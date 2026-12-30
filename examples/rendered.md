# Rendered example networks

These excerpts come from the public examples running with the terminal
tracer and the standalone Lain Renderer. The excerpts show a viewport of
each drawing. Rerun a program to see its complete graph. The library
files `math.lain`, `visualizer.lain`, and `messages.lain` contribute to the
graph of their entry program.

[Run the pinned preview](README.md#run-from-source) · [Set up the renderer](../docs/reference/inspection.md#load-a-visualization-helper)

## Greeting clock

[`hello.lain`](hello.lain) · `lain run examples/hello.lain`.

Printed values:

```text
let's all love lain
 [source: clock-1, premises: clock-1-enabled]
```

Rendered semantic trace excerpt. Running the file sent **15 nodes and 12
edges** to the renderer. The [interactive quickstart](../docs/cli.md#2-draw-the-semantic-trace)
shows the complete REPL drawing separately.

```text
       v                                       |                        |
+------------+                     +--------+  |                        |
| console:ec |+···················>| result |<·+·············+          |
|     ho     ||                    +--------+  |             |          |
+------------+                                 |             |          |
                                               |             |          |
                                               |             |          |
                                               |             |          |
                                               |             |          |
                                               |             |          |
  +-------+                      +------------+|             |+----+    |+---------
  | pulse |·····················+| [tracer:se ||             || -> |    || console:
  +-------+                     v| mantic {}] ||              +----+    ||     t
```

## Independent clock premises

[`clocks.lain`](clocks.lain) · `lain run examples/clocks.lain`.

Printed values:

```text
let's all love lain
 [source: clock-1, premises: clock-1-enabled]
let's all love lain
 [source: clock-2, premises: clock-2-enabled]
```

Rendered network excerpt:

```text
                   +--------+
+·················>| clocks |
|                  +--------+
|
|
|
|
|
```

## Bounded sample window

[`sample-window.lain`](sample-window.lain) · `lain run examples/sample-window.lain`.

Printed values:

```text
["sample"]
 [source: -, premises: -]
```

Rendered network excerpt:

```text
                                                 | [:compiler |
                                                 | -2/definit |
                                                 |    ion     |
                                                 | #propagato |
            +---------+                          | rs.infra.i |
+··········>| samples |<························+| ds.NodeId{ |
|          |+---------+                         ||   :uuid    |
|          |                                     |   #uuid    |
|          |                                     | "5d599c23- |
|          |                                     | 34df-3ab9- |
|          |                                     | 9c34-bfc27 |
|          |                                     | 5585796"}] |
```

## Live trace history

[`inspection.lain`](inspection.lain) · `lain run examples/inspection.lain`.

Printed values:

```text
let's all love lain
 [source: clock-1, premises: clock-1-enabled]
```

Rendered network excerpt:

```text
   | [:compiler |       |    |
   | -2/definit |       |    |
   |    ion     |       |    |
   | #propagato |       |    v
   | rs.infra.i |       |+------+
   | ds.NodeId{ |+······>| fast |
··>|   :uuid    ||       +------+
   |   #uuid    |
   | "5d599c23- |
   | 34df-3ab9- |
   | 9c34-bfc27 |
   | 5585796"}] |
```

## Missing term of a sum

[`constraints.lain`](constraints.lain) · `lain run examples/constraints.lain`.

Printed values:

```text
3
 [source: -, premises: -]
```

Rendered network excerpt:

```text
                        |     |
                        |     |
                        |     |
                        |     v
                        |+--------+
························>| answer |
                         +--------+
```

## Composed stages

[`composition.lain`](composition.lain) · `lain run examples/composition.lain`.

Printed values:

```text
42
 [source: -, premises: -]
```

Rendered network excerpt:

```text
        | [:compiler |                || [:compiler |
        | -2/definit |                || -2/definit |
        |    ion     |                ||    ion     |
+       | #propagato |                || #propagato |
|       | rs.infra.i |   +--------+   || rs.infra.i |
|       | ds.NodeId{ |++^| answer |   || ds.NodeId{ |
|······>|   :uuid    ||||+--------+   ||   :uuid    |
|       |   #uuid    | ||              |   #uuid    |
+       | "083a28e7- | ||              | "7dcfae05- |
        | 13d4-3a84- | ||              | 3654-3d30- |
        | 92c3-7b094 | ||              | b182-df2e1 |
        | 9536c36"}] | ||              | 281f771"}] |
```

## Temperature filter

[`cold-readings.lain`](cold-readings.lain) · `lain run examples/cold-readings.lain`.

Printed values:

```text
-4
 [source: -, premises: -]
```

Rendered network excerpt:

```text
|                     | [:compiler |
|                     | -2/definit |
|                     |    ion     |
|                     | #propagato |
|   +------+          | rs.infra.i |
|   | cold |<········+| ds.NodeId{ |
|   +------+         ||   :uuid    |
|       ^··+          |   #uuid    |
|       |  |          | "7dcfae05- |
|       |  |          | 3654-3d30- |
|       |  |          | b182-df2e1 |
|       |  |          | 281f771"}] |
```

## Expression forms

[`expressions.lain`](guide/expressions.lain) · `lain run examples/guide/expressions.lain`.

Printed values:

```text
5
 [source: -, premises: -]
8
 [source: -, premises: -]
7
 [source: -, premises: -]
:freezing
 [source: -, premises: -]
available
 [source: -, premises: -]
```

Rendered network excerpt:

```text
 |                   |      |                                      |    |
 |                   |      |                                      |    |
 |                   |      |                                      |    |
 <···················+······v·······················+              |    |
----++···············+   +-----+                    |              |    |
add |^··············++··>| sum |····+               |              |    |
----+|              ||   +-----+    |               |              |    |
 <···+··············++··············+···············+··············+····+·····
 |   +··············++··············+···············+··············+····+·····
 |   |              ||              |               |              |    |
 |   |              ||              |               |              |    |
 |   |              ||              |               |              |    |
```

## Tail-position recursion

[`recursion.lain`](guide/recursion.lain) · `lain run examples/guide/recursion.lain`.

Printed values:

```text
15
 [source: -, premises: -]
```

Rendered network excerpt:

```text
     |  ||      || propagator |    |
     |  ||      || s.infra.id |    |
     |  |+······v| s.NodeId@1 |    |
     |  |        |  2c85887   |    |
     |  |        +------------+    |
     |  |                          |
     |  |                          |
     v··+                          |
+--------+                         |+------------+
| answer |<························+| :cell/anon |
+--------+                          |   ymous    |···
                                    +------------+
```

## Multidirectional sum

[`relations.lain`](guide/relations.lain) · `lain run examples/guide/relations.lain`.

Printed values:

```text
3
 [source: -, premises: -]
5
 [source: -, premises: -]
2
 [source: -, premises: -]
9
 [source: -, premises: -]
```

Rendered network excerpt:

```text
 |       |  |                 |  | |             |
 |       |  |                 |  | |             |
 |       v··+                 |  | |             |
 |+------------+              v··+ |             |+------------+
 || propagator |         +--------+|             || propagator |
 || s.infra.id |        ^| answer ||             || s.infra.id |
·+| s.NodeId@1 |        |+--------++·············v| s.NodeId@3 |
  |  a719ec4   |        |                         |  d5edf2a   |
  +------------+        |                         +------------+
                        |
                        |
                        |
```

## Live structure fields

[`structure.lain`](guide/structure.lain) · `lain run examples/guide/structure.lain`.

Printed values:

```text
-4
 [source: -, premises: -]
12
 [source: -, premises: -]
```

Rendered network excerpt:

```text
                 |
                 |
                 |
                 |
+----------+     |
| measured |<····+
+----------++········································
            |
            |
            |
            |
            |
```

## Rooted inspection

[`inspection.lain`](guide/inspection.lain) · `lain run examples/guide/inspection.lain`.

Rendered network excerpt:

```text
ler |
nit |
    |
ato |
a.i |                    +-------+
Id{ |                   ^| total |
    |···················++-------+
    |
05- |
30- |
2e1 |
"}] |
```

## Explicit source and visualizer imports

[`main.lain`](guide/import/main.lain) · `cd examples/guide/import`, then `lain run main.lain`.

Printed values:

```text
42
 [source: -, premises: -]
```

Rendered network excerpt:

```text
                     |  |
                     |  |
                     |  |
                     |  |
                     |  |+---------+
                     +··^| tripled |
························++---------+
```

## Conditional source import

[`lazy.lain`](guide/import/lazy.lain) · `cd examples/guide/import`, then `lain run lazy.lain`.

Printed values:

```text
42
 [source: -, premises: -]
```

Rendered network excerpt:

```text
                                         |
                                         |
                                         |
······························>          |
      +----+             +--------+      |
·····^| |> |<············| answer |^     |
     |+----+             +--------+|     |
·····+···>                         |     |
     |   |                         |     |
     |   |                         |     |
     |   |                         |     |
     |   |                         |     |
```

## Live project heartbeat

[`main.lain`](live-project/main.lain) · `lain run examples/live-project/main.lain`.

Printed values:

```text
heartbeat
 [source: clock-1, premises: clock-1-enabled]
```

Rendered network excerpt:

```text
        +------------+
              +·
              |
              |
··············+·········++-----------+
              |+········v| heartbeat |
              ||        |+-----------+
              ||        |
              ||        |
              ||        |
              ||        |
              ||        |
```

## Source added in a live session

[`alerts.lain`](live-project/alerts.lain) · Load the alerts source with `(session:extend)` in the [live-session walkthrough](../docs/projects.md#load-another-source-file-during-a-session).

Printed values:

```text
heartbeat
 [source: clock-1, premises: clock-1-enabled]
heartbeat
 [source: clock-1, premises: clock-1-enabled]
live session extended
 [source: clock-1, premises: clock-1-enabled]
```

Rendered network excerpt:

```text
        |
        |
        |
       <+
   +-------+
+··| alert |<··+
|  +-------+   |
|              |
|              |
|              |
|              |
|              |
```

## Premise-supported alternatives

[`alternatives.lain`](reference/alternatives.lain) · `lain run examples/reference/alternatives.lain`.

Printed values:

```text
revised estimate accepted
 [source: -, premises: -]
```

Rendered network excerpt:

```text
r |                 |                         |
t |                 |                         |
  |                 |                         |
o |                 +························+|
i |                      +----------+        ||
{ |+····················>| estimate |<·····+ ||
  ||                     +----------+|     | ||
  |                                  |     | ||
- |                                  |     | ||
- |                                  |     | ||
7 |                                  |     | ||
] |                                  |     | ||
```

## Variable-arity fare

[`fare.lain`](reference/fare.lain) · `lain run examples/reference/fare.lain`.

Printed values:

```text
10
 [source: -, premises: -]
19
 [source: -, premises: -]
```

Rendered network excerpt:

```text
||                 |      ||                         |       |
||                 |      ||                         |       |
||                 |      ||                         |       |
||                 |      +v                         |       |
||                 |   +------+                      |       |
||                 +··>| fare |<··+                  |       |
||        +···········++------+   |                  |       |
||        |      +····+····>      |                  |       |
|+········+······+····+···········+···············+  |       |
|         |      |    |           |               |  |       |
|         |      |    |           |               |  |       |
|         |      |    |           |               |  |       |
```

## Retained graph frame

[`trace-snapshot.lain`](reference/trace-snapshot.lain) · `lain run examples/reference/trace-snapshot.lain`.

Printed values:

```text
42
 [source: -, premises: -]
```

Rendered network excerpt:

```text
                                     |     +------------+
                                     |
                                     |
                                     |
                         +----------+|
························>| subtotal |v
                        |+----------+
                        |
                        |
                        |
                        |
                        |
```

## Water-tank fields

[`water-tank.lain`](reference/water-tank.lain) · `lain run examples/reference/water-tank.lain`.

Printed values:

```text
30 litres used
 [source: -, premises: -]
```

Rendered network excerpt:

```text
    | [:compiler |                                                           |
    | -2/definit |                                                           |
    |    ion     |                                                           |
    | #propagato |                                                           |
    | rs.infra.i |       +-------+                                           |
    | ds.NodeId{ |      ^| usage |                                           +
···>|   :uuid    |······++-------+
    |   #uuid    |           ^+
    | "083a28e7- |           ||
    | 13d4-3a84- |           ||
    | 92c3-7b094 |           ||
    | 9536c36"}] |           ||
```

## World branches and replay

[`branch.lain`](worlds/branch.lain) · `lain run examples/worlds/branch.lain`.

Printed values:

```text
[11 8 11 :pending 2]
 [source: -, premises: -]
```

Rendered network excerpt:

```text
|                             |      +------------+
|                             |
|                             |
|                             |
|        +----+    +---------+|
+········| |> |+··>| summary |v
         +----+|  |+---------+
            |  |  |
            |  |  |
            |  |  |
            |  |  |
            +··+··+
```

## World source rewriting

[`rewrite.lain`](worlds/rewrite.lain) · `lain run examples/worlds/rewrite.lain`.

Printed values:

```text
[11 8 10]
 [source: -, premises: -]
```

Rendered network excerpt:

```text
       |          |  |        |
       |          |  |        |
       |          |  |        |
       |          |  +···     |                           +------------+
 +----+|          |+---------+|                           | propagator |
^| |> |v·········+v| summary |v                           | s.infra.id |
|+----+|         | +---------+                           ^| s.NodeId@4 |
|  +^··+·········+·······································+|  8cc5b4d   |
|  ||  +·········+·······································++------------+
|  |+············+······················+
|  |+······+     |                      |
|  ||      |     |                      |
```

## Project extension output

[`main.lain`](../templates/session-extension/main.lain) · `lain run templates/session-extension/main.lain`.

Printed values:

```text
hello from the project
 [source: -, premises: -]
```

Rendered network excerpt:

```text
        |  ||  |        |                | [:compiler ||
        |  ||  |        |                | -2/definit ||
        |  ||  |        |                |    ion     ||
        |  ||  |        |                | #propagato ||
        |  ||  |        |+----------+    | rs.infra.i ||
        |  ||  +········v| greeting |<··+| ds.NodeId{ ||
········+  ||            +----------+   ||   :uuid    |v
           ||                            |   #uuid    |
           ||                            | "7dcfae05- |
           ||                            | 3654-3d30- |
           ||                            | b182-df2e1 |
           ||                            | 281f771"}] |
```
