# Project sessions and inspection

`lain run FILE` opens a live terminal session. In the [clock quickstart](../README.md#open-a-live-session),
the scheduler keeps producing ticks while you enter session commands. To
experiment with independent clock inputs, run `lain run examples/clocks.lain`
from this repository and use `:retract fast-enabled` and `:assert fast-enabled`.

## Inspect a running network

Run [`inspection.lain`](../examples/inspection.lain), then enter
`:topology fast` for the connected graph. `:undefined` lists applications
waiting for a usable operator. Run [`composition.lain`](../examples/composition.lain)
and enter `:calls increment` for its call graph.

Core prints graph data as EDN. Enter `:export-topology topology.edn` to save a
graph to a new file. The optional [Lain Renderer](https://github.com/Semi-0/lain-renderer)
can render it with `lain-renderer topology.edn`. When that executable is installed
on `PATH`, the terminal can send inspection graphs to it directly.

The inspection example records three recent graph snapshots in `frames` as
changes arrive. Enter `:replay frames 0` to view the oldest retained snapshot.
The index starts at zero within the current window. A retained frame shows the
captured graph independently of the current live topology. Use `:quit` to leave
either session.

## Extend a project

Copy the [session extension template](../templates/session-extension/README.md).
Lain looks for `lain.edn` alongside the entry file. `:sources` loads additional
Lain source files and `:extensions` declares Clojure factories and local JARs.
Factories return the existing Clojure session extension bundle. Paths resolve
relative to the project root.

Use `:extend` after adding new manifest entries. It installs additions into
the running session. To edit or remove an existing source, script, or JAR, use
`:restart`. Updates to the global Lain binary keep these project files in place.

Clojure extensions and their libraries run with the permissions of your user
account. Review the project scripts and JARs before running a project that
loads them.

## World API and situation calculus

The World API and situation calculus are active research in
[Heuristic](https://github.com/Semi-0/heuristic). A world is an immutable
checkpoint of a settled network. Extending one creates a child with its own
supported observations. A situation gives those steps an action history that
can be queried, replayed, and checked when branches join.

The research prototype uses the embedded compiler/runtime's checkpoint and
TTMS interfaces. The terminal preview currently ships sessions, premises, and
trace history. A port of checkpoint creation, branch isolation, observation,
and action replay is needed before exposing World operations through the
public runtime API. Branching and replay must preserve the identity and support
of observations across the new runtime's native interfaces.

A first API slice can sample a settled session, apply a pure action in a child,
and observe a cell in that child. Situation history can then record and replay
those same actions. Port the research tests for a pending root, sibling
isolation, supported observations, and deterministic replay before exposing
those operations. Checked joins can follow once the basic action history is
stable.
