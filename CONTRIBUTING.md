# Contributing to Lain

Use this repository for installation, the public guide, examples, and release
issues. Send implementation patches to the component that owns the behavior.
The [architecture guide](docs/architecture.md) links to each component.

For a bug, include the Lain version, the platform, a small program, and the
observed output. For a language proposal, show a small program and explain what
the existing constructs make difficult. Research notes, teaching examples, and
feedback from creative uses are welcome. The [open problems](docs/open-problems.md)
also welcome experiments, counterexamples, and proposals.

Run changed examples with the current compiler and runtime. For component
changes, run that repository's test suite and mention the result in the pull
request. The [release guide](docs/releasing.md) covers distribution changes.

## Check the Lain examples

From the checkout root, use Python 3.9 or newer and Git to extract every
fenced `lain` block in tracked Markdown. Pick a fresh output directory.
This mode writes numbered source files and prints each file's document,
first code line, project and session.

```bash
scripts/check-docs --extract ./extracted-lain
```

Checking executes Lain code and can load Clojure extensions, JARs and
project dependencies. Run it only on a trusted checkout. Use Java 21
and Clojure CLI. The first run downloads the pinned dependencies.

```bash
scripts/check-docs docs/projects.md
scripts/check-docs
python3 scripts/test-check-docs.py
scripts/check-examples  # requires the installed version in scripts/preview.env
```

Put imports of project libraries in the example's `.lain` source with
`load-lain` so readers can see and reuse them. Keep host setup in the
project when an operator needs native support.

A plain block starts in a fresh terminal project at the repository root.
Use the following HTML comments immediately above the opening fence when
the example needs another environment. Keep the setup instructions visible
in the prose too.

| Comment | Meaning |
| --- | --- |
| `<!-- lain: session=demo -->` | Use this on each part of a live example in one document. The checker scans after the last block so a later import can satisfy an earlier call. |
| `<!-- lain: project=templates/session-extension -->` | Load this directory's manifest and run from this directory. |

The first block in each group runs as a file beside its project.
Later blocks extend the same session. Use one annotation with both
`session` and `project` if needed. The checker uses the pinned
terminal runtime for every block. Put all package imports in the code.

The [runtime scanner](docs/reference/host.md#inspect-operator-bindings)
checks realized applications, including installed closure bodies and pipe
stages. Enumeration leaves the live root unassigned. For that case the
checker inspects a private copy under a verified assignment. Inactive
branches may never install their calls.

`scripts/check-examples` exercises `lain run` outside the checkout with a
fresh home and a system-only search path. It checks files under `examples`
and `templates`, selected answer lines, missing calls and graph output.
When you add an example, include an assertion for its observable result.
Compare documentation transcripts with a real run.
