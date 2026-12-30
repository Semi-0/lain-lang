# Terminal project libraries

`lain`, `lain repl FILE`, and `lain run FILE` open sessions with these libraries
available. The session also loads the [language primitives](language.md) and
[trace operators](inspection.md). Host applications can open the same kind of
session with `propagators.runtime.api/open-project`.

## Time, events, and output

| Operator | Behavior |
| --- | --- |
| `(time:in)`, `(time:forever)` | The same periodic source. The default interval is 1,000 milliseconds. |
| `(time:in milliseconds)` | Set a positive integer interval. |
| `(time:in milliseconds options)` | Pass a `struct` with a quoted symbol under `'source` and a Lain `list` of quoted symbols under `'premises`. The terminal includes that provenance with each tick's output. `time:forever` accepts the same arguments. |
| `(event:substitute value)` | A stage that changes each event's value while preserving its source, state, and evidence. |
| `console:out` | A stage that prints its incoming value or event. |
| `(console:echo message)` | Connect an incoming cell to a console sink that prints the given message on each arrival. |

Try the tutorial's [two-clock program](../tutorial.md#withdraw-and-restore-a-premise)
to see independent sources and retract one clock's premise in the terminal.

## Compose stages and record values

| Operator | Behavior |
| --- | --- |
| `(\|> input stage …)` | Send a cell through stages in the written order. Each stage receives the result of the preceding one. |
| `(compose outer … inner)` | Create a unary stage that applies the supplied stages from right to left. |
| `(switch predicate)` | Create a unary stage that forwards its input when the predicate network returns a truthy value. `(switch value condition [out])` invokes the compiler primitive. |
| `(struct key value …)` | Build a compound value from pairs with distinct quoted symbol keys. |
| `(slot key)` | Create a unary slot-access stage, usable in a pipe or as `((slot 'field) value)`. |
| `(history capacity)` | Keep a vector of recent arrivals with a positive capacity. Active events are counted by their source and stamp; a scalar is recorded when it differs from the previously recorded scalar. |
| `(constraint:+ a b total)` | Connect `a + b = total` and both subtraction directions. Supply two of the three ports to derive the remaining port. |

[water-tank.lain](../../examples/reference/water-tank.lain) reads a tank
record, calculates usage, and lets readings of at least 25 litres reach the
console.

```lain
(define tank
  (struct
    'capacity 120
    'available 90))

(define litres-used
  (network [reading]
    (- ((slot 'capacity) reading) ((slot 'available) reading))))

(define usage (litres-used tank))

(|> usage
    (switch
     (network [used]
       (>= used 25)))
    (network [used]
      (str used " litres used"))
    console:out)

(|> (tracer:network usage)
    (visualize)
    console:out)
```

