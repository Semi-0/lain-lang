# Rendered example networks

These are complete console captures from `lain run PATH` with the
[standalone renderer](../docs/reference/inspection.md#load-a-visualization-helper)
on `PATH`. Expand a capture and scroll horizontally for wide graphs. A trace
ID identifies a particular observation. IDs, layout and the order in which
independent listeners print can vary. The clock examples show a short run.

[How to run the files](README.md) · [TTMS](#conditional-ttms-inputs) ·
[Hypotheses](#upstream-hypotheses) · [Decision trees](hypotheses/README.md#inspect-the-search-tree)

Libraries such as `math.lain`, `steps.lain` and `messages.lain` supply
bindings to their entry programs. The [model](hypotheses/model.lain)
prints its assignments on its own. Its [entry](#the-model-and-its-decision-tree)
also traces the network and draws the search tree.

## Greeting clock

[`hello.lain`](hello.lain) · `lain run examples/hello.lain`

<details>
<summary>Full CLI output</summary>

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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "122218e6-079c-310a-abcf-8199d512ec3d"}], timestamp: 5]
let's all love lain
 [source: clock-1, timestamp: 1, premises: clock-1-enabled]
```

</details>

## Independent clock premises

[`clocks.lain`](clocks.lain) · `lain run examples/clocks.lain`

<details>
<summary>Full CLI output</summary>

```text
                                     +------------+                               +------------+
                                     | console:ou |                               | console:ou |
                                    ^|     t      |                               |     t      |
                                    |+------------+                               +------------+
                                    |                                                    ^
                                    |                                                    |
                                    |                                                    |
   +------------+                   |                                                    |
   |   "let's   |                   |                                                    |
   |  all love  ||                  |                                                    |
   |   lain"    ||                  |                                                    |
   +------------+|                  |                                                    |
                 |                  |                                                    |
                 |                  |                                                    |
                 |                  |                                                    |
                 |  +------------+  |                 +------------+              +------------+
                 |  | event:subs |  |                 |   "let's   |              | event:subs |
                 +·>|   titute   |··+                 |  all love  |···········+·>|   titute   |
                    +------------+                    |   lain"    |           |  +------------+
                           ^                          +------------+           |
                           |                                                   |
                           |                                                   |
                           |                                                   |
    +---------+        +------+                                                |
    | time:in |·······>| slow |·························+                      |
    +---------+        +------+                         |                      |
         ^                                              |                      |
         |                                              |                      |
         |                                              |                      |
         |                                              |+------+              |
         |                                       +······v| list |^             |
         |                                       |       +------+|             |
         |                                       |               |             |
         |                                       |               |             |
         |                                       |               |             |
         |                                       |               |             |
         |                                       |               |             |
         |                             +--------+|               |     +------+|
         |                             | clocks |v               +·····| fast |<··+
         |                             +--------+                      +------+   |
         |                                                                        |
         |                                                                        |
         +·                                                                       |
      +------+                          +------+                                  |+---------+
      | 1800 |                          | 1000 |··································>| time:in |
      +------+                          +------+                                   +---------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "7d48d4d6-745c-3d91-a553-b58fc8f58ddc"}], timestamp: 8]
let's all love lain
 [source: clock-1, timestamp: 1, premises: clock-1-enabled]
let's all love lain
 [source: clock-2, timestamp: 1, premises: clock-2-enabled]
```

</details>

## Bounded sample window

[`sample-window.lain`](sample-window.lain) · `lain run examples/sample-window.lain`

<details>
<summary>Full CLI output</summary>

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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "122218e6-079c-310a-abcf-8199d512ec3d"}], timestamp: 5]
["sample"]
["sample" "sample"]
["sample" "sample" "sample"]
```

</details>

## Live trace history

[`inspection.lain`](inspection.lain) · `lain run examples/inspection.lain`

<details>
<summary>Full CLI output</summary>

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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "c3e2317f-7476-3e5a-99b9-09c3dc4e2c9f"}], timestamp: 6]
let's all love lain
 [source: clock-1, timestamp: 1, premises: clock-1-enabled]
```

</details>

## Missing term of a sum

[`constraints.lain`](constraints.lain) · `lain run examples/constraints.lain`

<details>
<summary>Full CLI output</summary>

```text
3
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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "c3e2317f-7476-3e5a-99b9-09c3dc4e2c9f"}], timestamp: 6]
```

</details>

## Composed stages

[`composition.lain`](composition.lain) · `lain run examples/composition.lain`

<details>
<summary>Full CLI output</summary>

```text
42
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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "c5919060-911b-399a-9d93-f5978504708d"}], timestamp: 7]
```

</details>

## Temperature filter

[`cold-readings.lain`](cold-readings.lain) · `lain run examples/cold-readings.lain`

<details>
<summary>Full CLI output</summary>

```text
-4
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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "c5919060-911b-399a-9d93-f5978504708d"}], timestamp: 7]
```

</details>

## Expression forms

[`guide/expressions.lain`](guide/expressions.lain) · `lain run examples/guide/expressions.lain`

<details>
<summary>Full CLI output</summary>

```text
5
8
7
:freezing
available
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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "7ea60d51-ec7e-3b1d-a758-170a0e757af3"}], timestamp: 12]
```

</details>

## A lazy Fibonacci list

[`guide/lazy-fibonacci.lain`](guide/lazy-fibonacci.lain) · `lain run examples/guide/lazy-fibonacci.lain`

<details>
<summary>Full CLI output</summary>

```text
0
1
0 1 1 2 3
0 1 1 2 3 5 8 13
0 1 1
                                  +------------+                      +---+                                           +-----+
                                  | console:ou |                +·····| 0 |                                     +····>| car |
                                  |     t      |                |     +---+                                     |     +-----+
                                  +------------+                |                                               |        ·+
                                         ^                      |                                               |         |
                                         |                      |                                               |         |
                                         |                      |                                               |         |
                                         |         +-----------+|                           +---+               |         |
                                         |         | fibonacci |<···························| 1 |               |         |
                                         |         +-----------+                            +---+               |         |
                                         |               |                                                      |         |
                                         |               |                                                      |         |
                                         |               |                                                      |         |
    +---+                         +------------+         |                                               +-----+|         |
    | 8 |························>| show-first |<··+     |     +········································>| cdr ||         |
    +---+                         +------------+   |     |     |                                         +-----+          |
                                                   |     |     |                                                          |
                                                   |     |     |                                                          |
                                                   |     |     |                                                          |
                                                   |     |     |                                                          |
                                                   |     |     |                                                          |
                                                   |     |     |                                                          |
                                                   |     v     |                                                          v
                                                   |+---------+|              +-----+                              +------------+
                               +···················+| numbers |+·············>| car |··+                           | console:ou |
                               |                    +---------+               +-----+  |                           |     t      |
                               |                         |                             |                           +------------+
                               |                         |                             |
                               |                         |                             |
                               |                         |                             |
                               |                         |                             |
                               |                         +>                            |
                 +------------+|                   +------------+                      |
              +··| show-first |v                  || show-first |^                     |
              |  +------------+                   |+------------+|                     |
              |         ^                         |              |                     |
              |         |                         |              |                     |
              |         |                         |              |                     |
              |         |                         |              |                     |
              |        ·+                         |              |                     |
+------------+|      +---+                        |              |                     |+------------+
| console:ou ||      | 5 |                        |              |                     || console:ou |
|     t      |v      +---+                        |              |                     v|     t      |
+------------+                                    |              |                      +------------+
                                                  |              |
                                                  |              |
                                                  |              |
                                  +------------+  |              |                          +---+
                                  | console:ou |  |              +··························| 3 |
                                  |     t      |<·+                                         +---+
                                  +------------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "93ef90d5-55a1-33d3-b431-62fb528f217c"}], timestamp: 11]
```

</details>

## Sibling calls and lexical scope

[`guide/lexical-scope.lain`](guide/lexical-scope.lain) · `lain run examples/guide/lexical-scope.lain`

<details>
<summary>Full CLI output</summary>

```text
6
12
34
                                                                     +------------+
                                                                     | console:ou |
                                                                  +·>|     t      |
                                                                  |  +------------+
                                                                  |
                                                                  |
                                                                  |
                                                     +-----------+|
                                             +······>| add-later ||
                                             |       +-----------+
                                             |
                                             |
                                             |
                                        +---+|
                                       || x |+·······+
                                       |+---+        |
                                       |             |
                                       |             |
                                       |             |
+------------+   +-----------+         |             |
| console:ou |+··| add-eight |<········+             |
|     t      |v  +-----------+                       |
+------------+                                       |
                                                     |
                                                     |
                                                     |
                                                     |+---------+
                                                     v| add-two |
                                                     |+---------+
                                                     |
                                                     |
                                                     |
                                    +------------+   |
                                    | console:ou |   |
                                    |     t      |<··+
                                    +------------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "7ea60d51-ec7e-3b1d-a758-170a0e757af3"}], timestamp: 12]
```

</details>

## The missing Fibonacci number

[`guide/fibonacci.lain`](guide/fibonacci.lain) · `lain run examples/guide/fibonacci.lain`

<details>
<summary>Full CLI output</summary>

```text
0
34
                                      +----+
                                     || 10 |
                                     |+----+
                                     |
                                     |
                                     |
                        +-----+      |
                        | fib |<·····+
                        +-----+
                           |
                           |
                           |
                           |
                           |
                           +>
+---+      +-----+   +------------+
| 8 |·····>| fib |··+| constraint |
+---+      +-----+  v|     :+     |
                     +------------+
                            ^
                            |
                           ·+
                       +-------+
                       | ninth |··············+
                       +-------+              |
                                              |
                                              |
                                              |
                                              |+------------+
                                              || console:ou |
                                              v|     t      |
                                               +------------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "152c3c03-2d17-3e3f-8728-e4e75682a094"}], timestamp: 10]
```

</details>

## Tail-position recursion

[`guide/recursion.lain`](guide/recursion.lain) · `lain run examples/guide/recursion.lain`

<details>
<summary>Full CLI output</summary>

```text
15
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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "c3e2317f-7476-3e5a-99b9-09c3dc4e2c9f"}], timestamp: 6]
```

</details>

## Multidirectional sum

[`guide/relations.lain`](guide/relations.lain) · `lain run examples/guide/relations.lain`

<details>
<summary>Full CLI output</summary>

```text
3
5
2
9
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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "ab7b9629-f688-3c84-b79b-3747951d90c8"}], timestamp: 13]
```

</details>

## Live structure fields

[`guide/structure.lain`](guide/structure.lain) · `lain run examples/guide/structure.lain`

<details>
<summary>Full CLI output</summary>

```text
-4
12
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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "7d48d4d6-745c-3d91-a553-b58fc8f58ddc"}], timestamp: 8]
```

</details>

## Connecting two structs

[`guide/struct-links.lain`](guide/struct-links.lain) · `lain run examples/guide/struct-links.lain`

<details>
<summary>Full CLI output</summary>

```text
12
celsius
east
                                                     +-------+    +------+    +------------+
                                                     | 'unit |···>| slot |···+| console:ou |
                                                     +-------+   |+------+   v|     t      |
                                                                 |            +------------+
                                                                 |
                                                                 |
                                                                 |
