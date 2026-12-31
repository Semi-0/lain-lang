# Lain libraries and primitives

The terminal loads the compiler basis, truth maintenance, the time and
console libraries, combinators, and the tracer when it opens a session.
`visualize` ships with the terminal. The optional renderer executable
draws the graph that `visualize` sends to the console. The World library
uses a project manifest. The dependency-directed backtracking library
runs in the companion research checkout.

| Library | What it provides |
| --- | --- |
| [Compiler basis](#compiler-basis) | Arithmetic, comparisons, cells, lists, routing, and predicates |
| [Combinators](#combinators) | Pipelines, composition, field access, filters, and event history |
| [Time](#time) | Wall-clock input with premise support |
| [Console I/O and events](#console-io-and-events) | Print values, echo on input, and replace event payloads |
| [Tracer](#tracer) | Capture graph views and choose their detail |
| [Snapshot reflection](inspection.md#inspect-a-frozen-network-snapshot) | Inspect individual cells and propagators through a project extension |
| [Visualizer and renderer](#visualizer-and-renderer) | Draw observed topology and render exported EDN |
| [Truth maintenance](#truth-maintenance) | Attach, believe, and retract the premises supporting values |
| [World API](../world-api.md#world-operations) | Branch, observe, rewrite, and replay isolated programs |
| [Dependency-directed backtracking](#dependency-directed-backtracking) | Experimental choice, learning, and repair |

[Run the pinned preview](../../examples/README.md#run-from-source) · [Terminal CLI](../cli.md) · [Language forms](language.md)

## Load a library

Start with [the pinned terminal](../../examples/README.md#run-from-source).
The project you open determines which names a call can use. Run the
commands below from the public checkout unless a directory is specified.

| If your code uses | How to load it |
| --- | --- |
| Arithmetic, lists, `p:slot`, `premise-input`, `premise-retract` | Start `lain`. Its standard environment supplies the compiler basis and distributed truth maintenance. |
| `struct`, `slot`, `\|>`, `compose`, `history`, `constraint:+` | Start `lain`. The terminal installs combinators and loads its [source library](https://github.com/Semi-0/lain-runtime-clojure/blob/990c8ca074c2bdd60316341ec9820c2b2da085af/src/propagators/runtime/terminal.lain). |
| `time:in`, `time:forever`, `event:substitute`, `console:out`, `console:echo` | Start `lain`. Time and console I/O are separate libraries loaded together. |
| `tracer:high-level`, `trace`, `visualize`, `observe` | Start `lain`. For drawings, add [the renderer](inspection.md#load-a-visualization-helper) to `PATH` before launch. |
| `data:record`, `data:vector`, `world:current`, `tell`, `extend` | Put `{:world true}` in `lain.edn` beside your entry file. Try `lain run examples/worlds/branch.lain`. |
| `network:once`, `neighbors`, `node-info` | Use `lain run examples/guide/reflection/main.lain`. Copy the [manifest](../../examples/guide/reflection/lain.edn) and [extension](../../examples/guide/reflection/reflection.clj) together to reuse these operators. |
| `hypo-net`, live `ddb:solve` | From `examples/hypotheses`, run `clojure -M:solve -`. For an exported goal and `ddb:tree`, use [the project REPL](../../examples/hypotheses/README.md#solve-it-in-the-repl). |
| `amb`, `learn`, `backtrack` in the file selection example | From `examples/file-premises`, run [`clojure -M run.clj`](../../examples/file-premises/README.md). |
| `ttms:init`, `ttms:scan`, `ttms:apply-step` | In a research program run from `examples/ttms`, use `(load-lain "../guide/ttms.lain")`. See [the counter example](../data-structures.md#turn-a-ttms-reading-into-a-state-update). |
| Your own Lain network | Call `(load-lain "examples/guide/import/math.lain")` for one file, or add `:sources` to [the project manifest](../projects.md#import-source-and-host-extensions). |
| Your own Clojure primitive | Add a factory under `:extensions` in `lain.edn`. See [the independent project template](../../templates/session-extension/README.md). |

Run `(session:undefined)` after submitting your code to
[find a missing import](../projects.md#find-a-missing-import). For host code,
`open-project` installs the terminal environment. A bare `create-session`
has a different set of bindings. [Inspect a name](host.md#inspect-operator-bindings)
in the exact project where you need it.

## Compiler basis

In signatures below, brackets around an argument mark it as optional.
Use plain arguments when you write the call. A name such as `'temperature`
is a quoted symbol. An unquoted name resolves to a cell.

| Primitive | Meaning |
| --- | --- |
| `+`, `-`, `*`, `/` | Add, subtract, multiply, and divide input values. |
| `<`, `<=`, `>`, `>=`, `=` | Compare ready values. |
| `not`, `str` | Negate truthiness or concatenate string representations. |
| `(-> a b …)` | Forward content through adjacent cells from left to right. |
| `(<-> a b …)` | Connect adjacent cells in both directions. Each connection propagates information to the other cell. |
| `(switch value condition [out])` | Forward `value` when `condition` permits it. The terminal also provides a one-argument stage constructor. |
| `(select condition then else [out])` | Forward the chosen cell to one output. Use the `if` form when the branch topology itself should be built lazily. |
| `(branch condition then-in then-out else-in else-out)` | Route the selected input to its corresponding output cell. |
| `(list values …)`, `(cons head tail)` | Build a linked list or prepend one element. `(list)` creates the empty-list value. |
| `(car list)`, `(cdr list)` | Read the head and tail of a linked list. |
| `p:cons`, `p:car`, `p:cdr` | List construction and access. [All `p:` propagators and argument orders](../language-guide.md#explicit-propagators). |
| `(apply operator arguments)` | Apply an operator to arguments supplied as a linked list. |
| `(p:slot key collection)` | Read the field at `key`. For a field of a `struct`, use a key such as `'temperature`. |
| `(p:slot key cell collection)` | Connect `cell` and the field in both directions. The collection's field protocol determines which keys it accepts. |
| `nothing?`, `contradiction?`, `value?` | Inspect the strongest information in a cell. On a pending input these predicates wait. On a contradiction only `contradiction?` emits true. |
| `symbol?`, `string?`, `number?`, `boolean?` | Classify a ready value by its type. |
| `cell?`, `network?`, `closure?` | Detect a cell identifier, a network value, or a compiler closure. |
| `behavior?`, `tms?` | Inspect behavior values or distributed truth-maintenance values. |
| `(call-graph closure [out])`, `(p:call-graph closure [out])` | Produce the graph for a callable, with potential and observed calls where available. |
| `(execute-sub-env expression parent-env …)` | Evaluate a source datum inside a child of a supplied compiler environment. This is a host-oriented primitive. |

Predicate operators accept an optional explicit output cell. For
definitions, lexical cells, and lazy branches, see the [language guide](../language-guide.md).
[Compiler basis source](https://github.com/Semi-0/lain-compiler/blob/9f4630af0ef9ecb4baccc7bd823cfeab3f8313b3/src/propagators/compiler/compiler/basis.clj)

## Combinators

| Primitive | Meaning |
| --- | --- |
| `(\|> input stage …)` | Wire an input through unary stages in the order written. With no stages, the input and result are connected directly. |
| `(compose outer … inner)` | Build a unary stage that applies the supplied stages from right to left. With no stages it connects its input to the result. |
| `(switch predicate)` | Build a unary stage that forwards its input when the predicate network yields a truthy value. |
| `(struct key value …)` | Build a collection of live fields. Use distinct quoted symbols for the keys. Each value expression supplies the corresponding cell. |
| `(slot key)` | Build a unary stage that reads a symbol-keyed field. Use it in a pipe or call it directly with a collection. |
| `(history capacity)` | Build a stage retaining at most the last `capacity` arrivals in a vector. Capacity is a positive integer. An active event is counted by source and stamp; a scalar is added when it differs from the previously recorded scalar. |
| `(constraint:+ a b total)` | Wire addition and both inverse subtraction directions. Any two known ports can supply the third. |

See the [composition example](../../examples/composition.lain),
[water-tank fields](../../examples/reference/water-tank.lain), and
[bounded event history](../../examples/sample-window.lain).

## Time

| Primitive | Meaning |
| --- | --- |
| `(time:in)`, `(time:forever)` | Open a periodic wall-clock input with a default interval of 1,000 milliseconds. |
| `(time:in milliseconds)` | Choose a positive integer interval. |
| `(time:in milliseconds options)` | Set a source name with the `'source` field and extra premise names with the `'premises` field, using a Lain `list` of quoted symbols for the premises. |
| `time:forever` | Shares the same zero-, one-, and two-argument forms as `time:in`. |

A clock emits the current wall-clock time in milliseconds as an event.
The terminal assigns names such as `clock-1` when you leave them unspecified
and attaches an enabled premise such as `clock-1-enabled`. Each clock has
its own enabled premise even when clocks share extra premises. Use the
[session controls](../cli.md#session-expressions) to pause delivery or
change premise activity. See [two independent clocks](../../examples/clocks.lain).

## Console I/O and events

| Primitive | Meaning |
| --- | --- |
| `console:out` | A unary sink. It prints a ready value or an active event's payload, followed by any provenance. It also displays a graph prepared by `visualize`. |
| `(console:echo message)` | Create a sink endpoint that prints the given message on each arrival. Connect a source to that endpoint with `->`. Event provenance follows the message. |
| `(event:substitute replacement)` | Build a stage that substitutes a new payload for each event while carrying its source, stamp, state, and evidence. Connect it to `console:out` if you want to print the new payload. |

The provenance line includes available fields only. An event's timestamp
orders updates from its source. For outputs that combine events,
`dependencies` shows their contributing sources as `source@timestamp`.
Truth-maintained values show active supporting premises as `premise@epoch`.
The terminal reads input as Lain source expressions. For entering forms and
controlling a session, see the [terminal CLI](../cli.md). See
[the live clock example](../../examples/hello.lain) for clock-to-console wiring.

## Tracer

Use the directional operators to observe a cell or the factories to build a
configured graph view. Directions as Lain values are `'upstream`,
`'downstream`, and `'both`.

| Primitive | Meaning |
| --- | --- |
| `(trace source out)`, `(trace source direction out)` | Write the semantic graph into an explicit output cell. The two-argument form selects the upstream graph. |
| `(trace:upstream source)` | Retain a graph of the connections feeding the source. |
| `(trace:downstream source)`, `(trace:downstream-retained source)` | Retain a graph of the connections receiving from the source. |
| `(trace:downstream-live source)` | Observe downstream topology and publish changed graphs as the program evolves. |
| `(trace:observe-retained source direction)` | Select a direction and retain the result. |
| `(trace:observe-live source direction)` | Select a direction and observe changes. |
| `(tracer:high-level source)` | Capture the connected source-level dataflow with named cells, calls, and pipe stages. |
| `(tracer:network source)` | Capture the connected top-level network at a cell, with graph-observation machinery filtered out. |
| `(tracer:roots modifier …)` | Create a unary stage for the connected top-level structural graph at a cell. |
| `(tracer:semantic modifier …)` | Create a unary stage for the reachable semantic graph at a cell. |
| `(tracer:children modifier …)` | Create a unary stage for the child topology of the nearest uniquely producing application. |
| `(tracer:dataflow modifier …)` | Create a unary stage that projects a path-qualified structural graph, such as a roots or children trace, into dataflow. |
| `modifier:with-values` | Capture available values along with node labels. |
| `modifier:caller` | Filter trace and visualization plumbing out of a rooted graph. |
| `(modifier:select labels)` | Retain the boundaries named by a complete Lain list of labels or node IDs. Names in a selection must resolve uniquely within the graph. |
| `modifier:high-level` | With selected boundaries, connect retained nodes through the paths removed by the selection. |
| `(observe root)` | In a standard terminal session, send a two-direction trace through the visualizer and console. In World projects, `observe` serves the situation API. |

The factories take zero or more modifiers and return a callable tracer.
Use `tracer:high-level` in ordinary examples and render its
result in a separate step. Use `(call-graph closure)` to draw calls inside a
callable and `(session:undefined)` to find applications waiting for their
operator. [Late-bound call walkthrough](inspection.md#inspect-a-late-bound-call) · [Rendered examples](../../examples/rendered.md)

## Visualizer and renderer

| Interface | Meaning |
| --- | --- |
| `(visualize)` | Create a unary stage that marks a graph for the terminal console to draw. Pipe it to `console:out`. |
| `(visualize options)` | Supply a `struct` of renderer options. Field names are quoted symbols. |
| `lain-renderer [FILE|-]` | Draw a plain EDN graph from a file or standard input. Add the renderer's `bin` directory to `PATH` for direct use and for terminal visualization. |

| Lain option field | Meaning |
| --- | --- |
| `'layout` | Choose `'stress`, `'force`, or `'sugiyama`. The default is stress. |
| `'stress-node-spacing` | Set target spacing for the stress layout. |
| `'stress-iterations` | Set the stress solver's iteration budget. |
| `'stress-refine-iterations` | Set its refinement budget. |
| `'routing` | Choose edge routing. The renderer defaults to shortest-path routing. |
| `'arrow-position` | Set arrow placement. The renderer defaults to arrows at the end of directed edges. |

The standalone renderer accepts one UTF-8 EDN map of up to 1 MiB. Its
`:nodes` entries have string `:id` and `:label` fields, and its `:edges` pairs
refer to declared IDs. The optional `:options` map uses EDN keywords. Run
this from the renderer checkout:

```bash
printf '%s\n' '{:nodes [{:id "a" :label "start"} {:id "b" :label "done"}] :edges [["a" "b"]]}' |
    bin/lain-renderer
```

Actual renderer output:

```text
   +-------+
   | start |
   +-------+
       |
       |
       v
   +------+
   | done |
   +------+
```

[Renderer checkout and protocol](https://github.com/Semi-0/lain-renderer/tree/2bbe109bb467aabfd80c9d028f636b060613b595) · [Lain tracer and call graph output](inspection.md)

### Compose views and share a selection

The experimental visualizer in `datalog-research` composes declarations
carried by Lain cells. A juxtaposed group is itself a declaration, so you can
nest groups and publish the resulting view once. The equivalent painter
composition pattern appears in section 2.2.4 of SICP. [SICP HTML edition](https://github.com/sarabander/sicp)

| Operator | Result |
| --- | --- |
| `(load-primitive-environment "../reference/visualizer_primitives.clj")` | Import the composition operators from a `.lain` file in the experimental compiler-2 session. Put this form before calls to those operators. [Import instructions](#import-the-composition-api) |
| `(load-lain "../reference/compose-views.lain")` | Load a Lain program that uses the imported operators. The example publishes a selectable list and a linked detail view. |
| `(juxtapose view-a view-b …)` | Group two or more views in argument order. A group can be passed as a child of another group. |
| `(transpose collection :list)` | Present a collection declaration as list rows, retaining each entry’s identity, value reference, and source links. `:list` is the supported target. |
| `(selectable collection selection)` | Publish the collection with a selection control. When the browser selects a row, the host updates `selection`. |
| `(focus collection selection)` | Use the same selection cell to focus a dependent collection on the chosen entry. |
| `(sources-of collection)` | Produce a collection of source references for the entries, following their recorded dependencies. |
| `(strongest-of reference)` | Read the strongest current value from a reference. Use it with `map` to make a detail view. |
| `(xr:io view)` | Publish the composed view to the experimental browser host. |
| `superpose` | The current visualizer exports no overlay operator by this name. |

In [the runnable example](../../examples/reference/compose-views.lain),
`selectable` displays two rows. Clicking a row changes the shared `selection`
cell, which updates the source values in the adjacent view.

Run from `examples/ttms` in the public checkout to use the pinned research
compiler. This example uses its experimental `:list` target. The terminal
compiler has a different reader and library environment.

<!-- lain: runner=views -->
```lain
(load-primitive-environment "../reference/visualizer_primitives.clj")

(define selection (let-cell [port] port))
(define values (map (network [item] (tracked+ item 1)) (list 2 3)))
(define rows (transpose values :list))
(define list-view (selectable rows selection))
(define sources (sources-of (focus rows selection)))
(define detail-view (map (network [ref] (strongest-of ref)) sources))
(define dashboard (juxtapose list-view detail-view))
(xr:io dashboard)
```

#### Import the composition API

Put `load-primitive-environment` at the top of your `.lain` file, before
any calls to `juxtapose`, `transpose`, or the selection operators. The
provided adapter exports the operators from the experimental visualizer.
[Visualizer import adapter](../../examples/reference/visualizer_primitives.clj)

From `examples/ttms`, load the adapter and the file into one research
session. Only load trusted modules. The headless check verifies the
two-child view declaration. Browser interaction needs the demo host below.

<!-- lain: runner=views -->
```lain
(load-primitive-environment "../reference/visualizer_primitives.clj")
(load-lain "../reference/compose-views.lain")
```

If you own the Clojure host, you can install the bundles when creating the
session instead. The demo runner uses these three bundles.

```clojure
(require '[propagators.compiler-2.runtime.session.file-loader :as loader]
         '[propagators.experimental.visualization.extension :as views]
         '[propagators.experimental.ttms-primitives :as ttms]
         '[propagators.experimental.visualization.layered-primitives :as primitives])

(loader/load-session-from-file "../lain/examples/reference/compose-views.lain"
  {:extensions [views/ttms-extension ttms/session-extension primitives/ttms-extension]})
```

To open the interactive example, start in the [research checkout](https://github.com/Semi-0/datalog-research/tree/60626932e98ebe4f2169de23ce054440c4c52ef1). Use the demo runner, which installs the
extensions and starts the browser host. Adjust `../lain` to your public Lain
checkout.

```bash
clojure -M -m examples.lain.visualization-combinators.demo \
  ../lain/examples/reference/compose-views.lain 45668 127.0.0.1
```

Open [the relationships view](http://127.0.0.1:45668/relationships).

#### Choose views in the dashboard

In the standalone live dashboard, `dashboard-layout` selects panels and
arranges them in rows. For example, put the network and value views side by
side with a full-width timeline below. [Live dashboard layout](live-dashboard.md#declare-the-dashboard-layout-in-lain)

```lain
(define dashboard-layout
  (list (list "topology" "value")
        (list "timeline")))
```

#### Compose a trace with dashboard views

Bind the tracer output to `diagram`. Arrange the panels with
`dashboard-layout` and use `dashboard-cells` to choose which cells share a
timeline. The headless publisher reads those bindings directly. The browser
renderer draws the views from that feed.

**Inspect a compound result.** Use `(tracer:high-level beat)` with `beat` as
the primary cell. Arrange `"value"` and `"chart"` together, with
`"timeline"` underneath. Selecting an observation pins its compound slots
and chart while the trace continues updating.
[Compound result example](../../examples/reference/live-compound-dashboard.lain)

**Follow an intermediate cell in both directions.** This example traces
around `adjusted` and shows its upstream input `raw` and downstream output
`result` on the same timeline. The graph and upstream tree use the trace
topology. Selecting a timeline block opens that cell’s chart and recorded
evidence. [Dependency timeline example](../../examples/reference/live-dependency-dashboard.lain)

```lain
(define raw (time:forever))
(define adjusted (+ raw 10))
(define result (* adjusted 2))

(define diagram (trace:observe-live adjusted 'both))
(define dashboard-cells (list "raw" "adjusted" "result"))
(define dashboard-layout
  (list (list "topology" "tree")
        (list "timeline")
        (list "chart" "dependency")))
```

Run the publisher with `adjusted` as the cell binding and `diagram` as the
trace binding, then open the web dashboard. Point the publisher at
`live-dependency-dashboard.lain` in the setup command. The standalone renderer
uses the `dashboard-layout` panel names. The experimental declarations above
are consumed by the relationships browser host.
[Publisher and dashboard setup](live-dashboard.md#run-a-live-example)

The DDB Observatory has its own `view:beside`, `view:below`, and `view:tabs`
operators for arranging trace views. Its `view:link` shares the current job
and timeline position across panels. The DDB example shows how it builds
the tabbed inspector. [Observatory layout example](https://github.com/Semi-0/heuristic/blob/58631ca383db771e771e04347c8b88b520aa10c5/experiments/world-search/observatory/fixtures/layout.lain)

## Truth maintenance

Premise updates carry epochs, so a newer update can change which conclusions
are currently supported. The operators in this table ship with the
compiler basis and work in a normal terminal project.

| Primitive | Meaning |
| --- | --- |
| `(premise-input value premise epoch [out])` | Put a supported value in a cell under the named premise. |
| `(premise-content-input value premise epoch [out])` | Contribute full upstream cell content under a named premise, preserving information beyond the strongest value. |
| `(premise-believe premise epoch out)` | Update the given cell with an active premise. |
| `(premise-retract premise epoch out)` | Update the given cell with an inactive premise so conclusions supported only by it can withdraw. |
| `(tms-closure closure)` | Wrap a compiled network so applications carry distributed truth-maintenance information. |
| `(premise-closure closure premise epoch)`, `(distributed-premise-closure closure premise epoch)` | Attach definition support to a callable. Both names use the same implementation. |

Two active premises can support the same value. Paste these forms into a
terminal session to see both epochs in the output.

```lain
(define reading
  (let-cell [value]
    (premise-input 20 'calibration 3 value)
    (premise-input 20 'confirmation 7 value)
    value))

(|> reading console:out)

(|> (tracer:high-level reading)
    (visualize)
    console:out)
```

```text
20
 [premises: calibration@3, confirmation@7]
```

<details>
<summary>Full CLI drawing</summary>

```text
            +----+                                          +----+              +---+
            | 20 |······+                                   | 20 ||             | 7 |
            +----+      |                                   +----+|             +---+
                        |                                         |               |
                        |                                         |               |
                        |                                         |               +>
                        |                                         |         +------------+
                        |                                         |         | premise-in |
                        |                                         +········>|    put     |
                        |                                                  |+------------+
                        |                                                  |       ^
                        |                                                  |       |
                        |                                                  |       |
        +------------+  |+------------+    +-------+                       |       |
        | 'calibrati |  || premise-in |+··>| value |<······················+       |
        |     on     |··v|    put     ||   +-------+                               |
        +------------+  |+------------+        |                                   |
                        |                      |                                   |
                        |                      |                                   |
                        |                      |                                   |
                        |                      |                            +------------+
                        |                      |                            | 'confirmat |
                        |                      |                            |    ion     |
                        |                      |                            +------------+
                        |                      |
                        |                      |
                        |                      v
+---+                   |                 +---------+
| 3 |···················+                 | reading ||
+---+                                     +---------+|
                                                     |
                                                     |
                                                     |
                                                     |  +------------+
                                                     |  | console:ou |
                                                     +·>|     t      |
                                                        +------------+
```

</details>

See [alternative readings and retraction](language.md#premises-and-retraction)
and [bidirectional truth maintenance](../language-guide.md#propagate-truth-maintained-values-in-both-directions)
for executable examples. File-scoped truth-maintenance policies and
provenance-aware search have a separate research environment.

## Dependency-directed backtracking

The [canonical upstream structural DDB example](../../examples/hypotheses/README.md#upstream-structural-facts)
uses `clojure -M:solve` from `examples/hypotheses`. In this project,
`hypo-net` labels an alternative definition. Connect a named result to its
observed value with `(<-> result 41)` and pass the cell to `(ddb:solve result)`.
Declare constraints before solving. Other constraints remain active.

| Form | Meaning in the hypotheses project |
| --- | --- |
| `(ddb:open a b c)` | Optional first form. Give the complete list of families in the desired order, including any unused family. |
| `(ddb:choice f)` | Mark a [particular argument](../../examples/hypotheses/README.md#choose-one-argument) as a hypothetical network in a live question. |
| `(ddb:solve result)` | Find one witness at the named wired cell. In an open question, continue in the winning World. |
| `(console:out result)` | Print the supported observation and premise labels after a witness succeeds. Use `(console:out a)` for the chosen callable. |
| `(ddb:solve-all result)` | Collect independent answers. Wire `(p:slot 'answers report)` to the console to observe changes. |
| `(ddb:close result)` | Declare that no more hypotheses will arrive for this question. |

In a live question the driver looks for direct calls to unknown names in
the definitions before the solve. It visits arguments first, in source
order, and reserves each family once. Known primitives and ordinary
definitions, even later ones in that block, are excluded. Check spelling
if a question unexpectedly waits for another family.

For a network passed as an argument, use `(apply-to (ddb:choice f) 5)`.
The marker belongs in the outer expression. The driver skips quoted data
and the bodies of `network`, `let` and `let-cell`. If a family is only
called inside such a body, list it in `ddb:open`. An explicit list replaces
inference and must include every marked family. An unused family still
needs an alternative. The set of families is fixed when the solver starts.

Use standard input or include a console listener after solving in a file
for the live examples. A file with an explicit opening also runs live.
Plain finite models retain their own domain declarations.

`ddb:solve` stops at the first answer. You only need `ddb:close` when you
want a final verdict on the available choices. It runs a full search.
If no combination works, the status is `:unsatisfiable`. If `ddb:solve-all`
found answers, the status is `:completed`. Ending the input alone leaves
an unresolved question open.

For example, after entering the [answer list example](../../examples/hypotheses/README.md#watch-the-answer-list-grow)
in a live session, finish enumeration with this form.

<!-- lain: runner=solve after=all.lain -->
```lain
(ddb:close result)
```

```text
{:status :completed}
```

[Extend a running question](../../examples/hypotheses/README.md#give-lain-another-hypothesis) ·
[Inspect a finite search](../../examples/hypotheses/README.md#compare-finite-searches)

### Inspect a full World trace

For comparison, the [hypothetical-network REPL project](../../examples/hypotheses/README.md)
loads Heuristic’s situation-based solver. Its model file accepts ordinary
top-level definitions, finite domains and `((hypo-net 'premise) [args] body)`
alternatives. `(ddb:solve goal)` in the same file selects the Boolean
cell for the search. A selected callable carries its decision’s TTMS support.
In the REPL, `(ddb:solve goal)` accepts the exported model cell and returns
a compound object with `'status`, `'answer`, `'answers`, `'tells`, `'conflicts`,
`'tree` and `'nogoods` slots. Model files return a compound object with the
same fields. `(ddb:solve goal n)` explores at most `n` new child situations
when `n` is a nonnegative integer. The `'answer` slot can be connected before the
goal settles. [Branch limits and lazy answer binding](../../examples/hypotheses/README.md#limit-the-search-and-connect-an-answer-early)
`(ddb:tree report)` renders the decision trace and the nogoods learned or
reused on individual branches. Pipe the resulting string to `console:out`.
`(ddb:explain report)` prints each observed failure and its supporting premises.

In World Search, `domain` declares a finite set of choices on an input cell.
Each family of hypothetical definitions also has a single choice cell.
[`(choose transform)`](../../examples/hypotheses/README.md#choose-locally-and-connect-outputs)
uses declaration order. Any explicit `choose` makes the model stop at
the [first answer](../../examples/hypotheses/README.md#find-one-answer).
The resulting status is `:satisfied`. Models without an explicit chooser
continue to enumerate answers. `(choose transform data:reverse)` reverses only
this family's alternatives. A custom strategy must return a permutation
of the input vector. Top-level `(<-> (transform 5) 10)` links a supported
output to a fixed scalar. The TTMS strongest handler selects the merged
value or reports a contradiction to World Search.

In [a model with shared calls](../../examples/hypotheses/README.md#share-a-choice-across-calls),
use one or more top-level `(require predicate)` forms in place of an
explicit solve. Every predicate must hold in the same situation.
Each child situation
assigns an input, propagates it and checks the condition. The report's
`'answer` field contains the first satisfying tuple of input choices.

A second research library provides the following AMB primitives for file and
value choices. Here the input cell can be driven by an `amb` propagator.
`require` observes a downstream constraint and `backtrack` feeds repairs
to the choice. This local feedback pattern is related to the premise-based
guesser in section 6 of [Radul and Sussman’s *The Art of the Propagator*](https://dspace.mit.edu/entities/publication/295b4ade-7ab5-4787-b5d1-417905fe7ab0).

| Research primitive | Meaning |
| --- | --- |
| `(amb domain repairs decision)` | Choose from a finite domain, expose the decision record and its support, and respond to repairs. |
| `(require predicate)` | Turn a supported failure into a certificate. A pending predicate waits. |
| `(learn failure decisions)` | Construct learned exclusions from failure support and participating decision records. |
| `(backtrack decisions knowledge)` | Choose a repair that changes a participating decision or identify an exhausted search. |

Run the [file-premise AMB example](../../examples/file-premises/README.md)
from this checkout. Its Lain query wires the four operators above into a
repair loop. The session returns choice 2 with three support entries.
The situation solver also has runnable [mixed-choice and finite-domain examples](../../examples/hypotheses/README.md#choose-a-definition-and-an-input).

[Research operator wiring and session example](https://github.com/Semi-0/datalog-research/blob/e1a376f558ce87d6ba20c30575d373d432a09472/propagators/doc/dependency-directed-backtracking.md)

## Project and host libraries

Project manifests load Lain source and host extension bundles. Lain code
can also request a source load directly with `(load-lain file [revision])`.
`load-primitive-environment` loads a host environment from a file and named
entry point. `save-environment` writes a selected environment checkpoint.
For embedded projects, the [host packages reference](host.md) covers the
extension API and cell merge. [Project setup and source imports](../projects.md)
