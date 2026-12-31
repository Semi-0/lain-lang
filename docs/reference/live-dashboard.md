# Live tracer, visualizer, and web renderer

The standalone web dashboard follows a headless Lain session. The publisher
selects the primary cell and trace at startup. The browser package in `lain-renderer`
renders a value chart, time stream, multi-cell timeline, recorded dependencies,
network topology, upstream tree, and expandable observed value from the same feed. Selecting an
observation in the chart, stream, or timeline pins its evidence while new
observations continue arriving. Use **Follow live** to return to the newest
observation.

## Run a live example

The dashboard uses these source revisions. The runtime publisher is on the
`live-dashboard` branch and is available through the Clojure CLI.

| Checkout | Tested revision |
|---|---|
| `lain-runtime-clojure` | [Runtime publisher `e4841c9`](https://github.com/Semi-0/lain-runtime-clojure/tree/e4841c90053ba3ba1e7037b0abbcbb5bf7948bb2) |
| `lain-renderer` | [Browser renderer `80019b2`](https://github.com/Semi-0/lain-renderer/tree/80019b2c96f2a4f253f9caf79fb9aece1ad1e1d9) |
| `heuristic` | [Observatory transport `58631ca`](https://github.com/Semi-0/heuristic/tree/58631ca383db771e771e04347c8b88b520aa10c5/experiments/world-search/observatory) |
| `datalog-research` | [Observatory runtime dependency `6062693`](https://github.com/Semi-0/datalog-research/tree/60626932e98ebe4f2169de23ce054440c4c52ef1) |

In the runtime checkout, start a publisher. Replace the first path with your
checkout of this repository. Use a private directory you can also give to the
Observatory process.

```bash
lain_docs="$HOME/projects/lain"
view_dir="$HOME/lain-live-view"
mkdir -p -m 700 "$view_dir"
clojure -Srepro -M -m propagators.runtime.live-dashboard \
  "$lain_docs/examples/reference/live-dashboard.lain" beat diagram "$view_dir/view.edn"
```

Build the Vega bundle in the `lain-renderer` checkout.

```bash
cd "$HOME/projects/lain-renderer/web/charts"
npm ci
npm run build
```

In the Heuristic checkout, set `LAIN_RUNTIME` to the `datalog-research`
checkout at the revision above and start the browser server.

```bash
cd experiments/world-search/observatory
LAIN_RUNTIME="$HOME/projects/datalog-research" \
  ./run.sh serve-views "$HOME/lain-live-view/view.edn"
```

Set `LAIN_RENDERER_WEB_ROOT` to the renderer checkout’s `web` directory if
you keep it outside `$HOME/projects/lain-renderer`.

Open [the loopback dashboard](http://127.0.0.1:8742/). As the example clock
ticks, the selected `beat` cell stays highlighted and the timeline receives
new observations, including the recorded `:clock-1-enabled` premise.
For a trace that follows topology edits, declare
`(define diagram (trace:observe-live beat 'both))`. The dashboard renders the
graph published by whichever trace you bind to `diagram`.
`OBS_PORT` overrides the browser server port. Hosting and authentication sit
outside the renderer. The bundled server listens on loopback.

## Declare the dashboard layout in Lain

```scheme
(define dashboard-layout
  (list (list "chart" "stream")
        (list "timeline" "dependency")
        (list "topology" "tree")
        (list "value")))
```

Each inner list is a row. Include at most three panels per row and use each
panel at most once. You can omit panels and change their order. The example
layout is the default when the binding is absent. Restart the example publisher
after saving changes to its source file. Live network observations update
automatically while the publisher runs.

The chart plots the change from the first retained numeric observation against
logical time. Hover or select a point to identify the original value. The
timeline and stream show observed events and include their wall-clock times.
The tree follows incoming topology edges from the selected cell. The recorded
dependencies panel shows the evidence carried by the selected observation.

## Inspect compound objects

Run the same publisher command with
[`live-compound-dashboard.lain`](../../examples/reference/live-compound-dashboard.lain)
to follow a `struct` with a live reading, nested sensor details, and a linked
list. The `value` panel expands public slots, keys, or collection entries from
the selected observation. A slot carrying a recorded event can also show its
tick and premises. Use the chart’s field picker when the observed value contains
multiple numeric fields. The chart uses the field’s recorded tick when
available and the sample number when the observation has no logical time.

The preview bounds displayed values to 24 nodes and five levels of expansion
per observation. The panel marks omitted children and recursive references.
Opaque runtime values use their text summaries.

## Compare related cells over time

The timeline automatically includes named runtime cells from the selected
trace. To choose cells across multiple modules and fix the row order, declare
a list of their binding names in Lain.

```scheme
(define dashboard-cells (list "reading" "adjusted" "beat"))
```

Each row follows one cell. Each column represents one sampled network
revision, and a block appears when that cell’s value or evidence changes.
Select a block to inspect that cell’s observed value, chart, and available
evidence. The topology highlights the cell when the trace includes its node.
The publisher includes the primary cell and limits the panel to
eight cells. Columns show which changes were observed together. The topology
and recorded evidence show the relationships available from the runtime.

## API reference

For `juxtapose`, `transpose`, and selection shared between composed views,
see the [visualizer composition API and import instructions](libraries.md#compose-views-and-share-a-selection).
For examples that combine a live tracer with topology, timeline, chart, and
evidence panels, see [Compose a trace with dashboard views](libraries.md#compose-a-trace-with-dashboard-views).

| Layer | Entry point | Inputs and result |
|---|---|---|
| Lain visualizer composition import | `(load-primitive-environment "../lain/examples/reference/visualizer_primitives.clj")` | In the experimental compiler-2 session, imports `juxtapose`, `transpose`, and the linked selection operators directly from a `.lain` file. [Import instructions](libraries.md#import-the-composition-api) |
| Tracer | `(tracer:high-level beat)` | A Lain cell produces a structured semantic graph. The example binds this graph stream to `diagram`. See [tracer operators](libraries.md#tracer) for other capture modes. |
| Evidence sampling | `propagators.runtime.inspection.live-trace/sample` | Takes one immutable runtime state, a cell label, and a trace binding label. Returns `{:cell … :graph …}`. The trace binding must resolve to one semantic graph. The cell record has `:id`, `:label`, `:value`, `:value-tree`, `:logical-time`, `:support`, and `:numeric-value` for finite numeric values. |
| Visualizer | `propagators.runtime.inspection.live-view/project` | Takes the sampled trace and an ordered vector of observed cell records. Resolves the existing structured graph through the visualizer and returns `{:topology … :timeline …}`. Topology has stable node IDs, directed edges, a selected node ID when available, and an omitted node count. |
| Layout | `propagators.runtime.inspection.live-view/layout` | Takes one immutable runtime state and a layout binding label. Returns ordered rows of panel names. |
| Publisher | `propagators.runtime.live-dashboard/publish!` | Takes a running terminal session and `{:file … :cell-label … :trace-label … :layout-label … :timeline-label …}`. The optional labels default to `"dashboard-layout"` and `"dashboard-cells"`. Atomically replaces one owner-readable EDN snapshot in an existing directory. Returns an idempotent stop function. The caller owns the session and closes it separately. |
| Web renderer | `lain-renderer/web` | Consumes the live snapshots and renders the declared layout, with Vega for numeric charts. |
| Browser transport | Observatory `serve-views FILE` | Serves the renderer at `GET /` and JSON snapshots over Server-Sent Events at `GET /live/events`. It reads just the configured snapshot file. Reconnecting receives the latest available snapshot, including its retained history. |

Schema 1 uses `schema`, `session`, `revision`, `observedAt` (Unix milliseconds),
`cell`, `layout`, and `views`. Revisions advance when the published view changes and
are scoped to one publisher run. `views.topology` contains positioned nodes,
directed edges, `selected`, and `omitted`. `views.timeline` contains the
ordered observations of the published cells, with a session-scoped `sample-id`,
`observedAt` in Unix milliseconds, and `numeric-value` for finite numeric
values. `views.timeline-lanes` lists the cell IDs and labels in row order.
Entries captured together share an `observation-id`. Each evidence item can carry its source, logical timestamp, and
recorded clock premises. Structural graph edges describe connections. The
timeline displays the support recorded on the sampled event and reports when
support is unknown.

`value-tree` can appear in the current cell and in timeline entries. A leaf
has `kind` and `text`. A collection has `kind`, an ordered `entries` array of
`{key, value}` pairs, and a `truncated` flag. Its child `value` is another
tree node. Event-backed nodes can include `logical-time` and `support`. Finite
numeric leaves include `numeric-value`.

The publisher samples at 100 ms intervals and divides its 128-observation
history budget among the displayed cells. The server follows revisions by reading the snapshot
file. Updates between samples may be coalesced. The timeline is a view of
observations and does not provide a complete propagation log. A connection
indicator describes the browser’s connection to the server. Check the revision
and observation time to tell whether the publisher is still advancing.

For the established terminal renderer, history, and snapshot APIs, see
[Inspection and rendering](inspection.md).
