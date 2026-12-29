# Inspection and rendering

## Trace operators

| Surface | Operator and behavior |
| --- | --- |
| Explicit output | `(trace source output)` requests an upstream graph. `(trace source direction output)` can request `:upstream`, `:downstream`, or `:both`. |
| Retained direction | `(trace:upstream source)`, `(trace:downstream source)`, `(trace:downstream-retained source)`, and `(trace:observe-retained source direction)` publish a retained result for that subscription. |
| Live direction | `(trace:downstream-live source)` and `(trace:observe-live source direction)` can publish new graphs as the committed program changes. |
| Composable snapshots | Call `tracer:roots`, `tracer:semantic`, or `tracer:children` with zero or more modifiers, then apply the returned operator to a cell. Roots shows connected top-level topology, semantic shows the reachable logical graph, and children shows the nearest producing call's children when the producer resolves uniquely. |
| Dataflow projection | Apply `(tracer:dataflow …)` to a structural graph such as the result from `tracer:roots`. |
| Presentation | `(visualize)` marks a graph for console presentation. `(visualize options)` takes a `struct` of renderer options. The terminal's `(observe root)` combines trace and console presentation. |

Pass `modifier:with-values` to capture available labels and values.
`modifier:caller` filters observation machinery from a rooted graph.
`(modifier:select (list "label" …))` retains boundaries with uniquely
matching labels. Use `modifier:high-level` with a selection to connect the
retained boundaries through omitted paths.

## Retain a graph and replay it

[trace-snapshot.lain](../../examples/reference/trace-snapshot.lain) stores a
rooted trace with values in a window of three snapshots:

```clojure
(define unit-price 7)
(define quantity 6)
(define subtotal (* unit-price quantity))

(define focused ((tracer:roots modifier:with-values) subtotal))
(define frames (|> focused (history 3)))
(|> subtotal console:out)
```

```bash
printf ':replay frames 0\n:quit\n' | lain run examples/reference/trace-snapshot.lain
```

The program prints `42` and the retained frame. The terminal prints the
frame as EDN when the renderer is absent.

## Terminal inspection

| Command | Behavior |
| --- | --- |
| `:topology` | Print the current program graph. |
| `:topology LABEL` | Print the graph connected to a named root. |
| `:calls NAME` | Inspect calls from a named closure. |
| `:undefined` | List applications waiting for a usable operator. |
| `:replay NAME INDEX` | View a retained trace frame from a history cell. The oldest current frame has index zero. |
| `:export-topology FILE` | Write the current graph as plain EDN to a new file. |

## Optional renderer and editor

The [Lain Renderer](https://github.com/Semi-0/lain-renderer) is a standalone
source package. Put its `bin` directory on `PATH` after following its Java
and Clojure setup. The terminal then passes graph EDN to `lain-renderer`.
Without it, the terminal prints graph data as EDN.
[Renderer setup and graph format](https://github.com/Semi-0/lain-renderer#readme)

## Draw a live trace and inspect a call

[Inspection example](../../examples/guide/inspection.lain)

```lain
(define subtotal
  (network [price quantity]
    (* price quantity)))

(define total (subtotal 7 6))
(define graph ((tracer:roots modifier:with-values) total))
(|> graph (visualize (struct 'layout :stress)) console:out)
```

```bash
graph_dir=$(mktemp -d)
printf ':calls subtotal\n:export-topology %s/topology.edn\n:quit\n' "$graph_dir" |
    lain run examples/guide/inspection.lain
lain-renderer "$graph_dir/topology.edn"
```

The program sends the rooted graph through `visualize` to `console:out`.
The drawing below is an excerpt of actual stdout with the separate
renderer on `PATH`. It shows the observed `total` cell and its definition
boundary. The transcript uses the quoted-field development build and renderer
`2bbe109`. Node IDs and spacing can vary between runs.

```text
                 +------------+
                 | [:compiler |
                 | -2/definit |
                 |    ion     |
                 | #propagato |
+------------+   | rs.infra.i |
| total = 42 |^  | ds.NodeId{ |
+------------++··|   :uuid    |
                 |   #uuid    |
                 | "7dcfae05- |
                 | 3654-3d30- |
                 | b182-df2e1 |
                 | 281f771"}] |
                 +------------+
```

`:calls subtotal` asks the compiler for the callable's graph. This excerpt
shows a call to multiplication and its primitive target. A call graph can
include potential calls from a declared body even before they activate.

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
```

The export command writes the full program graph to a new file.
`lain-renderer` can read that EDN independently. Use `:topology LABEL` for
a connected runtime view, `:replay NAME INDEX` for a stored view, and
`:undefined` to check for applications with unresolved operators.

Available layouts are `:stress`, `:force`, and `:sugiyama`. A `visualize`
options struct can also set `'routing`, `'arrow-position`,
`'stress-node-spacing`, `'stress-iterations`, and `'stress-refine-iterations`.

The [Lain Editor](https://github.com/Semi-0/lain-editor) is a separate
ClojureScript frontend that talks to a backend. Use its
[editor setup guide](https://github.com/Semi-0/lain-editor/blob/main/docs/running.md)
for backend and frontend setup. Client-scoped runtime bindings such as
`block`, `be:block`, and `%`, and low-level integration operators such as
`block-at`, `be:block-at`, `be:event-block-at`, `instance`, `trace-target`,
`runtime:list-text-events`, and `translate` belong to the
[live runtime surface](https://github.com/Semi-0/lain-runtime-clojure/blob/d7b5e9412b3f828d382654cef7e655e09daae6e1/doc/live-runtime-surface.md).
Their client and boundary behavior depends on the host's session setup.
