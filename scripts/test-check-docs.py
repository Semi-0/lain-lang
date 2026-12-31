"""Integration checks against the pinned terminal, including missing imports."""
from pathlib import Path
import subprocess
import tempfile
import unittest


def run_checker(*args):
    return subprocess.run([Path(__file__).with_name("check-docs"), *args],
                          capture_output=True, text=True, timeout=180)


class CheckDocs(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.doc = Path(temp.name) / "document.md"

    def test_extract(self):
        self.doc.write_text("""````text
```lain
(ignored)
```
````
~~~lain
(first)
~~~
```lain
(second)
```
""")
        out = self.doc.parent / "extracted"
        result = run_checker("--extract", out, self.doc)
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertEqual([p.read_text() for p in sorted(out.iterdir())], ["(first)\n", "(second)\n"])
        self.assertIn("document.md:7 ", result.stdout)
        self.assertIn("document.md:10 ", result.stdout)

    def test_reject_outside_project(self):
        self.doc.write_text("<!-- lain: project=../ -->\n```lain\n(unknown)\n```\n")
        result = run_checker(self.doc)
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("escapes checkout", result.stderr)

    def test_ttms_runners_use_the_extracted_import(self):
        guide = Path(__file__).resolve().parents[1] / "examples/guide"
        runners = {"ttms": "ttms-counter.lain", "ttms-input": "ttms-input.lain"}
        doc = "".join(f"<!-- lain: runner={runner} -->\n```lain\n{(guide / file).read_text()}\n```\n"
                      for runner, file in runners.items())
        self.doc.write_text(doc)
        result = run_checker(self.doc)
        self.assertEqual(result.returncode, 0, result.stderr)
        for runner in runners:
            self.assertIn(f"{runner} driver ran {self.doc}:", result.stdout)

        self.doc.write_text(doc.replace("../guide/ttms.lain", "../guide/missing-ttms.lain"))
        result = run_checker(self.doc)
        self.assertEqual(result.returncode, 1)
        self.assertEqual(result.stderr.count("Lain import failed"), len(runners), result.stderr)

    def test_imports_and_independent_sessions(self):
        self.doc.write_text("""```lain
(missing 1)
```
<!-- lain: session=delayed -->
```lain
(triple 14)
```
<!-- lain: session=delayed -->
```lain
(load-lain "examples/guide/import/math.lain")
```
```lain
(triple 14)
```
```lain
(|> 3 missing-pipe)
```
```lain
(define a (network [x] (missing-inner x)))
(a 1)
```
```lain
(load-lain "examples/guide/import/not-here.lain")
```
""")
        result = run_checker(self.doc)
        self.assertEqual(result.returncode, 1)
        log = result.stdout + result.stderr
        self.assertIn("document.md:2 unresolved operators missing", log)
        self.assertIn(f"terminal {self.doc}:6, {self.doc}:10", log)
        self.assertIn("document.md:13 unresolved operators triple", log)
        self.assertIn("document.md:16 unresolved operators missing-pipe", log)
        self.assertIn("document.md:19 unresolved operators missing-inner", log)
        self.assertIn("document.md:23 environment effect failed", log)


if __name__ == "__main__":
    unittest.main()
