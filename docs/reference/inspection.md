# Inspection and rendering

## Trace a connected network

Call `(tracer:network cell)` to capture a rooted graph with observation
plumbing filtered out. Send the resulting graph to `visualize` and
`console:out`. The examples use this preset to keep graph inspection
separate from the calculation or clock being inspected.
[All tracer primitives and configurable views](libraries.md#tracer)

## Graph scope and renderer settings

`(session:topology)` shows the current program's semantic graph. It
includes disconnected parts of the program and presents calls, cells, and
results at the source level. `(tracer:network pulse)` shows the connected
top-level structural graph at `pulse`, including runtime wiring around
that cell. Use `(session:calls 'name)` to inspect calls in a callable's
body and `tracer:children` to look at the child topology of a selected
application. Each view chooses its own nodes and edges before rendering. The
[quickstart](../cli.md#2-draw-the-network) and example gallery use `tracer:network`.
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

## Retain a graph and replay it

[trace-snapshot.lain](../../examples/reference/trace-snapshot.lain) stores a
rooted trace in a window of three snapshots:

```lain
(define unit-price 7)

(define quantity 6)

(define subtotal (* unit-price quantity))

(define focused (tracer:network subtotal))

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
                                                                                                                                                                   | [:compiler |
                                                                                                                                                                   | -2/definit |
                                                                                                                                                                   |    ion     |
                                                                      +------------+                                                                               | #propagato |
                                                                      | propagator |                                                                               | rs.infra.i |   +------------+
                                                                      | s.infra.id |                                                                               | ds.NodeId{ |   | :cell/anon |
                                                                      | s.NodeId@c ||                    +·························································|   :uuid    |<··|   ymous    |
                                                                      |  ff4d36a   ||                    |                                                         |   #uuid    |   +------------+
                                                                      +------------+|                    |                                                         | "5d599c23- |
                                                                                    |                    |                                                         | 34df-3ab9- |
                                                                                    |                    |                                                         | 9c34-bfc27 |
                                                                                    |                    |                                                         | 5585796"}] |
                                                                                    |                    |                                                         +------------+
                                                                                    |                    |
                                                                                    |                    |
                                                                                    |                    |
                                                                                    |                    |
                                                                                    |                    |
                                +------------+                                      |                    |                                        +------------+
                                | [:compiler |                                      |                    |                                        | [:compiler |
                                | -2/definit |                                      |                    |                                        | -2/definit |
                                |    ion     |                                      |                    |                                        |    ion     |
                                | #propagato |                                      |                    |                                        | #propagato |
+--------+                      | rs.infra.i |                                      |      +------------+|                                        | rs.infra.i |
| frames |^                     | ds.NodeId{ |                                      |      | unit-price |v                                        | ds.NodeId{ |
+--------++·····················|   :uuid    |                                      |      +------------+                  +······················|   :uuid    |
                                |   #uuid    |                                      |            +>                        |                      |   #uuid    |
                                | "8db1ebe9- |                                      |            ||                        |                      | "7dcfae05- |
                                | de91-386a- |                                      |            ||                        |                      | 3654-3d30- |
                                | 9d4e-99c2f |                                      |            ||                        |                      | b182-df2e1 |
                                | 60c8358"}] |                                      |            ||                        |                      | 281f771"}] |
                                +------------+                                      |            ||                        |                      +------------+
                                       ^                                            |            ||                        |                             ^
                                       |                                            |            ||                        |                             |
                                       |                                            |            <+························+············                 |
                                       |                              +------------+|          +---+                       |         +---+        +------------+
                                       |                              | :cell/anon |+·········^| * |<······················+····+    | * |        | :cell/anon |
                                       |                              |   ymous    |v·········++---++················+     |    |    +---+        |   ymous    |
                                       |                              +------------+|            ^···················+·····+···+|                 +------------+
                                       |                                            |            +············+      |     |   ||
                                       |                                            |                         |      |     |   ||
                                       |                                            |                         |      |     |   ||
                                       |                                            |                         |      |     |   ||
                                       |                                            |                         |      |     |   ||
                                       |                                            |                         |      |     |   ||
                                       |                                            |                         |      |     |   ||
                                       |                                            |                         |      |     |   ||
                                       |                                            +·············>           |      |     |   ||
                                       |                                                   +------------+     |      |     |   ||
                                       |                                                   | [:compiler |     |      |     |   ||
                                       |                                                   | -2/definit |     |      |     |   ||
                                       |                                                   |    ion     |     |      |     |   ||
                                       |         +------------+                            | #propagato |     |      |     |   ||
                                       |         | propagator |                            | rs.infra.i |     |      |     |   ||
                                       |         | s.infra.id |                            | ds.NodeId{ |     |      |     |   ||
                                       |         | s.NodeId@c |                   +········|   :uuid    |     |      |     |   ||
                                       |         |   379877   |                   |        |   #uuid    |     |      |     |   ||
                                       |         +------------+                   |        | "e3f2509e- |     |      |     |   ||
                                       |               +^                         |        | 6224-3da0- |     |      |     |   ||
                                       |               ||                         |        | b990-841cb |     |      |     |   ||
                                       |               ||                         |        | be07aee"}] |     |      |     |   ||
                                       |               ||                         |        +------------+     |      |     |   ||
                                       |               ||                         |                           |      |     |   ||
                                       |               ||                         |                           |      |     |   ||
                                       |               ||                         |                           |      |     |   ||
                                       |               ||                         |                           |      |     |   ||
                                       |               ||                         |                           |      |     |   ||
                                       |               ||                         |                           |      |     |   ||
                             +·········+············+  ||                         |                           |      |     |   ||
                             |  +------------+      |  +>···················>     |                           |      v     |   ||+------------+
               +------------+|  | propagator |      |+----++··········++---------+|                           |+----------+|   ||| propagator |
               | :cell/anon ||  | s.infra.id |+·····^| |> |v   +······^| focused |v                           || quantity |v   ||| s.infra.id |
               |   ymous    |^  | s.NodeId@c |<·····++----+    |      |+---------+                             +----------+    +>| s.NodeId@d |
               +------------+|  |  98930b7   |      |   |      |      |                                                          |  ce9513f   |
                             |  +------------+      |   |      |      |                                                          +------------+
     +·······················+······················+   |      |      |                                                                 |
     |                       +··························+      |      |                                                                 |
     |                                                         |      |                                                                 |
     |                                                         |      |                                                                 |
     |                                                         |      |                                                                 |
     |                                                         |      |                                                                 |
     |                                                         |      |                                                                 |
     |                                                         |      |                                                                 |
     |                                                         |      |                                                                 |
     |                                                         |      |                                                                 |
     |                                                         |      |                                                                 v
     |                                                         |      |                                                          +------------+
     |                                                         |      |                                                          | [:compiler |
     |                                                         |      |                                                          | -2/definit |
     |                                                         |      |                                                          |    ion     |
     |                                           +------------+|      |                                                          | #propagato |
     |                                           | propagator ||      |                                                          | rs.infra.i |
     |                                           | s.infra.id ||      |                                                          | ds.NodeId{ |
     |                                           | s.NodeId@6 ||      |                                                    +·····|   :uuid    |
     |                                           |  8f5a8f5   ||      |                                                    |     |   #uuid    |
     |                                           +------------+|      |                                                    |     | "083a28e7- |
     |                                                  ^··+   |      |                                                    |     | 13d4-3a84- |
     |                                                  |  |   |      |                                                    |     | 92c3-7b094 |
     |                                                  |  |   |      |                                                    |     | 9536c36"}] |
     |                                                  |  |   |      |                                                    |     +------------+
     |                                                  |  |   |      |                                                    |
     |                                                  |  |   |      |                                                    |
     +··············································+   |  |   |      |                                                    |
  +----+       +------------+                       |   |  |   |      |                                        +----------+|
  | |> ||      | :cell/anon |                       |   |  |   |      |         +·····························>| subtotal |v
  +----+|      |   ymous    |<················+     |   |  |   |      |         |                             |+----------+
        |      +------------+|                |     |   |  |   |      |         |                             |
        |                    |                |     |   |  |   |      |         |                             |
        |                    |                |     |   |  |   |      |         |                             |
        |                    |                |     |   |  |   |      |         |                             |
        |                    |                |     |   |  |   |      |         |                             |
        |                    |                |     |   |  |   |      |         |                             |
        |                    |                |     |   |  |   |      |         |                             |
        |                    |                |     |   |  |   |      |         |                             |
        |                    |                |     |   |  |   |      |         |                             |
        |                    |                |     |   |  |   |      |         |                             |
        |                    |                |     |   |  |   |      |         |                             |
        |                    +················+····+|   |  |   |      |         |                             |
        |                       +------------+|    ||   <··+···+      |         |                             |
        |                       | propagator ||    ||+----+|          |         |                             |
        |                       | s.infra.id |+····+v| |> |v··········+         |                             |
        |                       | s.NodeId@3 |<·····++----+                     |                             |
        |                       |  d5edf2a   |+·········>                       |                             |
        |                       +------------+                                  |                             |
        |                                                                       |                             |
        |                                                                       |                             |
        |                                                                       |                             |
        |                                                                       |                             |
        |                                                                       |                             |
        |                                                                       |                             |
        |                                                                    +··+·····························+
        +····································································v  |                             +------------+
                                                 +------------+           +----+|                             | propagator |
                                                 | :cell/anon |+·········>| |> |^····························+| s.infra.id |
                                                 |   ymous    |<·········++----++····························v| s.NodeId@c |
                                                 +------------+                                               |  993b9cb   |
                                                                                                              +------------+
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
`tracer:network` on its result cell, and sends that graph through
`draw-network` to the console.

<details>
<summary>Full CLI drawing</summary>

```text
                                                                                       +------------+                                     +------------+
+------------+                                     +------------+                      | propagator |                                     | propagator |
| :cell/anon |                                     | :cell/anon |                      | s.infra.id |                                     | s.infra.id |
|   ymous    |                                     |   ymous    |^·····+      +·······^| s.NodeId@d |          +··························| s.NodeId@7 |
+------------+                                     +------------+|     |      |       ||  63cfa78   |          |                          |  4299099   |
       |                                                         |     |      |       |+------------+          |                          +------------+
       |                                                         |     |      |       |                        |
       |                                                         |     |      |       |                        |
       |                                                         |     |      |       |                        |
       |                                                         |     |      |       |                        |
       v                                                         |     |      |       |                        v
+------------+                                                   |     |      |       |                 +------------+
| [:compiler |                                                   |     |      |       |                 | [:compiler |
| -2/definit |                                                   |     |      |       |                 | -2/definit |
|    ion     |                                                   |     |      |       |                 |    ion     |
| #propagato |                                                   |     |      |       |                 | #propagato |
| rs.infra.i |                                                   |     |      |       |                 | rs.infra.i |
| ds.NodeId{ |                                                   |     |      |       |                 | ds.NodeId{ |
|   :uuid    |                                                   |     |      |       |              +··|   :uuid    |
|   #uuid    |                                                   |     |      |       |              |  |   #uuid    |
| "e3f2509e- |                                                   |     |      |       |              |  | "7dcfae05- |
| 6224-3da0- |                                                   |     |      |       |              |  | 3654-3d30- |
| b990-841cb |                                                   |     |      |       |              |  | b182-df2e1 |
| be07aee"}] |                                                   |     |      |       |              |  | 281f771"}] |
+------------+                                                   |     |      |       |              |  +------------+
       |                                                         |     |      |       |              |
       |                                                         |     |      |       |              |
       |                                                         |     |      |       |              |
       |                                                         |     |      |       |              |
       |                                                         |     |      |       |              |
       v                                           +------------++·····+······+·······+              |                   +------------+
  +--------+                                       | propagator |      |+----+|        +------------+|                   | propagator |
  | triple |······+                                | s.infra.id |+·····v| |> |v·······+| draw-netwo ||                   | s.infra.id |
  +--------+      |                                | s.NodeId@3 |v·····++----++·······v|     rk     |v                   | s.NodeId@c |
                  |                                |  d5edf2a   |          ^           +------------+                    |  993b9cb   |
                  |                                +------------+          |                                             +------------+
                  |                                                        |                                                    ^
                  |                                                        |                                                    |
                  |                                                        |                                                    |
                  |                                                        |                                                    |
                  |                                                        |                                                    v
                  |                                                     +----+                                               +----+
                  |                                                     | |> |··············································>| |> |·······+
                  |                                                     +----+                                               +----+       |
                  |                                                                                                             <······+  |
                  |                                                                                                             |      |  |
                  |                                                                                                             |      |  |
                  |                                                                                                             |      |  |
                  |                                                                                                             v      |  |
+------------+    |               +------------+                                                                         +------------+|  |
| :cell/anon |    |               | :cell/anon |                                                                         | :cell/anon ||  |
|   ymous    |<··+|          +···^|   ymous    |                                                                         |   ymous    ||  |
+------------+|  ||          |   |+------------+                                                                         +------------+|  |
              |  ||          |   |                                                                                                     |  |
              |  ||          |   |                                                                                                     |  |
              |  ||          |   |                                                                                                     |  |
              |  ||          |   |                                                                                                     |  |
              |  ||          |   |                                                                                                     |  |
              |  ||          |   |                                                                                                     |  |
              |  ||          |   |                                  +------------+                                                     |  |
              |  ||          |   |                                  | [:compiler |                                                     |  |
              |  ||          |   |                                  | -2/definit |                                                     |  |
              |  ||          |   |                                  |    ion     |                                                     |  |
              |  ||     ·····+···+                 +------------+   | #propagato |                                                     |  |
              |  ||+--------+|                     | propagator |   | rs.infra.i |                                                     |  |+---------+
              +··+>| triple |^····················+| s.infra.id |   | ds.NodeId{ |                                                     +··^| tripled |
                   +--------++····················v| s.NodeId@c |··>|   :uuid    |························································++---------+
                                                   |  98930b7   |   |   #uuid    |
                                                   +------------+   | "8db1ebe9- |
                                                                    | de91-386a- |
                                                                    | 9d4e-99c2f |
                                                                    | 60c8358"}] |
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

(define graph (tracer:network total))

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
                                                        +------------+
                                                        | [:compiler |
                                                        | -2/definit |
                                                        |    ion     |
                                                        | #propagato |
                                                        | rs.infra.i |                  +------------+
                                                        | ds.NodeId{ |                  | :cell/anon |
                                                        |   :uuid    |<·················|   ymous    |
                                                        |   #uuid    |                  +------------+
                                                        | "5d599c23- |
                                                        | 34df-3ab9- |
                                                        | 9c34-bfc27 |
                                                        | 5585796"}] |
                                                        +------------+
                                                               ·········+
                                                                        |
                                                                        |
   +------------+                      +------------+                   |
   | :cell/anon |                      | :cell/anon |                   |
   |   ymous    |<··+      +··········>|   ymous    |                   |
   +------------+|  |      |          |+------------+                   |
                 |  |      |          |                                 |
                 |  |      |          |                                 |
                 |  |      |          |                                 |
                 |  |      |          |                                 |+----------+
                 |  |      |     +····+·································v| subtotal |
                 |  |      |     |    |                                  +----------+
                 |  |      |     |    |
                 |  |      |     |    |
                 |  |      |     |    |
                 |  |      |     |    |
                 |  |      |     |    |
                 |  |+----------++····+
                 +··>| subtotal |v····+
                     +----------+     |
                           ^······+   |
                           |      |   |
                           |      |   |
                           |      |   |
                           |      |   |
                           v      |   |+------------+
                    +------------+|   || propagator |
                    | :cell/anon ||   || s.infra.id |
                    |   ymous    |+···v| s.NodeId@7 ||
                    +------------+     |  4299099   ||
                                       +------------+|
                                                     |
                                                     |
                                                     |
                                                     |  +------------+
                                                     |  | [:compiler |
                                                     |  | -2/definit |
                                                     |  |    ion     |
                                                     |  | #propagato |
                                                     |  | rs.infra.i |                    +-------+
                                                     |  | ds.NodeId{ |                   ^| total |
                                                     +·>|   :uuid    |···················++-------+
                                                        |   #uuid    |
                                                        | "7dcfae05- |
                                                        | 3654-3d30- |
                                                        | b182-df2e1 |
                                                        | 281f771"}] |
                                                        +------------+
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
[live runtime surface](https://github.com/Semi-0/lain-runtime-clojure/blob/e36ca433d2a4c368c6a4304ec7b082e66132f9bc/doc/live-runtime-surface.md).
Their client and boundary behavior depends on the host's session setup.
