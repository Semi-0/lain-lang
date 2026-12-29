# Architecture and research status

The compiler lowers Lain forms to a network of connected cells. The
infrastructure provides propagation, scheduling, and support tracking. A
runtime session ties the network to external inputs, project extensions, and
inspection. The terminal release bundles the components needed to run `.lain`
programs. The editor has a separate installation and backend, and the optional
renderer consumes exported graphs across an executable boundary.

The public repository contains the language guide, examples, and release
instructions. Implementation repositories retain their source and detailed
engineering documentation:

- [Infrastructure](https://github.com/Semi-0/lain-infrastructure)
- [Compiler and syntax](https://github.com/Semi-0/lain-compiler)
- [Runtime and session API](https://github.com/Semi-0/lain-runtime-clojure)
- [Editor](https://github.com/Semi-0/lain-editor)
- [Optional renderer](https://github.com/Semi-0/lain-renderer)

The [last-generation compiler](https://github.com/Semi-0/lain-lang-compiler)
is a historical implementation. The compiler and runtime linked above govern
this preview's syntax and behavior.

The initial release focuses on terminal sessions and project-local extensions.
Clojure hosts can also use experimental World snapshots and situations.
Expanded tracer refinement, language-native World primitives, and incremental
replacement of existing session definitions remain research work. Restart a
session to load a changed extension. Treat captured trace and runtime
inspection formats as experimental.

See the [API reference](reference/README.md) for what the preview loads by
default and what a project or host needs to provide.
