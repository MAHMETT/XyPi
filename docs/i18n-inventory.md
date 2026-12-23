# i18n Candidate Inventory

## Purpose

Freeze the full candidate language inventory and admission criteria before any production catalog translation starts. The list is derived programmatically from the installed JDK, not hand-authored. Statuses in this document are snapshots for step 2; step 5 fills batches and step 6 freezes/updates statuses. A locale moves to `admitted` only when its reviewer name is recorded in the Reviewer column.

## Admission criteria (user decisions 1A / 2A / 3A)

- **1A: variants:** Variant locales (`zh-Hans`, `zh-Hant`, `sr-Latn`, `sr-Cyrl`, `pt-BR`, `pt-PT`) are candidates only when they receive separate translation and separate review. They are listed separately from their base languages (`zh`, `sr`, `pt`).
- **2A: admission:** A locale is `admitted` only if it has a complete translation, correct plural rules/forms, and a native reviewer recorded; RTL locales also require an RTL audit.
- **3A: initial state:** Indonesian is the `fallback-default` in `values/` (not a `values-*` folder); English is `candidate-batch-1` (the complete English AI draft is present in the working tree on branch `feat/multi-language`, uncommitted, but pending native review and not `admitted`, so it must not ship in a release yet); every other candidate is `ditunda` with no reviewer assigned. Nothing is `admitted` in this step.

## Source and generation method

- JDK used: OpenJDK 27.0.1.1+4 (Temurin-27.0.1.1+4), the build daemon JVM.
- Candidate source: `java.util.Locale.getISOLanguages()`.
- Canonicalization: `Locale.forLanguageTag(code).toLanguageTag()`, deduplicated (raw legacy aliases collapse to modern canonical tags).
- Exact invocation used: `java /tmp/opencode/GenerateInventory.java` (Java source-file mode; prints table rows; `java` is JDK 27.0.1.1+4).
- Counts: **188 raw ISO language codes → 185 unique canonical base tags** (3 raw aliases collapsed: `in`→`id`, `iw`→`he`, `ji`→`yi`). **6 variant rows** added separately. **1 fallback row** (`id`, `values/`). Candidate base rows excluding fallback: 184. Total table rows: **191** (185 base + 6 variants = 184 candidates + 1 fallback + 6 variants).
- All base codes returned by `getISOLanguages()` are two-letter codes; no base tag needs the `b+` form. Variants use `values-b+<tag with '-' replaced by '+'>`.

## Legacy Android qualifier mapping

JDK 27 canonicalizes to modern BCP-47 tags, while Android resource qualifiers use legacy codes. The mapping is explicit and applied in the table below, never silently mixed:

| Canonical BCP-47 | Raw JDK alias | Android res folder when qualified | Note |
|---|---|---|---|
| `id` | `in` | `values-in` | Indonesian; this inventory uses `values/` because it is `fallback-default` |
| `he` | `iw` | `values-iw` | Hebrew (RTL) |
| `yi` | `ji` | `values-ji` | Yiddish; legacy analog of `in`/`iw` (not explicitly named in the plan, flagged for confirmation) |

All other two-letter canonical tags map to `values-<tag>`. Tags containing a subtag (`-`) map to `values-b+<tag>` with `-` → `+` (e.g. `zh-Hans` → `values-b+zh+Hans`).

## Status definitions

- `fallback-default`: Indonesian default source in `values/`; ultimate fallback, not a `values-*` folder.
- `candidate-batch-1`: English candidate for batch 1; English AI draft is complete in the working tree (branch `feat/multi-language`, uncommitted) but pending native review and admission before it may ship.
- `ditunda`: Deferred candidate; no batch/reviewer yet.
- `admitted`: Not used yet. Requires complete translation + correct plurals + native reviewer (and RTL audit for RTL); reviewer name must be recorded in the Reviewer column. Step 5 defines batches; step 6 freezes/updates statuses.

## Step 6 provisional freeze

Shipping set for this branch is provisionally frozen as the Indonesian fallback (`id`, `values/`) plus the English candidate (`en`, `values-en/`, status `candidate-batch-1`). English is a complete AI draft present in the working tree; native review is still pending, so English is not `admitted` and must not be included in a release build until its reviewer is recorded above. The build currently filters locales to `in,en` (`localeFilters`) with a generated locale config, so a release before admission must either wait for the review or drop `en` from the build. All other candidate locales remain `ditunda`. Validate with `python3 tools/check_i18n.py .` (138 source strings; target locale `en`).

## Base languages (185 canonical base tags)

Reviewer column is intentionally empty in this step.

