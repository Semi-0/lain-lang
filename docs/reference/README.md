# Lain API reference

Start with the [tutorial](../tutorial.md) for a first project. The terminal
and Clojure host examples use the same [pinned preview source build](../../examples/README.md#run-from-source).

| Surface | Where it runs | Reference |
| --- | --- | --- |
| Library setup and missing operators | Terminal and project sessions | [Load a library](libraries.md#load-a-library) · [Check a session](../projects.md#find-a-missing-import) · [Inspect bindings](host.md#inspect-operator-bindings) |
| Complete terminal primitive and library guide | Terminal and companion research | [Libraries and primitives](libraries.md) |
| Values, compound cells, records, facts and premises | Terminal, World and research sessions | [Data structures](../data-structures.md) |
| Language forms and compiler primitives | Default Lain environment | [Language](language.md) |
| Project operators, clocks, output, composition and history | Terminal projects opened by `lain run` | [Terminal libraries](terminal.md) |
| Trace operators, topology and graph export | Runtime traces and terminal commands | [Inspection and rendering](inspection.md) |
| Live tracer, visualizer, and web renderer | Headless runtime and standalone Observatory | [Live dashboard](live-dashboard.md) |
| View composition and linked selection | Experimental compiler-2 visualizer | [Composition API and imports](libraries.md#compose-views-and-share-a-selection) |
| Neighbor and node snapshots | Opt-in project extension | [Snapshot reflection](inspection.md#inspect-a-frozen-network-snapshot) |
| Session, compiler, infrastructure, extensions, and Worlds | Clojure embedding or project extensions | [Host packages](host.md) |
| Upstream structural fact-based DDB | `clojure -M:solve` in the hypotheses project | [Choice and search](libraries.md#dependency-directed-backtracking) |
| World and situation-calculus library | Clojure hosts and opt-in Lain projects | [World API](../world-api.md) |
| Graph renderer and editor | Separate executables or projects | [Renderer and editor](inspection.md#load-a-visualization-helper) |

Files ending in `.lain` contain Lain source. Research projects such as
[upstream DDB](../../examples/hypotheses/README.md#upstream-structural-facts)
supply their own launchers. For terminal examples, run `lain run FILE`
from this repository's root. The command keeps a terminal session open until
`(session:quit)` or end of input. The reference's `.clj` files use the runtime and
compiler from a pinned Clojure checkout. See the [host setup](host.md#run-the-host-examples).

The preview loads its compiler basis, runtime environment, and terminal
libraries at different layers. Session extension manifests can add more
operators. APIs supplied by a particular client or extension depend on that
client or extension being present.