+------------+                       +------+                    |
| console:ou |+·····················^| slot |                    |
|     t      |v                     |+------+                    |
+------------+                      |    ^                       |
                                    |    |                       |
                                    |    |                       |
                                    |    |                       |
                                    |    |                       |
                                    |    +·······················+
 +----------+                       |+------+                                                                  +----------+
 | 'station |·······················+| east |<··················+                                              | 'celsius |
 +----------+                       |+------+                   |                                              +----------+
                                    |    ^                      |                                                    |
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
                 +------------+     |+------+                   |+--------+                                |  +------------+|
                 | 'temperatu |     ^| slot |                   ^| struct |^                               |  | 'temperatu ||
                 |     re     |·····++------+                   |+--------+|                               |  |     re     ||
                 +------------+          |                      |          |                               |  +------------+|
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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "373e1a8d-3905-311a-bcb1-c8442eda493e"}], timestamp: 9]
```

</details>

## Explicit propagators

[`guide/propagators.lain`](guide/propagators.lain) · `lain run examples/guide/propagators.lain`

<details>
<summary>Full CLI output</summary>

```text
7
12
                                                  +------------+   +-------+     +---+                     +------------+
                                                  | rest-readi |  ^| p:car |····>| + |<···················+| console:ou |
                                              +···|    ngs     |··++-------+     +---++···················>|     t      |
                                              |   +------------+                                          |+------------+
                                              |                                                           |
                                              |                                                           |
                                              |                                                           |
                                              |                                                           |
                                              |                                                           |
                                              |                                                           |
                                              |                                                           |
          +------+                   +-------+|                                                           |
          | cell |····+              | p:cdr |v                                                           |
          +------+    |              +-------+                                                            |
                      |                  |                                                                |
                      |                  |                                                                |
                      |                  |                                                                |
                      |+--------+        |                                                                |
                      v| p:cons |··+     |                                                                |
                      |+--------+  |     |                                                                |
                      |            |     |                                                                |
                      |            |     |                                                                |
                      |            |     |                                                                |
                      |            |     |                                                                |
                      |            |     v                                                                |
+---+                 |            |+---------+                    +-------+                              |+------------+
| 7 |·················+            v| samples |<···················| p:car |^                             || first-read |
+---+                               +---------+                    +-------++·····························+|    ing     |
                                         |                                                                 +------------+
                                         |
                                         |
                                         |
                                         |
                                         v
                                    +--------+
                    +··············>| p:slot |····+
                    |               +--------+    |
                    |                             |
                    |                             |
                    |                             |
                    |                             |
                    |                             |
        +----------+|                             |+---------+                 +--------+
        | 'samples ||                             v| station |················>| p:slot |^
        +----------+                               +---------+                |+--------+|
                                                        <+                    |          |
                                                         |                    |          |
                                                         |                    |          |
                                                         |                    |          |
                                                         |                    |          |
                                                    +--------+                |          |
                                                   ^| struct |                |          |
                                                   |+--------+                |          |
                                                   |    +>                    |          |
                                                   |    |                     |          |
                                                   |    |                     |          |
                       +-------+                   |    |                     |+-------+ |  +----------+
                       | 'name |···················+    |                     v| p:car ||+··| 'samples |
                       +-------+                        |                      +-------+|   +----------+
                                                        |                               |
                                                        |                               |
                                                        |                               |
                                                    +-------+                           |                  +------------+
                                                    | 'west |                           |                  | console:ou |
                                                    +-------+                           +·················>|     t      |
                                                                                                           +------------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "152c3c03-2d17-3e3f-8728-e4e75682a094"}], timestamp: 10]
```

</details>

## Rooted inspection

[`guide/inspection.lain`](guide/inspection.lain) · `lain run examples/guide/inspection.lain`

<details>
<summary>Full CLI output</summary>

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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "cb0fb72a-c5f3-30fa-aaf3-b882328a3ef8"}], timestamp: 6]
```

</details>

## Explicit source and visualizer imports

[`guide/import/main.lain`](guide/import/main.lain) · `lain run examples/guide/import/main.lain`

<details>
<summary>Full CLI output</summary>

```text
42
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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "373e1a8d-3905-311a-bcb1-c8442eda493e"}], timestamp: 9]
```

</details>

## Conditional source import

[`guide/import/lazy.lain`](guide/import/lazy.lain) · `lain run examples/guide/import/lazy.lain`

<details>
<summary>Full CLI output</summary>

```text
42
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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "152c3c03-2d17-3e3f-8728-e4e75682a094"}], timestamp: 10]
```

</details>

## Live project heartbeat

[`live-project/main.lain`](live-project/main.lain) · `lain run examples/live-project/main.lain`

<details>
<summary>Full CLI output</summary>

```text
                             +------+
                             | 1000 |
                             +------+
                                 |
                                 |
                                <+
      +-----------+        +---------+
      | heartbeat |<·······| time:in |
      +-----------+        +---------+
            |
            |
            |
            |
            |
            +>
      +------------+      +------------+
      | console:ec |      | "heartbeat |
      |     ho     |<·····|     "      |
      +------------+      +------------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "c3e2317f-7476-3e5a-99b9-09c3dc4e2c9f"}], timestamp: 6]
heartbeat
 [source: clock-1, timestamp: 1, premises: clock-1-enabled]
```

</details>

## Source added in a live session

[`live-project/alerts.lain`](live-project/alerts.lain) · `lain run examples/live-project/alerts.lain`

<details>
<summary>Full CLI output</summary>

```text
 +------+
 | 1000 |
 +------+
     |
     |
     v
+---------+                                                     +------------+
| time:in |··+                                                  | console:ou |
+---------+  |                                                  |     t      |^
             |                                                  +------------+|
             |                                                                |
             |                                                                |
             |                                                                |
             |                                                                |  +-------+
             |                                                                +·^| alert |
             |                                                                  |+-------+
             |                                                                  |
             |                                                                  |
             |                                                                  |
             |+-----------+                                                     |
             v| heartbeat |···················+                                 |
              +-----------+                   |                                 |
                                              |                                 |
                                              |                                 |
                                              |                                 |
                                              |+------------+                   |
                                              || event:subs |                   |
                                            +·>|   titute   |···················+
                                            |  +------------+
                                            |
                                            |
                                            |
                              +------------+|
                              |   "live    ||
                              |  session   ||
                              | extended"  |
                              +------------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "c5919060-911b-399a-9d93-f5978504708d"}], timestamp: 7]
live session extended
 [source: clock-1, timestamp: 1, premises: clock-1-enabled]
```

</details>

## Premise-supported alternatives

[`reference/alternatives.lain`](reference/alternatives.lain) · `lain run examples/reference/alternatives.lain`

<details>
<summary>Full CLI output</summary>

```text
revised estimate accepted
                              +---+                         +------------+                                +------------+
                              | 0 ||                        | 'revised-r |                                | console:ou |
                              +---+|                     +··|   eading   |                               ^|     t      |
                                   |                     |  +------------+                               |+------------+
                                   |                     |                                               |       ^
                                   |                     |                                               |       |
                                   |                     |                                               |       |
                                   |                     |                   +----+                      |       |
                                   |                     |                  || 20 |                      |       |
                                   |                     |                  |+----+                      |       |
                                   |                     |                  |                            |       |
                                   |                     |                  |                            |       |
                                   |                     |                  |                            |       |
                                   |                     |                  |                            |       |
                                   |                     |                  |                            |       |
+------------+                     |       +------------+|                  |                            |+------------+
| 'early-rea |   +----+            |       | premise-in ||                  |                            ||  "revised  |
|    ding    ||  | 10 ||           +······>|    put     |v··················+                            ||  estimate  |
+------------+|  +----+|                   +------------+                                                || accepted"  |
              |        |                          |                                                      |+------------+
              |        |                          |                                                      |
              |        |                          |                                                      |
              |        |                          |                                                      |
              |        |                          |                                                      |
              |        |                         <+                                                      |
              |        |  +------------+    +---------+      +----------+                                |
              |        |  | premise-in |+··^| reading |·····>| estimate |···+                            |
              +········+·>|    put     |+··++---------+      +----------+   |                            |
                         |+------------+|                                   |                            |
                         |              |                                   |                            |
                         |              |                                   |                            |
                         |              |                                   |                            |
                         |              |                                   |                            |
                         |              |                                   |                            |
                         |+------------+|                                   |+---+    +------------+     |
                         || premise-re ||                                   v| = |···>| when ready |·····+
                         ||   tract    |<·····+                              +---+    +------------+
                         |+------------+      |                                <+
                         |       ^            |                                 |
                         |       |            |                                 |
                         |       |            |                                 |
                         |+------------+      |                                 |
                         || 'early-rea |      |                                 |
                         ||    ding    |      |                                 |
                         |+------------+      |                                 |
                         |                    |                                 |
                         |                    |                                 |
                         |                    |                                 |
                 +---+   |                    |+---+                         +----+
                 | 0 |···+                    || 1 |                         | 20 |
                 +---+                         +---+                         +----+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "122218e6-079c-310a-abcf-8199d512ec3d"}], timestamp: 5]
```

</details>

## Variable-arity fare

[`reference/fare.lain`](reference/fare.lain) · `lain run examples/reference/fare.lain`

<details>
<summary>Full CLI output</summary>

```text
10
19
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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "c5919060-911b-399a-9d93-f5978504708d"}], timestamp: 7]
```

</details>

## Retained graph frame

[`reference/trace-snapshot.lain`](reference/trace-snapshot.lain) · `lain run examples/reference/trace-snapshot.lain`

<details>
<summary>Full CLI output</summary>

```text
42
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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "e0b60e36-10e9-35e6-9bf0-fe08ee374627"}], timestamp: 9]
```

</details>

## Water-tank fields

[`reference/water-tank.lain`](reference/water-tank.lain) · `lain run examples/reference/water-tank.lain`

<details>
<summary>Full CLI output</summary>

```text
30 litres used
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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "c5919060-911b-399a-9d93-f5978504708d"}], timestamp: 7]
```

</details>

## World records and vectors

[`worlds/data.lain`](worlds/data.lain) · `lain run examples/worlds/data.lain`

<details>
<summary>Full CLI output</summary>

