# Cells, constraints, and live sessions

Use the [installer](install.md) for your architecture. Each example below is
also a file in [`examples/`](../examples/).

## Cells and propagators

Start `lain` and paste the two console forms first.

```lain
(define pulse (time:forever))

(-> pulse
    (console:echo "let's all love lain"))
```

After the greeting is running, paste the
[network drawing step](cli.md#2-draw-the-network) in the same session.
[`hello.lain`](../examples/hello.lain) runs the clock and semantic trace
together. [Rendered clock examples](../examples/rendered.md#greeting-clock)

`time:forever` is another name for `time:in`. The clock contributes a tick about
once per second by default. `->` connects its cell to `console:echo`, which emits
the supplied greeting for each arrival. The next line shows the source and
supporting premise.

A cell can begin with no information. A propagator can fill it once its inputs
supply enough information. In [`constraints.lain`](../examples/constraints.lain),
`constraint:+` relates two terms and their sum. The named network uses a
local open cell for the missing term.

```lain
(define missing-addend
  (network [known total]
    (let-cell [other]
      (constraint:+ known other total)
      other)))

(define answer (missing-addend 2 5))

(|> answer console:out)

(|> (tracer:network answer)
    (visualize)
    console:out)
```

Captured from `constraints.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                                                                                                     +------------+
                                                                                                     | [:compiler |
                                                                                                     | -2/definit |
                                                                                                     |    ion     |
                                                                    <·······························+| #propagato |
                                                             +------------+       +------------+    || rs.infra.i |      +------------+
                                                             | missing-ad |       | :cell/anon |    || ds.NodeId{ |      | :cell/anon |
                                                             |    dend    |·····+ |   ymous    |^   ||   :uuid    |<·····|   ymous    |
                                                             +------------+     | +------------+|    |   #uuid    |      +------------+
                                                                                |        |      |    | "5d599c23- |
                                                                                |        |      |    | 34df-3ab9- |
                                                                                |        |      |    | 9c34-bfc27 |
                                                                                |        |      |    | 5585796"}] |
                                                                                |        |      |    +------------+
                                                                                |        |      |
                                                                                |        |      |
                                                                                |        |      |
                                                                                |        |      |
                                                                                |        |      |
                       +------------+                                           |        |      |
                       | propagator |     +------------+                        |        |      |
                       | s.infra.id |     | :cell/anon |                        |        |      |
                +·····^| s.NodeId@b |     |   ymous    |<·······················++       |      |
                |     ||  80f7aec   |     +------------+|                       ||       |      |
                |     |+------------+                   |                       ||       |      |
                |     |                                 |                       ||       |      |
                |     |                                 |                       ||       |      |
                |     |                                 |                       ||       |      |
                |     |                                 |                       ||       |      |
                |     |                                 |                       ||       |      |
+------------+  |     |                                 |                       ||       v      |
| propagator |  |     |                       +----+    |                       ||+------------+|    +------------+
| s.infra.id |  |     |                      || |> ||   |                       ||| missing-ad ||    | :cell/anon |
| s.NodeId@1 |^+|     |                      |+----+|   +·······················+>|    dend    |<···>|   ymous    |
|  5c72123   ||||     |                      |      |                            |+------------+     +------------+
+------------+|||     |                      |      |                            |       ^
              |||     |                      |      |                            |       |
              |||     |                      |      |                            |       |
              |||     |                      |      |                            |       |
              |||     |                      |      |                            |       |           +------------+
              |||     |                      |      |                            |       |           | [:compiler |
              |||     |                      |      |                            |       |           | -2/definit |
              |||     |                      |      |                            |       |           |    ion     |
+------------+|||     |                      |      |                            |+------------+     | #propagato |
| propagator ||||     |                      |      |        +------------+      || propagator |     | rs.infra.i |
| s.infra.id ||||     |                      |      |        | :cell/anon |      || s.infra.id |     | ds.NodeId{ |
| s.NodeId@5 ||||     |                      |      |        |   ymous    |      v| s.NodeId@7 |····>|   :uuid    |
|  abb16ca   ||||     |                      |      |        +------------+       |  4299099   |     |   #uuid    |
+------------+|||     |                      |      |               ^+            +------------+     | "7dcfae05- |
      +>      |||     |                      |      |               ||                               | 3654-3d30- |
      ||      |||     |                      |      |               ||                               | b182-df2e1 |
      ||      |||     |                      |      |               ||                               | 281f771"}] |
      ||      |||     |                      |      |               ||                               +------------+
      ||      |||     |                      |      |               ||                                      |
      ||      |||     |                      |      |               ||                                      |
      ||      |||     |                      |      |               ||                                      |
      |+······++|     |                      |      |               ||                                      |
      +v······+ |     |                      |      |               <+                                      |
    +----++·····+·····+                      |      |            +----+                                     |
    | |> |^·····+····························+      +···········^| |> |<······························+     |
    +----++·····+                                               |+----+|                              |     |
       <··············+                                         |   |  |                              |     |
       |              |                                         |   |  |                              |     |
       |              |                                         |   |  |                              |     |
       |              |                                         |   |  |                              |     |
       |              |                                         |   |  |                              |     |
       |              |                                         |   |  |                              |     |
       |              |                                         |   |  |                              |     v
       |              |                                         |   |  |                              |+--------+
       |              |                                         |   |  +······························>| answer |
       |              |                                         |   |                                  +--------+
       |              |                                         |   |
       |              |                                         |   |
       |              |                                         +···v
       |              |                                      +------------+
       |              |+------------+                        | propagator |
       |              || :cell/anon |                        | s.infra.id |
       +··············>|   ymous    |                        | s.NodeId@1 |
                       +------------+                        |  2c85887   |
                                                             +------------+
```

</details>

Run `lain run examples/constraints.lain`. It prints `3` because `known` and `total`
supply enough information to determine `other`. This relation can also infer the
total from both terms. Individual propagators define the directions they
support.

## Filter readings

[`cold-readings.lain`](../examples/cold-readings.lain) sends freezing
temperatures to the console.

```lain
(define freezing?
  (network [temperature]
    (< temperature 0)))

(define cold (|> -4 (switch freezing?)))

(|> cold console:out)
(|> 12 (switch freezing?) console:out)

(|> (tracer:network cold)
    (visualize)
    console:out)
```

Captured from `cold-readings.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                                                                                                 +------------+ +·························++-----------+      +------------+   +------------+
                                                                                                 | :cell/anon | |                  +·····+^| freezing? |      | :cell/anon |   | :cell/anon |
                                                                                                ^|   ymous    |||                  |     ||+-----------+ +····|   ymous    | +>|   ymous    |
                                                                                                |+------------+||                  |     ||      ^       |    +------------+ ||+------------+
                                                                                                |              ||                  |     ||      |       |                   ||
                                                                                                |              ||                  |     ||      |       |                   ||
                                                                                                |              ||                  |     ||      |       |                   ||
                                                                                                |              ||                  |     ||      |       |                   ||
                                                                                                |              ||                  |     ||      |       |                   ||
                                                                                                |              ||                  |     ||      |       |                   ||
                                                                                                |              ||                  |     ||      +·      |                   ||
                                                                                                |              ||                  |     ||+------------+|                   ||
                                                                                                |              ||                  |     ||| [:compiler ||                   ||
                                                                                                |              ||                  |     ||| -2/definit ||                   ||
                                                                                                |              ||                  |     |||    ion     ||                   ||
                                                       +------------+                           |              ||                  |     ||| #propagato ||                   ||
                                                       | propagator |           +------------+  |       +······++       +--------+ |     ||| rs.infra.i ||                   ||
                                                       | s.infra.id |           | :cell/anon |  |       |    +·+········| switch | |     ||| ds.NodeId{ ||                   ||
                                                       | s.NodeId@1 |+·········^|   ymous    |  |       |    | |        +--------+ |     |||   :uuid    |v                   ||
                                                       |  5c72123   ||         |+------------+  |       |    | |             |     |     |||   #uuid    |                    ||
                                                       +------------+|         |                |       |    | |             |     |     ||| "5d599c23- |                    ||
                                                             +^      |         |                |       |    | |             |     |     ||| 34df-3ab9- |                    ||
                                                             ||      |         |                |       |    | |             |     |     ||| 9c34-bfc27 |                    ||
                                                             ||      |         |                |       |    | |             |     |     ||| 5585796"}] |                    ||
                                                             ||      |         |                |       |    | |             |     |     ||+------------+                    ||
                                                             ||      |         |                |       |    | |             |     |     ||                                  ||
                                                             ||      |         |                |       |    | |             |     |     ||                                  ||
                                                             ||      |         |                |       |    | |             |     |     ||                                  ||
                                                             ||      |         |                |       |    | |             |     |     ||                                  ||
                                                             ||      |         |                |       v    | |             |     |     ||                                  ||
                 +------------+                              ||      |         |+------------+  |  +--------+| |             |     |     ||                                  ||
                 | :cell/anon |                              ||      |         || :cell/anon |+·+·^| switch |v·+·············+·····+·····++                                  ||
                 |   ymous    |<+                            ||      |         ||   ymous    |v·+·++--------+  |             |    ++·····+···································+|
                 +------------+||                            ||      |         |+------------+  |      +^      |             |    ||     |                                    |
                               ||                            ||      |         |                |      ||      |             |    ||     |                                    |
                               ||                            ||      |         |                |      ||      |             |    ||     |                                    |
                               ||                            ||      |         |                |      ||      |             |    ||     |                                    |
                               ||                            ||      |         |                |      ||      |             |    ||     |                                    |
                               ||                            ||      |         |                |      ||      |             |    ||     |                                    |
                               ||                            ||      |         |                |      ||      |             |    ||     |                                    |
                               ||                            ||      |         |                |      ||      |             |    ||     |                                    |
                               ||                            ||      |         |                |      ||      |             |    ||     |                                    |
                               ||                            ||      |         |                |      ||      |             |    ||     |                                    |
                               ||                            ||      |         |                |      ||      |             |    ||     |                                    |
                               ||                            ||      |         |                |      +>      |             |    ||     |                                    |
                               ||                            +>······+·········+                |+------------+|             v    ||     |                                    |
                 +------------+||                          +----++···+                          || propagator ||        +--------+||     |                                    |
                 | :cell/anon |++·························>| |> |<······························+| s.infra.id ||        | switch |<+·····+····································+
                 |   ymous    |<+·························++----++······························>| s.NodeId@5 ||        +--------++······+
                 +------------+||                             ^                                 ||  abb16ca   ||            +^
                               ||                             |                                 |+------------+|            ||
                               ||                             |                                 |              |            ||
                               ||                             |                                 |              |            ||
                               ||                             |                                 |              |            ||
                               ||                             |                                 |              |            ||
                               ||                             |                                 |              |            ||
                               ||                             |                                 |              |            ||
                               ||                             |                                 |              |            ||
                               ||                             |                                 |              |            ||
                               ||                             |                                 |              |            +>
+------------+                 ||   +------------+            |                                 |              |      +------------+
| propagator |                 ||   | propagator |            |                                 |              |      | propagator |
| s.infra.id |                 ||   | s.infra.id |            |                                 |       +······+      | s.infra.id |
| s.NodeId@2 ||                ||   | s.NodeId@d |            |                                 |       |  +·········^| s.NodeId@2 |
|  7f51927   ||                ||   |   cfaf2e   |            |                                 |       |  |         ||  190f4aa   |
+------------+|                ||   +------------+            |                                 |       |  |         |+------------+
       ^      |                |+······+   <+                 |                                 |       |  |         |
       |      |                |       |   ||                 |                                 |       |  |         |
       |      |                |       |   ||                 |                                 |       |  |         |
       |      |                |       |   ||                 |                                 |       |  |         |
       |      |                |       |   ||                 |                                 |       |  |         |
       |      |                |       |   ||                 |                                 |       |  |         |
       |      |                |       |   ||                 |                                 |       |  |         |
       |      |                |       |   ||                 |                                 |       |  |         |
       |      |                +·······+···>+                 +·································+·······>··+·········+
       |      +························++----+             +----+                               |    +----+|
       |                       +·······v| |> |<············| |> |·······························+····| |> |v·········+
       +·······················+·······++----+             +----+                               |    +----+|         |
                               |       |                                                        |       ^+ |         |
                               |       |                                                        |       || |         |
                               |       |                                                        |       || |         |
                               |       |                                                        |       || |         |
                               |       |                                                        |       || |         |
                               |       |                                                        |       || |         |
                               |       |                                                        |       || |         |
                               |       |                                                        |       || |         |
                               |       |                                                        |       || +·········+·······>
                               |       |                                                        |       <+           |+------------+
                               |       |                                                        |+------------+      || propagator |
                               |       |                                                        || :cell/anon |      || s.infra.id |
                               |       |                                                        ||   ymous    |      || s.NodeId@7 |
                               |       |                                                        |+------------+       |  4299099   |
                               |       |                                                        |                     +------------+
                               |       |                                                        |                            |
                               |       |                                                        |                            |
                               |       |                                                        |                            v
                               |       |                                                        |                     +------------+
                               |       |                                                        |                     | [:compiler |
                               |       |                                                        |                     | -2/definit |
                        <······+·······+                                                        |                     |    ion     |
                 +------------+|    +------------+                                              |                     | #propagato |
                 | propagator ||    | propagator |                                              |   +------+          | rs.infra.i |
                 | s.infra.id ||    | s.infra.id |                                              |   | cold |<········+| ds.NodeId{ |
                 | s.NodeId@6 ||    | s.NodeId@1 |<··················+                          |   +------+         ||   :uuid    |
                 |   717c75   |     |  2c85887   ||                  |                          |       ^··+          |   #uuid    |
                 +------------+     +------------+|                  |                          |       |  |          | "7dcfae05- |
                                                  |                  |                          |       |  |          | 3654-3d30- |
                                                  |                  |                          |       |  |          | b182-df2e1 |
                                                  |                  |                          |       |  |          | 281f771"}] |
                                                  |                  |                          |       |  |          +------------+
                                                  |                  |                          |       |  |
                                                  |                  |                          |       |  |
                                                  |                  |                          |       |  |
                                                  |                  |                          |       |  |
                                                  |                  |                          |       |  |
                                                  |                  |                          |       |  |
                                                  |                  |                          |       |  |
                                                  |                  |                          |       |  |
                                                  +··················+··························+···+   |  |
                                                       +------------+|                          +···++----+|
                                                       | :cell/anon |+······························^| |> |v
                                                       |   ymous    |^······························++----+
                                                       +------------++···································
```

</details>

Paste it into `lain`, or run `lain run examples/cold-readings.lain`. The console
prints `-4`. The warm reading leaves its switch output pending. `|>` feeds
cells through stages in the order written. The
[composition example](../examples/composition.lain) combines two reusable
stages. [Structures and partial lists](language-guide.md#structures-and-partial-lists)
shows how to use named fields when a reading carries more than one value.

## Maintain a bounded window

Run [`sample-window.lain`](../examples/sample-window.lain) with
`lain run examples/sample-window.lain`.

```lain
(define samples (time:in 500))

(|> samples
    (event:substitute "sample")
    (history 3)
    console:out)

(|> (tracer:network samples)
    (visualize)
    console:out)
```

Captured from `sample-window.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                                                                                           +------------+                        +------------+
                                                                                           | :cell/anon |                        | :cell/anon |
                                                                                           |   ymous    |^····+           +·····^|   ymous    |
                                                                                           +------------+|    |           |     |+------------+
                                                                                                         |    |           |     |
                                                                                                         |    |           |     |
                                                                                                         |    |           |     |
                                                                                                         |    |           |     |
                                                                                                         |    |           |     |
                                                                                                         |    |           |     |
+------------+                      +------------+                                                       |    |           |     |
| propagator |                      | propagator |                                                       |    |+---------++·····+                 +---------+
| s.infra.id |                      | s.infra.id |                                                       +····v| time:in |^·····+                || time:in |
| s.NodeId@2 |^····················+| s.NodeId@2 |                                                             +---------++·····+················++---------+
|  9141e4e   ||                    ||  10f14dd   |                                                                        |     |
+------------+|                    |+------------+                                                                        |     |
              +····················+···+   ^+                                                                             |     |
                                   |   |   ||                                                                             |     |
                                   |   |   ||                                                                             |     |
                                   |   |   ||                                                                             |     |
                                   |   |   ||                                                                             |     |
                                   |   |   ||                                                                             |     |
                                   |   |   ||                                                                             |     |
                                   |   |   ||                                                                             |     |
                                   |   |   ||                                                                             |     |
                                   |   |   ||                                                                             |     |
                                   |   |   ||                                                                             |     |
                 +------------+    +···+···<+                                                                             |     |+------------+
                 | propagator |        |+----+                                             +------------+                 |     || propagator |
                 | s.infra.id |+·······^| |> |<···········································+| :cell/anon |                 |     || s.infra.id |
                 | s.NodeId@1 |<·······++----++···········································>|   ymous    |                 +·····v| s.NodeId@4 |
                 |  2c85887   |        |                                                   +------------+                        |  9f33027   |
                 +------------+        |                                                                                         +------------+
                        +··············+                                                                                                |
                        |                                                                                                               |
                        |                                                                                                               |
                        |                                                                                                               |
                        |                                                                                                               |
                        |                                                                                                               |
                        |                                                                                                               v
                        |                                                                                                        +------------+
                        |                                                                                                        | [:compiler |
                        |                                                                                                        | -2/definit |
                        |                                                                                                        |    ion     |
                        |                                                                                                        | #propagato |
                        |                                                                   +---------+                          | rs.infra.i |
                        |                                                       +··········>| samples |<························+| ds.NodeId{ |
                        |                                                       |          |+---------+                         ||   :uuid    |
                        |                                                       |          |                                     |   #uuid    |
                        |                                                       |          |                                     | "5d599c23- |
                        |                                                       |          |                                     | 34df-3ab9- |
                        |                                                       |          |                                     | 9c34-bfc27 |
                        |                                                       |          |                                     | 5585796"}] |
                        |                                                       |          |                                     +------------+
                        |                                                       |          |
                        |                                                       |          |
                        |                                                       |          |
                        |                                                       |          |
                        |                                                       |          |
                        |                                                       |          |
                        +····················································>  |          |
                     +----+         +------------+   +------------+       +----+|          |
                     | |> |         | :cell/anon |   | :cell/anon |+·····^| |> |<··········+
                     +----+        ||   ymous    |   |   ymous    |v·····++----++····························+
                                   |+------------+   +------------+         +<+·+·········+                  |
                                   |       ^                                ||| |         |                  |
                                   |       |                                ||| |         |                  |
                                   |       |                                ||| |         |                  |
                                   |       |                                ||| |         |                  |
                                   |       |                                ||| |         |                  |
                                   |       |                                ||| |         |                  |
                                   |       |                                ||| |         |                  |
                                   |       |                                ||| |         |                  |
                                   |       |                                ||| |         |                  |
                                   |       |                                ||| |         |                  |
                                   |       |                                ||| |         |                  |
                                   |       |                                ||| |         |                  |+------------+
+------------+                     |+------------+                          ||| |         |                  || propagator |
| event:subs |                     || event:subs |                          ||| |         |                  || s.infra.id |
|   titute   |·················+···^|   titute   ||                         ||+·+·········+··················v| s.NodeId@4 |
+------------+                 |   |+------------+|                         ||  |         |                   |  c2d44da   |
                               |   |       <······+·························++··+···+     |                   +------------+
                               |   |              |                         ||  |   |     |
                               |   |              |                         ||  |   |     |
                               |   |              |                         ||  |   |     |
                               |   |              |                         ||  |   |     |
                               |   |              |                         ||  |   |     |
                               |   |              |                         ||  |   |     |
                               |   |              |                         +>  +···+·····+·······>
                               |   |              |                   +------------+|     |+------------+
                               |   |              |                   | propagator ||     || propagator |
                               |   |              |                   | s.infra.id ||     || s.infra.id |
                               |   |              |                   | s.NodeId@9 |+·····^| s.NodeId@8 |
                               |   |              |                   |  576be07   |      ||  9db372e   |
                               |   |              |                   +------------+      |+------------+
                               |   |              +·······································+
                               |   |
                               |   |
                 +------------+|   |
                 | :cell/anon ||   |
                 |   ymous    |v···+
                 +------------+
```

</details>

Each tick contributes a sample to a three-entry window. The windows start with
`["sample"]` and `["sample" "sample"]`, then stay at three entries. Repeated
payloads count as separate arrivals. The console prints the window when its
value changes, so the final three-entry window stays on screen. Enter
`(session:retract 'clock-1-enabled)` to suspend the source and `(session:assert 'clock-1-enabled)` to resume it.

## Withdraw and restore a premise

Run [`clocks.lain`](../examples/clocks.lain) with `lain run examples/clocks.lain`.

```lain
(define fast (time:in 1000))

(define slow (time:in 1800))

(|> fast (event:substitute "let's all love lain") console:out)
(|> slow (event:substitute "let's all love lain") console:out)

(define clocks (list fast slow))

(|> (tracer:network clocks)
    (visualize)
    console:out)
```

Captured from `clocks.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                                                                              +------------+                                                     +------------+                                                      +---------++···············+
                                                                              | :cell/anon |                                                     | :cell/anon |                                              +······^| time:in |^·······+       |
                                                                              |   ymous    |<·····+                                              |   ymous    |                                              |      |+---------+|       |       |
                                                                              +------------+|     |                                              +------------+                                              |      |     ^+    |       |       |
                                                                                            |     |                                                    +>                                                    |      |     ||    |       |       |
                                                                                            |     |                                                    ||                                                    |      |     ||    |       |       |
                                                                                            |     |                                                    ||                                                    |      |     ||    |       |       |
                                                                                            |     |                                                    ||                                                    |      |     ||    |       |       |
                                                                                            |     |                                                    ||                                                    |      |     ||    |       |       |
                                                                                            |     |                                                    ||                                                    |      |     ||    |       |       |
                                                                                            |     |                                                    ||                                                    |      |     ||    |       |       |
                                                                                            |     |                                                    ||                                                    |      |     ||    |       |       |
                                                                                            |     |                                                    ||                                                    |      |     ||    |       |       |
                   +------------+                                                           |     |+------------+                                      ||                                      +------------+|      |     ||    |       |       |
                   | :cell/anon |                                                           |     || :cell/anon |                                      ||                                      | :cell/anon ||      |     ||    |       |       |
                   |   ymous    |<···+                                                      |     ||   ymous    ||                                     ||    +································^|   ymous    ||      |     ||    |       |       |
                   +------------+|   |                                                      |     |+------------+|                                     ||    |                                |+------------+|      |     ||    |       |       |
                                 |   |                                                      |     |       ^      |                                     ||    |                                |              |      |     ||    |       |       |
                                 |   |                                                      |     |       |      |                                     ||    |                                |              |      |     ||    |       |       |
                                 |   |                                                      |     |       |      |                                     ||    |                                |              |      |     ||    |       |       |
                                 |   |                                                      |     |       |      |                                     ||    |                                |              |      |     ||    |       |       |
                                 |   |                                                      |     |       |      |                                     ||    |                                |              |      |     ||    |       |       |
                                 |   |                                                      |     |       |      |                                     ||    |                                |              |      |     ||    |       |       |
                                 |   |                                                      |     |       |      |                                     ||    |                                |              |      |     ||    |       |       |
                                 |   |                                                      |     |       |      |                                     ||    |                                |              |      |     ||    |       |       |
                                 |   |                                                      |     |       |      |                                     ||    |                                |              |      |     ||    |       |       |
+------------+                   |   |                                                      |     |       |      |            +------------+           <+    |                                |+------------+|      |     ||    |       |       |
| propagator |                   |   |+------------+         +------------+                 |     |+------------+|            | propagator |      +---------+|                                || propagator ||      |     ||    |       |       |
| s.infra.id |                   |   || :cell/anon |         | event:subs |                 +·····+| event:subs ||            | s.infra.id |+····^| time:in |^································+| s.infra.id ||      |     ||    |       |       |
| s.NodeId@2 |<+                 |   ||   ymous    |^       ||   titute   |·······················v|   titute   |v            | s.NodeId@4 |v····++---------+|                                 | s.NodeId@7 |v······+     ||    |       |       |
|  ede8181   |||                 |   |+------------+|       |+------------+                        +------------+|            |  9f33027   |                 |                                 |  4299099   ||            ||    |       |       |
+------------+||                 |   |       |      |       |                                             ^      |            +------------+                 |                                 +------------+|            ||    |       |       |
              ||                 |   |       |      |       |                                             |      |                   |                       |                                               |            ||    |       |       |
              ||                 |   |       |      |       |                                             |      |                   |                       |                                               |            ||    |       |       |
              ||                 |   |       |      |       |                                             |      |                   |                       |                                               |            ||    |       |       |
              ||                 |   |       |      |       |                                             |      |                   |                       |                                               |            ||    |       |       |
              ||                 |   |       |      |       |                                             |      |                   |                       |                                               |            ||    |       |       |
              ||                 |   |       |      |       |                                             |      |                   |                       |                                               |            ||    |       |       |
              ||                 |   |       |      |       |                                             |      |                   |                       |                                               |            ||    |       |       |
              ||                 |   |       |      |       |                                             |      |                   |                       |                                               |            ||    |       |       |
              ||                 |   |       |      |       |                                             |      |                   |                       |                                               |            ||    |       |       |
              ||                 |   |       |      |       |                                             |      |                   |                       |                                               |            ||    |       |       |
              ||                 |   |       |      |       |                                             |      |                   v                       |                                               |            ||    |       |       |
              ||                 |   |       |      |       |                                             |      |            +------------+                 |                                               |            ||    |       |       |
              ||                 |   |       |      |       |                                             |      |            | [:compiler |                 |                                               |            ||    |       |       |
              ||                 |   |       |      |       |                                             |      |            | -2/definit |                 |                                               |            ||    |       |       |
              ||                 |   |       |      |       |                                             |      |            |    ion     |                 |                                               |            ||    |       |       |
              ||                 |   |       v      |       |                                             |      |            | #propagato |                 |                                               |            ||    |       |       v
              ||                 |   |+------------+|       |                                             |      |            | rs.infra.i |                 |           +---------+                         |            ||    |       |+------------+
              ||                 +···+| event:subs ||       |                                             |      |            | ds.NodeId{ |                 +···········| time:in |·························+············+|    |       || :cell/anon |
              ||          +··········^|   titute   |<·······+                                             |      |            |   :uuid    ||                            +---------+                         |             |    +·······+|   ymous    |
              ||          |          |+------------+                                                      |      |            |   #uuid    ||                                                                |             |            |+------------+
              ||          |          |                                                                    |      |            | "5d599c23- ||                                                                |             |            |
              ||          |          |                                                                    |      |            | 34df-3ab9- ||                                                                |             |            |
              ||          |          |                                                                    |      |            | 9c34-bfc27 ||                                                                |             |            |
              ||          |          |                                                                    |      |            | 5585796"}] ||                                                                |             |            |
              ||          |          |                                                                    |      |            +------------+|                                                                |             |            |
              ||          |          |                                                                    |      |                          |                                                                |             |            |
              ||          |          |                                                                    |      |                          |                                                                |             |            |
              ||          |          |                                                                    |      |                          |                                                                |             |            |
              ||          |          |                                                                    |      |                          |                                                                |             |            |
              ||          |          |                                                                    |      |                          |                                                                |             |            |
              ||          |          |                                                                    |      |                          |                                                                |             |            |
              ||          v          |                                                                    |      |                          |                                                                |             |            |
              ||   +------------++···+···············································+             +------------+|                          |                                                                |             |            |
              ||   | propagator ||   |                       +------------+          |             | propagator ||                          |       +------+                                                 |             |            |
              ||   | s.infra.id ||   |                       | :cell/anon |          |             | s.infra.id ||                          +·····+^| fast |                                                 |             |            |
              ||   | s.NodeId@2 |^···+                       |   ymous    |<·····+   |             | s.NodeId@5 |v                                ||+------+                                                 |             |            |
              ||   |  9141e4e   ||                           +------------+|     |   |             |  abb16ca   |                                 ||   +^                                                    |             |            |
              ||   +------------+|                                         |     |   |             +------------+                                 ||   ||                                                    |             |            |
              |+·················+···········+                             |     |   |                    <+                                      ||   ||                                                    |             |            |
              |                  |           |                             |     |   |                    ||                                      ||   ||                                                    |             |            |
              |                  |           |                             |     |   |                    ||                                      ||   ||                                                    |             |            |
              |                  |           |                             |     |   |                    ||                                      ||   ||                                                    |             |            |
              |                  |           |                             |     |   |                    ||                                      ||   ||                                                    |             |            |
              |                  |           |                             |     |   |                    ||                                      ||   ||                                                    |             |            |
              |                  |           |                             |     |   |                    ||                                      ||   ||                                                    |             |            |
              |                  |           |                             |     |   |                    ||                                      ||   ||                                                    |             |            |
              |                  |           |                             |     |   |                    ||                                      ||   ||                                                    |             |            |
              |                  |           |                             |     |   |                    ||                                      ||   ||                                                    |             |            |
              |                  |           |                             |     |   |                    ||                                      ||   ||                                                    |             |            |
              |                  |           |                             |     |   |                    ||                                      ||   ||                                                    |             |            |
              |                  |           |                             |     |   |                    ||                                      ||   ||                                                    |             |            |
              |                  |           |                             |     |   |                    ||                                      ||   ||                                                    |             |            |
              |                  |           |                             |     |   |  +·················++······································+|   ||                                                    |             |            |
+------------+|                  +···········+·····························+·····+···v··+·················v+·······································+   ||                                                    |             |            |
| propagator |+··························++----+                 +----+    |     |+----+|              +----+                                          ||                                                    |             |            |+------------+
| s.infra.id |                   +·······v| |> |<················| |> ||   +·····>| |> |v            +>| |> |^··················+                      ||                                                    |             |            || :cell/anon |
| s.NodeId@c |^··················+·······++----+                 +----++·········++----+             ||+----+|                  |                      ||                                                    |             +············v|   ymous    |
|  993b9cb   |+··················+·······+··+>                      ················+^···············++···<+ |                  |                      ||                                                    |                           +------------+
+------------+                   |       |  ||                      +···············++···············+|   || |                  |                      ||                                                    |
                                 |       |  ||                      |               ||                |   || |                  |                      ||                                                    |
                                 |       |  ||                      |               ||                |   || |                  |                      ||                                                    |
                                 |       |  ||                      |               ||                |   || |                  |                      ||                                                    |
                                 |       |  ||                      |               ||                |   || |                  |                      ||                                                    |
                                 |       |  ||                      |               ||                |   || |                  |                      ||                                                    |
                                 |       |  ||                      |               ||                |   || |                  |                      ||                                                    |
                                 |       |  ||                      |               ||                |   || |                  |                      ||                                                    |
                                 |       |  ||                      |               ||                |   || |                  |                      ||                                                    |
                                 |       |  ||                      |               ||                |   || |                  |                      ||                                                    |
                                 |       |  ||                      |               ||                |   || |                  |                      ||                                                    |
                                 |       |  ||                      |               ||                |   || |                  |                      ||                                                    |
                                 |       |  ||                      |               ||                |   || |                  |                      ||                                                    |
                                 |       |  ||                      |               ||                |   || |                  |                      ||                                                    |
                                 |       |  ||                      |               ||                |   || |                  |                      ||                                                    |
                                 |       |  ||                      |               ||                |   || |                  |                      ||                                                    |
                                 |       |  ||                      |               ||                |   || |                  |                      ||                                                    |
                                 |       |  ||                      |               ||                |   || |                  |                      ||                                                    +·············>
                                 |       |  ||                      |               ||                |   || |                  |                      ||                                                           +------------+
                                 |       |  ||                      |               ||                |   || |                  |                      ||                                                           | [:compiler |
                                 |       |  ||                      |               ||                |   || |                  |                      ||                                                           | -2/definit |
                                 |       |  ||                      |               ||                |   || |                  |    +·················+>··························································+|    ion     |
                                 |       |  ||                      |               ||                |   || |                  |    v           +------------+         +------------+                             || #propagato |
                                 |       |  ||                      |               ||                |   || |                  |+------+        | [:compound |         | propagator |                             || rs.infra.i |
                                 |       |  ||                      |               ||                |   || +··················v| slow |^       | -object/ne |         | s.infra.id |                             || ds.NodeId{ |
                                 |       |  ||                      |               ||                |   ||                     +------+|       | twork-slot |^·······>| s.NodeId@c |+·······+                    ||   :uuid    |
                                 |       |  ||                      |               ||                |   ||                         |   |       |    :car]   |+·······+|  98930b7   ||       |                     |   #uuid    |
                                 |       |  ||                      |               ||                |   ||                         |   |       +------------+         +------------+|       |                     | "7dcfae05- |
                                 |       |  ||                      |               ||                |   ||                         |   |                                     ^      |       |                     | 3654-3d30- |
                                 |       |  ||                      |               ||                |   ||                         |   |                                     |      |       |                     | b182-df2e1 |
                                 |       |  ||                      |               ||                |   ||                         |   |                                     |      |       |                     | 281f771"}] |
                                 |       |  ||                      |               ||                |   ||                         |   |                                     |      |       |                     +------------+
                                 |       |  ||                      |               ||                |   ||                         |   |                                     |      |       |
                                 |       |  ||                      |               ||                |   ||                         |   |                                     |      |       |
                                 |       |  ||                      |               ||                |   ||                         |   |                                     |      |       |
                                 |       |  ||                      |               ||                |   ||                         |   |                                     |      |       |
                                 |       |  ||                      |               ||                |   ||                         |   |                                     |      |       |
                                 |       |  ||                      |               ||                |   ||                         |   |                                     |      |       |
                                 |       |  ||                      |               ||                |   ||                         |   |                                     |      |       |
                                 |       |  ||                      |               ||                |   ||                         |   |                                     |      |       |
                                 |       |  ||                      |      +········+>················+   ||                         v···+                                     |      |       |
                   +------------+|       |  ||               +------------+|  +------------+              v+                  +------------+                                   |      |       |
                   | propagator ||       |  ||               | propagator ||  | propagator |       +------------+             | [:compound |                                   |      |       |                                            +--------+
                   | s.infra.id ||       |  ||               | s.infra.id ||  | s.infra.id |       | :cell/anon |             | -object/ne |                                   |      |       |                                           ^| clocks |
                   | s.NodeId@9 |<·······+  ||               | s.NodeId@1 |v  | s.NodeId@1 |       |   ymous    |             | twork-slot |                                   |      |       |                                           |+--------+
                   |  590b580   |           ||               |  5c72123   |   |  2c85887   |       +------------+             |    :car]   |                                   |      |       |                                           |
                   +------------+           ||               +------------+   +------------+                                  +------------+                                   |      |       |                                           |
              +·····························+|                                                                                       ^                                         |      |       |                                           |
              |                              |                                                                                       |                                         |      |       |                                           |
              |                              |                                                                                       |                                         |      |       |                                           |
              |                              |                                                                                       |                                         |      |       |                                           |
              |                              |                                                                                       v                                         |      |       |                                           |
              |                              |                                                                                +------------+                            +------------+|       |                                           |
+------------+|                              |                                                                                | propagator |                            | [:compound ||       |                                           |
| :cell/anon ||                              |                                                                                | s.infra.id |+··························+| -object/ne ||       |                                           |
|   ymous    |<······························+                                                                               ^| s.NodeId@3 |v··························>| twork-slot |v       |                                           |
+------------+                                                                                                               ||  317cbdb   |                            |    :cdr]   |        |                                           |
                                                                                                                             |+------------+                            +------------+        |                                           |
                                                                                                                             |       |                                                        |                                           |
                                                                                                                             |       |                                                        |                                           |
                                                                                                                             |       |                                                        |                                           |
                                                                                                                             |       |                                                        |                                           |
                                                                                                                             |       |                                                        |       ····································+
                                                                                                                             |       |                                                        |+------------+
                                                                                                                             |       |                                                        || [:compiler |
                                                                                                                             |       |                                                        || -2/definit |
                                                                                                                             |       v                                                        ||    ion     |
                                                                                                                             |+------------+                                                  || #propagato |
                                                                                                                             || [:compound |                                                  || rs.infra.i |
                                                                                                                             || -object/ne |                                                  || ds.NodeId{ |
                                                                                                                             || twork-slot |                                                  v|   :uuid    |
                                                                                                                             ||    :cdr]   |                                                   |   #uuid    |
                                                                                                                             |+------------+                                                   | "8db1ebe9- |
                                                                                                                             |       ^                                                         | de91-386a- |
                                                                                                                             |       |                                                         | 9d4e-99c2f |
                                                                                                                             |       |                                                         | 60c8358"}] |
                                                                                                                             |       |                                                         +------------+
                                                                                                                             |       |
                                                                                                                             |       |
                                                                                                                             |       |
                                                                                                                             |       |
                                                                                                                             |       |
                                                                                                                             |       |
                                                                                                                             |+------------+
                                                                                                                             || :cell/anon |
                                                                                                                             v|   ymous    |
                                                                                                                              +------------+
```

</details>

The runtime names these sources `clock-1` and `clock-2` and gives each its
own premise. The same payload arrives with both support sets. Type
`(session:retract 'clock-1-enabled)` to withdraw the fast clock's premise. Slow-clock
messages continue. Type `(session:assert 'clock-1-enabled)` to restore the fast clock.
`(session:pause)` and `(session:resume)` control the whole terminal session. Enter `(session:quit)` to
end it.

Next, read [How to write Lain](language-guide.md) or
[inspect the network and extend a running project](projects.md).