| BCP-47 | Android res folder | Reviewer | Status |
|---|---|---|---|
| aa | values-aa | | ditunda |
| ab | values-ab | | ditunda |
| ae | values-ae | | ditunda |
| af | values-af | | ditunda |
| ak | values-ak | | ditunda |
| am | values-am | | ditunda |
| an | values-an | | ditunda |
| ar | values-ar | | ditunda |
| as | values-as | | ditunda |
| av | values-av | | ditunda |
| ay | values-ay | | ditunda |
| az | values-az | | ditunda |
| ba | values-ba | | ditunda |
| be | values-be | | ditunda |
| bg | values-bg | | ditunda |
| bh | values-bh | | ditunda |
| bi | values-bi | | ditunda |
| bm | values-bm | | ditunda |
| bn | values-bn | | ditunda |
| bo | values-bo | | ditunda |
| br | values-br | | ditunda |
| bs | values-bs | | ditunda |
| ca | values-ca | | ditunda |
| ce | values-ce | | ditunda |
| ch | values-ch | | ditunda |
| co | values-co | | ditunda |
| cr | values-cr | | ditunda |
| cs | values-cs | | ditunda |
| cu | values-cu | | ditunda |
| cv | values-cv | | ditunda |
| cy | values-cy | | ditunda |
| da | values-da | | ditunda |
| de | values-de | | ditunda |
| dv | values-dv | | ditunda |
| dz | values-dz | | ditunda |
| ee | values-ee | | ditunda |
| el | values-el | | ditunda |
| en | values-en | AI draft — native review pending | candidate-batch-1 |
| eo | values-eo | | ditunda |
| es | values-es | | ditunda |
| et | values-et | | ditunda |
| eu | values-eu | | ditunda |
| fa | values-fa | | ditunda |
| ff | values-ff | | ditunda |
| fi | values-fi | | ditunda |
| fj | values-fj | | ditunda |
| fo | values-fo | | ditunda |
| fr | values-fr | | ditunda |
| fy | values-fy | | ditunda |
| ga | values-ga | | ditunda |
| gd | values-gd | | ditunda |
| gl | values-gl | | ditunda |
| gn | values-gn | | ditunda |
| gu | values-gu | | ditunda |
| gv | values-gv | | ditunda |
| ha | values-ha | | ditunda |
| he | values-iw | | ditunda |
| hi | values-hi | | ditunda |
| ho | values-ho | | ditunda |
| hr | values-hr | | ditunda |
| ht | values-ht | | ditunda |
| hu | values-hu | | ditunda |
| hy | values-hy | | ditunda |
| hz | values-hz | | ditunda |
| ia | values-ia | | ditunda |
| id | values/ | | fallback-default |
| ie | values-ie | | ditunda |
| ig | values-ig | | ditunda |
| ii | values-ii | | ditunda |
| ik | values-ik | | ditunda |
| io | values-io | | ditunda |
| is | values-is | | ditunda |
| it | values-it | | ditunda |
| iu | values-iu | | ditunda |
| ja | values-ja | | ditunda |
| jv | values-jv | | ditunda |
| ka | values-ka | | ditunda |
| kg | values-kg | | ditunda |
| ki | values-ki | | ditunda |
| kj | values-kj | | ditunda |
| kk | values-kk | | ditunda |
| kl | values-kl | | ditunda |
| km | values-km | | ditunda |
| kn | values-kn | | ditunda |
| ko | values-ko | | ditunda |
| kr | values-kr | | ditunda |
| ks | values-ks | | ditunda |
| ku | values-ku | | ditunda |
| kv | values-kv | | ditunda |
| kw | values-kw | | ditunda |
| ky | values-ky | | ditunda |
| la | values-la | | ditunda |
| lb | values-lb | | ditunda |
| lg | values-lg | | ditunda |
| li | values-li | | ditunda |
| ln | values-ln | | ditunda |
| lo | values-lo | | ditunda |
| lt | values-lt | | ditunda |
| lu | values-lu | | ditunda |
| lv | values-lv | | ditunda |
| mg | values-mg | | ditunda |
| mh | values-mh | | ditunda |
| mi | values-mi | | ditunda |
| mk | values-mk | | ditunda |
| ml | values-ml | | ditunda |
| mn | values-mn | | ditunda |
| mo | values-mo | | ditunda |
| mr | values-mr | | ditunda |
| ms | values-ms | | ditunda |
| mt | values-mt | | ditunda |
| my | values-my | | ditunda |
| na | values-na | | ditunda |
| nb | values-nb | | ditunda |
| nd | values-nd | | ditunda |
| ne | values-ne | | ditunda |
| ng | values-ng | | ditunda |
| nl | values-nl | | ditunda |
| nn | values-nn | | ditunda |
| no | values-no | | ditunda |
| nr | values-nr | | ditunda |
| nv | values-nv | | ditunda |
| ny | values-ny | | ditunda |
| oc | values-oc | | ditunda |
| oj | values-oj | | ditunda |
| om | values-om | | ditunda |
| or | values-or | | ditunda |
| os | values-os | | ditunda |
| pa | values-pa | | ditunda |
| pi | values-pi | | ditunda |
| pl | values-pl | | ditunda |
| ps | values-ps | | ditunda |
| pt | values-pt | | ditunda |
| qu | values-qu | | ditunda |
| rm | values-rm | | ditunda |
| rn | values-rn | | ditunda |
| ro | values-ro | | ditunda |
| ru | values-ru | | ditunda |
| rw | values-rw | | ditunda |
| sa | values-sa | | ditunda |
| sc | values-sc | | ditunda |
| sd | values-sd | | ditunda |
| se | values-se | | ditunda |
| sg | values-sg | | ditunda |
| si | values-si | | ditunda |
| sk | values-sk | | ditunda |
| sl | values-sl | | ditunda |
| sm | values-sm | | ditunda |
| sn | values-sn | | ditunda |
| so | values-so | | ditunda |
| sq | values-sq | | ditunda |
| sr | values-sr | | ditunda |
| ss | values-ss | | ditunda |
| st | values-st | | ditunda |
| su | values-su | | ditunda |
| sv | values-sv | | ditunda |
| sw | values-sw | | ditunda |
| ta | values-ta | | ditunda |
| te | values-te | | ditunda |
| tg | values-tg | | ditunda |
| th | values-th | | ditunda |
| ti | values-ti | | ditunda |
| tk | values-tk | | ditunda |
| tl | values-tl | | ditunda |
| tn | values-tn | | ditunda |
| to | values-to | | ditunda |
| tr | values-tr | | ditunda |
| ts | values-ts | | ditunda |
| tt | values-tt | | ditunda |
| tw | values-tw | | ditunda |
| ty | values-ty | | ditunda |
| ug | values-ug | | ditunda |
| uk | values-uk | | ditunda |
| ur | values-ur | | ditunda |
| uz | values-uz | | ditunda |
| ve | values-ve | | ditunda |
| vi | values-vi | | ditunda |
| vo | values-vo | | ditunda |
| wa | values-wa | | ditunda |
| wo | values-wo | | ditunda |
| xh | values-xh | | ditunda |
| yi | values-ji | | ditunda |
| yo | values-yo | | ditunda |
| za | values-za | | ditunda |
| zh | values-zh | | ditunda |
| zu | values-zu | | ditunda |

