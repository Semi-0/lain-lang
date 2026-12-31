# Rendered example networks

These are full terminal drawings captured with the standalone Lain Renderer.
The examples use `tracer:high-level` for network diagrams and `call-graph`
for callable diagrams. Expand a drawing and scroll horizontally for
wide graphs. The source libraries `math.lain`, `visualizer.lain`, and
`messages.lain` contribute to the graph of their entry program.

[Run the pinned preview](README.md#run-from-source) · [Set up the renderer](../docs/reference/inspection.md#load-a-visualization-helper)

## Greeting clock

[`hello.lain`](hello.lain) · `lain run examples/hello.lain`.

Printed values:

```text
let's all love lain
 [source: clock-1, timestamp: 1, premises: clock-1-enabled]
```

**4 nodes and 3 edges** in the captured network.

<details>
<summary>Full CLI drawing</summary>

```text
                                              +------------+
                                              |   "let's   |
                                           +··|  all love  |
                                           |  |   lain"    |
                                           |  +------------+
                                           |
                                           |
                                           |
                             +------------+|
                             | console:ec ||
                          +·>|     ho     |v
                          |  +------------+
                          |
                          |
                          |
                 +-------+|
                ^| pulse ||
                |+-------+
                |
                |
                |
+------------+  |
| time:forev |  |
|     er     |··+
+------------+
```

</details>

## Independent clock premises

[`clocks.lain`](clocks.lain) · `lain run examples/clocks.lain`.

Printed values:

```text
let's all love lain
 [source: clock-1, timestamp: 1, premises: clock-1-enabled]
let's all love lain
 [source: clock-2, timestamp: 1, premises: clock-2-enabled]
```

**14 nodes and 13 edges** in the captured network.

<details>
<summary>Full CLI drawing</summary>

```text
                            +------------+                    +------------+   +------------+
                            | console:ou |                    | console:ou |   |   "let's   |
                            |     t      |                    |     t      |<·+|  all love  |
                            +------------+                    +------------+  ||   lain"    |
                                   ^                                          |+------------+
                                   |                                          |       |
                                   |                                          |       |
                                   |                                          |       v
+------------+                     |                                          |+------------+
|   "let's   |                     |                                          || event:subs |
|  all love  ||                    |                                     +····>|   titute   |
|   lain"    ||                    |                                     |     +------------+
+------------+|                    |                                     |
              |                    |                                     |
              |                    |                                     |
              |                    |                                     |
              |             +------------+                               |
              |             | event:subs |                               |
              +············>|   titute   |^                              |
                            +------------+|                              |
                                          |                              |
                                          |                              |
                                          |       ·······················+············>
                             +---------+  |   +------+           +------+|        +------+
                            ^| time:in || +···| fast |          ^| slow |+·······>| list |
                            |+---------+|     +------+          |+------+        |+------+
                            |           +·········^·············+                |
                            |                     |                              |
                            |                     |                              |
                            |                     |                              |
                            |                     |                              |
                            |                     |                              |
                            |                     |                              |
                            |                     |                              |
                            |                +---------+        +--------+       |
                            |               ^| time:in |        | clocks |<······+
                            |               |+---------+        +--------+
                            |               |
                            |               |
                            |               |
                 +------+   |  +------+     |
                 | 1800 |···+  | 1000 |·····+
                 +------+      +------+
```

</details>

## Bounded sample window

[`sample-window.lain`](sample-window.lain) · `lain run examples/sample-window.lain`.

Printed values:

```text
["sample"]
```

**8 nodes and 7 edges** in the captured network.

<details>
<summary>Full CLI drawing</summary>

```text
   +------------+                     +---+
   | console:ou |                    || 3 |
   |     t      |                    |+---+
   +------------+                    |
         +>                          |
         |                           |
         <···························+
    +---------+
    | history |<·················+
    +---------+                  |
                                 |
                                 |
                                 |
                                 |+------------+      +----------+
                                 || event:subs |+·····| "sample" |
                                 ||   titute   |v     +----------+
                                  +------------+
                                         ^
                                         |
                                         |
                                         |
                                         |
                                        ·+
                                   +---------+
                                  ^| samples |
                                  |+---------+
                                  |
                                  |
                                  |
      +-----+       +---------+   |
      | 500 |······>| time:in |···+
      +-----+       +---------+
```

</details>

## Live trace history

[`inspection.lain`](inspection.lain) · `lain run examples/inspection.lain`.

Printed values:

```text
let's all love lain
 [source: clock-1, timestamp: 1, premises: clock-1-enabled]
```

**6 nodes and 5 edges** in the captured network.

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

## Missing term of a sum

[`constraints.lain`](constraints.lain) · `lain run examples/constraints.lain`.

Printed values:

```text
3
```

**5 nodes and 4 edges** in the captured network.

<details>
<summary>Full CLI drawing</summary>

```text
                                        +---+
                                        | 2 |
                                        +---+
                                          ·+
                                           |
                                           |
+------------+                             |
| console:ou |                             |
|     t      |^                            |
+------------+|                            |
              |                            |
              |                            |
              |                            v
              |     +--------+      +------------+
              +·····| answer |<····+| missing-ad |
                    +--------+     ||    dend    |
                                    +------------+
                                           ^
                                           |
                                          ·+
                                        +---+
                                        | 5 |
                                        +---+
```

</details>

## Composed stages

[`composition.lain`](composition.lain) · `lain run examples/composition.lain`.

Printed values:

```text
42
```

**7 nodes and 6 edges** in the captured network.

<details>
<summary>Full CLI drawing</summary>

```text
                                                                         +------------+
                                                                         | console:ou |
                                                                      +·>|     t      |
                                                                      |  +------------+
                                                                      |
                                                                      |
                                                                      |
                                                        +------------+|
                                                        |    call    ||
                                                     +·>|   answer   |^
                                                     |  +------------+|
                                                     |                |
                                                     |                |
                                                     |                |
                                                     |                |      +----+
                                                     |                +······| 20 |
                                                     |                       +----+
                                                     |
                                                     |
                                                     |
+-----------+                +---------+   +--------+|
| increment |·············+·>| compose |··>| answer ||
+-----------+             |  +---------+   +--------+
                          |
                          |
                          |
                          |
                          |
                          |
                +--------+|
                | double ||
                +--------+
```

</details>

## Temperature filter

[`cold-readings.lain`](cold-readings.lain) · `lain run examples/cold-readings.lain`.

Printed values:

```text
-4
```

**8 nodes and 7 edges** in the captured network.

<details>
<summary>Full CLI drawing</summary>

```text
                                              +----+
                                             || 12 |
                                             |+----+
                                             |
                                             |
                                             |
+------------+                   +--------+  |
| console:ou |+·················^| switch |<·+
|     t      |v                 |+--------+
+------------+                  |
                                |
                                |
                                |
                                |                      +------+
                                |          +··········>| cold |··+
                                |          |           +------+  |
                                |          |                     |
                                |          |                     |
                                |          |                     |
                 +-----------+  |          |                     |
                 | freezing? |+·+          |                     |
                 +-----------+|            |                     |
                              |            |                     |
                              |            |                     |
                              |            |                     |
                              |  +--------+|                     |+------------+
                              +·>| switch ||                     || console:ou |
                                |+--------+                      v|     t      |
                                |                                 +------------+
                                |
                                |
                                |
                    +----+      |
                    | -4 |······+
                    +----+
```

</details>

## Expression forms

[`expressions.lain`](guide/expressions.lain) · `lain run examples/guide/expressions.lain`.

Printed values:

```text
5
8
7
:freezing
available
```

**7 nodes and 6 edges** in the captured network.

<details>
<summary>Full CLI drawing</summary>

```text
                              +---+
                             || 2 |
                             |+---+
                             |
                             |
                             |
+---+             +------+   |
| 3 |············>| list |<··+
+---+             +------+
                      |
                      |
                      |
                      |
                      |
                      v
                  +-------+
               +·>| apply ||
               |  +-------+|
               |           |
               |           |
               |           |
               |           |          +-----+
               |           +·········>| sum ||
               |                      +-----+|
               |                             |
               |                             |
               |                             |
        +-----+|                             |  +------------+
        | add ||                             |  | console:ou |
        +-----+                              +·>|     t      |
                                                +------------+
```

</details>

## Tail-position recursion

[`recursion.lain`](guide/recursion.lain) · `lain run examples/guide/recursion.lain`.

Printed values:

```text
15
```

**5 nodes and 4 edges** in the captured network.

<details>
<summary>Full CLI drawing</summary>

```text
                                      +---+
                                      | 5 |
                                      +---+
                                        |
                                        |
                                        |
+------------+                          |
| console:ou |                          |
|     t      |<····+                    |
+------------+     |                    |
                   |                    |
                   |                    |
                   |                    +>
                   |+--------+      +--------+
                   || answer |<·····| sum-to |
                    +--------+      +--------+
                                         ^
                                         |
                                        ·+
                                      +---+
                                      | 0 |
                                      +---+
```

</details>

## Multidirectional sum

[`relations.lain`](guide/relations.lain) · `lain run examples/guide/relations.lain`.

Printed values:

```text
3
5
2
9
```

**5 nodes and 4 edges** in the captured network.

<details>
<summary>Full CLI drawing</summary>

```text
                                        +---+
                                        | 2 |
                                        +---+
                                          ·+
                                           |
                                           |
+------------+                             |
| console:ou |                             |
|     t      |^                            |
+------------+|                            |
              |                            |
              |                            |
              |                            v
              |     +--------+      +------------+
              +·····| answer |<····+| infer-righ |
                    +--------+     ||     t      |
                                    +------------+
                                           ^
                                           |
                                          ·+
                                        +---+
                                        | 5 |
                                        +---+
```

</details>

## Live structure fields

[`guide/structure.lain`](guide/structure.lain) · `lain run examples/guide/structure.lain`

```text
-4
12
```

**8 nodes and 7 edges** in the captured network.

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
                                      |            +------------+
                                      |            | 'temperatu |
                                      |   +········|     re     |
                                      |   |        +------------+
                                      |   |
                                      |   |
                                      |   |
                                  +------+|
                                  | slot |v
                                  +------+
                                      ^
                                      |
                                     ·+
+----------+                    +---------+
| 'celsius |·····+             ^| partial |··········+
+----------+     |             |+---------+          |
                 |             |                     |
                 |             |                     |
                 |             |                     |
                 |             |                     |+------+
                 |             |                     v| slot |
                 |             |                      +------+
                 |             |
                 |             |
                 |             |
 +-------+       |+--------+   |
 | 'unit |·······v| struct |···+
 +-------+        +--------+
```

</details>

## Connecting two structs

[`guide/struct-links.lain`](guide/struct-links.lain) · `lain run examples/guide/struct-links.lain`

```text
12
celsius
east
```

**19 nodes and 18 edges** in the captured network.

<details>
<summary>Full CLI drawing</summary>

```text
                                                   +-------+    +------+    +------------+
                                                   | 'unit |···>| slot |···+| console:ou |
                                                   +-------+   |+------+   v|     t      |
                                                               |            +------------+
                                                               |
                                                               |
                                                               |
+------------+                     +------+                    |
| console:ou |+···················>| slot |                    |
|     t      |<···················++------+                    |
+------------+|                        ^                       |
              |                        |                       |
              |                        |                       |
              |                        |                       |
              |                        |                       |
              |                        +·······················+
+------------+|                    +------+                                                                  +----------+
| 'temperatu ||                   || east |<··················+                                              | 'celsius |
|     re     ||                   |+------+                   |                                              +----------+
+------------+                    |    ^                      |                                                    |
                                  |    |                      |                                                    |
                                  |    |                      |                                                    |
                                  |    |                      |                                                    |
                                  |    |                      |                                                    |
                                  |    |                      |                                                    v
                                  |    |                      |                +------+                       +--------+
                                  |    +······················+················| west |<·····················^| struct |<·+
                                  |                           |                +------+                  +···++--------+  |
                                  |                           |                                          |         ^      |
                                  |                           |                                          |         |      |
                                  |                           |                                          |         |      |
                 +----------+     |+------+                   |+--------+                                |  +------------+|
                 | 'station |·····v| slot |                   ^| struct |^                               |  | 'temperatu ||
                 +----------+      +------+                   |+--------+|                               |  |     re     ||
                                       |                      |          |                               |  +------------+|
                                       |                      |          |                               |                |
                                       |                      |          |                               |                |
                                       v                      |          |                               |                |
                                +------------+                |          |                      +-------+|                |
                                | console:ou |                |          |                      | 'unit ||                |
                                |     t      |                |          |                      +-------+                 |
                                +------------+                |          |                                                |
                                                              |          |                                                |
                                                              |          |                                                |
                                                              |          |                                                |
                                                   +-------+  |          |   +----------+                       +----+    |
                                                   | 'east |··+          +···| 'station |                       | 12 |····+
                                                   +-------+                 +----------+                       +----+
```

</details>

## Explicit propagators

[`guide/propagators.lain`](guide/propagators.lain) · `lain run examples/guide/propagators.lain`

```text
7
12
```

**21 nodes and 21 edges** in the captured network.

<details>
<summary>Full CLI drawing</summary>

```text
                                                            +---+                                                     +------------+
                                                      +·····| 7 |                                                     | console:ou |
                                                      |     +---+                                                    ^|     t      |
                                                      |                                                              |+------------+
                                                      |                                                              |
                                                      |                                                              |
                                                      |                                                              |
                                +------+              |                   +------------+     +-------+     +---+     |
                                | cell ||             |                   | first-read |+···>| p:car |····>| + |·····+
                                +------+|             |                   |    ing     ||    +-------+     +---+
                                        |             |                   +------------++····················>
                                        |             |                          |      |
                                        |             |                          |      |
                                        |             |                         <+      |
                                        |             |                     +-------+   |
                                        |             |             +·······| p:car |   |
                                        |             |             |       +-------+   |
                                        |             |             |                   |
                                        |             |             |                   |
                                        |             |             |                   |
                                        |             |             |                   |
                                        |             |       <·····+···················+···+
                                        |   +--------+|  +---------+|     +------------+|   |+-------+
                                        +··>| p:cons |v·>| samples |v     | rest-readi ||   ^| p:cdr |
                                            +--------+   +---------+      |    ngs     |+···++-------+
                                                              ·+          +------------+
                                                               |
                                                               |
                                                               |
                                                               |
                                                               |
                                                               v
                                                          +--------+
                                                          | p:slot |······+
                                                          +--------+      |
                                                               ^          |
                                                               |          |
                                                               |          |
+------------+                  +-------+                +----------+     |+---------+       +-------+
| console:ou |+·················| p:car |<·+             | 'samples |     v| station |^      | 'west |········+
|     t      |v                 +-------+  |             +----------+     |+---------+|      +-------+        |
+------------+                             |                              |           |                       |
                                           |                              |           |                       |
                                           |                              |           |                       |
                                           |                              |           |                       |
                                           |                              |           |                       |
                                           |                              |           |                       |
                                           |                              |           |                       |
                                           |                              |           |                       |
                                           |                              |           |      +-------+        |
                                           |                              |           |      | 'name |··+     |
                                           |                              |           |      +-------+  |     |
                                           |                              |           |                 |     |
                                           |                              |           |                 |     |
                                           |                              |           |                 |     |
                                           |                              |           |                 |     |
                                           |                              |           |                 |     v
                 +----------+              |+--------+                    |           |                 |+--------+
                 | 'samples |··············>| p:slot |<···················+           +·················v| struct |
                 +----------+               +--------+                                                   +--------+
```

</details>

## Rooted inspection

[`inspection.lain`](guide/inspection.lain) · `lain run examples/guide/inspection.lain`.

**4 nodes and 3 edges** in the captured network.

<details>
<summary>Full CLI drawing</summary>

```text
  +---+
  | 7 ||
  +---+|
       |
       |
       |
       |                      +---+
       |                +·····| 6 |
       |                |     +---+
       |                |
       |                |
       |                |
       |    +----------+|
       +···>| subtotal |v
           |+----------+
           |
           |
           |
+-------+  |
| total |<·+
+-------+
```

</details>

## Explicit source and visualizer imports

[`main.lain`](guide/import/main.lain) · `cd examples/guide/import`, then `lain run main.lain`.

Printed values:

```text
42
```

**4 nodes and 3 edges** in the captured network.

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

## Conditional source import

[`lazy.lain`](guide/import/lazy.lain) · `cd examples/guide/import`, then `lain run lazy.lain`.

Printed values:

```text
42
```

**4 nodes and 3 edges** in the captured network.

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

## Live project heartbeat

[`main.lain`](live-project/main.lain) · `lain run examples/live-project/main.lain`.

Printed values:

```text
heartbeat
 [source: clock-1, timestamp: 1, premises: clock-1-enabled]
```

**5 nodes and 4 edges** in the captured network.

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

## Source added in a live session

[`alerts.lain`](live-project/alerts.lain) · Load the alerts source with `(session:extend)` in the [live-session walkthrough](../docs/projects.md#load-another-source-file-during-a-session).

Printed values:

```text
heartbeat
 [source: clock-1, timestamp: 1, premises: clock-1-enabled]
heartbeat
 [source: clock-1, timestamp: 2, premises: clock-1-enabled]
live session extended
 [source: clock-1, timestamp: 2, premises: clock-1-enabled]
```

**9 nodes and 8 edges** in the captured network.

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

## Premise-supported alternatives

[`alternatives.lain`](reference/alternatives.lain) · `lain run examples/reference/alternatives.lain`.

Printed values:

```text
revised estimate accepted
```

**18 nodes and 17 edges** in the captured network.

<details>
<summary>Full CLI drawing</summary>

```text
                                      +----+       +------------+
                                      | 20 |       | 'revised-r |
                                      +----+    +··|   eading   |
                                         |      |  +------------+
                                         |      |
                                         |      |
                                         |      |
                 +------------+          |      |                         +---+
                 | 'early-rea |          |      |                        || 0 |
                 |    ding    |          |      |                        |+---+
                 +------------+          |      |                        |
                        |                |      |                        |
                        |                |      |                        |
                        |                |      |                        |
                        |                |      |                        |
                        v                v      |                        |
+---+            +------------+   +------------+|                        |
| 0 |···········+| premise-in |   | premise-in ||                        |
+---+         +·>|    put     ||  |    put     |v························+
              |  +------------+|  +------------+
              |                |         |
              |                |         |
              |                |         |
              |                |         |
              |                +········>+
              |                    +---------+      +----------+
              |                +··>| reading |·····>| estimate |
              |                |   +---------+      +----------+
              |                |                          |
              |                |                          |
              |                |                         <+
        +----+|  +------------+|                       +---+                           +----+      +------------+
        | 10 ||  | premise-re ||                       | = |<··························| 20 |      | console:ou |
        +----+  ^|   tract    ||                       +---+|                          +----+     ^|     t      |
                |+------------+                             |                                     |+------------+
                |       ^                                   |                                     |       ^
                |       |                                   |                                     |       |
                |       |                                   |                                     |       |
                |       |                                   |                                     |       |
                |       |                                   |                                     |       |
                |+------------+                             |                                     |       |
                || 'early-rea |                             |                                     |       |
                ||    ding    |                             |                                     |       |
                |+------------+                             |                                     |       |
                |                                           |                                     |       |
                |                                           |                                     |       |
                |                                           |                                     |       |
                |                                           |                                     |+------------+
                |    +---+                                  |         +------------+              ||  "revised  |
                +····| 1 |                                  +········>| when ready |··············+|  estimate  |
                     +---+                                            +------------+               | accepted"  |
                                                                                                   +------------+
```

</details>

## Variable-arity fare

[`fare.lain`](reference/fare.lain) · `lain run examples/reference/fare.lain`.

Printed values:

```text
10
19
```

**4 nodes and 3 edges** in the captured network.

<details>
<summary>Full CLI drawing</summary>

```text
                                             +---+
                                          +··| 3 |
                                          |  +---+
                                          |
                                          |
                                          |
                                  +------+|
                                 || fare |v
                                 |+------+
                                 |
                                 |
                                 |
                 +------------+  |
                 | standard-f |  |
                ||    are     |<·+
                |+------------+
                |
                |
                |
+------------+  |
| console:ou |  |
|     t      |<·+
+------------+
```

</details>

## Retained graph frame

[`trace-snapshot.lain`](reference/trace-snapshot.lain) · `lain run examples/reference/trace-snapshot.lain`.

Printed values:

```text
42
```

**5 nodes and 4 edges** in the captured network.

<details>
<summary>Full CLI drawing</summary>

```text
                                      +------------+
                                      | unit-price |
                                      +------------+
                                             |
                                             |
                                             |
+------------+                               |
| console:ou |                               |
|     t      |^                              |
+------------+|                              |
              |                              |
              |                              |
              |                             <+
              |     +----------+          +---+
              +·····| subtotal |<·········| * |
                    +----------+          +---+
                                            ^
                                            |
                                            +·
                                       +----------+
                                       | quantity |
                                       +----------+
```

</details>

## Water-tank fields

[`water-tank.lain`](reference/water-tank.lain) · `lain run examples/reference/water-tank.lain`.

Printed values:

```text
30 litres used
```

**12 nodes and 11 edges** in the captured network.

<details>
<summary>Full CLI drawing</summary>

```text
                                                  +------------+     +--------+        +-----+
                                                  | 'available |····>| struct |^·······| 120 |
                                                  +------------+    |+--------+|       +-----+
                                                                    |     |    |
                                                                    |     |    |
                                                                    |     |    |
                                                                    |     |    |
                                                                    |     |    |
                                                                    |     |    |
                                                                    |     |    |
                                                                    |     v    |
+------------+                                        +----+        | +------+ |    +-----------+
| console:ou |                                        | 90 |········+ | tank | +····| 'capacity |
|     t      |<·+                                     +----+          +------+      +-----------+
+------------+  |                                                         |
                |                                                         |
                |                                                         |
                |                                                         v
                |+------------+                                    +------------+
                ||    call    |                                    | litres-use |
                ||  network   |^                                   |     d      |
                 +------------+|                                   +------------+
                               |                                          |
                               |                                          |
                               |                                         <+
                               |  +--------+                         +-------+
                               +·^| switch |<························| usage |
                                 |+--------+                         +-------+
                                 |
                                 |
                                 |
                                 |
                                 |
+------------+                   |
|  network   |                   |
|   [used]   |···················+
+------------+
```

</details>

## World records and vectors

[`worlds/data.lain`](worlds/data.lain) · `lain run examples/worlds/data.lain`

```text
7
2
```

**15 nodes and 14 edges** in the captured network.

<details>
<summary>Full CLI drawing</summary>

```text
                                                  +---+          +--------+
                                           +······| 5 |          | 'value |·····+
                                           |      +---+          +--------+     |
                                           |                                    |
                                           |                                    |
                                           |                                    |
                                           |                                    |
                                           |                                    |
+-------+                    +------------+|                                    |+----------+    +------------+
| 'east |···················+| reading-fa ||                                    v| data:get |···+| console:ou |
+-------+                   v|     ct     |v·+                                   +----------+   v|     t      |
                             +------------+  |                                         ^         +------------+
                                             |                                         |
                                             |                                         |
                                             |                                         |
                                             |                                         |
                                             |                                         |
                                             |                                         |
+-------+   +------------+                   |+------------+                           |
| 'west ||  | reading-fa |                   || data:vecto |                           |
+-------++·>|     ct     |···················>|     r      |                           |
            +------------+                    +------------+                           |
                  +>                                +·                                 |
                  |                                 |                                  |
                  |                                 v                                  |
                  |                            +---------+     +------------+   +------------+
                  |                            | reports |+···>| data:first ||  | first-repo |
                  |                            +---------+|    +------------++·>|     rt     |
                  |                                       |                     +------------+
                  |                                       |
                  |                                       |
                  |                                       |
                +---+                                     |                     +------------+
                | 7 |                                     +····················>| data:count ||
                +---+                                                           +------------+|
                                                                                              |
                                                                                              |
                                                                                              |
                                                                                              |  +------------+
                                                                                              |  | console:ou |
                                                                                              +·>|     t      |
                                                                                                 +------------+
```

</details>

## World branches and replay

[`branch.lain`](worlds/branch.lain) · `lain run examples/worlds/branch.lain`.

Printed values:

```text
[11 8 11 :pending 2]
```

**3 nodes and 2 edges** in the captured network.

<details>
<summary>Full CLI drawing</summary>

```text
+------------+      +---------+
| branch-sco |     ^| summary ||
|    res     |·····++---------+|
+------------+                 |
                               |
                               |
                               |
                               |
                               |
                               |
                               |  +------------+
                               |  | console:ou |
                               +·>|     t      |
                                  +------------+
```

</details>

## World source rewriting

[`rewrite.lain`](worlds/rewrite.lain) · `lain run examples/worlds/rewrite.lain`.

Printed values:

```text
[11 8 10]
```

**19 nodes and 20 edges** in the captured network.

<details>
<summary>Full CLI drawing</summary>

```text
                                                   +------------+   +------------+   +------------+
                                                   |    "(+     |   | world:defi |   | "candidate |
                                                   |  baseline  |··>|     ne     |^··|     "      |
                                                   |    1)"     |   +------------+|  +------------+
                                                   +------------+          |      +·······················+
                                                                           |                              |
                                                                           |                              |
                                                                           |                              |
                                                                           |                              |
                                                                           |                              |
                                                                           |                              |                 +------------+
                                                                           |                              |                 | world:curr |
                                                                           |                              |                ||    ent     |
                                                                           |                              |                |+------------+
                                                                           |                              |                |
                                                                           |                              |                |
                                                                           v                              |                |
                 +------------+   +------------+                    +------------+   +------------+       |                |
                 |    "(-     |   | world:rewr |                    | parent-wor |   | world:eval |       |+------+        |
                 |  baseline  |··^|    ite     |<···················|     ld     |··^|    uate    |       || root |<·······+
                 |    2)"     |  |+------------+                    +------------+  |+------------+        +------+
                 +------------+  |       |                                          |       |                  |
                                 |       |                                          |       |                  |
                                 |       |                                          |       |                  |
                                 |       |                                          |       |                  |
                                 |       |                                          |       |                  |
                                 |       |                                          |       |                  v
