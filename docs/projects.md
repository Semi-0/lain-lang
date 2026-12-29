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

[`inspection.lain`](../examples/inspection.lain) contains the whole network:

```clojure
(define fast (time:in 1000 (struct :source :fast :premises (list :fast-enabled))))
(define frames (|> (trace:downstream-live fast) (history 3)))
(|> fast (event:substitute "let's all love lain") console:out)
```

## Add a behavior during a session

Copy [`examples/live-project`](../examples/live-project) into a fresh project
directory. From that directory, run `lain run main.lain`. This is `main.lain`:

```clojure
(define heartbeat (time:in 1000 (struct :source :heartbeat)))
(-> heartbeat (console:echo "heartbeat"))
```

While the terminal session is running, create `lain.edn` next to `main.lain`:

```clojure
{:sources ["alerts.lain"]}
```

The example's `alerts.lain` connects another consumer to the existing clock:

```clojure
(|> heartbeat
    (event:substitute "live session extended")
    console:out)
```

Enter `:extend` in the running session. After the extension is installed, both
`heartbeat` and `live session extended` print on subsequent ticks from the same
source. Enter `:quit` to close the session.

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

The preview runtime exposes an experimental World and situation API to Clojure
hosts. A world is an immutable checkpoint of a settled network. An action can
create a child with its own observations and premise evidence. Situation
histories support replay and checked joins. The separate
[Heuristic project](https://github.com/Semi-0/heuristic) explores search over
worlds. Language-native World primitives remain research work.
[Runnable Clojure example](reference/host.md#worlds-and-situations) ·
[Runtime World API guide](https://github.com/Semi-0/lain-runtime-clojure/blob/fbf92074ac4bf4cde4dff09c5bae51d247621b35/doc/world-api.md)
