# Project sessions and inspection

Run `lain` to paste Lain forms into a live terminal session. The scheduler
keeps producing ticks while you enter forms and commands. To open an entry
file and retain the same interactive prompt, run `lain repl FILE`.
[Clock quickstart](../README.md#live-session) · [Terminal CLI](cli.md)

## Inspect a running network

Run [`inspection.lain`](../examples/inspection.lain), then enter
`(session:topology 'fast)` for the connected graph. `(session:undefined)` lists applications
waiting for a usable operator. Run [`composition.lain`](../examples/composition.lain)
and enter `(session:calls 'increment)` for its call graph.

Core prints graph data as EDN. Enter `(session:export-topology "topology.edn")` to save a
graph to a new file. The optional [Lain Renderer](https://github.com/Semi-0/lain-renderer)
can render it with `lain-renderer topology.edn`. When that executable is installed
on `PATH`, the terminal can send inspection graphs to it directly.

The inspection example records three recent graph snapshots in `frames` as
changes arrive. Enter `(session:replay 'frames 0)` to view the oldest retained snapshot.
The index starts at zero within the current window. A retained frame shows the
captured graph independently of the current live topology. Use `(session:quit)` to leave
either session.

[`inspection.lain`](../examples/inspection.lain) contains the whole network:

```lain
(define fast (time:in 1000))

(define frames (|> (trace:downstream-live fast) (history 3)))

(|> fast (event:substitute "let's all love lain") console:out)

(|> (tracer:high-level fast)
    (visualize)
    console:out)
```

Captured from `inspection.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                    +------------+
                    | console:ou |
                    |     t      |
                    +------------+
                           ^
                           |
                           |
+------------+      +------------+
|   "let's   |      | event:subs |
|  all love  |·····>|   titute   |
|   lain"    |      +------------+
+------------+             ^
                           |
                           |
                           |
                           |                          +------+
                           |                       +··| 1000 |
                           |                       |  +------+
                           |                       |
                           |                       |
                           |                       |
                       +------+         +---------+|
                       | fast |<········| time:in |v
                       +------+         +---------+
```

</details>

## Add a behavior during a session

Start `lain` and paste this source before adding a consumer. The label
`heartbeat` identifies the same clock in both expressions.

<!-- lain: session=heartbeat -->
<!-- lain: project=examples/live-project -->
```lain
(load-lain "heartbeat.lain")

(-> heartbeat (console:echo "heartbeat"))

(|> (tracer:high-level heartbeat)
    (visualize)
    console:out)
```

Captured from `main.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                                                         +------+
                                                         | 1000 |
                                                         +------+
                                                             |
                                                             |
                                                             |
   +------------+                                            |
   | "heartbeat |                                            |
   |     "      |··+                                         |
   +------------+  |                                         |
                   |                                         |
                   |                                         |
                   |                                         v
                   |                                    +---------+
                   |                                 +··| time:in |
                   |                                 |  +---------+
                   |                                 |
                   |                                 |
                   |                                 |
                   |+------------+      +-----------+|
                   || console:ec |     || heartbeat |v
                   v|     ho     |<····++-----------+
                    +------------+
```

</details>

Then paste the consumer below. It attaches another output and trace to that
clock while the session runs.

<!-- lain: session=heartbeat -->
```lain
(define alert
  (|> heartbeat (event:substitute "live session extended")))

(|> alert console:out)

(|> (tracer:high-level alert)
    (visualize)
    console:out)
```

Captured from `alerts.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                                                                       +------+
                                                                      || 1000 |
                                                                      |+------+
                                                                      |
                                                                      |
                                                                      |
+------------+                                        +---------+     |
| "heartbeat |                                       || time:in |<····+
|     "      |                                       |+---------+
+------------+                                       |
       |                                             |
       |                                             |
       v                                             |
+------------+                       +-----------+   |
| console:ec |+······················| heartbeat |<··+
|     ho     |v                      +-----------+
+------------+                             ·+
                                            |
                                            |
                                            |
                                            |                       +------------+
                                            |                       | console:ou |
                                            |                      ^|     t      |
                                            |                      |+------------+
                                            |                      |
                                            |                      |
                                            v                      |
                                     +------------+    +-------+   |
                                     | event:subs |+··>| alert |···+
                                    ^|   titute   ||   +-------+
                                    |+------------+
                                    |
                                    |
                                    |
                 +------------+     |
                 |   "live    |     |
                 |  session   |·····+
                 | extended"  |
                 +------------+
```

</details>

## Load another source file during a session

Copy [`examples/live-project`](../examples/live-project) into a fresh project
directory. From that directory, run `lain run main.lain`. This is `main.lain`:

<!-- lain: session=alerts project=examples/live-project -->
```lain
(load-lain "heartbeat.lain")

(-> heartbeat (console:echo "heartbeat"))

(|> (tracer:high-level heartbeat)
    (visualize)
    console:out)
```

While the terminal session is running, create `lain.edn` next to `main.lain`:

```clojure
{:sources ["alerts.lain"]}
```

Both programs import the same `heartbeat.lain`. Extending the session adds
a second consumer to the existing clock.

<!-- lain: session=alerts project=examples/live-project -->
```lain
(load-lain "heartbeat.lain")

(define alert
  (|> heartbeat (event:substitute "live session extended")))

(|> alert console:out)

(|> (tracer:high-level alert)
    (visualize)
    console:out)
```

Enter `(session:extend)` in the running session. After the extension is installed, both
`heartbeat` and `live session extended` print on subsequent ticks from the same
source. Enter `(session:quit)` to close the session.

## Extend a project

Copy the [session extension template](../templates/session-extension/README.md).
Lain looks for `lain.edn` alongside the entry file. `:sources` loads additional
Lain source files and `:extensions` declares Clojure factories and local JARs.
Factories return the existing Clojure session extension bundle. Paths resolve
relative to the project root.

Use `(session:extend)` after adding new manifest entries. It installs additions into
the running session. To edit or remove an existing source, script, or JAR, use
`(session:restart)`. Updates to the global Lain binary keep these project files in place.

Clojure extensions and their libraries run with the permissions of your user
account. Review the project scripts and JARs before running a project that
loads them.

## Find a missing import

Start `lain` from the root of the public checkout. Try calling a network
before loading its definition.

<!-- lain: session=import -->
```lain
(define answer (triple 14))

(|> answer console:out)

(session:undefined)
```

Look for `:operator triple` and `:status :waiting-for-operator`. The runtime
also prints the source location and application identity. A call can reserve
a cell for its operator before that cell has a value. A misspelled name
and a deliberately late definition can look the same at this point.

Load [the definition](../examples/guide/import/math.lain) in the same session.
The original call already has its argument and its console connection.

<!-- lain: session=import -->
```lain
(load-lain "examples/guide/import/math.lain")

(session:undefined)
```

```text
42
[]
```

The empty vector means the scanner found no pending operators among the
applications it inspected, including installed closure bodies and pipe
stages. A body that has never been installed has no calls to inspect. A pending input to an already defined operator can still leave the
answer open. Use `(session:calls 'triple)` to inspect the callable and
`(session:topology 'answer)` to follow the wires to a pending input.

See [which libraries to load](reference/libraries.md#load-a-library),
[inspect the runtime environment from Clojure](reference/host.md#inspect-operator-bindings)
or [check the Markdown examples](../CONTRIBUTING.md#check-the-lain-examples).

## Import source and host extensions

For a project with an entry file, list shared Lain declarations under
`:sources` in `lain.edn`. The runtime loads them into the project session
before the entry file. Use the manifest's `:extensions` field for Clojure
factories and JARs. The [project template](../templates/session-extension/README.md)
imports ordinary Lain source explicitly and uses the manifest for its host bundle.

Run `lain run examples/guide/import/main.lain`. `load-lain` resolves
relative paths from the entry file’s directory. In a bare REPL, the
current directory is the project root.
The entry loads `math.lain` and the reusable graph display stage in
[`visualizer.lain`](../examples/guide/import/visualizer.lain).

<!-- lain: project=examples/guide/import -->
```lain
(load-lain "visualizer.lain")

(load-lain "math.lain")

(define tripled (triple 14))

(|> tripled console:out)

(|> (tracer:high-level tripled)
    draw-network
    console:out)
```

Captured from `main.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                                            +----+
                                         +··| 14 |
                                         |  +----+
                                         |
                                         |
                                         |
                               +--------+|
                              || triple |v
                              |+--------+
                              |
                              |
                              |
                 +---------+  |
                || tripled |<·+
                |+---------+
                |
                |
                |
+------------+  |
| console:ou |  |
|     t      |<·+
+------------+
```

</details>

```lain
(define triple
  (network [x]
    (* 3 x)))
```

```bash
cd examples/guide/import
printf '(session:quit)\n' | lain run main.lain
```

It prints `42`. An unconditional import loads during startup. To request
a file only after a condition selects it, put `load-lain` in a lazy branch.
In [lazy.lain](../examples/guide/import/lazy.lain), the application of
`triple` waits for the import to supply its operator. Defining `enabled`
as `true` supplies the branch condition.

<!-- lain: project=examples/guide/import -->
```lain
(load-lain "visualizer.lain")

(if enabled
  (load-lain "math.lain")
  'skipped)

(define answer (triple 14))

(define enabled true)

(|> answer console:out)

(|> (tracer:high-level answer)
    draw-network
    console:out)
```

Captured from `lazy.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                                           +----+
                                        +··| 14 |
                                        |  +----+
                                        |
                                        |
                                        |
                              +--------+|
                             || triple |v
                             |+--------+
                             |
                             |
                             |
                 +--------+  |
                || answer |<·+
                |+--------+
                |
                |
                |
+------------+  |
| console:ou |  |
|     t      |<·+
+------------+
```

</details>

From inside `examples/guide/import`, run `lain run lazy.lain`. It also
prints `42`. Use a `network` to declare reusable behavior, and use an
explicit import or manifest for the file that contains the declaration.
[Lazy branches and recursion](language-guide.md#lazy-branches-delayed-calls-and-tail-recursion)

## World API and situation calculus

Use the [World API guide](world-api.md) for immutable checkpoints,
premise-supported observations, branching, and replay from a Clojure host
or with the separately tested Lain-facing library.
