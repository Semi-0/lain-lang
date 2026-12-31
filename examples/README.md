# Run the examples

Run these entries from the public checkout with the compiler and runtime
builds described in the [API reference](../docs/reference/README.md). Every
terminal project starts with the compiler basis, terminal combinators,
console, clock, and trace libraries installed. The matching runtime
provides these libraries when it opens either `lain run FILE` or `lain`.

| Entry files | Run |
| --- | --- |
| [First clock](hello.lain), [independent clocks](clocks.lain), [sample window](sample-window.lain), [inspection](inspection.lain) | `lain run examples/FILE.lain`. Enter `(session:quit)` to close the session. |
| [Constraints](constraints.lain), [composition](composition.lain), [filtered readings](cold-readings.lain) | `lain run examples/FILE.lain` |
| [Expressions](guide/expressions.lain), [recursion](guide/recursion.lain), [relations](guide/relations.lain), [structures](guide/structure.lain), [struct links](guide/struct-links.lain), [explicit propagators](guide/propagators.lain), [rendered inspection](guide/inspection.lain) | `lain run examples/guide/FILE.lain`. For a terminal drawing, put [Lain Renderer](https://github.com/Semi-0/lain-renderer) on `PATH`. |
| [Snapshot reflection](guide/reflection/main.lain) | `lain run examples/guide/reflection/main.lain`. Its manifest loads the reflection primitives and the World library's cell reference operator. |
| [Partial list sum](guide/partial-sum.lain) | Run `lain run examples/guide/partial-sum.lain`, then [supply the second reading](../docs/language-guide.md#sum-an-unfinished-list) in that session. |
| [Late binding](guide/late-binding.lain), [lazy function selection](guide/lazy-binding.lain), [bidirectional truth maintenance](guide/bidirectional-ttms.lain) | Start with `lain run examples/guide/FILE.lain`. Then enter the relevant [late binding](../docs/reference/inspection.md#inspect-a-late-bound-call), [lazy binding](../docs/language-guide.md#bind-a-function-through-a-lazy-branch), or [premise update](../docs/language-guide.md#propagate-truth-maintained-values-in-both-directions) forms. |
| [Alternatives](reference/alternatives.lain), [fare](reference/fare.lain), [trace snapshot](reference/trace-snapshot.lain), [water tank](reference/water-tank.lain) | `lain run examples/reference/FILE.lain` |
| [Explicit import](guide/import/main.lain), [conditional import](guide/import/lazy.lain) | Enter `examples/guide/import`, then run `lain run main.lain` or `lain run lazy.lain`. Each entry loads the neighboring [math library](guide/import/math.lain) and [visualizer stage](guide/import/visualizer.lain). |
| [Live project](live-project/main.lain) | `lain run examples/live-project/main.lain` starts the heartbeat. Follow [the project walkthrough](../docs/projects.md#load-another-source-file-during-a-session) to install its [alerts source](live-project/alerts.lain) into the running session. |
| [Transitions as messages](guide/steps.lain) | Try [a sequence of Lain calls](../docs/reference/inspection.md#pass-a-transition-as-a-message) with `lain repl examples/guide/steps.lain`. For [one state cell and timestamped deliveries](../docs/data-structures.md#trigger-a-step-with-a-network), run `clojure -Srepro -M ../reference/triggered-steps.clj` from `examples/hypotheses`. |
| [Temporal inputs](reference/ttms-input.clj) | From `examples/hypotheses`, run `clojure -Srepro -M ../reference/ttms-input.clj`. See [TTMS](../docs/data-structures.md#temporal-truth-maintenance). |
| [World records](worlds/data.lain), [World branching](worlds/branch.lain), [World rewriting](worlds/rewrite.lain) | `lain run examples/worlds/FILE.lain` with the [pinned preview source build](#run-from-source). The included [manifest](worlds/lain.edn) loads the World and situation-calculus library. |
| [Upstream structural DDB](hypotheses/upstream.lain) | Run `clojure -M:solve` from `examples/hypotheses`. Choose a chain of hypothetical networks that turns 5 into 41. |
| [Extend a question](hypotheses/open.lain), [watch every answer](hypotheses/all.lain), [inspect counts](hypotheses/finite.lain) | In `examples/hypotheses`, use `clojure -M:solve FILE.lain` or [feed a live solver](hypotheses/README.md#give-lain-another-hypothesis) with `clojure -M:solve -`. |
| [Full World trace](hypotheses/README.md#run-the-model) | In the same directory, run `clojure -M:trace model.lain` or use the project REPL to inspect the failures. |
| [Mixed choices](hypotheses/README.md#choose-a-definition-and-an-input), [bounded search](hypotheses/README.md#limit-the-search-and-connect-an-answer-early), [Pythagorean triples](hypotheses/README.md#search-a-finite-domain) | Run the pinned situation solver and render its decisions to standalone HTML. |
| [File-premise AMB search](file-premises/README.md) | Run the file selection and read its supported answer from the session receipt. |
| [Session extension project](../templates/session-extension/main.lain) | `lain run templates/session-extension/main.lain`. Its [manifest](../templates/session-extension/lain.edn) loads both the Lain source library and the custom Clojure primitive. |

Replace `FILE` with the linked filename without its `.lain` extension.
The [host reference](../docs/reference/host.md#run-the-host-examples) has commands
for the Clojure programs in `examples/reference`.

[Rendered CLI output for every example](rendered.md)

## Run from source

While the first installer release is pending, use Java and Clojure CLI to
run the examples against the pinned preview runtime. Paste this Bash
function into your shell. It runs from your current directory, including
the import examples that resolve relative paths there.

```bash
lain() {
    clojure -Sdeps '{:deps {io.github.Semi-0/lain-runtime-clojure
      {:git/url "https://github.com/Semi-0/lain-runtime-clojure.git"
       :git/sha "886e9ac21f954b062f506f8eb5c7298f7b8d186a"}}}' \
        -M -m propagators.runtime.cli "$@"
}
```

The runtime pin selects the matching compiler. World entry files enable
their library through the adjacent `lain.edn`.
