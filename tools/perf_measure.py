#!/usr/bin/env python3
"""Pengukuran performa xypi di HP asli via adb (metode sama sebelum/sesudah perbaikan).

Macrobenchmark tidak bisa dipakai di Redmi 9 ini: traced_probes crash saat
tracing (lihat logcat StartupBenchmark), jadi metrik library kosong.
Harness ini mengukur hal yang sama lewat jalur sistem:
- Cold start TTID: `am start -W` TotalTime (sampai frame pertama), median.
- Waktu sampai daftar tampil: timestamp logcat `Start proc` -> `XypiPerf:
  list-loaded` (resolusi ms, metode sama sebelum/sesudah).
- Frame scroll/rel: `dumpsys gfxinfo framestats`, durasi antar-IntendedVsync.
- PSS diam: `dumpsys meminfo` TOTAL PSS setelah idle 10 detik.
- CPU diam: sampel `top` 15 detik (layanan batas waktu mati default).

Pakai: python3 tools/perf_measure.py [--label SEBELUM] [--out hasil.json]
Prasyarat: onboarding selesai, drawer tampil, xypi terinstall (varian benchmark).
"""
import argparse
import json
import re
import statistics
import subprocess
import time

PKG = "id.xypi"
ACT = "id.xypi/.MainActivity"


def sh(*args, timeout=120):
    r = subprocess.run(["adb", "shell", *args], capture_output=True, text=True, timeout=timeout)
    return r.stdout


def pct(data, p):
    if not data:
        return None
    s = sorted(data)
    k = min(len(s) - 1, int(round((p / 100) * (len(s) - 1))))
    return round(s[k], 2)


def cold_ttid(runs=15):
    times = []
    for _ in range(runs):
        sh("am", "force-stop", PKG)
        out = sh("am", "start", "-W", "-n", ACT)
        m = re.search(r"TotalTime:\s*(\d+)", out)
        if m:
            times.append(int(m.group(1)))
        time.sleep(1)
    return {"runs": times, "median_ms": statistics.median(times) if times else None,
            "p90_ms": pct(times, 90)}


def _ts_to_ms(ts):
    h, m, s = ts.split(":")
    sec, ms = s.split(".")
    return ((int(h) * 60 + int(m)) * 60 + int(sec)) * 1000 + int(ms)


def time_to_list(runs=10):
    """Waktu proses mulai -> daftar aplikasi siap, dari timestamp logcat.

    Referensi: baris `Start proc <pid>:id.xypi` (ActivityManager).
    Akhir: baris `XypiPerf: list-loaded` pertama dari pid yang sama.
    Keduanya timestamp dinding logcat (resolusi ms) — metode sama
    dipakai sebelum dan sesudah perbaikan cache.
    """
    results = []
    for i in range(runs):
        sh("am", "force-stop", PKG)
        sh("logcat", "-c")
        sh("am", "start", "-n", ACT)
        time.sleep(5)
        out = subprocess.run(["adb", "logcat", "-d"], capture_output=True, text=True,
                             timeout=60).stdout
        start_ms = None
        pid = None
        list_ms = None
        for line in out.splitlines():
            m = re.match(r"\d{2}-\d{2} (\d{2}:\d{2}:\d{2}\.\d{3}).*Start proc (\d+):id\.xypi/", line)
            if m and start_ms is None:
                start_ms = _ts_to_ms(m.group(1))
                pid = m.group(2)
                continue
            m = re.match(r"\d{2}-\d{2} (\d{2}:\d{2}:\d{2}\.\d{3})\s+(\d+)\s+\d+ D XypiPerf: list-loaded", line)
            if m and pid is not None and m.group(2) == pid and list_ms is None:
                list_ms = _ts_to_ms(m.group(1))
        delta = (list_ms - start_ms) if (start_ms is not None and list_ms is not None) else None
        results.append({"run": i, "proc_to_list_ms": delta})
        time.sleep(1)
    vals = [r["proc_to_list_ms"] for r in results if r["proc_to_list_ms"] is not None]
    return {"runs": results, "median_ms": statistics.median(vals) if vals else None,
            "p90_ms": pct(vals, 90),
            "method": "logcat: Start proc -> XypiPerf list-loaded pertama (pid sama)"}


