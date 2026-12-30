# Project sessions and inspection

Run `lain` to paste Lain forms into a live terminal session. The scheduler
keeps producing ticks while you enter forms and commands. To open an entry
file and retain the same interactive prompt, run `lain repl FILE`.
[Clock quickstart](../README.md#open-a-live-session) · [Terminal CLI](cli.md)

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

(|> (tracer:network fast)
    (visualize)
    console:out)
```

Captured from `inspection.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                                                                                                                +------------+
                                                                                                                | [:compiler |
                                                                                                                | -2/definit |
                                                                                                                |    ion     |
                 +------------+                                                                                 | #propagato |
                 | propagator |                                                                                 | rs.infra.i |         +--------+       +------------+
                 | s.infra.id |                                                                                 | ds.NodeId{ |        ^| frames |       | :cell/anon |
                 | s.NodeId@b |<·······+                                                                       ^|   :uuid    |········++--------+       |   ymous    ||
                 |  80f7aec   ||       |                                                                       ||   #uuid    |                          +------------+|
                 +------------+|       |                                                                       || "7dcfae05- |                                 ^      |
                               |       |                                                                       || 3654-3d30- |                                 |      |
                               |       |                                                                       || b182-df2e1 |                                 |      |
                               |       |                                                                       || 281f771"}] |                                 |      |
                               |       |                                                                       |+------------+                                 |      |
                               |       |                                                                       |                                               |      |
                               |       |                                                                       |                                               |      |
                               |       |                                                                       |                                               |      |
                               |       |                                                                       |                     +------------+            |      |
                               |       |                                +------------+                         |                     | propagator |            |      |
                               |       |                                | :cell/anon |                         |                     | s.infra.id |            |      |
                               |       |   +···························^|   ymous    |                         |                    || s.NodeId@e |            |      |
                               |       |   |  +························++------------+                         |                    ||  bf6ea3f   |            |      |
                               |       |   |  |                                                                |                    |+------------+            |      |
                               |       |   |  |                                 +······························+····················+·······>                  |      |
                               |       |   |  |                                 |                              |                    |                          |      |
                               |       |   |  |                                 |                              |                    |                          |      |
                               |       |   |  |                                 |                              |                    |                          |      |
                               |       |   |  |                                 |                              |                    |                          |      |
                               |       |   |  |                                 |                              |                    |                          |      |
                               |       |   |  |                                 |                              |                    |                          |      |
                               +·······+···>  |        +------------+           |                              |                    |                          |      |
                                       |+----+|        | propagator |           |                              |                    |                          |      |
              +························>| |> |^·······+| s.infra.id |           |                              |                    |                          |      |
              |                         +----++·······v| s.NodeId@1 |           |                              |                    |                          |      |
              |+····························  |        |  5c72123   |           |                              |                    |                          |      |
              ||                              |        +------------+           |                              |                    |                          |      |
              ||                              |                                 |                              |                    |                          |      |
              ||                              |                                 |                              |                    |                          |      |
              ||                              |                                 |                              |                    |                          |      |
              ||                              |                                 |                              |                    |                          |      |
              ||                              |                                 |                              |                    |                          |      |
              ||                              |                                 |                              |                    |                          |      |
              ||                              |                                 | +····························+····················+                          |      |
              ||                              |                                 | |          +------------+    |                     +------------+            |      |
              ||                              |                                 | |          | propagator |    |                     | propagator |            |      |
              ||                              |                                 | |          | s.infra.id |    |                     | s.infra.id |            |      |
              ||                              |                                ++·+·········^| s.NodeId@7 |····+          +·········^| s.NodeId@1 |            |      |
              ||                              |                                || |         ||  4299099   |               |         ||  2c85887   |            |      |
              ||                              |                                || |         |+------------+               |         |+------------+            |      |
              ||                              |                                || |         |                             |         |                          |      |
              ||                              |                                || |         |                             |         |                          |      |
              ||                              |                                || |         |                             |         |                          |      |
              ||                              |                                || |         |                             |         |                          |      |
              ||                              |                                || |         |                             |         |                          |      |
              ||                              |                                || |         |                             |         |                          |      |
              ||                              |                                || |         |                             |         |                          |      |
              ||                              |                                || |         |                             |         |                          |      |
              ||                              |                                || |         |                             |         |                          |      |
              ||                              |                                || |         |                             |         |                          |      |
              ||                              |                                || |         |                             |         |                          |      |
              ||                              +································v+·+·········+········                  ···+·········++------------+            |      |
              ||                                                            +----++·········+    +----+             +----+|          | propagator |            |      |
              ||                   +·······································>| |> |<··············| |> |···········+>| |> |v·········+| s.infra.id |            |      |
              ||                   |                                       |+----+               +----+           | +----++·········>| s.NodeId@2 |^···+       |      |
              ||                   |                                       |   ^+                                 |    <··+·········+|  9141e4e   ||   |       |      |
              ||                   |                                       |   ||                                 |    |  |         |+------------+|   |       |      |
              ||                   |                                       |   ||                                 |    |  |         |              |   |       |      |
              ||                   |                                       |   ||                                 |    |  |         |              |   |       |      |
              ||                   |                                       |   ||                                 |    |  |         |              |   |       |      |
              ||                   |                                       |   ||                                 |    |  |         |              |   |       |      |
              ||                   |                                       |   ||                                 |    |  |         |              |   |       |      |
              ||                   |                                       |   ||                                 |    |  |         |              |   |       |      |
              ||                   |                                       |   ||                                 |    |  |         |              |   |       |      |
              ||                   |                                       |   ||                                 |    |  |         |              |   |       |      |
              ||                   |                                       |   ||                                 |    |  |         |              |   |       |      |
              ||                   |                                       |   ||                                 |    |  |         |              |   |       |      |
              ||                   |                                       |   ||                                 |    |  |         |              |   |       |      |
              ||                   |                                       |   ||                                 |    |  |         |              |   |       |      |
              ||                   |                                       |   ||                                 |    |  |         |              |   |       |      |
              ||                   |                                       |   ||                                 |    |  |         |              |   |       |      |
       <······++···················+·······································+   ||                                 |    |  |         |              |   |       |      |
+------------+||                   |+------------+                             ||                                 |    |  |         |              |   |+------------+|
| :cell/anon |||                   || :cell/anon |                             ||                                 |    |  |         |              |   || event:subs ||
|   ymous    |++···················+|   ymous    |                             ||                                 |    |  |         |              +···^|   titute   |<···+
+------------+||                    +------------+                             ||                          +······+····+··+·········+··················++------------+    |
              ||                          +^                                   ||                          |      |    |  |         |                  |                  |
              ||                          ||                                   ||                          |      |    |  |         |                  |                  |
              ||                          ||                                   ||                          |      |    |  |         |                  |                  |
              ||                          ||                                   ||                          |      |    |  |         |                  |                  |
              ||                          ||                                   ||                          |      |    |  |         |                  |                  |
              ||                          ||                                   ||                          |      |    |  |         |                  |                  |
              ||                          ||                                   ||                          |      |    |  |         |                  |                  |
              ||                          ||                                   ||                          |      |    |  |         |                  |                  |
              ||                          ||                                   <+                          |      |    |  |         |                  |                  |
+------------+||                          v+                            +------------+                     |      |    |  |         |                  |                  |
| propagator ||| +------------+      +---------+                        | propagator |       +------------+|      |    |  |         |+------------+    |                  |+------------+
| s.infra.id ||| | :cell/anon |+····^| time:in |^·····+                 | s.infra.id |       | :cell/anon ||      |    |  |         || :cell/anon |    |                  || event:subs |
| s.NodeId@5 |<+ |   ymous    |v····++---------+|     |                 | s.NodeId@2 |       |   ymous    |^      |    |  +·········>|   ymous    |    |                  ||   titute   |
|  abb16ca   |   +------------+     |           |     |                 |  190f4aa   |       +------------+|      |    |             +------------+    |                   +------------+
+------------+                      |           |     |                 +------------+                     +······+····+·······························+
                                    |           |     |                                                           |    |
                                    |           |     |                                                           |    |
                                    |           |     |                                                           |    |
                                    |           |     |                                                           |    |
                                    |           |     |                                                           |    |
                                    |           |     |                                                           |    |
                                    |           |     |                                                           |    |
                                    |           |     |                                      +------------+       |    |
                                    |           |     |                                      | [:compiler |       |    |
                                    |           |     |                                      | -2/definit |       |    |
                                    |           |     |                                      |    ion     |       |    |
                                    |           |     |+------------+                        | #propagato |       |    v
                                    |           |     || propagator |                        | rs.infra.i |       |+------+
                                    |           |     || s.infra.id |                        | ds.NodeId{ |+······>| fast |
                                    |           +·····v| s.NodeId@4 |·······················>|   :uuid    ||       +------+
                                    |                  |  9f33027   |                        |   #uuid    |
                                    |                  +------------+                        | "5d599c23- |
                                    |                                                        | 34df-3ab9- |
                                    |                                                        | 9c34-bfc27 |
                                    |                                                        | 5585796"}] |
                                    |                                                        +------------+
                                    |
                                    |
                                    |
                  +---------+       |
                  | time:in |·······+
                  +---------+
```

</details>

## Add a behavior during a session

Start `lain` and paste this source before adding a consumer. The label
`heartbeat` identifies the same clock in both expressions.

```lain
(define heartbeat (time:in 1000))

(-> heartbeat (console:echo "heartbeat"))

(|> (tracer:network heartbeat)
    (visualize)
    console:out)
```

Captured from `main.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                                                     +------------+
                                                     | :cell/anon |
                                                     |   ymous    |
                                                     +------------+
                                                           +^
                                                           ||
                                                           ||
                    +------------+                         ||
                    | :cell/anon |                         ||
                    |   ymous    |^··················+     ||
                    +------------++···············+  |     ||
                                                  |  |     ||
                                                  |  |     ||
                                                  |  |     ||
                                                  |  |     ||
                                                  |  |     ||
                                                  |  |     v+           +------------+
                                       +---------+|  |+---------+       | propagator |
                                       | time:in |+··v| time:in |^·····+| s.infra.id |
                                       +---------+    +---------++·····v| s.NodeId@4 |
                                                                        |  9f33027   |
                                                                        +------------+
                                                                              +·
                                                                              |
                                                                              |
                    +------------+          +·································+·········++-----------+
                    | :cell/anon |          |                                 |+········v| heartbeat |
                    |   ymous    |^         |                                 ||        |+-----------+
                    +------------+|         |                                 ||        |
                           |      |         |                                 ||        |
                           |      |         |                                 ||        |
                           |      |         |                                 ||        |
                           |      |         |                                 ||        |
                           |      |         |                                 +>        |
                           |      |         |                           +------------+  |
                           |      |         |                           | [:compiler |  |
                           |      |         |                           | -2/definit |  |
                           |      |         |                           |    ion     |  |
                           v      |         |                           | #propagato |  |
                    +------------+|         |                           | rs.infra.i |  |
                    | console:ec ||         |                           | ds.NodeId{ |  |
                 ++>|     ho     ||         |                           |   :uuid    |  |
                 |||+------------+|         |                           |   #uuid    |  |
                 |||       ^      |         |                           | "5d599c23- |  |
                 |||       |      |         |                           | 34df-3ab9- |  |
                 |||       |      |         |                           | 9c34-bfc27 |  |
                 |||       |      |         |                           | 5585796"}] |  |
                 |||       |      |         |                           +------------+  |
                 |||       |      |         |                                           |
                 |||       |      |         |                                           |
                 |||       |      |         |                                           |
                 |||       |      |         |                                           |
                 |||       |      |         |                                           |
   +------------+|||+------------+|         |            +----+                         |
   | :cell/anon ||||| console:ec ||         |  +·········| -> |                         |
   |   ymous    |<+||     ho     ||         |  |         +----+                         |
   +------------+  |+------------+|         |  |                                        |
                   |              |         |  |                                        |
                   |              |         |  |                                        |
                   |              |         |  |                                        |
                   |              |         |  |                                        |
                   |              |         |  |                                        |
                   |+------------+|         <··+········································+
                   || propagator ||      +----+|     +------------+
                   || s.infra.id |+·····^| -> |v····+| :cell/anon |
                   || s.NodeId@8 |v·····++----++····>|   ymous    |
                    |  9db372e   |                   +------------+
                    +------------+
```

</details>

Then paste the consumer below. It attaches another output and trace to that
clock while the session runs.

```lain
(define alert
  (|> heartbeat (event:substitute "live session extended")))

(|> alert console:out)

(|> (tracer:network alert)
    (visualize)
    console:out)
```

Captured from `alerts.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                                                                                                                    +------------+                          +------------+
                                                                                                                    | :cell/anon |                          | console:ec |
                                                                                                                    |   ymous    |^·+                      ||     ho     |
                                                                                                                    +------------+| |                      |+------------+
                                                                                                                                  | |                      |
                                                                                                                                  | |                      |
                                                                                                                                  | |                      |
                                                   +------------+       +------------+                                            | |                      |
                                                   | :cell/anon |       | :cell/anon |                                            | |                      |
                                                  ||   ymous    |^      |   ymous    |^·············+                             | |                      |
                                                  |+------------+|      +------------+|             |                             | |                      |
                                                  |              |                    |             |                             | |                      |
                                                  |              |                    |             |                             | |                      |
                                                  |              |                    |             |                             | |                      |
                                                  |              |                    |             |                             | |                      |
                                                  |              |                    |             |                             | |                      |
                 +------------+                   |    +----+    |                    |             |                             | |+------------+        |                 +------------+
                 | event:subs |                   |    | -> |····+····················+·········+   |                             | || console:ec |+·······+················+| :cell/anon |
                 |   titute   |··········+        |    +----+    |                    |         |   |                             +·v|     ho     |<·······+                v|   ymous    |
                 +------------+          |        |              |                    |         |   |                             | |+------------++························++------------+
                                         |        |              |                    |         |   |                             | |
                                         |        |              |                    |         |   |                             | |
                                         |        |              |                    |         |   |                             | |
                                         |        |              |                    |         |   |                             | |
                                         |        |              |                    |         |   |                             | |
                                         |        |              |                    |         |   |                             | |
                                         |        |              |                    |         |   |                             | |
                                         |        |              |                    |         |   |                             | |
                                         |        |              |                    |         |   |                             | |
                                         |        |              |                    |         |   |                             | |
                                         |        |              |                    |         |   |                             | |
                                         |        |              |                    |         |   v               +------------+| |
+------------+                           |        |              |                    |         |+----+             | propagator || |                                                                        +---------+
| :cell/anon |                           |        |              |                    +·········v| -> |^···········+| s.infra.id || |              +·····················································+·+>| time:in |<·+
|   ymous    |^··················+       |        |              |                               +----++···········v| s.NodeId@8 |v·+              |                                                     | ||+---------+  |
+------------+|                  |       |        |              |                                 +>               |  9db372e   |                 |                                                     | ||     <+      |
              |                  |       |        |              |                                 ||               +------------+                 |                                                     | ||     ||      |
              |                  |       |        |              |                                 ||                                              |                                                     | ||     ||      |
              |                  |       |        |              |                                 ||                                              |                                                     | ||     ||      |
              |                  |       |        |              |                                 ||                                              |                                                     | ||     ||      |
              |                  |       |        |              |                                 ||                                              |                                                     | ||     ||      |
              |                  |       |        |              |                                 ||                                              |                                                     | ||     ||      |
              |                  |       |        |              |                                 ||                                              |                                                     | ||     ||      |
              |                  |       |        |              |                                 ||                                              |                                                     | ||     ||      |
              |                  |       |        |              |                                 ||                                              |                                                     | ||     ||      |
              |                  |       |        |              |                                 ||                                              |                                                     | ||     ||      |
              |                  |       |        |              |                                 ||                                              |                                                     | ||     ||      |
              |                  |       |        |              |                                 ||                                       <······+·····················································+·++     ||      |
              |                  |       v        |              |                                 <+                                +------------+|                                                     | |      +>      |
              |                  |+------------+  |              |                           +-----------+                           | propagator ||                                                     | |+------------+|
              |                  || event:subs |  |              |                +·········^| heartbeat |^                          | s.infra.id ||                                                     | || :cell/anon ||
              +··················^|   titute   |<+|              |                |         |+-----------+|                          | s.NodeId@4 ||                                                     | ||   ymous    ||
              +··················++------------+|||              |                |         |             |                          |  9f33027   ||                                                     | |+------------+|
              |                  |              |||              |                |         |             |                          +------------+|                                                     | |              |
              |                  |              |||              |                |         |             |                                        |                                                     | |              |
              |                  |              |||              |                |         |             |                                        |                                                     | |              |
              |                  |              |||              |                |         |             |                                        |                                                     | |              |
              |                  |              |||              |                |         |             |                                        |                                                     | |              |
              |                  |              |||              |                |         |             |                                        |                                                     | |              |
              |                  |              |||              |                |         |             |                                        |                                                     | |              |
              |                  |              |||              |                |         |             |                                        |                                                     | |              |
              |                  |              |||              |                |         |             |                                        |                                                     | |              |
              |                  |              |||              |                |         |             |                                        |                                                     | |              |
              |                  |              |||              |                |         |             |                                        |                                                     | |              |
              |                  |              |||              |                |         |             |                                        |                                                     | |              |
              |                  |              |||              |                |         |             |                                        |                                                     | |              |
              |                  |              |||              |                |         |             +········································+················                                     | |              |
              |                  |              |||              |                |         |                                        +------------+|        +------------+                               | |              |
              |                  |              |||              |                |         |                                        | [:compiler ||        | [:compiler |                               | |              |
              |                  |              |||              |                |         |                                        | -2/definit ||        | -2/definit |                               | |              |
              |                  |              |||              |                |         |                                        |    ion     ||        |    ion     |                               | |              |
              |                  |              |||+------------+|                |         |                                        | #propagato ||        | #propagato |                               | |              |
+------------+|                  |              |||| propagator ||                |         |                                        | rs.infra.i ||        | rs.infra.i |                               | |              |
| :cell/anon ||                  |              |||| s.infra.id ||                |         |                                        | ds.NodeId{ ||        | ds.NodeId{ |                               | |              |
|   ymous    |v··················+              ++>| s.NodeId@c |+·············+  |         |                                     +·>|   :uuid    |+·······>|   :uuid    |                               | |              |
+------------+                                    ||   379877   ||             |  |         |                                     |  |   #uuid    |         |   #uuid    |                               | |              |
                                                  |+------------+|             |  |         |                                     |  | "8db1ebe9- |         | "5d599c23- |                               | |              |
                                                  |       <······+·········+   |  |         |                                     |  | de91-386a- |         | 34df-3ab9- |                               | |              |
                                                  |              |         |   |  |         |                                     |  | 9d4e-99c2f |         | 9c34-bfc27 |                               | |              |
                                                  |              |         |   |  |         |                                     |  | 60c8358"}] |         | 5585796"}] |                               | |              |
                                                  |              |         |   |  |         |                                     |  +------------+         +------------+                               | |              |
                                                  |              |         |   |  |         |                                     |         |                                                            | |              |
                                                  |              |         |   |  |         |                                     |         |                                                            | |              |
                                                  |              |         |   |  |         |                                     |         |                                                            | |              |
                                                  |              |         |   |  |         |                                     |         |                                                            | |              |
                                                  |              |         |   |  |         |                                     |         |                                                            | |              |
                                                  |              |         |   |  |         |                                     |         |                                                            | |              |
                                                  |              |         |   |  |         |                                     |         |                                                            | |              |
                                                  |              |         |   |  |         |                                     |         |                                                            | |              |
                                                  |              |         |   |  |         |                                     |         |                                                            | |              |
                 +------------+                   |              |         |   v··+·········+                       +------------+|         |                                                            | |              |
                 | propagator |                   |+------------+|         |+----+|                                 | propagator ||         |                                                            | |+------------+|
                 | s.infra.id |                   || :cell/anon |+·········^| |> |v································+| s.infra.id ||         |                                                            | || :cell/anon ||
                 | s.NodeId@2 |^·················+||   ymous    |v·········++----++································>| s.NodeId@c ||         |                                                            | v|   ymous    ||
                 |  9141e4e   ||                 ||+------------+|             <················+                   |  98930b7   |          |                                                            |  +------------+
                 +------------+|                 ||              |                              |                   +------------+          |                                                            |
                               |                 ||              |                              |                                           |                                                            |
                               |                 ||              |                              |                                           |                                                            |
                               |                 ||              |                              |                                           |                                                            |
                               |                 ||              |                              |                                           |                                                            |
                               |                 ||              |                              |                                           |                                                            |
                               |                 ||              |                              |                                           |                                                            |
                               |                 ||              |                              |                                           |                                                            |
                               |                 ||              |                              |                                           |                                                            |
                               |                 ||              |                              |                                           |                                                            |
                               |                 ||              |                              |                                           |                                                            |
                               |                 ||              |                              |                                           |                                                            |
                               |                 ||              |                              |                                           |                                                            |
                               |                 ++·······+      |                              |                                           |                                                            |
                 +------------++··················+·······v······+                              |                                          <+                                                            |
                 | propagator |                   +···++----+                                   |+----+                                +-------+                                              +---------+|
                 | s.infra.id |                 +·····v| |> |<··································+| |> ||                            +··| alert |<··+                                          | time:in ||
                 | s.NodeId@2 |<················+·····++----+                                    +----+|                            |  +-------+   |                                          +---------+
                 |  10f14dd   |+················+·····+···>                                         |  |                            |              |
                 +------------+                 |     |                                             |  |                            |              |
                                                |     |                                             |  |                            |              |
                                                |     |                                             |  |                            |              |
                                                |     |                                             |  |                            |              |
                                                |     |                                             |  |                            |              |
                                                |     |                                             |  |                            |              |
                                                |     |                                             |  |                            |              |
                                                |     |                                             |  |                            |              |
                                                |     |                                             v  |                            |              |        +------------+
                                                |     |                                          +----+|                            |              |        | propagator |
                                                |     |          +······························>| |> |<···········+                |              |        | s.infra.id |
                                                |     |          |             +················++----++···········+················+··············+·······^| s.NodeId@6 |
                                                |     |          |             |      +·········+···+··+···········+················+··············+·······+|  8f5a8f5   |
                                                |     |          |             |      |         |   |  |           |                |              |        +------------+
                                                |     |          |             |      |         |   |  |           |                |              |
                                                |     |          |             |      |         |   |  |           |                |              |
                                                |     |          |             |      |         |   |  |           |                |              |
                                                |     |          |             |      |         |   |  |           |                |              |
                                                |     |          |             |      |         |   |  |           |                |              |
                                                |     |          |             |      |         |   |  |           |                |              |
                                                |     |          |             |      |         |   |  |           |                |              |
                                                |     |          |             |      |         |   |  |           |                |              |
                                                |     |          |             |      |         |   |  |           |                |              |
                                                |     |          |             |      |         |   |  |           |                |              |
                                                |     |          |             |      |         |   |  |           |                |              |
                                                |     |          |             |      |         |   |  |           |                |              |
                                                |     |          |             |      |         |   |  |           |                |              |
                                                |     |          |             |      |         |   |  |           |                |              |
                                         <······+·····+          |             |      |         |   |  |           |                |              |
                                  +------------+|  +------------+|             |      |         |   |  |           |                |              |
                                  | propagator ||  | propagator ||             |      |         |   |  |           |+------------+  |+------------+|
                                  | s.infra.id ||  | s.infra.id ||             |      |         |   |  |           || :cell/anon |  || :cell/anon ||
                                  | s.NodeId@1 ||  | s.NodeId@3 |<·············+······+·········+   +··+···········>|   ymous    |  ||   ymous    ||
                                  |  2c85887   |   |  d5edf2a   |              |      |                |            +------------+  |+------------+|
                                  +------------+   +------------+              |      |                |                            |       <+     |
                                                                               |      |                |                            |       ||     |
                                                                               |      |                |                            |       ||     |
                                                                               |      |                |                            |       ||     |
                                                                               |      |                |                            |       ||     |
                                                                               |      |                +····························+···+   ||     |
                                                                        +------------+|      +------------+                         |   |   v+     |
                                                                        | propagator ||      | propagator |                         |   |+----+    |
                                                                        | s.infra.id ||      | s.infra.id |                         +···^| |> |····+
                                                                        | s.NodeId@d |v      | s.NodeId@c |^····························++----+
                                                                        |  63cfa78   |       |  993b9cb   |+·································
                                                                        +------------+       +------------+
```

</details>

## Load another source file during a session

Copy [`examples/live-project`](../examples/live-project) into a fresh project
directory. From that directory, run `lain run main.lain`. This is `main.lain`:

```lain
(define heartbeat (time:in 1000))

(-> heartbeat (console:echo "heartbeat"))

(|> (tracer:network heartbeat)
    (visualize)
    console:out)
```

While the terminal session is running, create `lain.edn` next to `main.lain`:

```clojure
{:sources ["alerts.lain"]}
```

The example's `alerts.lain` connects another consumer to the existing clock:

```lain
(define alert
  (|> heartbeat (event:substitute "live session extended")))

(|> alert console:out)

(|> (tracer:network alert)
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

## Import source and host extensions

For a project with an entry file, list shared Lain declarations under
`:sources` in `lain.edn`. The runtime loads them into the project session
before the entry file. Use the manifest's `:extensions` field for Clojure
factories and JARs. The [project template](../templates/session-extension/README.md)
shows both mechanisms.

For an explicit source import, run this example from
`examples/guide/import`. `load-lain` resolves relative paths against the process working directory.
The entry loads `math.lain` and the reusable graph display stage in
[`visualizer.lain`](../examples/guide/import/visualizer.lain).

```lain
(load-lain "visualizer.lain")

(load-lain "math.lain")

(define tripled (triple 14))

(|> tripled console:out)

(|> (tracer:network tripled)
    draw-network
    console:out)
```

Captured from `main.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                                                                                       +------------+                                     +------------+
+------------+                                     +------------+                      | propagator |                                     | propagator |
| :cell/anon |                                     | :cell/anon |                      | s.infra.id |                                     | s.infra.id |
|   ymous    |                                     |   ymous    |^·····+      +·······^| s.NodeId@d |          +··························| s.NodeId@7 |
+------------+                                     +------------+|     |      |       ||  63cfa78   |          |                          |  4299099   |
       |                                                         |     |      |       |+------------+          |                          +------------+
       |                                                         |     |      |       |                        |
       |                                                         |     |      |       |                        |
       |                                                         |     |      |       |                        |
       |                                                         |     |      |       |                        |
       v                                                         |     |      |       |                        v
+------------+                                                   |     |      |       |                 +------------+
| [:compiler |                                                   |     |      |       |                 | [:compiler |
| -2/definit |                                                   |     |      |       |                 | -2/definit |
|    ion     |                                                   |     |      |       |                 |    ion     |
| #propagato |                                                   |     |      |       |                 | #propagato |
| rs.infra.i |                                                   |     |      |       |                 | rs.infra.i |
| ds.NodeId{ |                                                   |     |      |       |                 | ds.NodeId{ |
|   :uuid    |                                                   |     |      |       |              +··|   :uuid    |
|   #uuid    |                                                   |     |      |       |              |  |   #uuid    |
| "e3f2509e- |                                                   |     |      |       |              |  | "7dcfae05- |
| 6224-3da0- |                                                   |     |      |       |              |  | 3654-3d30- |
| b990-841cb |                                                   |     |      |       |              |  | b182-df2e1 |
| be07aee"}] |                                                   |     |      |       |              |  | 281f771"}] |
+------------+                                                   |     |      |       |              |  +------------+
       |                                                         |     |      |       |              |
       |                                                         |     |      |       |              |
       |                                                         |     |      |       |              |
       |                                                         |     |      |       |              |
       |                                                         |     |      |       |              |
       v                                           +------------++·····+······+·······+              |                   +------------+
  +--------+                                       | propagator |      |+----+|        +------------+|                   | propagator |
  | triple |······+                                | s.infra.id |+·····v| |> |v·······+| draw-netwo ||                   | s.infra.id |
  +--------+      |                                | s.NodeId@3 |v·····++----++·······v|     rk     |v                   | s.NodeId@c |
                  |                                |  d5edf2a   |          ^           +------------+                    |  993b9cb   |
                  |                                +------------+          |                                             +------------+
                  |                                                        |                                                    ^
                  |                                                        |                                                    |
                  |                                                        |                                                    |
                  |                                                        |                                                    |
                  |                                                        |                                                    v
                  |                                                     +----+                                               +----+
                  |                                                     | |> |··············································>| |> |·······+
                  |                                                     +----+                                               +----+       |
                  |                                                                                                             <······+  |
                  |                                                                                                             |      |  |
                  |                                                                                                             |      |  |
                  |                                                                                                             |      |  |
                  |                                                                                                             v      |  |
+------------+    |               +------------+                                                                         +------------+|  |
| :cell/anon |    |               | :cell/anon |                                                                         | :cell/anon ||  |
|   ymous    |<··+|          +···^|   ymous    |                                                                         |   ymous    ||  |
+------------+|  ||          |   |+------------+                                                                         +------------+|  |
              |  ||          |   |                                                                                                     |  |
              |  ||          |   |                                                                                                     |  |
              |  ||          |   |                                                                                                     |  |
              |  ||          |   |                                                                                                     |  |
              |  ||          |   |                                                                                                     |  |
              |  ||          |   |                                                                                                     |  |
              |  ||          |   |                                  +------------+                                                     |  |
              |  ||          |   |                                  | [:compiler |                                                     |  |
              |  ||          |   |                                  | -2/definit |                                                     |  |
              |  ||          |   |                                  |    ion     |                                                     |  |
              |  ||     ·····+···+                 +------------+   | #propagato |                                                     |  |
              |  ||+--------+|                     | propagator |   | rs.infra.i |                                                     |  |+---------+
              +··+>| triple |^····················+| s.infra.id |   | ds.NodeId{ |                                                     +··^| tripled |
                   +--------++····················v| s.NodeId@c |··>|   :uuid    |························································++---------+
                                                   |  98930b7   |   |   #uuid    |
                                                   +------------+   | "8db1ebe9- |
                                                                    | de91-386a- |
                                                                    | 9d4e-99c2f |
                                                                    | 60c8358"}] |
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

```lain
(load-lain "visualizer.lain")

(if enabled
  (load-lain "math.lain")
  'skipped)

(define answer (triple 14))

(define enabled true)

(|> answer console:out)

(|> (tracer:network answer)
    draw-network
    console:out)
```

Captured from `lazy.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                 +------------+
                 | [:compiler |
                 | -2/definit |
                 |    ion     |
                 | #propagato |
                 | rs.infra.i |                        +------------+
                 | ds.NodeId{ |                        | :cell/anon |
                ^|   :uuid    |                        |   ymous    |<+
                ||   #uuid    |                        +------------+||
                || "7dcfae05- |                                      ||
                || 3654-3d30- |                                      ||
                || b182-df2e1 |                                      ||
                || 281f771"}] |                                      ||
                |+------------+                                      ||
                |       |                                            ||
                |       |                                            ||
                |       v                                            ||
                |+------------+                                      ||     +------------+                      +------------+
                || draw-netwo |                                      ||     | :cell/anon |                      | :cell/anon |
                ||     rk     |<·······+                             ||     |   ymous    |^                     |   ymous    |
                |+------------+|       |                             ||     +------------+|                     +------------+
                |              |       |                             |+······+     |      |                            |
                |              |       |                             |       |     |      |                            |
                |              |       |                             |       |     |      |                            v
                |              |       |                             |       |     |      |                     +------------+
                |              |       |                             |       |     |      |                     | [:compiler |
                |              |       |                             |       |     |      |                     | -2/definit |
                |              |       |                             |       |     |      |                     |    ion     |
+------------+  |+------------+|       |                             |       |     v      |                     | #propagato |
| propagator |  || propagator ||       |                 +--------+  |       |+--------+  |                     | rs.infra.i |
| s.infra.id |  || s.infra.id |+·······+···+             | triple || +·······>| triple |··+                     | ds.NodeId{ |
| s.NodeId@7 |··+| s.NodeId@b |^·······+··+|             +--------++·········++--------+                       ||   :uuid    |
|  4299099   |   |  5517922   ||       |  ||                  <···················+^···························+|   #uuid    |
+------------+   +------------+|       |  ||                                      ||                            | "b55a3de8- |
                               |       |  ||                                      ||                            | 75f6-3676- |
                               |       |  ||                                      ||                            | b8f9-467d0 |
                               |       |  ||                                      ||                            | 3fce284"}] |
                               |       |  ||                                      ||                            +------------+
                               |       |  ||                                      ||
                               |       |  ||                                      ||
                               |       |  ||                                      ||
                               |       |  ||                                      ||
                               |       |  ||                                      ||
                               |       |  ||                                      ||
                               |       |  ||                                      +>
                               +·······+··+>                                +------------+
+------------++························++----+                              | propagator |
| :cell/anon ||                +·······v| |> |                              | s.infra.id |
|   ymous    |<················+·······++----+                              | s.NodeId@c |····+
+------------+          +······+···········^                                |  ff4d36a   |    |
                        |      |           |                                +------------+    |
                        |      |           |                                                  |
                        |      |           |                                                  |
                        |      |           |                                                  |
                        |      |           |                                                  |
                        |      |           |                                                  |
                        |      |           |                                                  |
                        |      |           |                                                  |
                        |      |           |                                                  |
                        v      |           |                                                  |
                 +------------+|+··········+·······································>          |
                 | propagator |||       +----+             +----+             +--------+      |
                 | s.infra.id |||       | |> |············^| |> |<············| answer |^     |
                 | s.NodeId@a |||       +----+            |+----+             +--------+|     |
                 |  3fd16da   |++·························+···>                         |     |
                 +------------+||                         |   |                         |     |
                               ||                         |   |                         |     |
                               ||                         |   |                         |     |
                               ||                         |   |                         |     |
                               ||                         |   |                         |     |
                               ||                         |   |                         |     |
                               ||                         |   |                         |     |
                               ||                         |   |                         +·····+········
                               ||                         |   |                               |+------------+
                               ||                         |   |                               || [:compiler |
                               ||                         |   |                               || -2/definit |
                               ||                         |   |                               ||    ion     |
                               ||                         |   |                               || #propagato |
                               ||                         |   |                               || rs.infra.i |
                               ||                         |   |                               || ds.NodeId{ |
                               ||                         |   |                               v|   :uuid    |
                               ||                         |   |                                |   #uuid    |
                               ||                         |   |                                | "e3f2509e- |
                               ||                         |   |                                | 6224-3da0- |
                               ||                         |   |                                | b990-841cb |
                               ||                         |   |                                | be07aee"}] |
                               ||                         |   |                                +------------+
                               ||                         |   |
                               ||                         |   |
                               ||                         |   |
                               ||                         |   |
                               ||          <··············+···+
                               ||   +------------+        |
                 +------------+||   | propagator |        |
                 | :cell/anon |||   | s.infra.id |        |
                 |   ymous    |<+   | s.NodeId@3 |········+
                 +------------+     |  d5edf2a   |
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