```text
7
2
                                                  +---+                           +--------+
                                           +······| 7 |                     +·····| 'value |
                                           |      +---+                     |     +--------+
                                           |                                |
                                           |                                |
                                           |                                |
+-------+     +-------+      +------------+|                                |
| 'east ||    | 'west ||     | reading-fa ||                                |
+-------+|    +-------++····>|     ct     |v·+                              |
         |                   +------------+  |                              |
         |                                   |                              |
         |                                   |                              |
         |                                   |                              |
         |                                   |                  +----------+|                    +------------+
         |                                   |                  | data:get |<··+                 | console:ou |
         |                                   |                  +----------++··+················>|     t      |
         |                                   |                                 |                 +------------+
         |                                   |                                 |
         |                                   |                                 |
         |                                   |                                 |
         |                                   |                                 |
         |                                   |                                 |
  +---+  |  +------------+                   |+------------+                   |+------------+
  | 5 |··+·+| reading-fa |                   || data:vecto |                   || first-repo |
  +---+  +·>|     ct     |···················>|     r      |                   ^|     rt     |
            +------------+                    +------------+                   |+------------+
                                                     |                         |
                                                     |                         |
                                                     |                         |
                                                     |                         |
                                                     |                         |
                                                     |         +------------+  |
                                                     |        ^| data:first |··+
                                                     |        |+------------+
                                                     |        |
                                                     |        |
                                                    <+        |
                                               +---------+    |                 +------------+   +------------+
                                               | reports |+···+                ^| data:count ||  | console:ou |
                                               +---------++····················++------------++·>|     t      |
                                                                                                 +------------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "7c450b07-dfb6-3a2b-a7a6-010106f53bf5"}], timestamp: 35]
```

</details>

## World branches and replay

[`worlds/branch.lain`](worlds/branch.lain) · `lain run examples/worlds/branch.lain`

<details>
<summary>Full CLI output</summary>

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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "56f9f22f-77af-3059-9365-27fb54577470"}], timestamp: 33]
[11 8 11 :pending 2]
```

</details>

## World source rewriting

[`worlds/rewrite.lain`](worlds/rewrite.lain) · `lain run examples/worlds/rewrite.lain`

<details>
<summary>Full CLI output</summary>

```text
                                                   +------------+       +------------+
                                                   |    "(-     |       | "candidate |
                                                   |  baseline  ||      |     "      |··+
                                                   |    2)"     ||      +------------+  |
                                                   +------------+|                      |
                                                                 |                      |
                                                                 |                      |
                                                                 |                      |
                 +------------+                                  |                      |                 +------------+
                 |    "(+     |                                  |                      |                 | "candidate |
                 |  baseline  |··+                               |                      |                 |     "      ||
                 |    1)"     |  |                               |                      |                 +------------+|
                 +------------+  |                               |                      |                               |
                                 |                               |                      |                               |
                                 |                               |                      |                               |
                                 |                               |                      |                               |
                                 |                               |                      |                               |
                                 |                               |                      |                               |
+------------+                   |+------------+   +------------+|                      |+------------+   +-----------+ |
| "candidate |                   || world:defi |   | parent-wor |+······················+| world:rewr |+·>| alternate | |
|     "      |···················>|     ne     |··>|     ld     |·······················>|    ite     ||  +-----------+ |
+------------+                    +------------+   +------------+                        +------------+         |       |
                                         ^                |                                                     |       |
                                         |                |                                                     |       |
                                         |                |                                                     |       |
                                         |                |                                                     |       |
                                         |                v                                                     +>      |
                                         |         +------------+                                         +------------+|                +------------+
                                         |         | world:eval |                                         | world:eval ||                | console:ou |
                                         |        ^|    uate    |······+              +···················|    uate    |v               ^|     t      |
                                         |        |+------------+      |              |                   +------------+                |+------------+
                                         |        |                    |              |                                                 |
                                         |        |                    |              |                                                 |
                                         |        |                    |              |                                                 |
                                         |        |                    |              |                                                 |
                                         |        |                    |              |                                                 |
                                     +------+     |+------------+      |+------------+|                                                 |
              +·····················>| root |·····+| world:eval |      || data:vecto ||                                                 |
              |                      +------+     v|    uate    |^·····v|     r      |v···································+             |
              |                                   |+------------+|      +------------+                                    |             |
              |                                   |              |                                                        |             |
              |                                   |              |                                                        |             |
              |                                   |              |                                                        |             |
              |                                   |              |                                                        |             |
              |                                   |              |                                                        |             |
              |                                   |+------------+|                                                        |+---------+  |
              |                                   || "candidate ||                                                        v| summary |··+
              |                                   ||     "      ||                                                         +---------+
              |                                    +------------+|
              |                                                  |
              |                                                  |
              |                                                  |
+------------+|                                    +------------+|
| world:curr ||                                    | "baseline" ||
|    ent     ||                                    +------------+
+------------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "e71f0869-94ca-3c8e-ab3c-11fe810b3158"}], timestamp: 36]
[11 8 10]
```

</details>

## Project extension output

[`../templates/session-extension/main.lain`](../templates/session-extension/main.lain) · `lain run templates/session-extension/main.lain`

<details>
<summary>Full CLI output</summary>

```text
hello from the project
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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "c5919060-911b-399a-9d93-f5978504708d"}], timestamp: 7]
```

</details>

## Snapshot reflection

[`guide/reflection/main.lain`](guide/reflection/main.lain) · `lain run examples/guide/reflection/main.lain`

<details>
<summary>Full CLI output</summary>

```text
:propagator -> :cell, reciprocal: true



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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "882c60c8-5873-3aee-bf6f-e75ac196e664"}], timestamp: 34]
```

</details>

## Late-bound call

[`guide/late-binding.lain`](guide/late-binding.lain) · `lain run examples/guide/late-binding.lain`

<details>
<summary>Full CLI output</summary>

```text
42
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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "c3e2317f-7476-3e5a-99b9-09c3dc4e2c9f"}], timestamp: 6]
```

</details>

## Lazy function binding

[`guide/lazy-binding.lain`](guide/lazy-binding.lain) · `lain run examples/guide/lazy-binding.lain`

<details>
<summary>Full CLI output</summary>

```text
42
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
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "7d48d4d6-745c-3d91-a553-b58fc8f58ddc"}], timestamp: 8]
```

</details>

## Bidirectional truth maintenance

[`guide/bidirectional-ttms.lain`](guide/bidirectional-ttms.lain) · `lain run examples/guide/bidirectional-ttms.lain`

<details>
<summary>Full CLI output</summary>

```text
20
 [premises: west-reading@3]
25
 [premises: east-reading@7]
25
 [premises: east-reading@7]
                        +----+                                              +------------+   +------------+
                        | 20 |········+                                     | console:ou |   | 'east-read |
                        +----+        |                               +····>|     t      |   |    ing     ||
                                      |                               |     +------------+   +------------+|
                                      |                               |                                    |
                                      |                               |                                    |
                                      |                               |                                    |
+------------+          +---+         |                               |                                    |      +---+
| 'west-read |          | 3 |········+|                               |                                    |      | 7 |
|    ing     ||         +---+        ||                               |                                    |      +---+
+------------+|                      ||                               |                                    |        |
              |                      ||                               |                                    |        |
              |                      ||                               |                                    |        |
              |                      ||                               |                                    |        |
              |                      ||                               |                                    |        |
              |                      ||                               |                                    |        |
              |                      ||+------------+         +------+|        +------+                    |        |
              |                      ||| premise-in |+·······^| east |<········| port |                    |        |
              +······················+>|    put     ||       |+------+         +------+                    |        |
                                       +------------+|       |    <········································+·+      |
                                              |      |       |                                             | |      |
                                              |      |       |                                             | |      |
                                              |      |       |                                             | |      |
                                              |      |       |                                             | |      |
                                              |      |       |                                             | |      |
                                              |      |       |                                             | |      |
                                              |      |       |                                             | |      |
                                              |      |       |                                             | |      |
                                              <······+       |                                             | |      +>
                                          +------+           |                                   +----+    | |+------------+
                                  +······>| west |+··········+                                   | 25 ||   | || premise-in |
                                  |       +------+|                                              +----++···+·>|    put     |
                                  |           ^   |                                                           +------------+
                                  |           |   |
                                  |           |   |
                                  |           |   |
                                  |           |   |
                                  |           |   |
                    +------------+|           |   |        +------------+
                    | premise-re ||           |   |        | console:ou |
                   ^|   tract    ||           |   +·······>|     t      |
                   |+------------+            |            +------------+
                   |       ^                  |
                   |       |                  |
                   |       |                  |
    +---+          |       |              +------+
    | 4 |··········+       |              | port |
    +---+                  |              +------+
                           |
                           |
                           |
                    +------------+
                    | 'west-read |
                    |    ing     |
                    +------------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "93ef90d5-55a1-33d3-b431-62fb528f217c"}], timestamp: 11]
```

</details>

## An unfinished list

[`guide/partial-sum.lain`](guide/partial-sum.lain) · `lain run examples/guide/partial-sum.lain`

<details>
<summary>Full CLI output</summary>

```text
7
12
                                   +---+                                              +-------+      +----------+
                          +········| 7 |                                              | 'east | +····| 'station |
                          |        +---+                                              +-------+ |    +----------+
                          |                                                               |     |
                          |                                                               |     |
                          |                                                               |     |
                 +-------+|                                                               |     |                   +--------+
                 | 'west ||                                                               |     |                  || 'value |
                 +-------+|                                                               |     |                  |+--------+
                     |    |                                                               |     |                  |
                     |    |                                                               |     |                  |
                     |    |                                                               |     |                  |
                     |    |                                                               |     |                  |
                     |    |                                                               +<····+··················+
+----------+         |    |                                                           +--------+|
| 'station ||        |    |                                                           | struct |v···················+
+----------+|        |    |                                                           +--------+|                   |
            |        |    |                                                                     |                   |
            |        |    |                                                                     |                   |
            |        |    |                                                                     |                   |
            |        |    |                                                                     |                   |
            |        |    |                                                                     |                   |
            |        |    |                                                                     |                   |
            |        v    |                                                                     |                   |
 +--------+ |   +--------+|     +---------+                                                     |                   | +---+
 | 'value |·+··>| struct |v····>| reading |·········+                                           +···················+·| 5 |
 +--------+     +--------+      +---------+         |                                                               | +---+
                                                    |                                                               |
                                                    |                                                               |
                                                    |                                                               |
                                                    |                                                               |
                                                    |                                                               |
                                                    |+------+           +------+                                    |+------+
                                                    v| cons |<··········| more |<···································v| list |
                                                     +------+           +------+                                     +------+
                                                         |
                                                         |
                                                         |
                                                         |
                                                         v
                                                   +----------+
                            +·····················+| readings |
                            |                     |+----------+
                            |                     |
                            |                     |
                            |                     |
                   +---+    |  +------------+     |
                   | 0 |    |  | console:ou |     |
                   +---+    | ^|     t      |     |
                     |      | |+------------+     |
                     |      | |                   |
                     |      | |                   |
                     |      | |                   |
                     |      | |                   |
                     v      | |                   |
               +-----------+| |                   |    +---+
               | sum-first |v·+                   |    | 1 |
               +-----------+|                     |    +---+
                            |                     |      |
                            |                     |      |
                            |                     |      v      +··························
                            |      +---+          |+-----------+|    +------------+     +---+
                            +······| 2 |          v| sum-first |v···+| console:ou |     | 0 |
                                   +---+           +-----------+    v|     t      |     +---+
                                                                     +------------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "373e1a8d-3905-311a-bcb1-c8442eda493e"}], timestamp: 9]