def frame_stats(mode):
    sh("am", "start", "-n", ACT)
    time.sleep(3)
    # Pastikan drawer di atas (bukan seksi bawah dari sesi sebelumnya).
    sh("input", "swipe", "540", "600", "540", "1800", "250")
    time.sleep(1)
    sh("dumpsys", "gfxinfo", PKG, "reset")
    if mode == "scroll":
        for _ in range(3):
            sh("input", "swipe", "400", "1700", "400", "500", "220")
            sh("input", "swipe", "400", "500", "400", "1700", "220")
    else:  # rail: x di tengah rel kanan (48dp ≈ 132px dari tepi kanan 1080)
        for _ in range(3):
            sh("input", "swipe", "1014", "750", "1014", "1600", "900")
            sh("input", "swipe", "1014", "1600", "1014", "750", "900")
    time.sleep(1)
    out = sh("dumpsys", "gfxinfo", PKG)
    result = {"frames": None, "p50_ms": None, "p90_ms": None, "p95_ms": None, "p99_ms": None}

    def grab(pat):
        m = re.search(pat, out)
        return int(m.group(1)) if m else None

    result["frames"] = grab(r"Total frames rendered:\s*(\d+)")
    result["p50_ms"] = grab(r"50th percentile:\s*(\d+)ms")
    result["p90_ms"] = grab(r"90th percentile:\s*(\d+)ms")
    result["p95_ms"] = grab(r"95th percentile:\s*(\d+)ms")
    result["p99_ms"] = grab(r"99th percentile:\s*(\d+)ms")
    m = re.search(r"HISTOGRAM:(.*)", out)
    if m:
        over167 = 0
        over33 = 0
        for bin_ms, count in re.findall(r"(\d+)ms=(\d+)", m.group(1)):
            b, c = int(bin_ms), int(count)
            if b >= 17:
                over167 += c
            if b >= 34:
                over33 += c
        result["over_16_7ms"] = over167
        result["over_33ms"] = over33
    result["note"] = "persentil & histogram dari ringkasan gfxinfo (resolusi 1 ms)"
    return result


def pss_idle():
    sh("am", "start", "-n", ACT)
    time.sleep(10)
    out = sh("dumpsys", "meminfo", PKG)
    m = re.search(r"TOTAL PSS:\s*(\d+)", out)
    return {"total_pss_kb": int(m.group(1)) if m else None, "detail": out[:2000]}


def cpu_idle(seconds=15):
    pid = sh("pidof", PKG).strip().split()
    if not pid:
        return {"error": "proses tidak jalan"}
    pid = pid[0]
    rounds = max(2, seconds // 5)
    samples = []
    out = sh("top", "-b", "-n", str(rounds), "-d", "5", "-p", pid, timeout=180)
    for line in out.splitlines():
        parts = line.split()
        if len(parts) >= 9 and parts[0] == pid:
            try:
                samples.append(float(parts[8]))
            except ValueError:
                pass
    return {"samples_pct": samples, "mean_pct": round(statistics.mean(samples), 2) if samples else None}


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--label", default="baseline")
    ap.add_argument("--out", default="")
    ap.add_argument("--with-list-timing", action="store_true")
    ap.add_argument("--only", default="", help="koma: ttid,list,scroll,rail,pss,cpu")
    args = ap.parse_args()
    only = set(args.only.split(",")) if args.only else None

    def want(name):
        return only is None or name in only

    result = {"label": args.label, "device": sh("getprop", "ro.product.model").strip(),
              "android": sh("getprop", "ro.build.version.release").strip()}
    if want("ttid"):
        print(f"[{args.label}] cold TTID ...", flush=True)
        result["cold_ttid"] = cold_ttid()
    if want("list") and args.with_list_timing:
        print(f"[{args.label}] time-to-list (video) ...", flush=True)
        result["time_to_list"] = time_to_list()
    if want("scroll"):
        print(f"[{args.label}] frame scroll ...", flush=True)
        result["frames_scroll"] = frame_stats("scroll")
    if want("rail"):
        print(f"[{args.label}] frame rail ...", flush=True)
        result["frames_rail"] = frame_stats("rail")
    if want("pss"):
        print(f"[{args.label}] PSS idle ...", flush=True)
        result["pss_idle"] = pss_idle()
    if want("cpu"):
        print(f"[{args.label}] CPU idle ...", flush=True)
        result["cpu_idle"] = cpu_idle()
    print(json.dumps(result, indent=2, ensure_ascii=False))
    if args.out:
        with open(args.out, "w") as f:
            json.dump(result, f, indent=2, ensure_ascii=False)


if __name__ == "__main__":
    main()
