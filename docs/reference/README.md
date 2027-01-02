# Lain API reference

Start with the [tutorial](../tutorial.md) for a first project. The
[installed preview](../install.md) runs the Lain examples, including
World rewrites and hypothesis search. The [Clojure examples](host.md#run-the-host-examples)
use the same component revisions through the Clojure CLI.

| Surface | Where it runs | Reference |
| --- | --- | --- |
| Library setup and missing operators | Terminal and project sessions | [Load a library](libraries.md#load-a-library) · [Check a session](../projects.md#find-a-missing-import) · [Inspect bindings](host.md#inspect-operator-bindings) |
| Complete terminal primitive and library guide | Terminal and imported packages | [Libraries and primitives](libraries.md) |
| Console input, output and TTMS updates | Terminal and [browser editor](../editor.md) | [Console API](libraries.md#console-io-and-events) |
| Values, compound cells, records, facts and premises | Terminal and bundled packages | [Data structures](../data-structures.md) |
| Language forms and compiler primitives | Default Lain environment | [Language](language.md) |
| Project operators, clocks, output, composition and history | Terminal projects opened by `lain run` | [Terminal libraries](terminal.md) |
| Trace operators, topology and graph export | Runtime traces and terminal commands | [Inspection and rendering](inspection.md) |
| Live tracer, visualizer, and web renderer | Headless runtime and standalone Observatory | [Live dashboard](live-dashboard.md) |
| View composition and linked selection | Terminal, optional dashboard | [Composition API and imports](libraries.md#compose-views-and-share-a-selection) |
| Neighbor and node snapshots | `(load-lain "lain:reflection")` | [Snapshot reflection](inspection.md#inspect-a-frozen-network-snapshot) |
| Session, compiler, infrastructure, extensions, and Worlds | Clojure embedding or project extensions | [Host packages](host.md) |
| Upstream structural fact-based DDB | `(load-lain "lain:ddb")` | [Choice and search](libraries.md#dependency-directed-backtracking) |
| Conflict reports (experimental) | `console:out` or the live prompt | [Explain a contradiction](../language-guide.md#explain-a-contradiction) |
| World and situation-calculus library (experimental) | `(load-lain "lain:world")` | [World API](../world-api.md) · [Rewrite a definition](../world-api.md#evaluate-a-candidate-definition) |
| Graph renderer and editor | Separate executables or projects | [Renderer and editor](inspection.md#load-a-visualization-helper) |

Use `lain run PATH` for every `.lain` entry program. Run these commands
from this repository's root. The command keeps a terminal session open until
`(session:quit)` or end of input. The reference's `.clj` files use the runtime and
compiler from a pinned Clojure checkout. See the [host setup](host.md#run-the-host-examples).

The preview loads its compiler basis, runtime environment, and terminal
libraries at different layers. Session extension manifests can add more
operators. APIs supplied by a particular client or extension depend on that
client or extension being present.