```

</details>

## Choosing a source file

[`file-premises/main.lain`](file-premises/main.lain) · `lain run examples/file-premises/main.lain`

<details>
<summary>Full CLI output</summary>

```text
shift=one | [false] expected true
[[shift ten 1]]
                                                                       +------------+        +------+
                                                                       |  network   |       || 'ten |
                                                                    +··|    [x]     |       |+------+
                                                                    |  +------------+       |
                                                                    |                       |
                                                                    |                       |
                                                                    |                       |
                                                                    |                       |
                                                              <·····+·······················+
                    +------------+                      +----------+|
                    | console:ou |                      | hypo-net |v···+
                    |     t      |                      +----------+    |
                    +------------+                                      |
                           ^                                            |
                           |                                            |
                           |                                            |
+-----------+          +------+                                         |                                    +------+
| 'premises |·········>| slot |                                         |                                   || 'one |
+-----------+          +------+                                         |                                   |+------+
                           ^                                            |                                   |
                           |                                            |                                   |
                           |                                            |                                   |
                           |                                            |                                   |
                           |                                            |                                   |
                           |                                            |+-------+         +----------+     |
                           |                                            || shift |········>| hypo-net |<····+
                           |                                             +-------+         +----------+|
                           |                                                 ·+                        |
                           |                                                  |                        |
                           |                                                  |                        |
                           |                                                  |                        |
                           |                                                  v                        |
                      +--------+                                       +------------+                  |  +------------+
                      | report |^·····+                                | ddb:choice |                  |  |  network   |
                      +--------+|     |                                +------------+                  +··|    [x]     |
                                |     |                                       |                           +------------+
                                |     |                                       |
                                |     |                                       |
                                |     |                                      <+
                                |     |+-----------+                    +---------+
                                +·····+| ddb:solve |<····+        +·····| accepts |
                                      |+-----------+     |        |     +---------+
                                      |                  |        |
                                      |                  |        |
                                      |                  |        |
                                      |                  |        |
                                      |                  |        |
+------------+                        |+------------+    |+------+|
| console:ou |                        || ddb:explai |    || goal |v
|     t      |<·······················v|     n      |     +------+
+------------+                         +------------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "a1bce205-6831-3e3f-a61a-07b32b57b15d"}], timestamp: 58]
```

</details>

## Conditional TTMS inputs

[`guide/ttms-input.lain`](guide/ttms-input.lain) · `lain run examples/guide/ttms-input.lain`

<details>
<summary>Full CLI output</summary>

```text
5
 [dependencies: a@1, b@1]
10
 [dependencies: a@1, b@1]
20
 [dependencies: a@2, b@1]
8
 [dependencies: a@2, b@1]
15
 [dependencies: a@2, b@2]
8
 [dependencies: a@2, b@2]
9
 [dependencies: a@2, b@3]
10
 [dependencies: a@2, b@3]
8
 [dependencies: a@2, b@4]
20
 [dependencies: a@2, b@4]
7
 [dependencies: a@3, b@4]
10
 [dependencies: a@3, b@4]
    +---------+
    | largest |
    +---------+
         ·+
          |
          v
   +------------+
   | console:ou |
   |     t      |
   +------------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "c7c18d6c-4858-36e1-b9ba-85ca7e4ca3cb"}], timestamp: 16]
```

</details>

## Triggered reducer

[`guide/ttms-counter.lain`](guide/ttms-counter.lain) · `lain run examples/guide/ttms-counter.lain`

<details>
<summary>Full CLI output</summary>

```text
1
 [source: counter, timestamp: 7]
2
 [dependencies: counter@7]
7
 [source: counter, timestamp: 8]
14
 [dependencies: counter@8]
26
 [dependencies: counter@9]
13
 [source: counter, timestamp: 9]
18
 [dependencies: counter@10]
9
 [source: counter, timestamp: 10]
+-----------+   +---+        +---+                 +---+         +---+
| ttms:send |^··| 1 |        | 3 |············+    | 2 |         | 1 ||
+-----------+|  +---+        +---+            |    +---+         +---+|
   +··>      |                                |      |                |
   |         |                                |      |                |
   |         |                                |      |                |
   |         |                                |      |                |
   |         |                                |      |                |
   |         |  +---+                         |      |                |                      +---+                                        +---+
   |         |  | 3 |···+                     |      |                |               +······| 3 |                                        | 1 |
   |         |  +---+   |                     |      |                |               |      +---+                                        +---+
   |         |          |                     |      |                |               |                                                     |
   |         |          |                     |      |                |               |                                                     |
   |         |          |      ···············+······v················+·+             |                                                     |
   |         |          | +---------++········++-----------+          | |+-----------+|                                                     |
   |         +··········+·| reading |++·······v| ttms:send |          +·>| ttms:send |v                                                     |
   |                    | +---------+ |       |+-----------+             +-----------+                                                      |
   |                    |      <······+·······+·+                                                                                           |
   |                    |      |      |       | |                                                                                           |
   |                    |      |      |       | |                                                                                           |
   |                    |      |      |       | |                                                                                           |
   |                    |      v      |       | |                                                                                           v
   |+---+               |+-----------+|       | |+------+                                                                             +-----------+        +---+
   || 2 |···············v| ttms:send ||       | || port |                                                                            || ttms:init |<·······| 7 |
   |+---+                +-----------+|       |  +------+                                                                            |+-----------+        +---+
   |                                  |       |                                                                                      |
   |                                  |       |                                                                                      |
   |                                  |       |                                                                                      |
   |                                  |       |                                                                                      |
   |                                  |       |                                                                                      |
   |                                  |       |                                                                                      |
   |                                  |       |                                                                                      |
   |                                  |       |                                                                                      |
   |                                  |       |                                                                                      |
   |+---+                             |       |                              +---+                        +---------+                |
   || 3 |                             |       +·····························>| * |······+                || counter |<···············+
    +---+                             |                                      +---+      |                |+---------++································+
                                      |                                        ^        |                |           |                                |
                                      |                                        |        |                |           |                                |
                                      |                                        |        |                |           |                                |
                                      |                                        |        |                |           |                                |
                                      |                                        |        |                |           |                                |
                                      |                                        |        |                |           |                                |
                                      |                                        |        |                |           |                                |
                                      |        +-----------+                 +---+      |+-----------+   |           |     +---+                      |    +---+
                                      +·······>| ttms:send |                 | 2 |      v| ttms:scan |<··+           +····>| * |<·····················+····| 2 |
                                              |+-----------+                 +---+       +-----------+                     +---+                      |    +---+
                                              |      ^                                         <+                            |                        |
                                              |      |                                          |                            |                        |
                                              |      |                                          |                            |                        |
                                              |      |                                          |                            |                        |
                                              |      |                                          |                            |                        |
                +----+                        |      |                                   +------------+                      |                        |
                | -2 |························+      |                                   | accumulate |                      |                        |
                +----+                               |                                   +------------+                      |                        |
                                                     |                                                                       |                        |
                                                     |                                                                       |                        |
                                                     |                                                                       v                        |
                                                   +---+                                                                +---------+                   |+------------+
                                                   | 3 |                                                                | doubled |··+                || console:ou |
                                                   +---+                                                                +---------+  |                v|     t      |
                                                                                                                                     |                 +------------+
                                                                                                                                     |
                                                                                                                                     |
                                                                                                                                     |
                                                                                                                                     |+------------+
                                                                                                                                     || console:ou |
                                                                                                                                     v|     t      |
                                                                                                                                      +------------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "6d715777-6915-3b65-9114-a67c89ffa213"}], timestamp: 17]
```

</details>

## Network messages

[`guide/ttms-commands.lain`](guide/ttms-commands.lain) · `lain run examples/guide/ttms-commands.lain`

<details>
<summary>Full CLI output</summary>

```text
1
 [source: counter, timestamp: 0]
2
 [source: counter, timestamp: 1]
4
 [source: counter, timestamp: 2]
5
 [source: counter, timestamp: 3]
6
 [source: counter, timestamp: 4]
                                      +---+                             +---+
                                      | 4 ||                           || 1 |
                                      +---+|                           |+---+
                                           |                           |
                                           |                           |
                                           |                           |
+-----------+                              |    +-----------+          |                             +---+
| ttms:send |^·····························+···+| ttms:send |^·········+                          +··| 3 |
+-----------+|                             |   |+-----------++······+                             |  +---+
      ^      |                             |   |             |      |                             |
      |      |                             |   |             |      |                             |
      |      |                             |   |             |      |                             |
      |      |                             |   |             |      |                             |
      |      |                             |   |             |      |                             |
      |      |                             |   |+-----------+|      |+---------+                  |
      |      |                             +···>| ttms:send |<······+| advance |+···+             |
      |      |                                 |+-----------+|       +---------+|   |             |
      |      |                                 |      ^      |                  |   |             |
      |      |                                 |      |      |                  |   |             |
      |      |                                 |      |      |                  |   |             |
      |      |                                 |      |      |                  |   |             |
      |      |                                 |      |      |                  |   |             |
      |      |                                 |      |      |                  |   |             |
      |      |                                 |      |      |                  |   |             |
      |      |      +-----------+              |      |      |                  |   |+-----------+|              +---+
      |      |     ^| ttms:send |^·········+   |      |     ++··················+···v| ttms:send |v             || 1 |
      |      |     |+-----------+|         |   |      |     ||                  |    +-----------+              |+---+
      |      |     |             |         |   |      |     ||                  |                               |
      |      |     |             |         |   |      |     ||                  |                               |
      |      |     |             |         |   |      |     ||                  |                               |
      |      |     |             |         |   |      |     ||                  |                               |
      |      |     |             |         |   |      |     ||                  |                               |
      |      |     |             |         |   |      |     ||                  |                               |
      |      |     |             |         |   |      |     ||                  |                               |
      |      |     |             |         |   |      |     ||                  |                               |
      |      |     |             |         |   |      |     ||                  |                               |
    +---+    |     |             |    +---+|   |+----------+||                  +···++-----------+              |
    | 2 |    |     |             +····| 2 |+···^| incoming |++······················v| ttms:send |<·············+
    +---+    |     |                  +---+    |+----------+|                        +-----------+
             |     |                           |            |
             |     |                           |            |
             |     |                           |            |
             |     |                           |            |
             |     |                           |            |
             |     |                           |            |
             |     |                           |            |
             |     |                 +------+  |            |       +-----------+                                +---+
             |     |                 | port |··+            +······^| ttms:scan |^                               | 0 |
             |     |                 +------+                      |+-----------+|                               +---+
             |     |                                               |             |                                 |
             |     |                                               |             |                                 |
             |     |                                               |             |                                 |
             |     |                                               |             |                                 |
             |     |                                               |             |                                 |