+------------+                   |       |                                          |       |           +------------+      +------------+
| "candidate |                   |       |                                          |       |           | world:eval |+·····| "baseline" |
|     "      |···················+       |                                          |       |      +····|    uate    |v     +------------+
+------------+                           |                                          |       |      |    +------------+
                                         |                                          |       |      |
                                         |                                          |       |      |
                                         |                                          |       |      |
                                         |                                          |       |      |
                                        <+                                          |       v      |
                                  +-----------+                                     |+------------+|
                                  | alternate |                                     || data:vecto ||
                                  +-----------+ +···································>|     r      |v····+
                                        |       |                                   |+------------+     |
                                        |       |                                   |                   |
                                        |       |                                   |                   |
                                        |       |                                   |                   |
                                        |       |                                   |                   |
                                        +>      |                                   |                   |
                                  +------------+|                                   |+------------+     |+---------+        +------------+
                                  | world:eval ||                                   || "candidate |     v| summary ||       | console:ou |
                               +·>|    uate    ||                                   ||     "      |      +---------++······>|     t      |
                               |  +------------+                                     +------------+                         +------------+
                               |
                               |
                               |
                               |
                               |
                 +------------+|
                 | "candidate ||
                 |     "      ||
                 +------------+
```

</details>

## Project extension output

[`main.lain`](../templates/session-extension/main.lain) · `lain run templates/session-extension/main.lain`.

Printed values:

```text
hello from the project
```

**4 nodes and 3 edges** in the captured network.

<details>
<summary>Full CLI drawing</summary>

```text
                                                 +------------+
                                                 | project-la |
                                              +··|    bel     |
                                              |  +------------+
                                              |
                                              |
                                              |
                                +------------+|
                                | project:gr ||
                               ||    eet     |v
                               |+------------+
                               |
                               |
                               |
                 +----------+  |
                || greeting |<·+
                |+----------+
                |
                |
                |
