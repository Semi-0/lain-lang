# Lain libraries and primitives

The terminal loads the compiler basis, truth maintenance, the time and
console libraries, combinators, and the tracer when it opens a session.
`visualize` ships with the terminal. The optional renderer executable
draws the graph that `visualize` sends to the console. Files and live sessions can import
World, hypothesis search, TTMS and network reflection with `load-lain`.

| Library | What it provides |
| --- | --- |
| [Compiler basis](#compiler-basis) | Arithmetic, comparisons, cells, lists, routing, and predicates |
| [Combinators](#combinators) | Pipelines, composition, field access, filters, and event history |
| [Time](#time) | Wall-clock input with premise support |
| [Console I/O and events](#console-io-and-events) | Declare inputs, send versioned values, update state and print results |
| [Tracer](#tracer) | Capture graph views and choose their detail |
| [Snapshot reflection](inspection.md#inspect-a-frozen-network-snapshot) | Inspect individual cells and propagators with the reflection library |
| [Visualizer and renderer](#visualizer-and-renderer) | Draw observed topology and render exported EDN |
| [Truth maintenance](#truth-maintenance) | Attach, believe, and retract the premises supporting values |
| [World API](../world-api.md#world-operations) | Branch, observe, rewrite, and replay isolated programs |
| [Dependency-directed backtracking](#dependency-directed-backtracking) | Experimental choice, learning, and repair |

[Run the pinned preview](../../examples/README.md#run-from-source) · [Terminal CLI](../cli.md) · [Language forms](language.md)

## Load a library

Start with [the installed terminal](../install.md).
The project you open determines which names a call can use. Run the
commands below from the public checkout unless a directory is specified.

| If your code uses | How to load it |
| --- | --- |
| Arithmetic, lists, `p:slot`, `premise-input`, `premise-retract` | Start `lain`. Its standard environment supplies the compiler basis and distributed truth maintenance. |
| `struct`, `slot`, `\|>`, `compose`, `history`, `constraint:+` | Start `lain`. The terminal installs combinators and loads its [source library](https://github.com/Semi-0/lain-runtime-clojure/blob/1fc9abed89a67d89de7d3a0088e9fe316b52b853/src/propagators/runtime/terminal.lain). |
| `time:in`, `time:forever`, `event:substitute`, `port:in`, `port:out`, `console:in`, `console:out`, `console:echo` | Start `lain`. Time and console I/O are separate libraries loaded together. |
| `tracer:high-level`, `trace`, `visualize`, `observe` | Start `lain`. For drawings, add [the renderer](inspection.md#load-a-visualization-helper) to `PATH` before launch. |
| `data:record`, `data:vector`, `world:current`, `cell:reference`, `tell`, `extend` | `(load-lain "lain:world")`. Try `lain run examples/worlds/branch.lain`. |
| `network:once`, `neighbors`, `node-info` | `(load-lain "lain:reflection")`. The [reflection example](../../examples/guide/reflection/main.lain) also imports `lain:world` for `cell:reference`. |
| `hypo-net` with `ddb:solve`, `choose` or `ddb:tree` | `(load-lain "lain:ddb")`. This also installs World. Try [choosing between source files](../../examples/file-premises/README.md). |
| `ttms:init`, `ttms:send`, `ttms:scan`, `ttms:apply-step` | `(load-lain "lain:ttms")`. See the [counter example](../data-structures.md#turn-a-ttms-reading-into-a-state-update). |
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
| `(switch value condition [out])` | Forward `value` when `condition` permits it. In alpha.4, [closing the gate can leave a stale value visible](../language-guide.md#conditions-and-changing-inputs). The terminal also provides a one-argument stage constructor. |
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
[Compiler basis source](https://github.com/Semi-0/lain-compiler/blob/5b79e7733543d61601334d6b9f4a6a62b7f36236/src/propagators/compiler/compiler/basis.clj)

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

The alpha.4 candidate loads the console operators by default. Import
`(load-lain "lain:ttms")` for the versioned inputs and reducers below.
The [browser editor](../editor.md) and terminal send the same Lain expressions.

| Primitive | Meaning |
| --- | --- |
| `(port:in)` | Create an empty versioned input. A top-level `(define amount (port:in))` gives the live editor a Send field. In a script or REPL use `ttms:send`. |
| `(port:out value)` | Observe a cell. In a script this prints like `console:out`. In the editor a top-level call or pipeline ending in `port:out` displays a foldable inline result. |
| `(console:in)` | Create a versioned input without an editor control. Both input forms accept explicit deliveries and neither consumes raw stdin. |
| `(ttms:send input revision value)` | Deliver a number, text, boolean or network. Use a fresh increasing revision for each new reading. |
| `(ttms:scan event step state)` | Apply `step` to the previous state and incoming value on new evidence. Read the updated state from the initialized state cell. |
| `console:out` | Listen to a cell. Print its value or an active event with provenance, explain [conflicting claims](../language-guide.md#explain-a-contradiction) with their premises, or display a graph prepared by `visualize`. |
| `(console:echo message)` | Create a sink endpoint that prints the given message on each arrival. Connect a source to that endpoint with `->`. Event provenance follows the message. |
| `(event:substitute replacement)` | Build a stage that substitutes a new payload for each event while carrying its source, stamp, state, and evidence. Connect it to `console:out` if you want to print the new payload. |

The provenance line includes available fields only. An event's timestamp
orders updates from its source. For outputs that combine events,
`dependencies` shows their contributing sources as `source@timestamp`.
Truth-maintained values show active supporting premises as `premise@epoch`.
The terminal reads input as Lain source expressions. For entering forms and
controlling a session, see the [terminal CLI](../cli.md). See
[the live clock example](../../examples/hello.lain) for clock-to-console wiring.

### Accumulate console inputs

```lain
(load-lain "lain:ttms")

(define amount (port:in))

(define total (ttms:init 0 0))

(define add-amount
  (network [previous delta]
    (+ previous delta)))

(ttms:scan amount add-amount total)

(port:out total)

(ttms:send amount 1 4)

(ttms:send amount 2 7)
```

The terminal prints 0, 4 and 11 with source `total` at revisions 0, 1
and 2. To enter values yourself, omit the two sends and use **Start live**
in the editor. Enter 4 and 7 in the field below `amount`. In the terminal,
submit the send expressions at the prompt. A plain `let-cell` stays an
ordinary cell even if a scan reads it. Only a named top-level `port:in`
requests a widget. See [versioned inputs and reducers](#versioned-inputs-and-reducers)
for revision and state semantics.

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

Start with [a small terminal view](../../examples/reference/compose-views.lain).
Run `lain run examples/reference/compose-views.lain`. The tracer observes
the cells behind `total`. A single reusable visualizer stage turns the
trace into a display request. Both values and graph views use `console:out`.

```lain
(define west 2)

(define east 3)

(define total (+ west east))

(define focused (tracer:high-level total))

(define draw (visualize))

(|> total console:out)

(|> focused draw console:out)
```

The result is `5` followed by the network. For another view, call
`(session:topology 'west)` at the prompt. The terminal prints the
connected graph. Sharing a selection between graphical panels requires
the separate [dashboard](live-dashboard.md).
[Full CLI drawing](../../examples/rendered.md#composing-views)

#### Import the composition API

The installed terminal supplies `compose`, `|>`, `visualize` and
`tracer:high-level` on startup. A project can name its preferred settings
in a [small source file](../../examples/guide/import/visualizer.lain) and
use `(load-lain "visualizer.lain")` to share the stage between programs.
[Example with imports](../projects.md#import-source-and-host-extensions)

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
uses the `dashboard-layout` panel names.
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
for executable examples. For search over competing definitions, import `lain:ddb`.
See [choosing between source files](../../examples/file-premises/README.md).

## Versioned inputs and reducers

Use `(load-lain "lain:ttms")` for the temporal truth maintenance system.
The standard premise operators above manage belief in assertions. TTMS
associates events with source revisions.

| Expression | Effect |
| --- | --- |
| `(ttms:init value revision)` | Create a source with an initial value and a nonnegative integer revision. |
| `(ttms:send input revision value)` | Publish an event to a source. The value can itself be a callable network. |
| `(ttms:scan event step state)` | On new supporting evidence, apply `step` to the previous state and the incoming value. Publish the result on the initialized state cell at its next revision. |
| `(ttms:apply-step previous step)` | Apply an incoming network to the last snapshot. Pass `ttms:apply-step` as the second argument of `ttms:scan` for a stream of commands. |

[Change a condition](../data-structures.md#temporal-truth-maintenance) ·
[Reduce events](../data-structures.md#turn-a-ttms-reading-into-a-state-update) ·
[Send a network](../data-structures.md#trigger-a-step-with-a-network)

## Dependency-directed backtracking

Import `(load-lain "lain:ddb")` in your file or at the prompt. The
compiler understands hypothetical definitions. The library adds search
and imports World. The [upstream example](../../examples/hypotheses/README.md#upstream-structural-facts)
builds the question before defining its candidates. **A nogood** records
a set of choices sufficient to explain a failure under this question's
constraints. The solver can skip another branch containing the same set.

| Expression | What it does |
| --- | --- |
| `(define f ((hypo-net 'ten) [x] (+ x 10)))` | Add a candidate to `f` with premise label `ten`. Give each definition of one family a distinct label and the same arity. Calls share the choice. |
| `(domain x (list 1 2 3))` | Declare a finite set of alternatives. The input can also be a `data:vector` or an inclusive `(range lo hi)`. |
| `(choose x)` | Put choice at the input cell. With a constraint such as `(<-> (+ x y) 4)`, the first `choose` returns the report for the coordinated search. |
| `(choose x data:reverse)` | Reorder the local domain with a network. The output must be a permutation of the input vector. |
| `(ddb:choice f)` | Pass the selected definition as an argument to [a higher-order network](../../examples/hypotheses/README.md#choose-one-argument). |
| `(require predicate)` | Require the predicate to become true. A wire to a fixed observation is often clearer. |
| `(ddb:solve result)` | Check `result` against its wired observation, or require a Boolean goal to be true. Commit the first verified assignment and return a report. A miss can wait for more definitions. |
| `(ddb:solve-all result)` | Report the verified assignments without committing one to the live input cells. More definitions can update the answer set. |
| `(ddb:solve goal 1)` | Inspect a bounded search. The positive integer limits child-world proposals. A budgeted search can stop with `branch-limit` and a partial answer list. |
| `(ddb:open g f)` | Optionally put these families first, in this order, including a family the goal never calls. Ordinary examples omit it. |
| `(ddb:close result)` | Request a final verdict for the current alternatives. A fully checked failure can now report `unsatisfiable`. A still-missing input can remain pending. |
| `(ddb:tree report)` | Render the sequence of visits, pruned proposals, conflicts and answers as a string. |
| `(ddb:explain report)` | Render the learned conflicts with their supporting choices, observed values and expectation. A proposal excluded by a structural fact need never cause a live contradiction. |

A report is a Lain `struct`. Use `(|> report (slot 'premises) console:out)`
to see which hypotheses won. Connect the reader before or after the
report arrives. A first-answer query keeps its report pending while it
waits for a witness or an explicit close.

| Field | Meaning |
| --- | --- |
| `'status` | A symbol such as `satisfied`, `completed`, `pending`, `unsatisfiable` or `branch-limit` |
| `'value` | The verified value of the target of an unbounded first-answer solve. A predicate has the value `true`. |
| `'answer` and `'answers` | The first assignment, when present, and a vector of assignments in family order |
| `'premises` | Triples of family, selected value or label, and premise revision for the first witness |
| `'tree` | Decision records with a path of named choices and a status |
| `'nogoods` and `'conflicts` | Learned failure records with `'literals`, `'observed` and `'expected` |
| `'tells`, `'recoveries`, `'pruned` | Child worlds entered, conflicts learned, and proposals skipped in this evaluation |

### Inspect a full World trace

Run `lain run examples/hypotheses/choose-chain.lain` to see the sequence
of attempted hypotheses. Use `lain run examples/hypotheses/main.lain`
for the finite relation that prunes three proposals before creating a
child world. [Inspect both trees](../../examples/hypotheses/README.md#inspect-the-search-tree).

The preview coordinates one related set of domains and constraints per
session. Start a fresh session for an independent question. For finite
integer arithmetic and simple unary hypotheses, structural facts can
eliminate choices early. Other applications can fall back to ordinary
World propagation. In either case the network must verify an answer.
No single strategy is guaranteed to prune every problem.

## Project and host libraries

Project manifests load Lain source and host extension bundles. Lain code
can also request a source load directly with `(load-lain file [revision])`.
`load-primitive-environment` loads a host environment from a file and named
entry point. `save-environment` writes a selected environment checkpoint.
For embedded projects, the [host packages reference](host.md) covers the
extension API and cell merge. [Project setup and source imports](../projects.md)
