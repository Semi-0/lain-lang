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

    def test_the_source_is_responsible_for_its_imports(self):
        guide = Path(__file__).resolve().parents[1] / "examples/guide"
        doc = "".join(f"```lain\n{(guide / file).read_text()}\n```\n"
                      for file in ("ttms-counter.lain", "ttms-input.lain"))
        self.doc.write_text(doc)
        result = run_checker(self.doc)
        self.assertEqual(result.returncode, 0, result.stderr)
        self.doc.write_text(doc.replace("lain:ttms", "lain:unknown"))
        result = run_checker(self.doc)
        self.assertEqual(result.returncode, 1)
        self.assertEqual(result.stderr.count("Failed to import lain:unknown"), 2, result.stderr)

    def test_enumeration_checks_an_answer_and_rejects_a_missing_call(self):
        src = (Path(__file__).resolve().parents[1] / "examples/hypotheses/all.lain").read_text()
        self.doc.write_text(f"```lain\n{src}\n```\n")
        result = run_checker(self.doc)
        self.assertEqual(result.returncode, 0, result.stderr)
        self.doc.write_text(f"```lain\n{src}\n(unknown 5)\n```\n")
        result = run_checker(self.doc)
        self.assertEqual(result.returncode, 1)
        self.assertIn("unresolved operators unknown", result.stderr)

    def test_no_alternate_compiler(self):
        self.doc.write_text("<!-- lain: runner=solve -->\n```lain\n(unknown)\n```\n")
        result = run_checker(self.doc)
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("unknown Lain annotation", result.stderr)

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
        self.assertIn("document.md:23 Failed to import", log)


if __name__ == "__main__":
    unittest.main()