+------------+  |
| console:ou |  |
|     t      |<·+
+------------+
```

</details>

## Snapshot reflection

[`guide/reflection/main.lain`](guide/reflection/main.lain) · `lain run examples/guide/reflection/main.lain`

```text
:propagator -> :cell, reciprocal: true
```

**9 nodes and 8 edges** in the captured network.

<details>
<summary>Full CLI drawing</summary>

```text
+------------+      +------+                       +------------+
| inspect-pr |      | true |                       | cell:refer |
|   oducer   ||     +------+   +···················|    ence    |^
+------------+|         |      |                   +------------+|
              |         |      |                                 |
              |         |      |                                 |
              |         |      |                                 |
              |         |      |                                 |    +-------+
              |         |      |                                 +···^| total |
              |         |      |                                     |+-------+
              |         |      |                                     |
              |         |      |                                     |
              |         v      |                                     |
              |  +------------+|  +------------+                     |
              |  | network:on ||  | console:ou |                     |
              +·>|     ce     |v·>|     t      |                     |
                 +------------+   +------------+                     |
                                                                     |
                                                                     |
                                                                     |
                                                       +---+         |            +---+
                                                       | + |·········+            | 5 |
                                                       +---+                      +---+
                                                         <···························
                                                         |
                                                         |
                                                       +---+
                                                       | 7 |
                                                       +---+