+-----------+|     |                                               |             |    +---------+                  |           +---+
| double-it |+·····+                                               |             +···+| counter |^                 |      +····| 1 |
+-----------+                                                      |                 |+---------+|                 |      |    +---+
                                                                   |                 |           |                 |      |
                                                                   |                 |           |                 |      |
                                                                   |                 |           |                 |      |
                    +------------+                                 |                 |           |                 |      |
                    | ttms:apply |                                 |                 |           |                 |      |
                    |   -step    |·································+                 |           |                 |      |
                    +------------+                                                   |           |                 |      |
                                                                                     |           |                 |      |
                                                                                     |           |                 |      |
                                                                                     |           |                 |      |
                                                                                     |           |                 |      |
                                                                                     |           |                 v      |
                                                                    +------------+   |           |           +-----------+|
                                                                    | console:ou |   |           +···········| ttms:init |v
                                                                    |     t      |<··+                       +-----------+
                                                                    +------------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "9ab59324-1e64-3997-9153-a26ddbaaa63d"}], timestamp: 18]
```

</details>

## Composing views

[`reference/compose-views.lain`](reference/compose-views.lain) · `lain run examples/reference/compose-views.lain`

<details>
<summary>Full CLI output</summary>

```text
5
                                   +------+
                                   | west |
                                   +------+
                                       |
                                       |
                                       |
+------------+                         |
| console:ou |                         |
|     t      |^                        |
+------------+|                        |
              |                        |
              |                        |
              |                       <+
              |     +-------+       +---+
              +·····| total |<······| + |
                    +-------+       +---+
                                      ^
                                      |
                                      +·
                                   +------+
                                   | east |
                                   +------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "e0b60e36-10e9-35e6-9bf0-fe08ee374627"}], timestamp: 9]
```

</details>

## Live dashboard

[`reference/live-dashboard.lain`](reference/live-dashboard.lain) · `lain run examples/reference/live-dashboard.lain`

<details>
<summary>Full CLI output</summary>

```text
   +------------+
   | time:forev |
   |     er     |
   +------------+
          |
          |
          v
      +------+
      | beat |
      +------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "3ff26e72-a25b-374f-876a-4ebc2486d78d"}], timestamp: 6]
```

</details>

## Compound dashboard

[`reference/live-compound-dashboard.lain`](reference/live-compound-dashboard.lain) · `lain run examples/reference/live-compound-dashboard.lain`

<details>
<summary>Full CLI output</summary>

```text
                               +----------+                       +--------+
                              || "online" |                       | "live" |
                              |+----------+                       +--------+
                              |                                        |
                              |                                        |
                              |                                        |
                              |                                        |                         +--------+
                              |                                        |   +·····················| "demo" |
                              |                                        |   |                     +--------+
                              |                                        |   |
                              |                                        |   |
                              |                                        |   |
                              |                                        |   |
                              |                                        v   |
+---------+     +--------+    |                 +----------+       +------+|   +------------+
| 'status |··++>| struct |<···+                 | 'reading |      || list |v   | time:forev |
+---------+  || +--------+|                     +----------+      |+------+    |     er     |
             ||           |                           |           |            +------------+
             ||           |                           |           |                  +·
             ||           |                           |           |                  |
             ||           |                           |           |                  |
             ||           |                           |           |                  |
             ||           +···························v           |                  |
             ||                                  +--------++······+                  |
             ||                           +····+>| struct |^···················+     |
             ||                           |    ||+--------+|                   |     |
             ||                           |    ||     ^    |                   |     |
             ||                           |    ||     |    |                   |     |
             ||                           |    ||     |    |                   |     |
             ||                           |    ||     |    |                   |     |
             ||                           |    ||     |    |                   |     |
             ||                           |    ||     |    |                   |     |
             ||                           |    ||     |    |                   |     v
 +-------+   ||+---------+                |    ||     |    |                   |+---------+                       +---+
 | 'name |···++| 'sensor |················+····++     |    |                   || reading |······················>| + |
 +-------+   | +---------+                |    |      |    |                    +---------+                      |+---+
             |                            |    |      |    +···································+                 |  ^
             |                            |    |      |                                        |                 |  |
             |                            |    |      |                                        |                 |  |
             |                            |    |      |                                        |                 |  |
             |                            |    |      |                                        |                 |  |
             |+------------+   +---------+|    |+-----------+                                  |+----------+     |  |
             ||   "Demo    |   | 'labels ||    || 'adjusted |                                  || adjusted |<····+  |
             ||  sensor"   |   +---------+     |+-----------+                                   +----------+        |
              +------------+                   |                                                                    |
                                               |                                                                    |
                                               |                                                                    |
                                               |                                                                    +·
                                               |  +------+                                                        +----+
                                               +·>| beat |                                                        | 10 |
                                                  +------+                                                        +----+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "e0b60e36-10e9-35e6-9bf0-fe08ee374627"}], timestamp: 9]
```

</details>

## Dependency dashboard

[`reference/live-dependency-dashboard.lain`](reference/live-dependency-dashboard.lain) · `lain run examples/reference/live-dependency-dashboard.lain`

<details>
<summary>Full CLI output</summary>

```text
+------+                    +----------+
| both ||                +··| adjusted |
+------+|                |  +----------+
        |                |
        |                |
        |                |
        |                |
        |                |
        |                |
        |  +------------+|
        |  | trace:obse ||
        +·>|  rve-live  |v
          |+------------+
          |
          |
          |
+------+  |                                              +----------+
| cell |<·+                                              | adjusted |
+------+                                                 +----------+
                                                               |
                                                               |
                                                               |
                                              +------+         |
                                              | cell |<····+   |
                                              +------+     |   |
                                                           |   |
                                                           |   |
                                                           |  <+
                               +---+                       |+---+
                               | 2 |·······················>| * |
                               +---+                        +---+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "e0b60e36-10e9-35e6-9bf0-fe08ee374627"}], timestamp: 9]
```

</details>

## Upstream hypotheses

[`hypotheses/upstream.lain`](hypotheses/upstream.lain) · `lain run examples/hypotheses/upstream.lain`

<details>
<summary>Full CLI output</summary>

```text
41
[[a plus-ten 1] [b triple 1] [c minus-four 1]]
                                           +-----------+   +------+   +------------+
                                           | 'premises |··>| slot |··+| console:ou |
                                           +-----------+  |+------+  v|     t      |
                                                          |           +------------+
                                                          |
                                                          |
                                                          |
+------------+                                            |
| console:ou |                                            |
|     t      |                                            |
+------------+                                            |
       ^                                                  |
       |                                                  |
       |                                                  |
   +------+                 +--------+                    |
   | slot |<················| report |^···················+
   +------+                 +--------+|
       ^                              |
       |                              |
       |                              |
       |                              |
       |                              |
  +--------+                          |    +-----------+
  | 'value |                          +···^| ddb:solve |
  +--------+                              |+-----------+
                                          |
                                          |
                                          |
                                          |    +---+
                                   +······+···>| b |························+
                                   |      |    +---+                        |
                                   |      |                                 |
                                   |      |                                 |
                                   |      |                                 v
                                   |      | +--------+                    +---+
                                   |      +·| result |<···················| c |
                                   |        +--------+                    +---+
                                   |             ^
                                   |             |
                                   |             v
                 +---+        +---+|         +------+
                 | 5 |·······>| a ||         | cell |
                 +---+        +---+          +------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "b06f64f0-4097-3249-911e-5418675e5d52"}], timestamp: 57]
```

</details>

## Higher-order hypothesis

[`hypotheses/argument.lain`](hypotheses/argument.lain) · `lain run examples/hypotheses/argument.lain`

<details>
<summary>Full CLI output</summary>

```text
15
[[f ten 1]]
                 +------+                                     +------------+
                 | 'ten ||                                    |  network   |
                 +------+|              +·····················|    [x]     |
                         |              |                     +------------+
                         |              |
                         |              |
                         |              |
                         |              |
                         |              |
                         |  +----------+|                                      +------------+     +------+       +------------+
                         +·>| hypo-net |v                                     || ddb:choice |     | 'one |       |  network   |
                            +----------+|                                     |+------------+     +------+      ||    [x]     |
                                        |                                     |      +>               |         |+------------+
                                        |                                     |      |                |         |
                                        |                                     |      |                |         |
                                        |                                     |      |                |         |
                                        |                                     |      |                |         |
                                        +·····································+······+                v         |
                              +------+     +------------+                     |    +---+        +----------+    |
            +················>| slot |^···+| console:ou |                     |    | f |·······>| hypo-net |<···+
            |                 +------+|   v|     t      |                     |    +---+        +----------+
            |                         |    +------------+                     |
            |                         +·····+                                 |
            |                               |                                 |
            |                               |                                 |
            |                               |                                 |
            |                               |                                 |
  +--------+|                               |                 +-----------+   |
  | 'value ||                               |                || ddb:solve |<··+·················+
  +--------+                                |                |+-----------+   |                 |
                                            |                |                |                 |
                                            |                |                |                 |
                                            |                |                |                 |
                                            |                |                |                 |
                                            |                |                |       <·········+·······················
                                            |+--------+      |                | +----------+    |+--------+          +---+
                                      +·····+| report |<·····+                +>| apply-to |····>| result |^         | 5 |
                                      |      +--------+                         +----------+     +--------+|         +---+
                                      |                                                               |    |
                                      |                                                               |    |
                                      |                                                               |    |
+------------+                        |                                                               |    |
| console:ou |                        |                                                               |    |
|     t      |^                       |                                                               |    |
+------------+|                       |                                                               |    |
              |                       |                                                               |    |
              |                       |                                                               |    |
              |                       |                                                               |    |
              |                       |                                                               |    |
              |                       |                                                               v    |
              |               +------+|                       +-----------+                       +------+ |
              +···············| slot |<·······················| 'premises |                       | cell |·+
                              +------+                        +-----------+                       +------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "f0fbcaae-2e09-34cf-81af-4e6d8a7805da"}], timestamp: 54]
```

</details>

## Hypothesis chain

[`hypotheses/chain.lain`](hypotheses/chain.lain) · `lain run examples/hypotheses/chain.lain`

<details>
<summary>Full CLI output</summary>

```text
[41 45 15 5]
 [premises: a/plus-ten@1, b/triple@1]
+---+
| 5 |
+---+
  |
  |
  |
  |                                                              +-------+
  |                                 +···························>| chain ||
  |                                 |                            +-------+|
  |                                 |                                     |
  |                                 |                                     |
  v                                 |                                     |
