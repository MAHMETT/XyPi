#!/usr/bin/env python3
"""Validasi sinkronisasi resource i18n xypi.

Pakai: python3 tools/check_i18n.py [ROOT]
ROOT default adalah root repo (dua level di atas file ini).
"""
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

REQUIRED_PLURAL_CATEGORIES = {
    "id": {"other"},
    "en": {"one", "other"},
}
CLDR_CATEGORIES = {"zero", "one", "two", "few", "many", "other"}
LEGACY_LANGUAGE_MAP = {"in": "id", "iw": "he", "ji": "yi"}
PLACEHOLDER_RE = re.compile(r"%%|%(\d+)\$([ds])")
LANGUAGE_OPTION_RE = re.compile(
    r'LanguageOption\(\s*"([^"]+)"\s*,\s*"([^"]+)"\s*\)'
)


def normalize_language_tag(tag: str) -> str:
    parts = tag.split("-")
    parts[0] = LEGACY_LANGUAGE_MAP.get(parts[0].lower(), parts[0].lower())
    return "-".join(parts)


def locale_from_values_dir(directory: Path) -> str:
    suffix = directory.name[len("values-"):]
    if suffix.startswith("b+"):
        raw = suffix[2:].replace("+", "-")
    else:
        raw = suffix
    return normalize_language_tag(raw)


def placeholders(text: str) -> list[str]:
    tokens = []
    for match in PLACEHOLDER_RE.finditer(text):
        if match.group(0) == "%%":
            continue
        tokens.append(f"%{match.group(1)}${match.group(2)}")
    return tokens


def parse_strings(path: Path, failures: list[str]) -> dict[str, str]:
    try:
        root = ET.parse(path).getroot()
    except (OSError, ET.ParseError) as error:
        failures.append(f"FAIL: cannot parse {path}: {error}")
        return {}
    result = {}
    for element in root.findall("string"):
        name = element.attrib.get("name")
        if name is None:
            failures.append(f"FAIL: <string> without name in {path}")
            continue
        result[name] = "".join(element.itertext())
    return result


def parse_plurals(path: Path, failures: list[str]) -> dict[str, dict[str, str]]:
    try:
        root = ET.parse(path).getroot()
    except (OSError, ET.ParseError) as error:
        failures.append(f"FAIL: cannot parse {path}: {error}")
        return {}
    result = {}
    for element in root.findall("plurals"):
        name = element.attrib.get("name")
        if name is None:
            failures.append(f"FAIL: <plurals> without name in {path}")
            continue
        quantities = {}
        for item in element.findall("item"):
            quantity = item.attrib.get("quantity")
            if quantity is None:
                failures.append(f"FAIL: plural {name} item without quantity in {path}")
                continue
            quantities[quantity] = "".join(item.itertext())
        result[name] = quantities
    return result


def validate_plural_categories(
    plural_name: str,
    quantities: dict[str, str],
    locale: str,
    path: Path,
    failures: list[str],
) -> None:
    required = REQUIRED_PLURAL_CATEGORIES.get(locale)
    if required is None:
        failures.append(f"FAIL: add CLDR categories for {locale} ({path})")
    else:
        missing = sorted(required - set(quantities))
        if missing:
            failures.append(
                f"FAIL: plural {plural_name} for {locale} missing required CLDR categories "
                f"{missing} in {path}"
            )
    invalid = sorted(set(quantities) - CLDR_CATEGORIES)
    if invalid:
        failures.append(
            f"FAIL: plural {plural_name} for {locale} has unknown CLDR categories "
            f"{invalid} in {path}"
        )


