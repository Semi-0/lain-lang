# Inspection and rendering

## Trace a connected network

Call `(tracer:high-level cell)` to capture the connected source-level dataflow.
The view shows named cells, calls, pipe stages, and output consumers. It
collapses closure bodies and private cells. A `when ready` node shows how a
realized top-level guard activates its branch. Send the resulting graph to
`visualize` and `console:out`. The examples use this preset to keep graph inspection
separate from the calculation or clock being inspected.
[All tracer primitives and configurable views](libraries.md#tracer)

[Follow a running network in the standalone web dashboard](live-dashboard.md).

## Graph scope and renderer settings

`(session:topology)` shows the current program's semantic graph. It
includes disconnected parts of the program and presents calls, cells, and
results at the source level. `(tracer:network pulse)` shows the connected
top-level structural graph at `pulse`, including runtime wiring around
that cell. Use `(session:calls 'name)` to inspect calls in a callable's
body and `tracer:children` to look at the child topology of a selected
application. Each view chooses its own nodes and edges before rendering. The
[quickstart](../cli.md#2-draw-the-network) and example gallery use `tracer:high-level`.
For a semantic trace around a cell, use `((tracer:semantic modifier:caller) cell)`
to filter out the trace and visualization calls.

The default layout is directed **stress majorization** (`'stress`).
It uses node spacing `1.7`, a stress iteration setting of `200`, a
refinement iteration setting of `200`, shortest-path routing, and
end-position arrows. These match the settings from the previous in-process
terminal renderer. Changing the layout or spacing changes the drawing's
geometry. For a different set of nodes and edges, choose a different graph
view. The [example gallery](../../examples/rendered.md) shows the full drawings.
[Renderer defaults](https://github.com/Semi-0/lain-renderer/blob/2bbe109bb467aabfd80c9d028f636b060613b595/src/lain_renderer/main.clj) · [Layout parity fixtures](https://github.com/Semi-0/lain-renderer/blob/2bbe109bb467aabfd80c9d028f636b060613b595/test/lain_renderer/main_test.clj)

## Inspect a frozen network snapshot

The [reflection project](../../examples/guide/reflection/main.lain) loads the
compiler's observation primitives through a [session extension](../../examples/guide/reflection/reflection.clj).
Its [manifest](../../examples/guide/reflection/lain.edn) also enables the World
library for `cell:reference`. The resulting node ID identifies the cell itself.

| Primitive | What it returns |
| --- | --- |
| `(neighbors snapshot node [out])` | A record with `'node/id`, `'node/inputs`, and `'node/outputs`. The last two fields are lists of neighboring node IDs. Accepts cell and propagator IDs. |
| `(node-info snapshot node [out])` | A record with `'node/id`, `'node/kind`, and `'node/name` when available. |
| `(network:once trigger closure args …)` | Run a closure with a frozen network snapshot as its first parameter. It returns the result of the temporary network and discards that network. |
| `(cell:reference cell)` | Return the cell's node ID. This operator comes from the World library in this project. |

Run `lain run examples/guide/reflection/main.lain`. The example follows one
incoming edge from `total` to its producer. It then reads the producer's
outgoing edge and checks that it reaches `total` again.

<!-- lain: runner=entry project=examples/guide/reflection -->
```lain
(define total (+ 7 5))

(define inspect-producer
  (network [snapshot root]
    (let [nearby (neighbors snapshot root)
          producer (car ((slot 'node/inputs) nearby))
          producer-nearby (neighbors snapshot producer)
          producer-output (car ((slot 'node/outputs) producer-nearby))
          producer-info (node-info snapshot producer)
          root-info (node-info snapshot root)]
      (str ((slot 'node/kind) producer-info)
           " -> "
           ((slot 'node/kind) root-info)
           ", reciprocal: "
           (= producer-output root)))))

(|> (network:once true inspect-producer (cell:reference total))
    console:out)

(|> (tracer:high-level total)
    (visualize)
    console:out)
```

```text
:propagator -> :cell, reciprocal: true
```

<details>
<summary>Full CLI drawing</summary>

```text
+------------+      +------+                       +------------+
| inspect-pr |      | true |                       | cell:refer |
|   oducer   ||     +------+   +···················|    ence    |^
+------------+|         |      |                   +------------+|
              |         |      |                                 |
              |         |      |                                 |
              |         |      |                                 |
              |         |      |                                 |    +-------+
              |         |      |                                 +···^| total |
              |         |      |                                     |+-------+
              |         |      |                                     |
              |         |      |                                     |
              |         v      |                                     |
              |  +------------+|  +------------+                     |
              |  | network:on ||  | console:ou |                     |
              +·>|     ce     |v·>|     t      |                     |
                 +------------+   +------------+                     |
                                                                     |
                                                                     |
                                                                     |
                                                       +---+         |            +---+
                                                       | + |·········+            | 5 |
                                                       +---+                      +---+
                                                         <···························
                                                         |
                                                         |
                                                       +---+
                                                       | 7 |
                                                       +---+
```

</details>

You can implement a tracer on the same primitives by keeping a list of visited
IDs and following `'node/inputs` or `'node/outputs` until the worklist is empty.
Each snapshot describes topology at the time it was taken.
[Runtime breadth-first tracer source](https://github.com/Semi-0/lain-runtime-clojure/blob/990c8ca074c2bdd60316341ec9820c2b2da085af/src/propagators/runtime/lain/network_trace.lain)

## Pass a transition as a message

A machine can receive a network as its next instruction. Give that network
the previous state and use the returned value as the next state. No
dispatcher needs to know what each instruction means.

Open `lain repl examples/guide/steps.lain` in the public checkout. The
[file](../../examples/guide/steps.lain) contains these two definitions.
Both work in the default terminal.

<!-- lain: session=steps -->
```lain
(define advance
  (network [previous]
    (+ previous 1)))

(define double-it
  (network [previous]
    (* 2 previous)))
```

Paste this expression into that session. It prints `5`. The inner call to
`advance` gives 2, `double-it` gives 4 and the outer call gives 5.

<!-- lain: session=steps -->
```lain
(|> (advance (double-it (advance 1))) console:out)
```

Here the nesting gives the order. The
[triggered TTMS experiment](../data-structures.md#trigger-a-step-with-a-network)
sends the same networks one at a time to a single input. Its host supplies
a snapshot of the machine state to each step. The terminal inspection
operator `network:once` supplies a snapshot of the whole graph instead.

## Retain a graph and replay it

[trace-snapshot.lain](../../examples/reference/trace-snapshot.lain) stores a
rooted trace in a window of three snapshots:

```lain
(define unit-price 7)

(define quantity 6)

(define subtotal (* unit-price quantity))

(define focused (tracer:high-level subtotal))

(define frames (|> focused (history 3)))

(|> subtotal console:out)

(|> focused
    (visualize)
    console:out)
```

```bash
printf '(session:replay (quote frames) 0)\n(session:quit)\n' | lain run examples/reference/trace-snapshot.lain
```

The program prints `42` and draws the captured frame. The replay call draws
that saved frame again. The terminal prints graph EDN when it has no
renderer on its search path.

<details>
<summary>Full CLI drawing</summary>

```text
                                      +------------+
                                      | unit-price |
                                      +------------+
                                             |
                                             |
                                             |
+------------+                               |
| console:ou |                               |
|     t      |^                              |
+------------+|                              |
              |                              |
              |                              |
              |                             <+
              |     +----------+          +---+
              +·····| subtotal |<·········| * |
                    +----------+          +---+
                                            ^
                                            |
                                            +·
                                       +----------+
                                       | quantity |
                                       +----------+
```

</details>

## Terminal inspection

| Command | Behavior |
| --- | --- |
| `(session:topology)` | Print the current program graph. |
| `(session:topology 'label)` | Print the graph connected to a named root. |
| `(session:calls 'name)` | Inspect calls from a named closure. |
| `(session:undefined)` | List applications waiting for a usable operator. |
| `(session:replay 'history index)` | View a retained trace frame from a history cell. The oldest current frame has index zero. |
| `(session:export-topology "file.edn")` | Write the current graph as plain EDN to a new file. |

## Load a visualization helper

Terminal sessions load the Lain `visualize` operator at startup. To draw
its output, install the standalone renderer from source. With Java and
Clojure CLI installed, run the following from the directory where you want
the renderer checkout:

```bash
git clone https://github.com/Semi-0/lain-renderer.git
git -C lain-renderer checkout 2bbe109bb467aabfd80c9d028f636b060613b595
export PATH="$PWD/lain-renderer/bin:$PATH"
```

You can then call `visualize` directly or define a reusable stage in a
Lain file. The import example loads this stage from
[`visualizer.lain`](../../examples/guide/import/visualizer.lain):

```lain
(define draw-network (visualize))
```

From `examples/guide/import` in the public checkout, run `lain run main.lain`.
The entry file loads the helper with `(load-lain "visualizer.lain")`, calls
`tracer:high-level` on its result cell, and sends that graph through
`draw-network` to the console.

<details>
<summary>Full CLI drawing</summary>

```text
                                            +----+
                                         +··| 14 |
                                         |  +----+
                                         |
                                         |
                                         |
                               +--------+|
                              || triple |v
                              |+--------+
                              |
                              |
                              |
                 +---------+  |
                || tripled |<·+
                |+---------+
                |
                |
                |
+------------+  |
| console:ou |  |
|     t      |<·+
+------------+
```

</details>

## Draw a live trace and inspect a call

[Inspection example](../../examples/guide/inspection.lain)

```lain
(define subtotal
  (network [price quantity]
    (* price quantity)))

(define total (subtotal 7 6))

(define graph (tracer:high-level total))

(|> graph (visualize) console:out)
```

```bash
graph_dir=$(mktemp -d)
printf '(session:calls (quote subtotal))\n(session:export-topology "%s/topology.edn")\n(session:quit)\n' "$graph_dir" |
    lain run examples/guide/inspection.lain
lain-renderer "$graph_dir/topology.edn"
```

The program sends the rooted graph through `visualize` to `console:out`.
The drawing below is the complete renderer output.

<details>
<summary>Full CLI drawing</summary>

```text
  +---+
  | 7 ||
  +---+|
       |
       |
       |
       |                      +---+
       |                +·····| 6 |
       |                |     +---+
       |                |
       |                |
       |                |
       |    +----------+|
       +···>| subtotal |v
           |+----------+
           |
           |
           |
+-------+  |
| total |<·+
+-------+
```

</details>

`(session:calls 'subtotal)` asks the compiler for the callable's graph. It
shows a call to multiplication and its primitive target. A call graph can
include potential calls from a declared body even before they activate.

<details>
<summary>Full CLI drawing</summary>

```text
                +------------+
               ^| :primitive |
               |+------------+
               |       ^
               |       |
               |       |
   +--------+  |       |
   | call * |^·+       |
   +--------+|         |
             |         |
             |         |
             |         |
             |  +------------+
             |  | potential  |
             |  |     *      |<·+
             |  +------------+  |
             |                  |
             |                  |
             |                  |
             |                  |+---------+      +------------+
             +··················+| closure |·····+| potential  |
                                 +---------+     v|     ->     |
                                      |           +------------+
                                      |                  |
                                      |                  |
                                      v                  |
                                 +---------+             |
                                 | call -> |·········+   |
                                 +---------+         |   |
                                                     |   |
                                                     |   |
                                                     |   v
                                                     |+----+
                                                     v| -> |
                                                      +----+
```

</details>

The export command writes the full program graph to a new file.
`lain-renderer` can read that EDN independently. Use `(session:topology 'label)` for
a connected runtime view, `(session:replay 'history index)` for a stored view, and
`(session:undefined)` to check for applications with unresolved operators.

Available layouts are `'stress`, `'force`, and `'sugiyama`. A `visualize`
options struct can also set `'routing`, `'arrow-position`,
`'stress-node-spacing`, `'stress-iterations`, and `'stress-refine-iterations`.

The [Lain Editor](https://github.com/Semi-0/lain-editor) is a separate
ClojureScript frontend that talks to a backend. Use its
[editor setup guide](https://github.com/Semi-0/lain-editor/blob/main/docs/running.md)
for backend and frontend setup. Client-scoped runtime bindings such as
`block`, `be:block`, and `%`, and low-level integration operators such as
`block-at`, `be:block-at`, `be:event-block-at`, `instance`, `trace-target`,
`runtime:list-text-events`, and `translate` belong to the
[live runtime surface](https://github.com/Semi-0/lain-runtime-clojure/blob/990c8ca074c2bdd60316341ec9820c2b2da085af/doc/live-runtime-surface.md).
Their client and boundary behavior depends on the host's session setup.

## Inspect a late-bound call

If the operator should come from another file, [check the live environment
and load that file](../projects.md#find-a-missing-import).

Start `lain run examples/guide/late-binding.lain`. The file installs an
application whose callable, `later`, is still pending.

<!-- lain: session=later -->
```lain
(define answer (later 41))

(|> answer console:out)
```

Enter these expressions in the running session. The first
`(session:undefined)` lists `later` as `:waiting-for-operator`. Defining
`later` settles the original call and prints `42`. The next scan prints
`[]`. The scanner checks the application records of submitted forms. Its
coverage is limited for calls inside closure bodies and for inactive branches.

<!-- lain: session=later -->
```lain
(session:undefined)
(define later
  (network [value]
    (+ value 1)))
(session:undefined)
(|> (call-graph later)
    (visualize)
    console:out)
(|> (tracer:high-level answer)
    (visualize)
    console:out)
```

```text
42
```

The callable graph shows the call to `+`. The application graph shows where
the argument and result flow. `(session:calls 'later)` also draws the callable graph.

<details>
<summary>Full CLI call graph</summary>

```text
                +------------+
               ^| :primitive |
               |+------------+
               |       ^
               |       |
               |       |
   +--------+  |       |
   | call + |^·+       |
   +--------+|         |
             |         |
             |         |
             |         |
             |  +------------+
             |  | potential  |
             |  |     +      |<·+
             |  +------------+  |
             |                  |
             |                  |
             |                  |
             |                  |+---------+      +------------+
             +··················+| closure |·····+| potential  |
                                 +---------+     v|     ->     |
                                      |           +------------+
                                      |                  |
                                      |                  |
                                      v                  |
                                 +---------+             |
                                 | call -> |·········+   |
                                 +---------+         |   |
                                                     |   |
                                                     |   |
                                                     |   v
                                                     |+----+
                                                     v| -> |
                                                      +----+
```

</details>

<details>
<summary>Full CLI application graph</summary>

```text
                                          +----+
                                       +··| 41 |
                                       |  +----+
                                       |
                                       |
                                       |
                              +-------+|
                             || later |v
                             |+-------+
                             |
                             |
                             |
                 +--------+  |
                || answer |<·+
                |+--------+
                |
                |
                |
+------------+  |
| console:ou |  |
|     t      |<·+
+------------+
```

</details>

The [lazy function example](../language-guide.md#bind-a-function-through-a-lazy-branch)
uses the same scanner with a conditional operator value.