## Variants (6 candidate rows; separate translation and review per 1A)

These are only candidates when they have separate translation and review from their base language.

| BCP-47 | Android res folder | Reviewer | Status |
|---|---|---|---|
| zh-Hans | values-b+zh+Hans | | ditunda |
| zh-Hant | values-b+zh+Hant | | ditunda |
| sr-Latn | values-b+sr+Latn | | ditunda |
| sr-Cyrl | values-b+sr+Cyrl | | ditunda |
| pt-BR | values-b+pt+BR | | ditunda |
| pt-PT | values-b+pt+PT | | ditunda |

## Unverified / follow-up before release

- **Native review:** English (`values-en`) is a complete AI draft with status `candidate-batch-1`, not `admitted`; it must be natively reviewed before merge/release, or removed from `localeFilters`. Review-flagged ambiguities: `status_active`/`status_inactive`, `status_visible`, `pause_cancel`, `stats_range_last_24h`, `onboarding_finish`.
- **Pluralization debt:** Non-plural English count strings are grammatically wrong for count 1 (`settings_permissions_summary`, `settings_limit_minutes`/`settings_limits_count` style values, apps count); convert them to plurals before admission, and apply the same check to future locales.
- **Unverified on API 26-32:** No API<33 device/emulator was available; the disabled Language row, its footer, and follow-system behavior are code-review only.
- **Unverified real TalkBack:** Only uiautomator semantics (`checkable`/`checked`) were verified; spoken radio announcements were not tested.
- **Unverified macrobenchmark runtime:** The `UiAutomation` locale pin compiles, but baseline profile generation was not run on device; generate once on API 33+ and API <33 to confirm pin behavior/failure messages.
- **Unverified API 35+ behavior:** The generated `xml-v35` locale config has no `defaultLocale` attribute (observed); behavior on API 35+ devices was not tested (test device was API 33).
- **Modal visibility caveat:** Pause/Block locale switching while resumed was verified without crash, but visual "over third-party app" appearance was not proven (task-visibility caveat from step 1).
- **Validator gaps (`tools/check_i18n.py`):** Does not yet reject empty string values, check `app_name` stays `xypi`, cross-check `localeFilters` in `app/build.gradle.kts` against `values-*` folders, or enforce `admitted`/reviewer status in this inventory.
- **Future-locale prerequisites:** Tag matching must prefer exact tag before primary-subtag fallback before region/script variants (`pt-BR`/`pt-PT`, `zh-Hans`/`zh-Hant`) can be admitted; RTL locales require the RTL screen audit already stated in admission criteria.
- **Breadth gap:** 189 candidate locales remain `ditunda` (no translation or reviewer yet); the "almost all system languages" goal is not met — locales move only via the admission criteria above.
