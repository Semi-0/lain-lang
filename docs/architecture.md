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

Every terminal entry file uses the same compiler and a live lexical frame.
A late name can resolve even after a call has installed its network. Nested
calls see the nearest lexical binding. Pending names remain inspectable
through their lookup paths.

A source import extends the current session. The [World library](world-api.md)
exposes immutable snapshots and situations. [Search](../examples/hypotheses/README.md)
builds on it. The compiler lowers a named `hypo-net` to a network guarded by
a shared choice input. The [Lain search program](https://github.com/Semi-0/lain-runtime-clojure/blob/1fc9abed89a67d89de7d3a0088e9fe316b52b853/src/propagators/runtime/ddb/search.lain)
proposes alternatives and learns from conflicts. A finite relation can rule
out choices early. Surviving proposals must still propagate in a child
world. Only an accepted first answer reaches the live network.

Restart a session to replace a changed host extension. Trace and runtime
inspection formats remain experimental.

See the [API reference](reference/README.md) for what the preview loads by
default and what a project or host needs to provide.