```

</details>

## Late-bound call

[`late-binding.lain`](guide/late-binding.lain) · [Session forms](../docs/reference/inspection.md#inspect-a-late-bound-call).

Printed values:

```text
42
```

<details>
<summary>Full CLI call graph</summary>

```text
                +------------+
               ^| :primitive |
               |+------------+
               |       ^
               |       |
               |       |
   +--------+  |       |
   | call + |^·+       |
   +--------+|         |
             |         |
             |         |
             |         |
             |  +------------+
             |  | potential  |
             |  |     +      |<·+
             |  +------------+  |
             |                  |
             |                  |
             |                  |
             |                  |+---------+      +------------+
             +··················+| closure |·····+| potential  |
                                 +---------+     v|     ->     |
                                      |           +------------+
                                      |                  |
                                      |                  |
                                      v                  |
                                 +---------+             |
                                 | call -> |·········+   |
                                 +---------+         |   |
                                                     |   |
                                                     |   |
                                                     |   v
                                                     |+----+
                                                     v| -> |
                                                      +----+
```

</details>

<details>
<summary>Full CLI application graph</summary>

```text
                                          +----+
                                       +··| 41 |
                                       |  +----+
                                       |
                                       |
                                       |
                              +-------+|
                             || later |v
                             |+-------+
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

