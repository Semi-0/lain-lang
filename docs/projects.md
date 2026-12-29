# Project sessions and inspection

Run `lain` to paste Lain forms into a live terminal session. The scheduler
keeps producing ticks while you enter forms and commands. To open an entry
file and retain the same interactive prompt, run `lain repl FILE`.
[Clock quickstart](../README.md#open-a-live-session) · [Terminal CLI](cli.md)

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
(define fast (time:in 1000))

(define frames (|> (trace:downstream-live fast) (history 3)))

(|> fast (event:substitute "let's all love lain") console:out)
```

## Add a behavior during a session

Start the [live clock](../README.md#open-a-live-session), then paste this
form at the prompt. It attaches another consumer to the existing heartbeat.
Subsequent ticks print the greeting and `live session extended`.

```clojure
(|> heartbeat
    (event:substitute "live session extended")
    console:out)
```

## Load another source file during a session

Copy [`examples/live-project`](../examples/live-project) into a fresh project
directory. From that directory, run `lain run main.lain`. This is `main.lain`:

```clojure
(define heartbeat (time:in 1000))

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

## Import source and host extensions

For a project with an entry file, list shared Lain declarations under
`:sources` in `lain.edn`. The runtime loads them into the project session
before the entry file. Use the manifest's `:extensions` field for Clojure
factories and JARs. The [project template](../templates/session-extension/README.md)
shows both mechanisms.

For an explicit source import, run this example from
`examples/guide/import`. `load-lain` resolves this relative path against the
process working directory and loads the file into the live environment.

```lain
(load-lain "math.lain")
(|> (triple 14) console:out)
```

```lain
(define triple
  (network [x]
    (* 3 x)))
```

```bash
cd examples/guide/import
printf ':quit\n' | lain run main.lain
```

It prints `42`. An unconditional import loads during startup. To request
a file only after a condition selects it, put `load-lain` in a lazy branch.
In [lazy.lain](../examples/guide/import/lazy.lain), the application of
`triple` waits for the import to supply its operator. The final wire
supplies `true` to the branch condition.

```lain
(define enabled)

(if enabled
  (load-lain "math.lain")
  :skipped)

(define answer (triple 14))

(-> true enabled)
(|> answer console:out)
```

From inside `examples/guide/import`, run `lain run lazy.lain`. It also
prints `42`. Use a `network` to declare reusable behavior, and use an
explicit import or manifest for the file that contains the declaration.
[Lazy branches and recursion](language-guide.md#lazy-branches-delayed-calls-and-tail-recursion)

## World API and situation calculus

Use the [World API guide](world-api.md) for immutable checkpoints,
premise-supported observations, branching, and replay from a Clojure host
or with the separately tested Lain-facing library.
