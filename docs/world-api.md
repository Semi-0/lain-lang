# World API and situation calculus

A World captures a program's network and lexical environment. Applying an
action creates a child that can settle independently. An observation can
report a value, a pending or contradictory cell, and evidence supporting the
result. A situation pairs a world with the action and parent that produced it.

## Clojure host API

The preview runtime provides the World and situation-calculus API
in `propagators.runtime.api`. A Clojure host can capture a session, apply
`world-tell` actions, observe branches, and join or replay histories.
The [host reference](reference/host.md#worlds-and-situations) includes a
runnable example whose parent stays pending while the joined child derives
`42`.

## Lain source API

The Heuristic-derived Lain library is included in the pinned preview source
build. Put `{:world true}` in `lain.edn` beside the entry file. The runtime
samples `(world:current)` once after the project's initial declarations settle.
Later forms can use that snapshot. Restart to capture a new one.
[Run the pinned build](../examples/README.md#run-from-source) · [Runtime World library](https://github.com/Semi-0/lain-runtime-clojure/tree/e36ca433d2a4c368c6a4304ec7b082e66132f9bc/src/propagators/runtime/world)

[Branch example](../examples/worlds/branch.lain)

```lain
(define branch-scores
  (network []
    (let-cell [baseline delta]
      (define score (+ baseline delta))

      (define root (world:current))

      (define initial
        (extend (initial-situation root)
          (tell baseline 10)))

      (define left (extend initial (tell delta 1)))

      (define right (extend initial (tell delta -2)))

      (define replayed
        (replay (parent left)
                (data:vector (action left))))

      (data:vector (data:get (observe left (cell:reference score)) 'value)
                   (data:get (observe right (cell:reference score)) 'value)
                   (data:get (observe replayed (cell:reference score)) 'value)
                   (data:get (world:observe root (cell:reference delta)) 'status)
                   (data:count (actions left))))))

(define summary (branch-scores))

(|> summary console:out)

(|> (tracer:network summary)
    (visualize)
    console:out)
```

```bash
printf '(session:quit)\n' | lain run examples/worlds/branch.lain
```

```text
[11 8 11 :pending 2]
 [source: -, premises: -]
```

Captured from `branch.lain`. The graph follows the
live observations and their result.

<details>
<summary>Full CLI drawing</summary>

```text
   +------------+
   | propagator |                                 +------------+
   | s.infra.id |                                 | :cell/anon |
   | s.NodeId@2 |^···+                           ^|   ymous    |
   |  1b7658a   ||   |                           |+------------+
   +------------+|   |                           |       |
                 |   |                           |       |
                 |   |                           |       |
                 |   |                           |       |
                 |   |                           |       |                               +------------+
                 |   |                           |       |                               | [:compiler |
                 |   |                           |       |                               | -2/definit |
                 |   |                           |       |                               |    ion     |
                 |   |+------------+             |       |                               | #propagato |
                 |   || propagator |             |       |                               | rs.infra.i |   +------------+
                 |   || s.infra.id |             |       |                               | ds.NodeId{ |   | branch-sco |
                 |   || s.NodeId@c |             |       |                               |   :uuid    |··>|    res     |
                 |   ||  886a8b9   |             |       |                               |   #uuid    |  |+------------+
                 |   |+------------+             |       |                               | "44961482- |  |
                 |   |       ^+                  |       |                               | f912-341d- |  |
                 |   |       ||                  |       |                               | b9bd-05247 |  |
                 |   |       ||                  |       |                               | 5daf1e7"}] |  |
                 |   |       ||                  |       |                               +------------+  |
                 |   |       ||                  |       |                                      ^        |
                 |   |       ||                  |       |                                      |        |
                 |   |       ||                  |       |                                      |        |
   +------------++···+·······<+                  |       v      +·······························+········+
   | propagator |    +···++----+                 |+------------+|                        +------------+
   | s.infra.id |+·······v| |> |^                || branch-sco ||                        | :cell/anon |
   | s.NodeId@c |<·······++----+|                ||    res     |v                        |   ymous    |
   |  db2f0fd   |+·······+···>  |                 +------------+|                        +------------+
   +------------+|       |      |                        |      |
                 |       |      |                        |      |
                 |       |      |                        |      |
                 |       |      |                        |      |
                 |       |      |                        |      |
                 |       |      |                        v      |
                 |       |      |                 +------------+|
                 |       |      |                 | propagator ||
                 |       |      |                 | s.infra.id ||
                 |       |      |                 | s.NodeId@1 ||
                 |       |      |                 |  9a670ad   ||
                 |       |      |                 +------------+|
                 |       |      |                               |
                 |       |      |                               |
                 |       |      |                               |
                 |       |      |                               |
                 |       |      |                               +···········>
                 |       |      |                                    +------------+
                 |       |      |                                    | [:compiler |
                 |       |      |                                    | -2/definit |
                 |       |      |                                    |    ion     |
                 |       |      |                                    | #propagato |
   +------------+|       |      |                                    | rs.infra.i |
   | :cell/anon ||       |      |                                    | ds.NodeId{ |
   |   ymous    |<·······+      |                             +······|   :uuid    |
   +------------+               |                             |      |   #uuid    |
                                |                             |      | "aca89b28- |
                                |                             |      | e7ee-38f8- |
                                |                             |      | b111-f294d |
                                |                             |      | ed0f50a"}] |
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
                                            v  |  +------------+
                      +------------+     +----+|  | propagator |
                      | :cell/anon |+···^| |> |^·+| s.infra.id |
                      |   ymous    |v···++----++·v| s.NodeId@6 |
                      +------------+              |  2f71d46   |
                                                  +------------+
```

</details>

The first two values are sibling answers. The third is the replayed answer.
The origin's sum is still pending and the successful history has two actions.

## Evaluate a candidate definition

The [rewrite example](../examples/worlds/rewrite.lain) shows a definition,
a revised candidate, and the original baseline.

```lain
(define baseline 10)

(define root (world:current))

(define parent-world
  (world:define root "candidate" "(+ baseline 1)"))

(define alternate
  (world:rewrite parent-world "candidate" "(- baseline 2)"))

(define summary
  (data:vector (world:evaluate parent-world "candidate")
               (world:evaluate alternate "candidate")
               (world:evaluate root "baseline")))

(|> summary console:out)

(|> (tracer:network summary)
    (visualize)
    console:out)
```

```bash
printf '(session:quit)\n' | lain run examples/worlds/rewrite.lain
```

```text
[11 8 10]
 [source: -, premises: -]
```

Captured from `rewrite.lain`. The graph follows the
live observations and their result.

<details>
<summary>Full CLI drawing</summary>

```text
                                                                                                                                                                                +------------+
                                                                                                                                                                                | [:compiler |
                                                                                                                                                                                | -2/definit |
                                                                                                                                                                                |    ion     |
                                                                                                                                                                                | #propagato |
                                                       +------------+                                                                                                           | rs.infra.i |                      +------------+
                                                       | :cell/anon |                                                                                                           | ds.NodeId{ |                      | :cell/anon |
                                                     +>|   ymous    |·+                                                                                                         |   :uuid    |<·····················|   ymous    |
                                                     | +------------+ |                                                                                                         |   #uuid    |                      +------------+
                                                     |                |                                                                                                         | "5ddcd80e- |
                                                     |                |                                                                                                         | 4e5e-3936- |
                                                     |                |                                                                                                         | 965c-489bc |
                                                     |                |                                                                                                         | 828cff6"}] |
                                                     |                |                                                                                                         +------------+
                                                     |                |                                                                                                                ·········+
                                                     |                |                                                                                                                         |
                                                     |                |                                                                                                                         |
                                    +------------+   |                |                                                                                                                         |
                                    | [:compiler |   |                |                                                                                                                         |
                                    | -2/definit |   |                |                                                                                                                         |
                                    |    ion     |   |                |                                                                                                                         |
                                    | #propagato |   |                |                                                                                                                         |
+------------+                      | rs.infra.i |   |                |                                                                                                                         |
| :cell/anon |                      | ds.NodeId{ |   |                |                                                                                                                         |
|   ymous    |<+                   ^|   :uuid    |   |                |                                                                                                                         |
+------------+||                   ||   #uuid    |   |                |                                                                                                                         |
              ||                   || "fde1f63d- |   |                |                                                                                                                         |
              ||                   || c6ea-3d99- |   |                |                                                                                                                         |
              ||                   || b44a-5d10e |   |                |                                                                                                                         |
              ||                   || 5613d94"}] |   |                |                                                                                                                         |
              ||                   |+------------+   |                |                                                                                                                         |
              ||                   |       ··········++               |                                                                                                                         |
              ||                   |                 ||               |                                                                                                                         |
              ||                   |                 ||               |                                                                                                                         |
              ||                   |                 ||               |                                                       +------------+             +------------+         +------------+  |+------------+                                                                  +------------+
              ||                   |                 ||               |                                                       | :cell/anon |             | :cell/anon |         | world:curr |  || world:rewr |                                                                  | :cell/anon |
              ||                   |                 ||               |                                                       |   ymous    |^···········+|   ymous    |^++·····>|    ent     |<+v|    ite     |                                                                  |   ymous    |
              ||                   |                 ||               |                                                       +------------+|           |+------------+|||     |+------------+|||+------------+                                                                  +------------+
              ||                   |                 ||               |                                                                     |           |              |||     |       ^      |||                                                                                       |
              ||                   |                 ||               |                                                                     |           |              |||     |       |      |||                                                                                       |
              ||                   |                 ||               |                                                                     |           |              |||     |       |      |||                                                                                       |
              ||                   |                 ||               |                                                                     |           |              |||     |       |      |||                                                                                       |
              ||                   |                 ||               |                                                                     |           |              |||     |       |      |||                                                                                       |
              ||                   |                 ||               |                                                                     |           |              |||     |       |      |||                                                                                       |
              ||                   |                 ||               |                                                                     |           |              |||     |       |      |||                                                                                       |
              ||                   |                 ||               |                                                                     |           |              |||     |       |      |||                                                                                       |
              ||                   |                 ||               |                                                                     |           |              |||     |       |      |||                                                                                       v
              ||                   |+------------+   ||               |                                                                     |           |              |||     |       |      |||                                                                                +------------+
              ||                   || [:compiler |   ||               |                                                                     |           |              |||     |       |      |||                                                                                | [:compiler |
              ||                   || -2/definit |   ||               |                                                                     |           |              |||     |       |      |||                                                                                | -2/definit |
              ||                   ||    ion     |   ||               |                                                                     |           |              |||     |       |      |||                                                                                |    ion     |
              ||                   || #propagato |   ||               |                                  +------------+                     |           |+------------+|||     |       |      |||                                                                                | #propagato |
              ||                   || rs.infra.i |   ||+------------+ |                                  | propagator |                     |           || propagator ||||     |+------------+|||                   +------------+                                               | rs.infra.i |
              ||                   || ds.NodeId{ |   ||| world:defi | |                                  | s.infra.id |                     |           || s.infra.id ||||     || :cell/anon ||||                   | world:curr |                                               | ds.NodeId{ |
              ||                   ||   :uuid    |^  |v|     ne     |++·································+| s.NodeId@3 |+····················+···········+| s.NodeId@1 |<++·····+|   ymous    |v++···················|    ent     |<··············································|   :uuid    |
              ||                   ||   #uuid    ||  | +------------+||                                 ||  7c613d4   ||                    |           ||  9a670ad   |||       +------------+  |                   +------------+                                               |   #uuid    |
              ||                   || "b8c3cc8c- |+··+········+······++·······················+         |+------------+|                    |           |+------------+||                       |                                                                                | "5d599c23- |
              ||                   || 5b97-39d3- |   |        |      ||+······················+·········+·······>      |                    |           |              ||                       |                                                                                | 34df-3ab9- |
              ||                   || ace5-0b6a1 |   |        |      |||                      |         |              |                    |           |              ||                       |                                                                                | 9c34-bfc27 |
              ||                   || c8f461f"}] |   |        |      |||                      |         |              |                    |           |              ||                       |                                                                                | 5585796"}] |
              ||                   |+------------+   |        |      |||                      |         |              |                    |           |              ||                       |                                                                                +------------+
              ||                   |       ··········++       |      |||                      |         |              |                    |           |              ||                       |
              ||                   |                 ||       |      |||                      |         |              |                    |           |              ||                       |
              ||                   |                 ||       |      |||                      |         |              |                    |           |              ||                       |
              ||                   |                 ||       |      |||                      |         |              |                    |           |              ||                       |
              ||                   |                 ||       |      |||                      |         |              |                    |           |              ||                       |
              ||                   |                 ||       |      |||                      |         |              |                    |           |              ||                       |
              ||                   |                 ||       |      |||                      |         |              |                    |           |              ||                       |
              ||                   |                 ||       |      |||                      |         |              |                    |           |              ||                       |
              ||                   |                 ||       |      |||                      |         |              |                    |           |              ||                       |
              ||                   |                 ||       |      |||                      |         |              |                    |           |              ||                       |
              ||                   |                 ||       |      |||                      |         |              |                    |           |              ||                       |
              ||                   |                 ||       |      |||                      |         |              |                    |           |              ||                       |
              ||                   |                 ||       |      |||                      |         |              |                    |           |              ||                       |
              ||                   |                 ||       |      |||                      |         |              |                    |           |              ||                       |
              ||                   |                 ||       |      |||                      |         |              |                    |           |              ||                       |
              ||                   |                 ||       |      |||                      |         |+------------+|                    |           |              ||                       |
              ||                   |                 ||       |      |||                      |         || [:compiler ||                    |           |              ||                       |
              ||                   |                 ||       |      |||                      |         || -2/definit ||                    |           |              ||                       |
              ||                   |                 ||       |      |||                      |         ||    ion     ||                    |           |              ||                       |
              ||                   |                 ||       v      |||                      |         || #propagato ||                    |           |       <······++                       |
              ||                   |                 ||+------------+|||                      |         || rs.infra.i ||                    |           |+------------+|                        |+------------+
              |+···················+·················++| world:defi ||||                      |         || ds.NodeId{ ||                    |           || world:rewr |+························+| :cell/anon |
              +····················+·················+>|     ne     |<++············+        ++·········+|   :uuid    |v                    +···········v|    ite     |<························v|   ymous    |
                                   |                  |+------------+|              |        ||         ||   #uuid    |+································++------------++························++------------+
                                   |                  |      +>      |              |        ||         || "aca89b28- ||                                |       ^      |
                                   |                  |      ||      |              |        ||         || e7ee-38f8- ||                                |       |      |
                                   |                  |      ||      |              |        ||         || b111-f294d ||                                |       |      |
                                   |                  |      ||      |              |        ||         || ed0f50a"}] ||                                |       |      |
                                   |                  |      ||      |              |        ||         |+------------+|                                |       |      |
                                   |                  |      ||      |              |        ||         |              |                                |       |      |
                                   |                  |      ||      |              |        ||         |              |                                |       |      |
                                   |                  |      ||      |              |        ||         |              |                                |       |      |
                                   |                  |      ||      |              |        ||         |              |                                |       |      |
                                   |                  |      ||      |              |        ||         |              |                                |       |      |
                                   |                  |      ||      |              |        ||         |              |                                |       |      |
                                   |                  |      ||      |              |        ||         |              |                                |       |      |
                                   |                  |      ||      |              |        ||         |              |                                |       |      |
                                   |                  |      ||      |              |        ||         |              |                                |       |      |
                                   |                  |      ||      |              |        ||         |              |                                |       |      |
                                   |                  |      ||      |              |        ||         |              |                                |       |      |
                                   |                  |      ||      |              |        ||         |              |                                |       |      |
                                   |                  |      ||      |              |        ||         |              |                                |       |      |
                                   |                  |      ||      |              |        ||         |              |                                |       |      |
                                   |                  |      ||      |              |        ||         |       <······+································+       |      |
                                   |                  |      +v      |              |        ||         |+------------+|                                        |      |
                   +------------+  |                  |+------------+|              |+------+||         || propagator ||                                 +------------+|                                                                                        +------------+
                   | :cell/anon |  |                  || :cell/anon |+··············>| root |v|         || s.infra.id |+································+| parent-wor ||                                                                                        | :cell/anon |
                   |   ymous    |··+                  ||   ymous    |                +------+|+·········+| s.NodeId@e ||                    +···········v|     ld     |v                                                                        +··············^|   ymous    |
                   +------------+                     |+------------+                    |   |          ||  2834026   ||                    |           |+------------+                                                                         |              |+------------+
                                                      |                                  |   |          |+------------+|                    |           |                                                                                       |              |
                                                      |                                  |   |          |              |                    |           |                                                                                       |              |
                                                      |                                  |   |          |              |                    |           |                                                                                       |              |
                                                      |                                  |   |          |              |                    |           |                                                                                       |              |
                                                      |                                  |   |          |              |                    |           |                                                                                       |              |
                                                      |                                  |   |          |              |                    |           |                                                                                       |              |
                                                      |                                  |   |          |              |                    |           |                                                                                       |              |
                                                      |                                  |   |          |              |                    |           |                                                                                       |              |
                                                      |                                  |   |          |              |                    |           |                                                                                       |              |
                                                      |                                  |   |          |              |                    |           |                                                                                       |              |
                                                      |                                  |   |          |              |                    |           |                                                                                       |              |
                                                      |                                  |   |          |              |                    |           |                                                                                       |              |
                                                      |                                  |   |          |+------------+|                    |           |                                                                                       |              |
                                                      |                                  |   |          || [:compiler ||                    |           |                                                                                       |              |
                                                      |                                  |   |          || -2/definit ||                    |           |                                                                                       |              |
                                                      |                                  |   |          ||    ion     ||                    |           |                                                                                       |              |
              +·······································+··························+       v···+          || #propagato ||             <······+···········+                                                                                       v··············+                 +------------+
              |                                       |+-----------+             |+------------+        || rs.infra.i ||      +------------+|                                                                                                +----+                              | propagator |
              |                                       v| alternate |^··········+ || world:eval |        || ds.NodeId{ ||      | world:eval ||                                                                                               ^| |> |^·+··························+| s.infra.id |
              |                                        +-----------+|+·········++v|    uate    |^·······v|   :uuid    |+·····>|    uate    |<++·········+                                                                                   |+----++·+··························v| s.NodeId@8 |
              |                                                     ||         |||+------------+|       ||   #uuid    ||  +··++------------+|||         |                                                                                   |   ^    |                           |   89c271   |
              |                                                     ||         |||       ^      |       || "bfb8bdbe- ||  |  |              |||         |                                                                                   |   |    |                           +------------+
              |                                                     ||         |||       |      |       || 1a5a-36d8- ||  |  |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |      |       || 893e-15b95 ||  |  |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |      |       || 8e56c57"}] ||  |  |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |      |       |+------------+|  |+·+              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |      +·······+··············+··++·+              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                                                                   |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                        +------------+                             |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                        | [:compiler |                             |   |    |
              |                                                     ||         |||       |              |              |  || |              |||         |                                        | -2/definit |                             |   |    |
              |                                                     ||         |||       |              +··············+··++·+·······>      |||         |                                        |    ion     |                             |   |    |
              |                                                     ||         |||       |                             |  || |+------------+|||         |+------------+                          | #propagato |                             |   |    |
              |                                                     ||         |||       |               +------------+|  || || propagator ||||         || propagator |                          | rs.infra.i |                             |   |    |
              |                                                     ||         |||       |               | world:eval ||  || || s.infra.id |+++·········+| s.infra.id |                          | ds.NodeId{ |                             |   |    |
              |                                                     ||         |||       +··············+|    uate    ||  || ^| s.NodeId@7 |+++·········v| s.NodeId@7 |                         ^|   :uuid    |                             |   |    |
              |                                                     ||         |||                      |+------------+   || ||  49b291a   ||||         ||  1332cc7   |                         ||   #uuid    |                             |   |    |
              |                                                     ||         |||                      |                 || |+------------+|||         |+------------+                         || "22aad9ae- |                             |   |    |
              |                                                     ||         |||                      |                 || |       |      |||         |                                       || e887-3b44- |                             |   |    |
              |                                                     ||         |||                      |                 || |       |      |||         |                                       || 8a13-7b5dc |                             |   |    |
              |                                                     ||         |||                      |                 || |       |      |||         |                                       || 8eabe06"}] |                             |   |    |
              |                                                     ||         |||                      |                 || |       |      |||         |                                       |+------------+                             |   |    |
              |                                                     ||         |||                      |                 || |       |      |||         |                                       |       ·································+  |   |    |
              |                                                     ||         |||                      |                 || |       |      |||         |                                       |                                        |  |   |    |
              |                                                     ||         |||                      |                 || |       |      |||         |                                       |                                        |  |   |    |
              |                                                     ||         |||                      |                 || |       |      |||         |                                       |                                        |  |   |    |
              |                                                     ||         |||                      |                 || |       |      |||         |                                       |                                        |  |   |    |
              |                                                     ||         |||                      |                 || |       |      |||         |                                       |                                        |  |   |    |
              |                                                     ||         |||                      |                 || |       |      |||         |                                       |                                        |  |   |    |
              |                                                     ||         |||                      |                 || |       |      |||         |                                       |                                        |  |   |    |
              |                                                     ||         |||                      |                 || |       |      |||         |                                       |                                        |  |   |    |
              |                                                     ||         |||                      |                 || |       |      |||         |                                       |                                        |  |   |    |
              |                                                     ||         |||                      |                 || |       |      |||         |                                       |                                        |  |   |    |
              |                                                     ++·········+++·······<··············+                 || |       v······+++·········+                       +------------+  |                                        |  |   |    |
              |                                        +------------+|         |||+------------+                          || |+------------+|++·········+                       | propagator |  |                                        |  |+----+  |
              |                                        | :cell/anon ||         |||| world:eval |                          || || data:vecto |+·+·········+······················+| s.infra.id |  |                             +··········+··+| |> |  |
              |                                        |   ymous    |<·········++>|    uate    |^·······+              +··+++>|     r      |<++·········+······················v| s.NodeId@a |··+                             |          |  |+----+  |
              |                                        +------------++··········+++------------+|       |              |  ||||+------------+|||         |                       |  418cd49   |                                |          |  |        |
              |                                   +··················+··········++·······>      |       |              |  ||||              |||         |                       +------------+                                |          |  |        |
              |                                   |                  |          ||       |      |       |              |  ||||              |||         |                                                                     |          |  |        |
              |                                   |                  |          ||       |      |       |              |  ||||              |||         |                                                                     |          |  |        |
              |                                   |                  |          ||       |      |       |              |  ||||              |||         |                                                                     |          |  |        |
              |                                   |                  |          ||       |      |       |              |  ||||              |||         |                                                                     |          |  |        |
              |                                   |                  |          ||       |      |       |              |  ||||              |||         |                                                                     |          |  |        |
              |                                   |                  |          ||       |      |       |              |  ||||              |||         |                                                                     |          |  |        |
              |                                   |                  |          ||       |      |       |              |  ||||              |||         |                                                                     |          |  |        |
              |                                   |                  |          ||       |      |       |              |  ||||              |||         |                                                                     |          |  |        |
              |                                   |                  |          ||       |      |       |              |  ||||              |||         |                                                                     |          |  |        |
              |                                   |                  |          ||       |      |       |              |  ||||              |||         |                                                                     |          |  |        |
              |                                   |                  |          ||       |      |       |              |  ||||              |||         |                                                                     |          |  |        |
              |                                   |                  |          ||       |      |       |              |  ||||              |||         |                                                                     |          |  |        |
              |                                   |                  |          ||       |      |       |              |  ||||              |||         |                                                                     |          |  |        |
              |                                   |                  |          ||       |      |       |              |  ||||              |||         |                                                                     |          |  |        |
              |                                   |                  |          ||       |      |       |              |  ||||              |||         |                                                                     |          |  |        |
              |                                   |                  |          ||       |      |       |              |  ||||              |||         |                                                                     |          |  |        |
              |                                   |                  |          ||       |      |       |              |  ||||              |||         |                                                                     |          |  |        |
              |                                   |                  |          ||       |      |       |              |  ||||              |||         |                                                                     |          |  |        |
              |                                   |                  |          ||       |      |       |              |  ||||              |||         |                                                                     |          |  |        |
              |                                   |                  |          ||       |      |       |              |  ||||              |||         |                                                                     |          |  |        |
              |                                   |                  |          ||       |      |       |              |  ||||              |||         |                                                                     |          |  |        |
              |                                   |                  |          ||       |      |       |+------------+|  ||||              |||         |                                                                     |          |  +···     |                           +------------+
              |                     +------------+|                  |          ||       |      |       || propagator ||  ||||+------------+|||         |                                                               +----+|          |+---------+|                           | propagator |
              |                     | :cell/anon ||                  |          ||       |      |       || s.infra.id ||  ||||| :cell/anon ||||         |                                                              ^| |> |v·········+v| summary |v                           | s.infra.id |
              |                     |   ymous    |<··················+··········+|       |      +·······v| s.NodeId@6 |v··+++>|   ymous    ||||         |                                                              |+----+|         | +---------+                           ^| s.NodeId@4 |
              |                     +------------+                   |           |       |               |  a45e9c1   |     | +------------+|||         |                                                              |  +^··+·········+·······································+|  8cc5b4d   |
              |                                                      |           |       |               +------------+     |               |||         |                                                              |  ||  +·········+·······································++------------+
              |                                                      |           |       |                                  |               |||         |                                                              |  |+············+······················+
              |                                                      |           |       |                                  |               |||         |                                                              |  |+······+     |                      |
              |                                                      |           |       |                                  |               |||         |                                                              |  ||      |     |                      |
              |                                                      |           |       |                                  |               |||         |                                                              |  ||      |     |                      |
              |                                                      |           |       |                                  |               |||         |                                                              |  ||      |     |                      |
              |                                                      |           |       |                                  |               |||         |                                                              |  ||      |     |                      |
              |                                                      |           |       |                                  |               |||         |                                                              |  ||      |     |                      |
              |                                                      |           |       |                                  |               |||         |                                                              |  ||      |     |                      |
              |                                                      |           |       |                                  |               |||         |                                                              |  ||      |     |                      |
              |                                                      |           |       |                                  |               |||         |                                                              |  ||      |     |                      |
              |                                                      |           |       |                                  |               |||         |                                                              |  ||      |     |                      |
              |                                                      |           |       |                                  |               |||         |                                                              |  ||      |     |                      |
              |                                                      |           |       |                                  |               |||         |                                                              |  ||      |     |                      |
              |                                        +------------+|           |       |               +------------+     | +------------+|||         |                                                              |  ||      |     |                      |+------------+
              |                                        | :cell/anon ||           |       |               | data:vecto |     | | :cell/anon ||||         |                                                              |  ||      |     |                      || :cell/anon |
              |                                        |   ymous    |v···········+·······+               |     r      |·····+ |   ymous    |v+|         |                                                              |  |+······+·····+······················v|   ymous    |
              |                                        +------------+            |                       +------------+       +------------+  |         |                                                              |  |       |     |                       +------------+
              |                                                                  |                                                            |         |                                                              |  |       |     |
              |                                                                  |                                                            |         |                                                              |  |       |     |
              |                                                                  |                                                            |         |                                                              +··+>      |     |
              |                                                                  |                                                            |         |                                                           +------------+|     |+------------+
+------------+|                                                                  |                                                            |         |+------------+                                             | propagator ||     || propagator |
| :cell/anon ||                                                                  |                                                            |         || :cell/anon |                                             | s.infra.id ||     || s.infra.id |
|   ymous    |<··································································+                                                            +·········>|   ymous    |                                             | s.NodeId@8 |+·····v| s.NodeId@b |
+------------+                                                                                                                                           +------------+                                             |  0d226bb   |       |  c2ffb2f   |
                                                                                                                                                                                                                    +------------+       +------------+
```

</details>

## World operations

A World holds a network and lexical environment at a point in the program.
The initial snapshot includes the program declared when the project starts.
Each action can produce a fresh child World. This lets two children draw
different conclusions from the same starting point.

### Capture and branch

| Lain operation | Meaning |
| --- | --- |
| `(world:current)` | Read the initial project snapshot. |
| `world:root` | Read the cell the host uses to publish that snapshot. `world:current` is the accessor for this cell. |
| `(world:spawn world)` | Create a child with the parent's network and a new lineage entry for a spawn. |
| `(world:extend world action)` | Apply an action in a child, settle its network, and return the child. |
| `(world:alternatives world actions)` | Apply each action independently to the same parent and return the children in input order. |
| `(world:branches world actions children)` | The accumulator form of `world:alternatives`. Append the children of the remaining actions to the supplied vector. |
| `(world:join base left right)` | Replay the two descendant histories from `base` and return a combined World if compatible. |
| `(world:run world)` | Return the world already produced by its action. Applying the action is what settled it. |

### Tell, define, and edit

| Lain operation | Meaning |
| --- | --- |
| `(tell cell value)` | Build a tell action using the identity of the input cell. It can name a cell declared without a value. |
| `(cell:reference cell)` | Get a cell's identity so another operator can address it in a snapshot. |
| `(world:tell target value)` | Build a tell action from an explicit reference or a binding name. The tell target must be open when the action is applied. |
| `(world:once world tell-action target)` | Settle a temporary child for a tell and return the supported scalar at `target`. This operation returns a value for further propagation. |
| `(world:action? world action)` | Check whether the runtime can resolve the action's shape and target in that World. Use `possible?` to also test the open-cell precondition for a tell in a situation. |
| `(define-action name expression)` | Build a definition action. `expression` is a string containing one Lain expression. |
| `(rewrite-action name expression)` | Build an action to replace a visible definition in a child. |
| `(load-action source)` | Build an action from a string of Lain source forms. |
| `(world:define world name expression)` | Add a new binding in a child lexical frame. |
| `(world:rewrite world name expression)` | Create a child frame that gives an existing name a replacement expression. |
| `(world:forget world name)` | Shadow a visible binding with an open cell in a child frame. Previously compiled connections in the snapshot still refer to their original cells. |
| `(world:load world source)` | Load source forms into a child frame. The path uses source text and requires fresh names for any top-level definitions it introduces. |
| `(world:evaluate world source)` | Evaluate source in a disposable child frame and return its final settled scalar. |

Use quoted names or strings to look up bindings. Use `cell:reference` when you
need the exact identity of a particular cell, such as a local cell you want to
observe in multiple children. Source actions can use the libraries already
loaded by the host. File imports are session effects and belong in project
setup.

### Observe and inspect

| Lain operation | Meaning |
| --- | --- |
| `(world:observe world target)` | Read the strongest information for a named cell or cell reference, along with its state and evidence. |
| `(world:inspect world target)` | Read the same observation and include neighboring input and output propagator IDs. |

Use `data:get` with quoted field names to read the observation. The equivalent
Clojure API returns an EDN map with keyword fields. Here is what each field
means:

| Lain field | Meaning |
| --- | --- |
| `'cell` | The cell identifier. |
| `'value` | The strongest scalar or data value, or a marker for pending or contradictory information. |
| `'status` | Whether the cell is ready, pending, stale, or contradictory. Stale means the available claims lost their support. |
| `'open?` | Whether the cell can accept a tell. |
| `'evidence` | The cell's support records. |
| `'versions` | Recorded premise states and epochs. |
| `'node/inputs`, `'node/outputs` | Neighboring propagator IDs returned by `world:inspect`. |

### Lineage and source history

| Lain operation | Meaning |
| --- | --- |
| `(world:lineage world)` | Read the world ID, creating action, and parent lineage. The lineage contains history metadata without the captured networks. |
| `(world:release world)` | Project a World to its lineage data. |
| `(world:parent world)` | Read the parent lineage record, or the absence marker at the root. |
| `(world:action world)` | Read the action recorded for the World, or the initial marker at the root. |
| `(world:ancestors world)` | Collect parent lineage records, nearest first. |
| `(world:walk parent-lineage path)` | Accumulate ancestor lineage into the supplied path, starting at `parent-lineage`. |
| `(world:neighbors world)` | Return a record with the parent lineage and creating action. |
| `(world:diff ancestor descendant)` | Return the ordered action suffix from the ancestor to the descendant. An unrelated World has no such suffix. |
| `(world:source world)` | List source-action texts in history order. |
| `(world:bindings world)` | List distinct top-level definition names recorded by the World's source actions as strings. |

### Situations and replay

A Situation tracks a World and an action history rooted at an explicit
starting point. Use it when you want to replay or join histories, rather than
just inspect the lineage metadata of a World.

| Lain operation | Meaning |
| --- | --- |
| `(initial-situation world)`, `(situation:initial world)` | Begin a new history at a World. |
| `(world-of situation)`, `(situation:world situation)` | Read the current World. |
| `(parent situation)`, `(situation:parent situation)` | Read the previous Situation, or the absence marker for the starting point. |
| `(action situation)`, `(situation:action situation)` | Read the creating action, or the initial marker at the starting point. |
| `(extend situation action)`, `(situation:child situation action)` | Settle an action in a descendant Situation. |
| `(observe situation target)` | Observe a cell in the Situation's World. This is the `observe` binding used by World projects. |
| `(possible? situation action)`, `(situation:possible? situation action)` | Check the action and current input preconditions without applying it. |
| `(actions situation)`, `(situation:actions situation)` | Read actions from the starting point to the current Situation in execution order. |
| `(replay situation path)`, `(situation:replay situation path)` | Apply an ordered action sequence from the supplied Situation and return its final descendant. |
| `(situation:root-id situation)` | Read the World ID of the starting Situation. |
| `(situation:failure? situation observation)` | Check that an observation of false or a contradiction still agrees with the current value and evidence. |
| `(situation:join base left right [observations])` | Join two descendants of one Situation, replaying their action suffixes. Optional observations must remain current. |

Joins reject incompatible actions or new contradictions. Equal tells to
the same cell can coalesce. A checked observation must still agree with
its value, evidence, and premise versions after the join. The result is
the joined World or Situation on success, or the incompatibility marker.

### Data helpers

These helpers are installed with the World library. Use quoted field names
for records. Use vectors for histories and collections of alternatives.

| Lain operation | Meaning |
| --- | --- |
| `(data:record key value …)` | Build a World data record from field/value pairs. |
| `(data:get record key)` | Read a field, or return the absence marker if the field is missing. |
| `(data:vector values …)` | Collect values into a vector. |
| `(data:add vector value)` | Append one value to a vector. |
| `(data:count collection)` | Count elements or entries. |
| `(data:empty? collection)` | Check whether a collection has any entries. |
| `(data:first sequence)` | Read the first element. |
| `(data:rest sequence)` | Return the remaining elements as a vector. |
| `(data:reverse sequence)` | Return the elements in reverse order as a vector. |
| `(data:equal? values …)` | Check whether the supplied values are equal. |

### Clojure counterparts

The following names are exported by `propagators.runtime.api`. The two
interfaces use the same World and Situation data. Clojure action records
and observation maps use EDN keyword fields.

| Task | Clojure entry points |
| --- | --- |
| Snapshot and type checks | `(capture-world session)`, `world?`, `situation?` |
| Build and test actions | `world-tell` builds a tell, `world-definition-action` builds a definition or rewrite, and `world-possible?` checks action preconditions |
| Branch and inspect | `spawn-world`, `extend-world`, `observe-world`, `inspect-world` |
| Evaluate and read history | `evaluate-world`, `world-lineage`, `world-diff`, `world-sources`, `world-bindings` |
| Start, step, and replay a Situation | `initial-situation`, `extend-situation`, `replay-situation` |
| Read Situation metadata | `situation-world`, `situation-parent`, `situation-action`, `situation-actions` |
| Inspect or check a Situation | `observe-situation`, `situation-possible?`, `current-situation-observation?` |
| Join descendants | `join-worlds`, `join-situations` |

For graph inspection in a terminal project that enables World, use the
[tracer library](reference/libraries.md#tracer) or the
[terminal session controls](cli.md#session-expressions).

Speculative propagation rejects new runtime boundary requests. Trusted host
extensions can still execute host code. World snapshots support experiments
over network information. Heuristic’s search policy and legacy module linker
belong to its research environment.
