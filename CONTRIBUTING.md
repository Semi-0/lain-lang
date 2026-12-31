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
first code line, runner, project, session and prerequisite.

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
| `<!-- lain: runner=entry project=examples/worlds -->` | Load the first block as an entry file before the World snapshot is taken. |
| `<!-- lain: runner=solve -->` | Use the live hypotheses project driver. Add `after=all.lain` for the final command of the enumeration example. |
| `<!-- lain: runner=trace -->` | Run the finite World model with its trace driver. |
| `<!-- lain: runner=ttms -->` or `<!-- lain: runner=ttms-input -->` | Check the TTMS counter or the two-input branching example with its research driver. |
| `<!-- lain: runner=views -->` | Load the composition adapter and verify its two-view declaration in a headless research session. |
| `<!-- lain: runner=amb -->` | Compare with the file-premise project's search expression and run its host. |

The [runtime scanner](docs/reference/host.md#inspect-operator-bindings)
checks applied operators. The checker also inspects realized calls and pipe
stages. Follow a reported location to the [library setup](docs/reference/libraries.md#load-a-library)
and check the example in that session. An inactive branch may never install
its calls. The research drivers use their own execution paths. A clean run
does not verify printed output, every possible branch, or inline API
signatures in prose. Compare changed transcripts with a real run.
