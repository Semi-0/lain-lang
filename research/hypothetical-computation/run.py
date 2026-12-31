#!/usr/bin/env python3
"""Run the hypotheses lab with the unmodified preview installation."""
import argparse
import csv
import hashlib
import os
import re
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile

HERE = Path(__file__).resolve().parent
WORK = HERE / "examples"
VERSION = "v0.1.0-alpha.2"
PINS = ("3700179c3200ef440867c81c7b74c48a0177ce7d",  # runtime
        "26d57a4b79f394a22b03334b4f3e8d89fabe30a4",  # compiler
        "aba1603d7bab7b8953a7a88695a8c33ee0fa4eac")  # infrastructure
SEARCH = "7c27a723767fb2c224eee5a93776d7b7ec4f7740f1190a4e2af6446073eb4e28"
MODES = ("exhaustive", "chronological", "ddb", "upstream")


def installation(lain):
    root = lain.resolve(strict=True).parent
    info = (root / "BUILD-INFO").read_text()
    if (root / "VERSION").read_text().strip() != VERSION or not all(p in info for p in PINS):
        sys.exit(f"These experiments require the pinned {VERSION} distribution.")
    sources = list(root.glob("lib/*/propagators/runtime/ddb/search.lain"))
    if len(sources) != 1 or hashlib.sha256(sources[0].read_bytes()).hexdigest() != SEARCH:
        sys.exit("Unexpected search.lain. Revalidate the controls before changing the pin.")
    cp = os.pathsep.join(map(str, [*sorted((root / "lib").iterdir()), HERE]))
    return [root / "jre/bin/java", "-XX:ActiveProcessorCount=2", "-Xms128m", "-Xmx2304m",
            "-cp", cp, "clojure.main"]


def fixtures(java, selected):
    code = """(doseq [{:keys [id file stages]} (clojure.edn/read-string (slurp "../cases.edn"))]
               (println (str id "|" (or file (str id ".lain")) "|"
                             (pr-str (nth (last stages) 2)))))"""
    text = subprocess.check_output([*java, "-e", code], cwd=WORK, text=True, timeout=60)
    rows = [line.split("|") for line in text.splitlines()]
    result = [r for r in rows if not selected or r[0] == selected]
    if not result:
        sys.exit(f"Unknown fixture {selected}")
    return result


def live_example(lain, guide, home, env):
    pattern = r"<!-- lain: session=dispatch -->\n```lain\n(.*?)\n```\n\n```text\n(.*?)\n```"
    blocks = re.findall(pattern, guide.read_text(), re.DOTALL)
    if len(blocks) != 2:
        sys.exit("Missing live dispatch examples")
    source = "\n".join(code for code, _ in blocks) + "\n(session:quit)\n"
    expected = "\n".join(output for _, output in blocks) + "\n"
    r = subprocess.run([lain], cwd=home, env=env, input=source, capture_output=True,
                       text=True, timeout=180)
    if r.returncode or r.stdout != expected:
        sys.exit(f"Live dispatch transcript differs\n{r.stderr}\n{r.stdout[:1200]}")
    print("PASS live dispatch transcript", flush=True)


def cli(lain, cases):
    # Run real files from an unrelated directory. Stage markers are comments.
    with tempfile.TemporaryDirectory() as home:
        env = dict(HOME=home, LANG="C.UTF-8", PATH="/usr/bin:/bin",
                   JAVA_TOOL_OPTIONS="-XX:ActiveProcessorCount=2 -XX:TieredStopAtLevel=1 -Xmx2304m")
        for name, file, answer in cases:
            result = subprocess.run([lain, "run", (WORK / file).resolve()], cwd=home, env=env,
                                    input="", capture_output=True, text=True, timeout=180)
            errors = [x for x in result.stderr.splitlines() if not x.startswith("Picked up JAVA_TOOL_OPTIONS:")]
            if result.returncode or errors or answer not in result.stdout.splitlines():
                sys.exit(f"{name} expected {answer}\n{result.stderr}\n{result.stdout[:1200]}")
            print(f"PASS {name}  {answer}", flush=True)
            if name == "dispatch":
                live_example(lain, (WORK / file).with_name("README.md"), home, env)


def peaks(java, out, cases):
    if sys.platform != "linux" or not Path("/usr/bin/time").is_file() or not shutil.which("timeout"):
        sys.exit("The separate RSS measurement requires Linux, GNU time and timeout.")
    with tempfile.TemporaryDirectory() as tmp, (out / "peaks.csv").open("w") as stream:
        writer = csv.writer(stream, lineterminator="\n")
        writer.writerow(["case", "mode", "max_rss_kib", "signatures"])
        stats, rss = Path(tmp) / "cold.csv", Path(tmp) / "rss"
        for name, _, _ in cases:
            for mode in MODES:
                cmd = ["/usr/bin/time", "-f", "%M", "-o", rss, "timeout", "-k", "5", "180",
                       *java, "-m", "measure", stats, "forward", "0", name, mode]
                subprocess.run(cmd, check=True, cwd=WORK)
                with stats.open() as f:
                    signatures = " ".join(row["signature"] for row in csv.DictReader(f))
                writer.writerow([name, mode, int(rss.read_text()), signatures])
                stream.flush()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("task", choices=["cli", "verify", "measure", "peaks", "probes"])
    parser.add_argument("--lain", type=Path, default=shutil.which("lain"))
    parser.add_argument("--case", help="one fixture, e.g. delivery")
    parser.add_argument("--out", type=Path, help="directory for generated results")
    args = parser.parse_args()
    if not args.lain:
        parser.error("Pass --lain /path/to/lain or put lain on PATH.")
    if not args.out and args.task != "cli":
        parser.error("Pass --out pointing to a scratch directory.")
    for key in ["CLASSPATH", "JAVA_TOOL_OPTIONS", "JDK_JAVA_OPTIONS", "_JAVA_OPTIONS"]:
        os.environ.pop(key, None)
    lain = args.lain.absolute()
    java = installation(lain)
    if args.task == "cli":
        return cli(lain, fixtures(java, args.case))
    out = args.out.resolve()
    out.mkdir(parents=True, exist_ok=True)
    extra = [args.case] if args.case else []
    if args.task == "measure":
        for order in ["forward", "reverse"]:
            subprocess.run([*java, "-m", "measure", out / f"{order}.csv", order, "3", *extra],
                           cwd=WORK, check=True, timeout=2700)
    elif args.task == "peaks":
        peaks(java, out, fixtures(java, args.case))
    else:
        if args.task == "probes" and args.case:
            parser.error("The additional probes run as one group.")
        subprocess.run([*java, "-m", args.task, out, *extra], cwd=WORK, check=True, timeout=1200)


if __name__ == "__main__":
    main()