+---+   +---------+                 |    +---+                            |
| a |··>| after-a |··+              |   || 5 |                            |
+---+   +---------+  |              |   |+---+                            |
             |       |              |   |                                 |
             |       |              |   |                                 |
             |       |              |   |                                 |
             |       |              |   |                                 |
             |       |              |   |                                 |
             |       |+------------+|   |            +---+                |  +------------+
             |       || data:vecto ||   |           ^| c |                |  | console:ou |
             |       v|     r      |^···+           |+---+                +·>|     t      |
             |        +------------+|               |  |                     +------------+
             |               ^      |               |  |
             |               |      |               |  |
             v              ·+      |               |  |
           +---+       +---------+  |               |  |
           | b |······>| after-b |··+···············+  |
           +---+       +---------+  |                  |
                                    |                  |
                                    |                  |
                                    |                  v
                         +------+   |             +--------+                    +------+
                         | slot |···+             | result |^··················>| cell |
                         +------+                 +--------++··················++------+
                             ^                         |
                             |                         |
                             |                         |
                             |                         |
                             |                         v
                        +--------+               +-----------+
                        | report |<··············| ddb:solve |
                        +--------+               +-----------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "76c111e3-6f3f-3367-8316-7cb0859342bb"}], timestamp: 59]
```

</details>

## An additional hypothesis

[`hypotheses/open.lain`](hypotheses/open.lain) · `lain run examples/hypotheses/open.lain`

<details>
<summary>Full CLI output</summary>

```text
42
[[a plus-ten 1] [b triple 1] [c minus-three 1]]
                                           +-----------+   +------+   +------------+
                                           | 'premises |··>| slot |··+| console:ou |
                                           +-----------+  |+------+  v|     t      |
                                                          |           +------------+
                                                          |
                                                          |
                                                          |
+------------+                                            |
| console:ou |                                            |
|     t      |                                            |
+------------+                                            |
       ^                                                  |
       |                                                  |
       |                                                  |
   +------+                 +--------+                    |
   | slot |<················| report |^···················+
   +------+                 +--------+|
       ^                              |
       |                              |
       |                              |
       |                              |
       |                              |
  +--------+                          |    +-----------+
  | 'value |                          +···^| ddb:solve |
  +--------+                              |+-----------+
                                          |
                                          |
                                          |
                                          |    +---+
                                   +······+···>| b |························+
                                   |      |    +---+                        |
                                   |      |                                 |
                                   |      |                                 |
                                   |      |                                 v
                                   |      | +--------+                    +---+
                                   |      +·| result |<···················| c |
                                   |        +--------+                    +---+
                                   |             ^
                                   |             |
                                   |             v
                 +---+        +---+|         +------+
                 | 5 |·······>| a ||         | cell |
                 +---+        +---+          +------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "a1bce205-6831-3e3f-a61a-07b32b57b15d"}], timestamp: 58]
```

</details>

## All matching hypotheses

[`hypotheses/all.lain`](hypotheses/all.lain) · `lain run examples/hypotheses/all.lain`

<details>
<summary>Full CLI output</summary>

```text
[[ten] [triple]]
 [source: ddb, timestamp: 1]
+------------+                    +----------+
| console:ou |                   || 'answers |
|     t      |                   |+----------+
+------------+                   |
       ^                         |
       |                         |
       <·························+
   +------+
   | slot |^
   +------+|
           |
           |
           |
           |       +--------+                      +---+         +---+
           +·······| report |                      | f |<········| 5 |
                   +--------+                      +---+         +---+
                        ^                            |
                        |                            |
                        |                            +>
                        |      +················++--------+
                        |      |           +····>| result |
                        |      |           |    |+--------+
                        |      |           |    |
                        |      |           |    |
                        |      |           |    |
                 +------------+|           |    |
                 | ddb:solve- ||           |    |
                 |    all     |v           |    |
                 +------------+            |    |
                                           |    |
                                           |    |
                                           |    |
                                     +----+|    |
                                     | 15 |<····+
                                     +----+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "919234df-3ba8-3fe4-8dd9-21a1daa2fd20"}], timestamp: 53]
```

</details>

## Finite structural search

[`hypotheses/finite.lain`](hypotheses/finite.lain) · `lain run examples/hypotheses/finite.lain`

<details>
<summary>Full CLI output</summary>

```text
a=plus-one  pruned
a=plus-ten  visit
  b=double  pruned
  b=triple  visit
    c=minus-one  pruned
    c=minus-four  answer
 [dependencies: ddb@1]
[[plus-ten triple minus-four]]
 [source: ddb, timestamp: 1]
                                                     +------+                     +----------+
                                                    ^| slot |<····················| 'answers |
                                                    |+------+|                    +----------+
                                                    |        |
                                                    |        |
                                                    |        |
                                                    |        |
                                                    |        |
+------------+           +----------+               |        |                   +------------+
| console:ou |+··········| ddb:tree |^              |        |                   | console:ou |
|     t      |v          +----------+|              |        +··················>|     t      |
+------------+                       |              |                            +------------+
                                     |              |
                                     |              |
                                     |              |
                                     |              |
                                     |              |
                                     |  +--------+  |           +------------+
                                     +··| report |^·+           | ddb:solve- |
                                        +--------++·············|    all     |<···+
                                                                +------------+    |
                                                                                  |
                                                                                  |
                                                                                  |
                                                                                  |
                                                                                  |
                                                                                  |
                                                                                  |
                                                                                  |
                                                                                  |+--------+
                                                                                  ^| result |
                                                                                  |+--------+
                                                                                  |     ^
                                                                                  |     |
                                                                                  |     v
    +---+        +---+                                                            |  +----+
    | 5 |·······>| a ||                                                           |  | 41 |
    +---+        +---+|                                                           |  +----+
                      |                                                           |
                      |                                                           |
                      |                                                           |
                      |                   +---+                     +---+         |
                      +··················>| b |····················>| c |·········+
                                          +---+                     +---+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "b06f64f0-4097-3249-911e-5418675e5d52"}], timestamp: 57]
```

</details>

## One input choice

[`hypotheses/choose.lain`](hypotheses/choose.lain) · `lain run examples/hypotheses/choose.lain`

<details>
<summary>Full CLI output</summary>

```text
transform=increment  conflict
transform=double  answer
[double]
                                                                   +------------+
                                                                   | console:ou |
                                                               +··>|     t      |
                                                               |   +------------+
                                                               |
                                                               |
                                                               |
+------------+   +------------+                    +----------+|
| 'increment ||  |  network   |                    | ddb:tree |^
+------------+|  |    [x]     |                    +----------+|
              |  +------------+                                |
              |         |                                      |
              |         |                                      |
              |         |                                      |
              |         |                           +--------+ |
              |         |                      +···>| choose |·+····+
              |         |                      |    +--------+ |    |
              |         |                      |               |    |
              |         |                      |               |    |
              |         v                      |               |    |
              |   +----------+                 |               |    |                  +------------+
              +··>| hypo-net |<··+             |               |    |                  | console:ou |
                  +----------+   |             |               |    |                  |     t      |^
                                 |             |               |    |                  +------------+|
                                 |             |               |    |                                |
                                 |             |               |    |                                |
                                 |             |               |    |                                |
                                 |+-----------+|               |    |+--------+         +---------+  |
                              +··+| transform ||               +····v| report ||        | 'answer |  |
                              |   +-----------+                      +--------+|        +---------+  |
                              |                                                |             ·+      |
                              |                                                |              |      |
                              |                                                |              |      |
                              |                                                |              |      |
                              |                                                |              v      |
                  +----------+|                                                |          +------+   |
                  | hypo-net |^··················+                             +·········>| slot |···+
                  +----------+|                  |                                        +------+
                              |                  |
                              |                  |
                              |                  |
                              |                  |
                              |                  |
                              |    +---------+   |+------------+
                              +····| 'double |   ||  network   |
                                   +---------+   ||    [x]     |
                                                  +------------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "919234df-3ba8-3fe4-8dd9-21a1daa2fd20"}], timestamp: 53]
```

</details>

## Two constraints on a chain

[`hypotheses/choose-chain.lain`](hypotheses/choose-chain.lain) · `lain run examples/hypotheses/choose-chain.lain`

<details>
<summary>Full CLI output</summary>

```text
a=plus-one  conflict
a=plus-ten  visit
  b=double  visit
    c=minus-one  conflict
    c=minus-four  conflict
  b=triple  visit
    c=minus-one  conflict
    c=minus-four  answer
[plus-ten triple minus-four]
                                  +------+
                                  | cell ||
                                  +------+|
                                      ^   |
                                      |   |
                                      |   |
                     +---+        +------+|
                     | c |·······>| cell |v
                     +---+        +------+
                       ^
                       |
                       |
                     +---+
                     | b |
                     +---+
                       ^
                       |
                       |
+---+                  |
| 5 ||                 |
+---+|                 |
     |                 |
     |                 |
     |                 |
     |     +---+   +-------+
     +····>| a |··>| stage |^····+
           +---+   +-------+|    |
                            |    |
                            |    |
                            |    |
                            |    |
                            |    |
                            |    |+------+
                            +····v| cell |
                                  +------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "d6eb738b-729a-35ed-8cdc-0800d9effaf5"}], timestamp: 60]
```

</details>

## Choose numbers

[`hypotheses/choose-numbers.lain`](hypotheses/choose-numbers.lain) · `lain run examples/hypotheses/choose-numbers.lain`

<details>
<summary>Full CLI output</summary>

```text
x=1  visit
  y=1  pruned
  y=2  pruned
  y=3  answer
[1 3]
                            +--------+                   +------------+
                            | report |^···+              | console:ou |
                            +--------+|   |        +····>|     t      |
                                 |    |   |        |     +------------+
                                 |    +···+········+······+
                                 |        |        |      |
                                 |        |        |      |
                                 |        |        |      |
                                 |        |        |      |
                                 |        |        |      |
                                 |        |        |      |
        +------------+           |        |+------+|      |                       +---------+
        | console:ou |           |        v| slot |<······+·······················| 'answer |
        |     t      |^          |         +------+       |                       +---------+
        +------------+|          |                        |
                      |          |                        |
                      |          |                        |
                      |          |                        |
                      |          |                        |
                      |          v                        |
                      |    +----------+                   |                                     +---+
                      +····| ddb:tree |                   |                                    || 1 |
                           +----------+                   |                                    |+---+
                                                          |                                    |
                                                          |                                    |
                                                          |                                    |
            +---+                                         |+--------+                          |
            | 2 |···········+                             ^| choose |                          |
            +---+           |                             |+--------+                          |
                            |                             |                                    |
                            |                             |                                    |
                            |                             |                                    |
                            |                             |                                    |
                            |                             |                                    |
                            |               +---+         |                        +------+    |
                            |               | x |+········+                        | list |^···+
                            |               +---+|                                 +------++··············+
                            |                 ·+ |                                     <···············+  |
                            |                  | |                                     |               |  |
                            |                  | |                                     |               |  |
                            |                  | |                                     |               |  |
                            |                  | |                                     v               |  |
                            |+------+          | |                        +---+   +--------+           |+---+
                 +··········v| list ||         | |                +······+| y |··>| domain |           || 3 |
                 |          |+------+|         | |                |      |+---+   +--------+           |+---+
                 |          |        |         | |                |      |                             |
                 |          |        |         | |                |      |                             |
                 |          |        |         | |                |      |                             |
                 |          |        |         | |                |      |                             |
                 |          |        |         | |                |      |                             |
                 |          |        |         | |                |      |                             |
                 |          |        |         v +·············>  |      |                             |
