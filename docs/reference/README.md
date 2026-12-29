# Lain API reference

This reference describes runtime preview [`fbf9207`](https://github.com/Semi-0/lain-runtime-clojure/tree/fbf92074ac4bf4cde4dff09c5bae51d247621b35). Start with the [tutorial](../tutorial.md) for a first project.

| Surface | Where it runs | Reference |
| --- | --- | --- |
| Language forms and compiler primitives | Default Lain environment | [Language](language.md) |
| Project operators, clocks, output, composition and history | Terminal projects opened by `lain run` | [Terminal libraries](terminal.md) |
| Trace operators, topology and graph export | Runtime traces and terminal commands | [Inspection and rendering](inspection.md) |
| Session, compiler, infrastructure, extensions, and Worlds | Clojure embedding or project extensions | [Host packages](host.md) |
| Graph renderer and editor | Separate executables or projects | [Renderer and editor](inspection.md#optional-renderer-and-editor) |

Files ending in `.lain` contain Lain source. Run them with `lain run FILE`
from this repository's root. The command keeps a terminal session open until
`:quit` or end of input. The reference's `.clj` files use the runtime and
compiler from a pinned Clojure checkout. See the [host setup](host.md#run-the-host-examples).

The preview loads its compiler basis, runtime environment, and terminal
libraries at different layers. Session extension manifests can add more
operators. APIs supplied by a particular client or extension depend on that
client or extension being present.