Captured from `water-tank.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                +------------+                                               +------------+
                | :cell/anon |                                               | :cell/anon |
                |   ymous    |+·············································^|   ymous    |
                +------------++···············+                             |+------------+
                              |               |                             |
                              |               |                             |
                              |               |                             |
                              |               |                             |
                              |               v                             |
                              |        +------------+                       |
                              |        | [:compiler |                       |
                              |        | -2/definit |                       |
                              |        |    ion     |                       |
                              |        | #propagato |                       |
                +------------+|        | rs.infra.i |                       |                                        +------------+
                | :cell/anon ||        | ds.NodeId{ |                       |                                        | :cell/anon |
              +^|   ymous    ||        |   :uuid    |                       |                                        |   ymous    |<+······+
              ||+------------+|        |   #uuid    |                       |                                        +------------+ |      |
              ||              |        | "7dcfae05- |                       |                                                       |      |
              ||              |        | 3654-3d30- |                       |                                                       |      |
              ||              |        | b182-df2e1 |                       |                                                       |      |
              ||              |        | 281f771"}] |                       |                                                       |      |
              ||              |        +------------+                       |                                                       |      |
              ||              |               ···········+                  |                                                       |      |
              ||              |                          |                  |                                                       |      |
              ||              |                          |                  |                                                       |      |
              ||              |                          |                  |                                                       |      |
              ||              |                          |                  |                                                       |      |
              ||+------------+|                          |+------------+    |                                                       |      |
              ||| :cell/anon ||                          || litres-use |    |                                                       |      |
              |||   ymous    |<+·························v|     d      |    |                                                       |      |
              ||+------------+||                         |+------------+    |                                                       |      |
              ||            +·++·························+·······+··········+                                                       |      |
              ||            | ||                         |       |                                                                  |      |
              ||            | ||                         |       |                                                                  |      |
              ||            | ||                         |       |                                                                  |      |
              ||            | ||                         |       |                                                                  |      |
              ||            | ||                         |       |                                                                  |      |
              ||            | ||                         |       |                                                                  |      |
              ||            | ||                         |       |                                                   +------------+ |      |
              ||            | ||                         |       |                                                   | [:compiler | |      |
              ||            | ||                         |       |                                                   | -2/definit | |      |
              ||            | ||                         |       |                                                   |    ion     | |      |
              ||       <····+·++·························+·······>                                                   | #propagato | |      |
              ||  +--------+|                            |+------------+                               +------+      | rs.infra.i | |      |
              ++·^| switch |<·········+                  || litres-use |+·····························^| tank |<····+| ds.NodeId{ | |      |
                 |+--------+|         |              +···>|     d      |v·····························++------+     ||   :uuid    | |      |
                 |          |         |              |   |+------------+                                             |   #uuid    | |      |
                 |          |         |              |   |                                                           | "5d599c23- | |      |
                 |          |         |              |   |                                                           | 34df-3ab9- | |      |
                 |          |         |              |   |                                                           | 9c34-bfc27 | |      |
                 |          |         |              |   |                                                           | 5585796"}] | |      |
                 |          |         |              |   |                                                           +------------+ |      |
                 |          |         |              |   |                                                                  ^       |      |
                 |          |         |              |   |                                                                  |       |      |
                 |          |         |              |   |                                                                  |       |      |
                 |          |         |              |   |                                                                  |       |      |
                 |          |         |              |   |                                                                  |       |      |
                 |          |         |              |   |                                                                  |       |      |
                 |          |         |              |   |                                                                  |       |      |
                 |          |         |              |   |                                                                  |       |      |
                 |          |         |              |   |                                                                  |       |      |
                 |          |         |              |   |                                                                  |       |      |
                 |          |         |              |   |                                                                  |       |      |
                 |          |         |              |   |                                                                  |       |      |
                 |          |         |              |   |                                                                  |       |      |
                 |          |         |+------------+|   |                                                           +------------+ |      |
                 |          |         || propagator ||   |                                                           | propagator | |      |                            +------------+
                 |          |         || s.infra.id ||   |                                                           | s.infra.id | |      |                            | :cell/anon |
                 |          |         || s.NodeId@d |<···+                                                           | s.NodeId@4 |^++     |    +······················>|   ymous    |
                 |          |         ||  ce9513f   ||                                                               |  9f33027   ||||     |    |                      |+------------+
                 |          |         |+------------+|                                                               +------------+|||     |    |                      |
                 |          |         |              |                                                                             |||     |    |                      |
                 |          |         |              |                                                                             |||     |    |                      |
                 |          |         |              |                                                                             |||     |    |                      |
                 |          |         |              |                                                                             |||     |    |                      |
                 |          |         |              |                                                                             |||     |    |                      |
                 |          |         |              |                                                                             |||     |    |                      |
                 |          |         |              |                                                                             |||     |    |                      |
                 |          |         |              |                                                                             |||     |    |                      |
                 |          |         |              |                                                                             |||     |    |                      |
                 |          |         |              |                                                                             |||     |    |                      |
                 |          |         |              |                                                                             |||     |    |                      |
                 |          |         |              |    +------------+                                                           |||     |    |                      |
                 |          |         |              |    | [:compiler |                                                           |||     |    |                      |
                 |          |         |              |    | -2/definit |                                                           |||     |    |                      |
                 |          |         |              |    |    ion     |                                                           |||     |    |                      |
                 |          |         |              |    | #propagato |                                                           |||     v    |                      |
   +--------+    |          |         |              |    | rs.infra.i |       +-------+                                           |||+--------+|                      |
   | switch |····+          |         |              |    | ds.NodeId{ |      ^| usage |                                           ++v| struct |<+·····················+
   +--------+               |         |              +···>|   :uuid    |······++-------+                                             |+--------+++···················+
                            |         |                   |   #uuid    |           ^+                                                |     +····++···················+·+
                            |         |                   | "083a28e7- |           ||                                                |     |    ++····+              | |
                            |         |                   | 13d4-3a84- |           ||                                                |     |    ||    |              | |
                            |         |                   | 92c3-7b094 |           ||                                                |     |    ||    |              | |
                            |         |                   | 9536c36"}] |           ||                                                |     |    ||    |              | |
                            |         |                   +------------+           ||                                                |     |    ||    |              | |
                            |         |                                            ||                                                |     |    ||    |              | |
                            |         |                                            ||                                                |     |    ||    |              | |
                            |         |                                            ||                                                |     |    ||    |              | |
                            |         |                                            ||                                                |     |    ||    |              | |
                            |         |                                            ||                                                |     |    ||    |              | |
                            |         |                                            ||                                                |     |    ||    |              | |
                            |         |                                            ||                                                |     |    ||    |              | |
                            |         |                                            ||                                                |     |    ||    |              | |
                            |         |                                            ||                                                |     |    ||    |              | |
                            |         |                                            ||                                                |     |    ||    |              | |
                            |         |                                            ||                                                |     |    ||    |              | |
                            |         |+------------+                              ||                                                |     |    ||    |              | |
                            |         || propagator |                              ||                                                |     |    ||    |+------------+| |+------------+
                            |         || s.infra.id |                              ||                                                |     |    ||    || :cell/anon || || :cell/anon |
                            +·········>| s.NodeId@5 |···························+  ||                                                |     |    ++····>|   ymous    |+·v|   ymous    |
                                       |  abb16ca   |                           |  ||                                                |     |     |     +------------+   +------------+
                                       +------------+                           |  ||                                                |     |     |
                                              <·····················+           |  ||                                                |     |     |
                                                                    |           |  ||                                                |     |     |
                                                                    |           |  ||                                                |     |     |
                                                                    |           |  ||                                                |     |     |
                                                                    |           |  ||                                                |     |     |
                                                                    |           |  +v·······························++------------+  |     +·····+····+
                                                              +----+|           |+----++···········++------------+  || propagator |  |+--------+ |    |+------------+
                                                              | |> |+···········v| |> |^···········+| :cell/anon |  || s.infra.id |  || struct | |    || :cell/anon |
                                                              +----+             +----++···········>|   ymous    |  v| s.NodeId@1 |   +--------+ +····v|   ymous    |
                                                                 +··················^  |           |+------------+  ||  5c72123   |                    +------------+
                                                                 |                  |  +···········+················++------------+
                                                                 |                  |              |
                                                                 |                  |              |
                                                                 |                  |              |
                                                                 |                  |              |
                                                                 |                  |              |
                                                                 |                  |              |
                                                                 |                  |              |
                                                                 |                  |              |
                                                                 |                  |              |
                                                                 |                  |              |
                                                                 v                  |              |
                              +······························++----+                |              |+------------+
                              |                      +·······^| |> |^·······+       |              || :cell/anon |
                              |                      |       |+----+|       |       +··············v|   ymous    |
                              |                      |       |+··^··+·······+······················++------------+
                              |                      |       ||  |  |       |                      |
                              |                      |       ||  |  |       |                      |
                              |                      |       ||  |  |       |                      |
                              |                      |       ||  |  |       |                      |
                              |                      |       ||  |  |       |                      |
                              |                      |       ||  |  |       |                      |
                              |                      |       ||  |  |       |                      |
                              |                      |       ||  |  |       |                      |
                              |                      |       ||  |  |       |                      |
                              |                      |       ||  |  |       |                      |
                              |                      |       ||  |  |       |                      |
                +------------+|                      |       ||  |  |       |                      |+------------+
                | propagator ||                      |       ||  |  |       |                      || propagator |
                | s.infra.id ||                      |       ||  |  |       |                      || s.infra.id |
                | s.NodeId@2 |v······················+·······+|  |  +·······+······················v| s.NodeId@d |
                |  7f51927   |                       |        |  |          |                       |   cfaf2e   |
                +------------+                       |        |  |          |                       +------------+
                                                     |        |  |          |
                                                     |        |  |          |
                                                     |        |  |          |
                                       +------------+|        |  |          |
                                       | propagator ||        |  |          |+------------+
                                       | s.infra.id ||        |  |          || :cell/anon |
                                       | s.NodeId@6 |<········+  +··········v|   ymous    |
                                       |   717c75   |                        +------------+
                                       +------------+
```

</details>

```bash
printf '(session:quit)\n' | lain run examples/reference/water-tank.lain
```

The value line is `30 litres used`.

## Session commands

| Command | Behavior |
| --- | --- |
| `(session:pause)`, `(session:resume)` | Pause or resume delivery from the session's clocks. |
| `(session:retract 'name)`, `(session:assert 'name)` | Change a named terminal clock premise. Pass the premise name as a quoted symbol. |
| `(session:status)` | Show the paused flag and current clock premises. |
| `(session:extend)` | Load additional entries from the project's `lain.edn`. |
| `(session:restart)` | Start a new session and reread the entry file and manifest. |
| `(session:quit)` | End the session. |
| `(session:topology)`, `(session:export-topology)`, `(session:calls)`, `(session:undefined)`, `(session:replay)` | [Inspect or export the program](inspection.md#terminal-inspection). |

The [project manifest](host.md#project-extensions) loads project-specific
sources and Clojure extensions. The runtime environment also registers the
lower-level `load-lain`, `load-primitive-environment`, and `save-environment`
effect operators. These use the runtime's environment-effect boundary. For
terminal projects, start with the manifest and session commands.