+---+            |          |        |    +--------+         +---+|      |                             |
| 3 |············+··········+        +···>| domain |         | + |v      |                             |
+---+            |                        +--------+         +---+|      |                             |
                 |                                                |      |                             |
                 |                                                |      |                             |
                 |                                                |      |                             |
            +---+|                                                |      |         +------+            |+---+
            | 1 ||                                                +······+········>| cell |            || 2 |
            +---+                                                        |         +------+             +---+
                                                                         |             ^
                                                                         |             |
                                                                         |             v
                            +--------+                                   |         +------+
                            | choose |<··································+         | cell |
                            +--------+                                             +------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "919234df-3ba8-3fe4-8dd9-21a1daa2fd20"}], timestamp: 53]
```

</details>

## Reuse a transformation

[`hypotheses/choose-reuse.lain`](hypotheses/choose-reuse.lain) · `lain run examples/hypotheses/choose-reuse.lain`

<details>
<summary>Full CLI output</summary>

```text
[2 double]
batch=1  visit
  transform=increment  conflict
  transform=double  conflict
batch=2  visit
  transform=increment  pruned
  transform=double  answer
                 +------------+                +----------+                   +------------+
                 | console:ou |+···············| ddb:tree |                   | console:ou |
                 |     t      |v               +----------+                   |     t      |<····+
                 +------------+                      ^                        +------------+     |
                                                     |                                           |
                                                     |                                           |
                                                     |                                           |
                                                     |                                           |
                                                     |                                           |
                                                     |                                           |+------+
                                                     |    +······································>| slot |
                                                     |    |                                       +------+
                                                     |    |                                           ^
                                                     |    |                                           |
                                                     |    |                                          ·+
                                                +--------+|                                     +---------+
                                               ^| report ||                                     | 'answer |
                                               |+--------+                                      +---------+
                                               |
                                               |
                                               |
                                  +--------+   |
                                  | choose |^··+
                                  +--------+|
                                            |
                                            |
                                            |
+------------+                              |  +-----------+   +----------+                    +------------+
|  network   |                              +·+| transform |··>| hypo-net |^                   |  network   |
|    [x]     |                                |+-----------+   +----------++···················|    [x]     |
+------------+                                |                     +>                         +------------+
       |                                      |                     |
       |                                      |                     |
       |                                      |                     |
       |                                      |                     |
       v                                      |                     |
 +----------+                                 |                     |
 | hypo-net |<································+                     |
 +----------+|                                                      |
             |                                                      |
             |                                                      |
             |                                                      |
             |   +------------+                                +---------+
             +···| 'increment |                                | 'double |
                 +------------+                                +---------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "f0fbcaae-2e09-34cf-81af-4e6d8a7805da"}], timestamp: 54]
```

</details>

## An irrelevant input

[`hypotheses/choose-backjump.lain`](hypotheses/choose-backjump.lain) · `lain run examples/hypotheses/choose-backjump.lain`

<details>
<summary>Full CLI output</summary>

```text
x=1  pruned
x=2  pruned
x=3  visit
  spare=7  visit
    z=1  pruned
    z=2  answer
[3 7 2]
                                                     +------------+
                                                     | console:ou |
                                                     |     t      |^
                                                     +------------+|
                                                                   |
                                                                   |
                                                                   |
        +------------+      +---+                                  |             +---------+     +---+
        | console:ou |  +···| 2 |                                  |             | 'answer |     | 1 |·····+
        |     t      |^ |   +---+                                  |             +---------+     +---+     |
        +------------+| |                                          +·············+    |                    |
                      | |                                                        |    |                    |
                      | |                                                        |    |                    |
                      | |                                                        |    v                    |
                      | |+----------+                                            |+------+                 |
                      +·+| ddb:tree |<················+          +···············>| slot |                 |
                        |+----------+                 |          |                +------+                 |
                        |                             |          |                                         |
                        |                             |          |                                         |
                        |                             |          |                                         |
                        |                             |          |                                         |
                        |                             |          |                                         |
+---+                   |               +--------+    |+--------+|                                         |
| 3 ||                  |               | choose |^···>| report ||                                         |
+---+|                  |               +--------+|    +--------+                                          |
     |                  |                         |                                                        |
     |                  |                         |                                                        |
     |                  |                         |                                                        |
     |                  |                         |                                                        |
     |                  +······>                  +·········                                               |
     +····················++------+                      +---+                                             | +---+
                 +········>| list |····+          +······| x |                                             | | 2 |
                 |         +------+    |          |      +---+                                             | +---+
                 |                     |          |        |                                               |   |
                 |                     |          |        |                                               |   |
                 |                     |          |        |                                               |   |
                 |                     |          |        |                                               |   |
                 |                     |          |        v                                               |   +>
                 |                     |+--------+|      +---+                                 +--------+  |+------+
                 |                     v| domain |v      | + |<·······+                       ^| domain |<·v| list |
                 |                      +--------+       +---+        |                       |+--------+   +------+
                 |                                         ··········+|                       |
                 |                                                   ||                       |
                 |                                                   ||                       |
                 |                                                   ||                       |
                 |                                                   ||                       |
                 |                                                   ||                       |
                 |                                                   ||                       |
            +---+|                                                   ||+---+                  |
            | 1 ||                                                   ||| z |··················+
            +---+                                                    | +---+
                                                                     |
                                                                     |
                                                                     |
                                                                     |
                                                                     |
                                                                     |
                                                        +------+     |+------+
                                                        | cell |<····v| cell |
                                                        +------+      +------+
                                                            ··············>
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "919234df-3ba8-3fe4-8dd9-21a1daa2fd20"}], timestamp: 53]
```

</details>

## Two calls to one hypothesis

[`hypotheses/shared.lain`](hypotheses/shared.lain) · `lain run examples/hypotheses/shared.lain`

<details>
<summary>Full CLI output</summary>

```text
transform=increment  conflict
transform=double  answer
 [dependencies: ddb@1]
[[double]]
 [source: ddb, timestamp: 1]
+------------+                                                                +----------+
| console:ou |                                           +····················| 'answers |
|     t      |^                                          |                    +----------+
+------------+|                                          |
              |                                          |
              |                                          |
              |                                          |
              |                                          |                   +------------+
              |                                          |                   | console:ou |
              |                                          | +················>|     t      |
              |                                          | |                 +------------+
              |                                          | |
              |                                          | |
              |                                          | |
              |                                          | |
              |                                          | |
              |     +----------+    +--------+   +------+| |+------------+
              +·····| ddb:tree |<···| report |^·>| slot |v·+| ddb:solve- |
                    +----------+    +--------+|  +------+  ||    all     |
                                              +············++------------+
                                                                   ^
                                                                   |
                                                                   |
                                                                   |
                                                                   |
                                                                   |
                                                                   |
                                                                   |
                        +---+         +---+                    +------+
                        | b |········>| = |···················>| goal |
                        +---+         +---+                    +------+
                          ^             <········+
                          |                      |
                          |                      |
                          |                      |
                          |                      |
    +---+           +-----------+                |
    | 8 |··········>| transform |                |
    +---+           +-----------+                |
                                                 |
                                                 |
                                                 |
                                                 |+----+
                                                 || 16 |
                                                  +----+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "384017c5-62d9-38a3-9c52-d71a3535c22a"}], timestamp: 55]
```

</details>

## A definition and a number

[`hypotheses/mixed.lain`](hypotheses/mixed.lain) · `lain run examples/hypotheses/mixed.lain`

<details>
<summary>Full CLI output</summary>

```text
shift=one  pruned
shift=ten  visit
  input=5  answer
  input=6  pruned
 [dependencies: ddb@1]
[[ten 5]]
 [source: ddb, timestamp: 1]
                    +------------+                                                             +---+
                    | console:ou |                                                        +····| 6 |
                    |     t      |                                                        |    +---+
                    +------------+                                                        |
                           ^                                                              |
                           |                                                              |
                           |                                                              |
                           |                                                      +------+|    +---+
                           |                                                      | list |v·+··| 5 |
                           |                                                      +------+  |  +---+
                           |                                                                |
                           |                                                                |
                           |                                                                |
 +----------+          +------+                                                             |
 | 'answers |·········>| slot |                                                             |
 +----------+          +------+                                                             |
                           ^                                                                |
                           |                                                                |
                           |                                                                |
                      +--------+                +------------+                              |
             +········| report |^               | ddb:solve- |                              |
             |        +--------++··············^|    all     |                              |
             |                                 |+------------+                              |
             |                                 |                                            |
             |                                 |                                            |
             |                                 |                                            |
             |                                 |                                            |
             |                                 |                                            |
 +----------+|                                 |  +-------+                                 |+--------+
 | ddb:tree |v                                 |  | input |·································>| domain |
 +----------+                                  |  +-------+                                  +--------+
       |                                       |      |
       |                                       |      |
       v                                       |      v
+------------+                                 |  +-------+      +---+
| console:ou |                                 |  | shift |·····>| = |<·+
|     t      |                                 |  +-------+     |+---+  |
+------------+                                 |                |       |
                                               |                |       |
                                               |                |       |
                                               |                |       |
                                               |                |       |
                                         <·····+················+       |
                                     +------+  |                        |+----+
                                     | goal |··+                        || 15 |
                                     +------+                            +----+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "919234df-3ba8-3fe4-8dd9-21a1daa2fd20"}], timestamp: 53]
```

</details>

## One child world

[`hypotheses/bounded.lain`](hypotheses/bounded.lain) · `lain run examples/hypotheses/bounded.lain`

<details>
<summary>Full CLI output</summary>

```text
shift=one  answer
 [dependencies: ddb@1]
branch-limit
 [source: ddb, timestamp: 1]
[one]
 [source: ddb, timestamp: 1]
                                            +---------+                    +------------+
                                            | 'status |·····+              | console:ou |
                                            +---------+     |             ^|     t      |
                                                            |             |+------------+
                                                            |             |
                                                            |             |
                                                            |             |
                                                            |             |
                                                            |             |
                 +---------+                                |+------+     |
                 | 'answer |···+                            v| slot |·····+
                 +---------+   |                            |+------+
                               |                            |
                               |                            |
                               |                            |
