# Live tracer, visualizer, and web renderer

The standalone web dashboard follows a headless Lain session. The publisher
selects the cell and trace at startup. The browser package in `lain-renderer`
renders a value chart, time stream, block timeline, recorded dependencies,
network topology, and upstream tree from the same feed. Selecting an
observation in the chart, stream, or timeline pins its evidence while new
observations continue arriving. Use **Follow live** to return to the newest
observation.

## Run a live example

The dashboard uses these source revisions. The runtime publisher is on the
`live-dashboard` branch and is available through the Clojure CLI.

| Checkout | Tested revision |
|---|---|
| `lain-runtime-clojure` | [Runtime publisher `8eefe20`](https://github.com/Semi-0/lain-runtime-clojure/tree/8eefe20f2da03cc71210618691f3e58a8bc21766) |
| `lain-renderer` | [Browser renderer `c9f4d7c`](https://github.com/Semi-0/lain-renderer/tree/c9f4d7c1bd4a771b2a33c8cac5996fd7d5d27cff) |
| `heuristic` | [Observatory transport `3d2414c`](https://github.com/Semi-0/heuristic/tree/3d2414cf0b597fd163e20b5bbfc8ac4a0d9cb380/experiments/world-search/observatory) |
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
        (list "topology" "tree")))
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

## API reference

| Layer | Entry point | Inputs and result |
|---|---|---|
| Tracer | `(tracer:high-level beat)` | A Lain cell produces a structured semantic graph. The example binds this graph stream to `diagram`. See [tracer operators](libraries.md#tracer) for other capture modes. |
| Evidence sampling | `propagators.runtime.inspection.live-trace/sample` | Takes one immutable runtime state, a cell label, and a trace binding label. Returns `{:cell … :graph …}`. The trace binding must resolve to one semantic graph. The cell record has `:id`, `:label`, `:value`, `:logical-time`, `:support`, and `:numeric-value` for finite numeric values. |
| Visualizer | `propagators.runtime.inspection.live-view/project` | Takes the sampled trace and an ordered vector of observed cell records. Resolves the existing structured graph through the visualizer and returns `{:topology … :timeline …}`. Topology has stable node IDs, directed edges, a selected node ID when available, and an omitted node count. |
| Layout | `propagators.runtime.inspection.live-view/layout` | Takes one immutable runtime state and a layout binding label. Returns ordered rows of panel names. |
| Publisher | `propagators.runtime.live-dashboard/publish!` | Takes a running terminal session and `{:file … :cell-label … :trace-label … :layout-label …}`. `:layout-label` defaults to `"dashboard-layout"`. Atomically replaces one owner-readable EDN snapshot in an existing directory. Returns an idempotent stop function. The caller owns the session and closes it separately. |
| Web renderer | `lain-renderer/web` | Consumes the live snapshots and renders the declared layout, with Vega for numeric charts. |
| Browser transport | Observatory `serve-views FILE` | Serves the renderer at `GET /` and JSON snapshots over Server-Sent Events at `GET /live/events`. It reads just the configured snapshot file. Reconnecting receives the latest available snapshot, including its retained history. |

Schema 1 uses `schema`, `session`, `revision`, `observedAt` (Unix milliseconds),
`cell`, `layout`, and `views`. Revisions advance when the published view changes and
are scoped to one publisher run. `views.topology` contains positioned nodes,
directed edges, `selected`, and `omitted`. `views.timeline` contains the
ordered observations of the published cell, with a session-scoped `sample-id`,
`observedAt` in Unix milliseconds, and `numeric-value` for finite numeric
values. Each evidence item can carry its source, logical timestamp, and
recorded clock premises. Structural graph edges describe connections. The
timeline displays the support recorded on the sampled event and reports when
support is unknown.

The publisher samples at 100 ms intervals and retains the most recent 128
changed cell observations. The server follows revisions by reading the snapshot
file. Updates between samples may be coalesced. The timeline is a view of
observations and does not provide a complete propagation log. A connection
indicator describes the browser’s connection to the server. Check the revision
and observation time to tell whether the publisher is still advancing.

For the established terminal renderer, history, and snapshot APIs, see
[Inspection and rendering](inspection.md).
