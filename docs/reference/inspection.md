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

The [Lain Renderer](https://github.com/Semi-0/lain-renderer) is a separate
source package awaiting publication. The command below was verified against
the renderer source checkout. With its executable on `PATH`, the runtime can
send it graph EDN for terminal drawings. You can also render an exported
file directly. The renderer accepts one UTF-8 EDN map with `:nodes`, `:edges`,
and optional `:options`.

With `lain` and `lain-renderer` on `PATH`, run this from the public checkout:

```bash
graph_dir=$(mktemp -d)
printf ':export-topology %s/topology.edn\n:quit\n' "$graph_dir" |
    lain run examples/reference/trace-snapshot.lain
lain-renderer "$graph_dir/topology.edn"
```

Available layouts are `:stress`, `:force`, and `:sugiyama`. A `visualize`
options struct can also set `:routing`, `:arrow-position`,
`:stress-node-spacing`, `:stress-iterations`, and `:stress-refine-iterations`.

The [Lain Editor](https://github.com/Semi-0/lain-editor) is a separate
ClojureScript frontend that talks to a backend. Use its
[editor setup guide](https://github.com/Semi-0/lain-editor/blob/main/docs/running.md)
for backend and frontend setup. Client-scoped runtime bindings such as
`block`, `be:block`, and `%`, and low-level integration operators such as
`block-at`, `be:block-at`, `be:event-block-at`, `instance`, `trace-target`,
`runtime:list-text-events`, and `translate` belong to the
[live runtime surface](https://github.com/Semi-0/lain-runtime-clojure/blob/fbf92074ac4bf4cde4dff09c5bae51d247621b35/doc/live-runtime-surface.md).
Their client and boundary behavior depends on the host's session setup.
