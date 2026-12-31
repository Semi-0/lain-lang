# Run the examples

[Install the preview](../docs/install.md) or run `lain update v0.1.0-alpha.2`.
From the root of this checkout, use **`lain run PATH`**. Every entry file
imports the packages it needs. With `lain repl PATH` you can keep exploring
and see the result of each expression you type. Use `(session:quit)` to
leave. For a finite program in a script, redirect standard input from
`/dev/null` to exit when the file finishes.

```bash
lain run examples/hypotheses/upstream.lain
```

You can also run `lain` and paste the contents of a file. Start in the
file's directory when it uses relative imports or a project manifest.
The [library guide](../docs/reference/libraries.md#load-a-library)
lists built-ins and imports. To see the drawings below, put the optional
[renderer](../docs/reference/inspection.md#load-a-visualization-helper)
on `PATH`. Without it, `visualize` prints the graph as EDN.

| Try | Command | What to look for |
| --- | --- | --- |
| [A clock](hello.lain) | `lain run examples/hello.lain` | A greeting on each tick with the premise and timestamp |
| [Two clocks](clocks.lain) | `lain run examples/clocks.lain` | Withdraw one premise and watch the other clock continue |
| [A contradiction](guide/contradiction.lain) | `lain run examples/guide/contradiction.lain` | Inspect the conflicting values and see which premise still supports the answer after a retraction |
| [A missing addend](constraints.lain) | `lain run examples/constraints.lain` | Propagation in reverse finds 3 |
| [A lazy Fibonacci list](guide/lazy-fibonacci.lain) | `lain run examples/guide/lazy-fibonacci.lain` | Three readers ask for five, eight and three terms from the same list. [Trace](rendered.md#a-lazy-fibonacci-list) |
| [Sibling calls](guide/lexical-scope.lain) | `lain run examples/guide/lexical-scope.lain` | Three networks capture different cells named `x`. One waits for its input. [Trace](rendered.md#sibling-calls-and-lexical-scope) |
| [The missing Fibonacci number](guide/fibonacci.lain) | `lain run examples/guide/fibonacci.lain` | An unfinished list supplies the first seed. A constraint fills in 34 after the second arrives. [Trace](rendered.md#the-missing-fibonacci-number) |
| [Tail recursion](guide/recursion.lain) | `lain run examples/guide/recursion.lain` | An accumulator reaches 15 |
| [An unfinished list](guide/partial-sum.lain) | `lain run examples/guide/partial-sum.lain` | The first sum is 7, then the second reaches 12 |
| [A late definition](guide/late-binding.lain) | `lain run examples/guide/late-binding.lain` | A waiting call wakes up and prints 42 |
| [Sibling source files](guide/import/main.lain) | `lain run examples/guide/import/main.lain` | A local library supplies a network and another supplies its visualizer |
| [Premises](guide/bidirectional-ttms.lain) | `lain run examples/guide/bidirectional-ttms.lain` | A second reading travels in the opposite direction |
| [Timestamped inputs](guide/ttms-input.lain) | `lain run examples/guide/ttms-input.lain` | Two inputs select different `if` and `cond` branches |
| [A network as a message](guide/ttms-commands.lain) | `lain run examples/guide/ttms-commands.lain` | Send a different step on each event |
| [A triggered reducer](guide/ttms-counter.lain) | `lain run examples/guide/ttms-counter.lain` | A derived event changes a counter |
| [Hypotheses](hypotheses/README.md) | `lain run examples/hypotheses/upstream.lain` | One chain turns 5 into 41 |
| [Search tree](hypotheses/main.lain) | `lain run examples/hypotheses/main.lain` | Three proposals are pruned and one chain is verified |
| [Choosing between files](file-premises/README.md) | `lain run examples/file-premises/main.lain` | See why one definition fails |
| [World branching](worlds/branch.lain) | `lain run examples/worlds/branch.lain` | Branch and replay without changing the parent |
| [World rewriting](worlds/rewrite.lain) | `lain run examples/worlds/rewrite.lain` | Compare two definitions with a baseline |
| [Reflection](guide/reflection/main.lain) | `lain run examples/guide/reflection/main.lain` | Inspect both ends of a connection |
| [Live project](live-project/main.lain) | `lain run examples/live-project/main.lain` | [Add a consumer](../docs/projects.md#load-another-source-file-during-a-session) to an active clock |
| [Host extension](../templates/session-extension/main.lain) | `lain run templates/session-extension/main.lain` | Load a trusted Clojure bundle plus local Lain source |

[Complete CLI drawings](rendered.md) · [Host API examples in Clojure](../docs/reference/host.md#run-the-host-examples)

Individual libraries such as `steps.lain` and `math.lain` only define
names. Running one by itself is quiet. Start a REPL with it or run the
entry that uses it.

## Run from source

As an alternative to the [installer](../docs/install.md), use Java and Clojure CLI to
run the examples against the pinned preview runtime. Paste this Bash
function into your shell. It starts the same terminal compiler as the installed command.

```bash
lain() {
    clojure -Sdeps '{:deps {io.github.Semi-0/lain-runtime-clojure
      {:git/url "https://github.com/Semi-0/lain-runtime-clojure.git"
       :git/sha "3700179c3200ef440867c81c7b74c48a0177ce7d"}}}' \
        -M -m propagators.runtime.cli "$@"
}
```

The runtime pin selects the matching compiler and infrastructure. Package
imports and project files work exactly as in the installed session. The
launcher commands for installing another version require the installer.