+------------+                 |                            |              +------------+                     +---+
| console:ou |                 |                            |              | console:ou |                    || 6 |
|     t      |^                |                        +···+·············>|     t      |                    |+---+
+------------+|                |                        |   |              +------------+                    |
              |                |                        |   |                                                |
              |                |                        |   |                                                |
              |                |                        |   |                                                |
              |                |                        |   |                                                |
              |                |                        |   |                                                |
              |                |+------+    +----------+|   |                                                |
              +················v| slot | +·>| ddb:tree ||   |                                                |
                                +------+ |  +----------+    |                                                |
                                    ^    |                  |                                                |
                                    |    |                  |                                                |
                                    |    |                  |                                                |
                                    |    |                  |                                                |
                                    +····+··················+                                                |
                               +--------+|                                                        +---+      |
                               | report |<················+                           +···········| = |<·····+
                               +--------+                 |                           |           +---+
                                                          |                           |             <+
                                                          |                           |              |
                                                          |                           |              |
                                                          |                           |              |
                                                          |                           |              |
                                                          |+-----------+      +------+|        +----------+
                                                          || ddb:solve |<·····| goal |v        | selected |^
                                                           +-----------+      +------+         +----------+|
                                                                 ^                                         |
                                                                 |                                         |
                                                                 |                                         |
                                                                 |                                         |
                                                                 |                                         |
                                                               +---+                                       |  +---+
                                                               | 1 |                                       +··| 5 |
                                                               +---+                                          +---+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "384017c5-62d9-38a3-9c52-d71a3535c22a"}], timestamp: 55]
```

</details>

## Pythagorean triples

[`hypotheses/pythagorean.lain`](hypotheses/pythagorean.lain) · `lain run examples/hypotheses/pythagorean.lain`

<details>
<summary>Full CLI output</summary>

```text
a=1  pruned
a=2  pruned
a=3  visit
  b=1  pruned
  b=2  pruned
  b=3  pruned
  b=4  visit
    c=1  pruned
    c=2  pruned
    c=3  pruned
    c=4  pruned
    c=5  answer
  b=5  pruned
a=4  visit
  b=1  pruned
  b=2  pruned
  b=3  visit
    c=1  pruned
    c=2  pruned
    c=3  pruned
    c=4  pruned
    c=5  answer
  b=4  pruned
  b=5  pruned
a=5  pruned
 [dependencies: ddb@1]
[[3 4 5] [4 3 5]]
 [source: ddb, timestamp: 1]
                                                                                                         +---+
                                                                                                         | 1 |
                                                                                                         +---+
                                                                                                           |
                                                                                                           |
                                                                                                           |
        +-------+                                                        +---+                             |
       ^| range |^···················+                                  ^| * |                             |
       |+-------+|                   |                                  |+---+                             |
       |         |                   |                                  |  |                               |
       |         |                   |                                  |  |                               |
       |         |                   |                                  |  |                               |
       |         |                   |                                  |  |                               |
       |         |                   |                                  |  |                               v
       |         |                   |                    +---+         |  |                           +-------+                +---+
       |         |                   |                    | a |·········+  |                          || range |<···············| 5 |
       |         |                   |                    +---+            |                          |+-------+                +---+
       |         |                   |                      ·+             |                          |
       |         |                   |                       |             |                          |
       |         |                   |                       |             |                          |
       |         |                   |                       |             |                          |
       |         |                   |                       v             |                          |
       |         |      +---+        |                  +--------+         |                          |  +---+       +---+
       |         +······| 5 |        |                  | domain |<········+··························+ || * |<······| b |
       |                +---+        |                  +--------+         |                            |+---+       +---+
       |                             |                                     |                            |              ·+
       |                             |                                     |                            |               |
       |                             |                                     |                            |               |
       |                             |                                     |                            |               |
       |                             |                                     |                            |               |
       |                             |                                     |                            |               |
       |                             |                                     v····························+               v
+---+  |                             |+--------+                         +---+                                     +--------+
| 1 |··+                             v| domain |<········+               | + |···········+                         | domain |
+---+                                 +--------+         |               +---+           |                         +--------+
                                                         |                               |                             +>
                                                         |                               |                             |
                                                         |                               |                             |
                                                         |                               |                             |
                                                         |                               |                             |
                                      +--------+         |+---+          +---+           |+---+                        |                +---+
                                    +·| report |^+       || c |·········>| * |···········v| = |                        |               || 1 |
                                    | +--------+||        +---+          +---+            +---+                        |               |+---+
                                    |           ++··················+                       ·+                         |               |
                                    |            |                  |                        |                         |               |
                                    |            |                  |                        |                         |               |
                                    |            |                  |                        |                         |               |
                                    |            |                  |                        v                         |               |
                                    |+----------+|                  |+------------+      +------+                  +-------+           |
                                   ++| 'answers ||                  || ddb:solve- |+·····| goal |                  | range |^··········+
                                   ||+----------+|                  ||    all     |v     +------+                  +-------+|
                                   ||            |                   +------------+                                         |
                                   ||            |                                                                          |
                                   ||            |                                                                          |
                                   ||            |                                                                          |
                                   ||            |                                                                          |
                                   ||            |                                                                          |
                                   ||+----------+|                                                                          |   +---+
                                   |v| ddb:tree ||                                                                          +···| 5 |
                                   ||+----------+|                                                                              +---+
                                   ||            |
                                   ||            |
                                   ||            |
                    +------------+ ||  +------+  |                                    +------------+
                    | console:ou | ++·>| slot |<·+                                    | console:ou |
                    |     t      |<·+  +------++·····································>|     t      |
                    +------------+                                                    +------------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "919234df-3ba8-3fe4-8dd9-21a1daa2fd20"}], timestamp: 53]
```

</details>

## Independent batches

[`hypotheses/reuse.lain`](hypotheses/reuse.lain) · `lain run examples/hypotheses/reuse.lain`

<details>
<summary>Full CLI output</summary>

```text
batch=1  visit
  shift=one  answer
  shift=ten  pruned
batch=2  visit
  shift=one  answer
  shift=ten  pruned
 [dependencies: ddb@1]
[[1 one] [2 one]]
 [source: ddb, timestamp: 1]
                               +------------+
                               | console:ou |
                               |     t      |<···················+
                               +------------+                    |
                                                                 |
                                                                 |
                                                                 |
                                                                 |+----------+
                                                                 ^| ddb:tree |
                                                                 |+----------+
                                                                 |
                                                                 |
                                                                 |
+---+                                                            |
| 6 |··················+                                         |
+---+                  |                                         |
                       |                                         |
                       |                                         |
                       v                                         |
                     +---+                        +--------+     |  +------+
                 +··>| = |                        | report |+····+ ^| slot |^
                 |   +---+                        +--------++······++------+|
                 |     |                               ^                |   |
                 |     |                               |                |   |
                 |     +>                              |                |   |
                 |  +------+                    +------------+          |   |     +----------+
                 |  | goal |···················+| ddb:solve- |          |   +·····| 'answers |
                 |  +------+                   v|    all     |          |         +----------+
                 |                              +------------+          |
                 |                                                      |
                 |                                                      |
                 |                                                      v
+---+   +-------+|                                               +------------+
| 5 |··>| shift ||                                               | console:ou |
+---+   +-------+                                                |     t      |
                                                                 +------------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "919234df-3ba8-3fe4-8dd9-21a1daa2fd20"}], timestamp: 53]
```

</details>

## The model and its decision tree

[`hypotheses/main.lain`](hypotheses/main.lain) · `lain run examples/hypotheses/main.lain`

<details>
<summary>Full CLI output</summary>

```text
a=plus-one  pruned
a=plus-ten  visit
  b=double  pruned
  b=triple  visit
    c=minus-one  pruned
    c=minus-four  answer
 [dependencies: ddb@1]
[[plus-ten triple minus-four]]
 [source: ddb, timestamp: 1]
                 +----------+
                 | 'answers |······························+
                 +----------+                              |
                                                           |
                                                           |
                                                           |
    +---+                                                  |+------+   +------------+
    | 5 ||                                                 v| slot ||  | console:ou |
    +---+|                                                 |+------++·>|     t      |
         |                                                 |           +------------+
         |                                                 |
         |                                                 |
         |                                                 |
         |                        +---+        +---+       |
         +·······················>| a |·····+·>| b |       |
                                  +---+     |  +---+       |
                                            |              |
                                            |              |
                                            |              |
                                            |+--------+    |
                             +··············+| report |^···+
                             |              |+--------+|
                             |              |          |
                             |              |          |
                             |              |          |
                             |              |          |
                             |              |          |
+------------+   +----------+|  +--------+  |          |               +------------+
| console:ou |  || ddb:tree |v  | result |^ |          |               | ddb:solve- |
|     t      |<·++----------+   +--------+| |          +··············^|    all     |
+------------+                      +·    | |                         |+------------+
                                    |     | |                         |
                                    |     | |                         |
                                    |     | |                         |
                                    |     | |                         |
                                    v     | +····>                    |
                                  +---+   |    +---+                  |
                                 ^| = |   +····| c |                  |
                                 |+---+        +---+                  |
                                 |  ·······················+          |
                                 |                         |          |
                                 |                         |          |
                                 |+----+                   |+------+  |
                                 || 41 |                   v| goal |··+
                                  +----+                    +------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "76c111e3-6f3f-3367-8316-7cb0859342bb"}], timestamp: 59]
```

</details>

## Explaining a contradiction

[`guide/contradiction.lain`](guide/contradiction.lain) · `lain run examples/guide/contradiction.lain`

<details>
<summary>Full CLI output</summary>

```text
10
 [premises: east@3]
Contradiction in reading
  10 [premises: east@3]
  20 [premises: west@2]
10
 [premises: east@3]
                                 +---+                                           +----+       +-------+
                                 | 4 |                                           | 20 |    +··| 'west |
                                 +---+                                           +----+    |  +-------+
                                   |                                                |      |
                                   |                                                |      |
                                   |                                                v      |
+-------+                          |                            +---+        +------------+|
| 'west ||                         |                            | 2 |·······+| premise-in ||
+-------+|                         |                            +---+       v|    put     |v
         |                         |                                        |+------------+
         |                         |                                        |
         |                         |                                        |
         |                         +>                                       |
         |                   +------------+                                 |
         |                   | premise-re |                                 |
         +··················>|   tract    |··+                              |
                             +------------+  |                              |
                                             |                              |
                                             |                              |
                                             |                              |
                                             |                              |
                                             |                              |
                                             |+---------+                   |
                          +··················>| reading |<··················+
                          |                   +---------+|
                          |                              |
                          |                              |
                          |                              |
 +----+                   |                              |
 | 10 ||                  |                              |
 +----+|                  |                              |
       |                  |                              |
       |                  |                              |
       |                  |                              |
  +---+|    +------------+|                              |  +------------+
  | 3 |+···+| premise-in ||                              |  | console:ou |
  +---++···v|    put     ||                              +·>|     t      |
           |+------------+                                  +------------+
           |
           |
           |
+-------+  |
| 'east |··+
+-------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "c5919060-911b-399a-9d93-f5978504708d"}], timestamp: 7]
```

</details>