def main() -> int:
    root = (
        Path(sys.argv[1]).resolve()
        if len(sys.argv) > 1
        else Path(__file__).resolve().parent.parent
    )
    res_dir = root / "app" / "src" / "main" / "res"
    failures: list[str] = []
    warnings: list[str] = []

    if not res_dir.is_dir():
        print(f"FAIL: missing resource directory {res_dir}")
        return 1

    source_strings_path = res_dir / "values" / "strings.xml"
    if not source_strings_path.is_file():
        print(f"FAIL: missing source strings {source_strings_path}")
        return 1
    source_strings = parse_strings(source_strings_path, failures)

    target_dirs = sorted(
        directory
        for directory in res_dir.iterdir()
        if directory.is_dir()
        and directory.name.startswith("values-")
        and (
            (directory / "strings.xml").is_file()
            or (directory / "plurals.xml").is_file()
        )
    )

    for directory in target_dirs:
        locale = locale_from_values_dir(directory)
        if locale not in REQUIRED_PLURAL_CATEGORIES:
            failures.append(f"FAIL: add CLDR categories for {locale}")
        strings_path = directory / "strings.xml"
        if strings_path.is_file():
            target_strings = parse_strings(strings_path, failures)
            missing = sorted(set(source_strings) - set(target_strings))
            extra = sorted(set(target_strings) - set(source_strings))
            if missing:
                failures.append(
                    f"FAIL: missing string keys for {locale} in {strings_path}: {missing}"
                )
            if extra:
                failures.append(
                    f"FAIL: extra string keys for {locale} in {strings_path}: {extra}"
                )
            for key in sorted(set(source_strings) & set(target_strings)):
                source_tokens = placeholders(source_strings[key])
                target_tokens = placeholders(target_strings[key])
                if source_tokens != target_tokens:
                    failures.append(
                        f"FAIL: placeholder mismatch for {locale} key '{key}': "
                        f"source={source_tokens} target={target_tokens}"
                    )
            for line_number, line in enumerate(
                strings_path.read_text(encoding="utf-8").splitlines(), start=1
            ):
                if "\u2014" in line:
                    warnings.append(
                        f"WARNING: em dash in {strings_path.relative_to(root)}:{line_number}"
                    )

        plurals_path = directory / "plurals.xml"
        if plurals_path.is_file():
            for line_number, line in enumerate(
                plurals_path.read_text(encoding="utf-8").splitlines(), start=1
            ):
                if "\u2014" in line:
                    warnings.append(
                        f"WARNING: em dash in {plurals_path.relative_to(root)}:{line_number}"
                    )

    source_plurals_path = res_dir / "values" / "plurals.xml"
    source_plurals: dict[str, dict[str, str]] = {}
    if source_plurals_path.is_file():
        source_plurals = parse_plurals(source_plurals_path, failures)
        if "id" not in REQUIRED_PLURAL_CATEGORIES:
            failures.append("FAIL: add CLDR categories for id")
        for plural_name, quantities in source_plurals.items():
            validate_plural_categories(
                plural_name, quantities, "id", source_plurals_path, failures
            )

    for directory in target_dirs:
        locale = locale_from_values_dir(directory)
        plurals_path = directory / "plurals.xml"
        if not plurals_path.is_file():
            continue
        target_plurals = parse_plurals(plurals_path, failures)
        missing = sorted(set(source_plurals) - set(target_plurals))
        extra = sorted(set(target_plurals) - set(source_plurals))
        if missing:
            failures.append(
                f"FAIL: missing plural keys for {locale} in {plurals_path}: {missing}"
            )
        if extra:
            failures.append(
                f"FAIL: extra plural keys for {locale} in {plurals_path}: {extra}"
            )
        for plural_name in sorted(set(target_plurals)):
            quantities = target_plurals[plural_name]
            if locale in REQUIRED_PLURAL_CATEGORIES:
                validate_plural_categories(
                    plural_name, quantities, locale, plurals_path, failures
                )
            source_items = source_plurals.get(plural_name)
            if source_items is None:
                continue
            if "other" not in source_items:
                failures.append(
                    f"FAIL: source plural '{plural_name}' has no 'other' quantity in "
                    f"{source_plurals_path}"
                )
                continue
            source_other_tokens = placeholders(source_items["other"])
            for quantity, text in sorted(quantities.items()):
                expected = (
                    placeholders(source_items[quantity])
                    if quantity in source_items
                    else source_other_tokens
                )
                actual = placeholders(text)
                if actual != expected:
                    failures.append(
                        f"FAIL: plural placeholder mismatch for {locale} "
                        f"'{plural_name}' quantity '{quantity}': "
                        f"source={expected} target={actual}"
                    )

    option_path = (
        root
        / "app"
        / "src"
        / "main"
        / "java"
        / "id"
        / "xypi"
        / "ui"
        / "settings"
        / "LanguageOption.kt"
    )
    if not option_path.is_file():
        failures.append(f"FAIL: missing LanguageOption.kt at {option_path}")
    else:
        pairs = LANGUAGE_OPTION_RE.findall(option_path.read_text(encoding="utf-8"))
        if not pairs:
            failures.append(f"FAIL: no LanguageOption entries found in {option_path}")
        option_tags = [normalize_language_tag(tag) for tag, _ in pairs]
        duplicates = sorted(
            {tag for tag in option_tags if option_tags.count(tag) > 1}
        )
        if duplicates:
            failures.append(
                f"FAIL: duplicate LanguageOption languageTag entries: {duplicates}"
            )
        shipped_tags = {"id"} | {
            locale_from_values_dir(directory) for directory in target_dirs
        }
        option_tag_set = set(option_tags)
        if option_tag_set != shipped_tags:
            missing = sorted(shipped_tags - option_tag_set)
            extra = sorted(option_tag_set - shipped_tags)
            failures.append(
                "FAIL: LanguageOption tags must match shipped values-* plus fallback id: "
                f"missing={missing} extra={extra}"
            )
        endonyms = [endonym for _, endonym in pairs]
        sorted_endonyms = sorted(endonyms, key=str.casefold)
        if endonyms != sorted_endonyms:
            failures.append(
                "FAIL: LanguageOption list is not sorted A-Z by endonym (casefold): "
                f"actual={endonyms} expected={sorted_endonyms}"
            )

    for warning in warnings:
        print(warning)
    for failure in failures:
        print(failure)
    if failures:
        print(f"FAIL: i18n validation failed with {len(failures)} failure(s)")
        return 1
    locales = ", ".join(locale_from_values_dir(d) for d in target_dirs) or "none"
    print(
        f"OK: i18n validation passed ({len(source_strings)} source strings; "
        f"target locales: {locales}; warnings: {len(warnings)})"
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
