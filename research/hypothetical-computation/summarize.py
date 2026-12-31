#!/usr/bin/env python3
"""Check completeness and trace equivalence before aggregating paired timings."""
from collections import defaultdict
import csv
from pathlib import Path
from statistics import median
import sys

sys.dont_write_bytecode = True
from run import MODES

METRICS = ("ns", "cpu_ns", "bytes", "search_ns", "search_cpu_ns", "search_bytes")


def read(directory, filename):
    with (directory / filename).open() as f:
        return list(csv.DictReader(f))


def require(ok, context):
    if not ok:
        raise ValueError(f"Inconsistent benchmark data in {context}")


def summarize(directory):
    fingerprints = {}
    groups = defaultdict(list)
    for row in read(directory, "search.csv"):
        key = row["case"], row["mode"], row["stage"]
        require(key not in fingerprints, key)
        fingerprints[key] = row["signature"]
        groups[key[:2]].append(key)
    require(groups and all((case, mode) in groups for case, _ in groups for mode in MODES),
            "control coverage")
    samples = {pair: defaultdict(list) for pair in groups}
    for direction in ("forward", "reverse"):
        seen = set()
        for row in read(directory, direction + ".csv"):
            trial, pos = int(row["round"]), int(row["position"])
            order = MODES if (trial % 2 == 0) == (direction == "forward") else MODES[::-1]
            key = row["case"], row["mode"], row["stage"]
            require(row["mode"] == order[pos] and (trial, key) not in seen, key)
            require(fingerprints[key] == row["signature"], (key, direction, trial))
            seen.add((trial, key))
            if trial:
                samples[key[:2]][direction, trial].append([int(row[k]) for k in METRICS])
        require(seen == {(r, k) for r in range(4) for k in fingerprints}, direction)
    peaks = {}
    for row in read(directory, "peaks.csv"):
        key = row["case"], row["mode"]
        require(row["signatures"].split() == [fingerprints[k] for k in groups[key]], key)
        require(key not in peaks and int(row["max_rss_kib"]) > 0, key)
        peaks[key] = int(row["max_rss_kib"])
    require(peaks.keys() == groups.keys(), "peak coverage")
    with (directory / "timing.csv").open("w") as f:
        writer = csv.writer(f, lineterminator="\n")
        writer.writerow(["case", "mode", "samples", "min_ms", "median_ms", "max_ms",
                         "cpu_ms", "allocated_MB", "search_ms", "search_cpu_ms",
                         "search_allocated_MB", "max_rss_MiB"])
        for key, trials in samples.items():
            # Sum the stages of each run before taking its sample median.
            totals = [list(map(sum, zip(*rows))) for rows in trials.values()]
            elapsed = [t[0] for t in totals]
            stats = [min(elapsed), median(elapsed), max(elapsed)]
            stats.extend(median(values) for values in list(zip(*totals))[1:])
            writer.writerow([*key, len(totals), *(round(n / 1e6, 3) for n in stats),
                             round(peaks[key] / 1024, 2)])
    print(f"{len(fingerprints)} stage traces agree across the audit, eight runs and cold JVMs.")


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit("Usage: python3 summarize.py RESULTS_DIRECTORY")
    summarize(Path(sys.argv[1]))