## Lazy function binding

[`lazy-binding.lain`](guide/lazy-binding.lain) · [Session forms](../docs/language-guide.md#bind-a-function-through-a-lazy-branch).

Printed values:

```text
42
```

<details>
<summary>Full CLI drawing</summary>

```text
                                             +----+
                                          +··| 41 |
                                          |  +----+
                                          |
                                          |
                                          |
                              +----------+|
                             || strategy |v
                             |+----------+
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

## Bidirectional truth maintenance

[`bidirectional-ttms.lain`](guide/bidirectional-ttms.lain) · [Session forms](../docs/language-guide.md#propagate-truth-maintained-values-in-both-directions).

Printed values:

```text
20
 [premises: west-reading@3]
25
 [premises: east-reading@7]
```

<details>
<summary>Full CLI drawing</summary>

```text
                                                       +---+                                    +---+
                                                       | 4 |                                    | 7 |
                                                       +---+                                    +---+
                                                         |                                        |
                                                         |                                        |
                                                         |                                        |
                 +------------+                          |                                        |               +------------+
                 | 'west-read |                          |                                        |               | 'east-read |
                 |    ing     ||                         |                                        |       +·······|    ing     |
                 +------------+|                         |                                        |       |       +------------+
                               |                         |                                        |       |
                               |                         |                                        |       |
                               |                         |                                        |       |
                               |                         |                                        |       |
                               |                         +>                                       +>      |
                               |                   +------------+                           +------------+|
                               |                   | premise-re |                           | premise-in ||
                               +··················>|   tract    ||                         ||    put     |v··········+
                                                   +------------+|                         |+------------+           |
                                                                 |                         |                         |
                                                                 |                         |                         |
                                                                 |                         |                         |
    +---+                                          +------------+|                         |                         |+----+
    | 3 |························+                 | console:ou ||                         |                         || 25 |
    +---+                        |                 |     t      ||                         |                          +----+
                                 |                 +------------+|                         |
                                 |                        ^      |                         |
                                 |                        |      |                         |
                                 |                        <······+                         |
                                 |+------------+      +------+                   +------+  |
                                 || premise-in |+····^| west |<··················| port |  |
                           +·····^|    put     ||    |+------+                   +------+  |
                           |     |+------------+     |    |                                |
                           |     |                   |    |                                |
                           |     |                   |    |                                |
                           |     |                   |    |                                |
                           |     |                   |    |                                |
                           |     |                   |    |                                |
                           |     |                   |    |                                |
                           |     |                   |    v                                |
+------------+             |     |                   |+------+                             |+------------+
| 'west-read |             |     |                   || east |<····························+| console:ou |
|    ing     |·············+·····+                    +------++····························>|     t      |
+------------+             |                                  |                             +------------+
                           |                                  |
                           |                                  |
                           |                                  |
                           |                                  |
                           |                                  |
                     +----+|                                  |       +------+
                     | 20 ||                                  +·······| port |
                     +----+                                           +------+
```

</details>

[Hypothetical-network REPL — complete report graph](hypotheses/README.md#draw-the-report-network)

[Upstream structural DDB — three choices and three pruned proposals](hypotheses/README.md#upstream-structural-facts)

[Comparison World trace with all seven conflicts and the successful branch](hypotheses/README.md#inspect-the-search-tree)

[Mixed numeric and hypothetical choices, full tree](hypotheses/mixed-tree.png) ·
[Pythagorean triples, full HTML tree](hypotheses/pythagorean-tree.html)

[One-branch search with a late-bound answer](hypotheses/bounded-tree.html)
