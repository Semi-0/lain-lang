# How to write Lain

Start with the relationship you want the network to maintain. For a sum, ask
which of its three ports can supply information and what can be inferred from
the other two. For a clock, ask which ticks count, which premises support them,
and what should happen when a premise is withdrawn. The same network can
receive information after its declarations have settled.

This guide adapts the relationship-first approach to the compiler and
libraries in the terminal preview. Start with the clock tutorial for a first
run. [How to Think in Lain](https://github.com/Semi-0/heuristic/blob/main/docs/how-to-think-in-lain.md) · [Clock tutorial](tutorial.md)

## Expressions, cells, and scope

| Expression | What it connects or returns |
| --- | --- |
| `42`, `"sample"`, `'ready`, `true`, `false`, `nil` | A cell containing a literal. `nil` and `false` are concrete values. |
| `'field`, `(quote field)` | A cell containing the symbol `field`, independent of any lexical binding with that name. |
| `x` | The cell for the lexical binding. A binding can exist before any value arrives. |
| `(define x expression)` | Bind a name to an expression. Inspect `x` to see the cell's value. |
| `(let [x expression] body…)`, `(let-cell [x y] body…)` | Introduce local bindings or open cells. Their bodies return the final expression. |
| `(network [x y] body…)`, `(network [head & tail] body…)` | Declare a callable network. A rest parameter receives a linked list. |
| `(operator x y)`, `(apply operator (list x y))` | Apply an operator directly or through a linked argument list. |
| `(when input body…)` | Wait for usable information, including a usable `false`, before declaring the body. |
| `(if condition then else)`, `(cond [test value else fallback])` | Declare only the selected branch. A pending condition leaves the result pending. |
| `(list x y)`, `(cons head tail)` | Construct a complete linked list or a prefix whose tail can arrive later. |
| `(struct 'key x)`, `(p:slot 'key object)` | Construct a compound value and read a named cell within it. |

Bodies are sequences of expressions. Vectors delimit parameter and binding
lists and the clauses of `cond`. Use `struct` for keyed values in Lain and EDN
maps in host configuration. A `define` adds information to a cell. In an
ordinary scalar cell, two incompatible values produce contradiction. Use a
local `let` to introduce a separate binding.

[Expressions example](../examples/guide/expressions.lain)

```lain
(define add
  (network [x y]
    (+ x y)))

(define first-of
  (network [head & tail]
    head))

(define classify
  (network [x]
    (cond [(< x 0) 'cold
           (= x 0) 'freezing
           else 'warm])))

(define sum (apply add (list 2 3)))

(|> sum console:out)
(|> (first-of 8 9 10) console:out)
(|> (let [x 6] (add x 1)) console:out)
(|> (str ":" (classify 0)) console:out)
(|> (when false "available") console:out)

(|> (tracer:network sum)
    (visualize)
    console:out)
```

Captured from `expressions.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                                                                   +------------+                                                                                                                                                                            +------------+                      +------------+
                                                                   | :cell/anon |                                                                                                                                                                            | :cell/anon |                      | :cell/anon |
                                                                   |   ymous    |<·+                                                                                     +··················································································>|   ymous    |+····················^|   ymous    |
                                                                   +------------+| |                                                                                     |                                                                                  |+------------+|                    |+------------+
                                                                                 | |                                                                                     |                                                                                  |              |                    |
                                                                                 | |                                                                                     |                                                                                  |              |                    |
                                                                                 | |                                                                                     |                                                                                  |              |                    |
                                                                                 | |                                                                                     |                                                                                  |              |                    |
                                                                                 | |                                                                                     |                                                                                  |              |                    |
                                                                                 | |                                                                                     |                                                                                  |              |                    |
                                                                                 | |                                                                                     |                                                                                  |              |                    |
                                                                                 | |                                                                                     |                                                                                  |              |                    |
                                                                                 | |                                                                                     |                                                                                  |              |                    |
                                                                                 | |                                                                                     |                                                                                  |              |                    |
                                                                                 | |                                                                                     |                                                                                  |              |                    |
                                                                                 | |+------------+                                                         +------------+|                                                                                  |              |                    |
                                                                                 | || [:compound |                                                         | [:compound ||                                                                                  |              |                    |
                                                                                 | || -object/ne |                                                         | -object/ne ||                                                                                  |              |                    |
                                                                                 +·>| twork-slot |<······························+              +·········>| twork-slot |<··················································································+              |                    |
                                                                                    |    :car]   ||                              |              |         ||    :cdr]   |                                                                                                  |                    |
                                                                                    +------------+|                              |              |         |+------------+                                                                                                  |                    |
                                                                                                  |                              |              |         |                                                                                                                |                    |
                                                                                                  |                              |              |         |                                                                                                                |                    |
                                                                                                  |                              |              |         |                                                                                                                |                    |
                                                                                                  |                              |              |         |                                                                                                                |                    |
                                                                                                  |                              |              |         |                                                                                                                |                    |
                                                                                                  |                              |              |         |                                                                                                                |                    |
                                                                                                  |                              |              |         |                                                                                                                |                    |
                                                                                                  |                              |              |         |                                                                                                                |                    |
                                                                                                  +······························+·······>      |         |                                                                                                                |                    |
                                                                                                                                 |+------------+|         |                                                                                                                |                    |
                                                                                                                                 || propagator ||         |+------------+           +------------+                                                           +------------+|                    |
                                                                                                                                 || s.infra.id ||         || :cell/anon |           | :cell/anon |                                                           | :cell/anon ||                    |
                                                                                                                       +·········>| s.NodeId@f |<·········+|   ymous    |         +^|   ymous    |                                                   +······>|   ymous    ||                    |
                                                                                                                       |         ||  f56c11a   |           +------------+         ||+------------+                                                   |      |+------------+|                    |
                                                                                                                       |         |+------------+                 +>               ||                                                                 |      |              |                    |
                                                                                                                       |         |                               ||               ||                                                                 |      |              |                    |
                                                                                                                       |         |                               ||               ||                                                                 |      |              |                    |
                                                                                                                       |         |                               ||               ||                                                                 |      |              |                    |
                                                                                                                       |         |                               ||               ||                                                                 |      |              |                    |
                                                                                                                       |         |                               ||               ||                                                                 |      |              |                    |
                                                                                                         +------------+|         |                               ||               ||                                                                 |      |              |                    |
+------------+                                                                      +------------+       | [:compound ||         |+------------+                 ||               ||   +-----+                                                       |      |              |                    |
| :cell/anon |                                                                      | :cell/anon |       | -object/ne ||         || :cell/anon |                 ||  +············++···| str |                                                       |      |              |                    |
|   ymous    |·································+                                    |   ymous    |·····+ | twork-slot |^·········+|   ymous    |^············+   ||  |            ||   +-----+                                                       |      |              |                    |
+------------+                                 |                                    +------------+     | |    :cdr]   ||          +------------+|            |   ||  |            ||                                                                 |      |              |                    |
                                               |                                                       | +------------+|                        |            |   ||  |            ||                                                                 |      |              |                    |
                                               |                                                       |        |      |                        |            |   ||  |            ||                                                                 |      |              |                    |
                                               |                                                       |        |      |                        |            |   ||  |            ||                                                                 |      |              |                    |
                                               |                                                       |        |      |                        |            |   ||  |            ||                                                                 |      |              |                    |
                                               |                                                       |        |      |                        |            |   ||  |            ||                                                                 |      |              |                    |
                                               |                                                       |        |      |                        |            |   ||  |            ||                                                                 |      |              |                    |
                                               |                                                       |        |      |                        |            |   ||  |            ||                                                                 |      |              |                    |
                                               |                                                       |        |      |                        |            |   ||  |            ||                                                                 |      |              |                    |
                                               |                                                       |        |      |                        |            |   ||  |            ||                                                                 |      |              |                    |
                                               |                                                       |        |      |                        |            |   ||  |            ||                                                                 |      |              |                    |
                                               |                                                       |        |      |                        |            |   ||  |            ||                                                                 |      |              |                    |
                                               |                                                       |        |      |                        |            |   ||  |            ||                                                                 |      |              |                    |
                                               |                                                       |        |      |                        |            |   ||  |            ||                                                                 |      |              |                    |
                               +···············+··················+                                    |        |      |                        |            |   ||  |            ||                                                                 |      |              |                    |
                               |               |+------------+    |                                    |        |      |                        |            |   ||  |            ||                                                                 |      |              |                    |
                               |               || [:compiler |    |                                    |        |      |                        |            |   ||  |            ||                                                                 |      |              |                    |
                               |               || -2/definit |    |                                    |        |      |                        |            |   ||  |            ||                                                                 |      |              |                    |
                               |               ||    ion     |    |                                    |        |      |                        |            |   ||  |            ||                                                                 +······+              |                    |
                               |               || #propagato |    |+------------+                      |        |      |                        |            |   <+  |            ||                                 +------------+            <·····+·····················+                    |
                 +------------+|               || rs.infra.i |    || [:compound |                      |        |      |                        |            |+-----+|            ||                                 | propagator |      +----------++··········································+
                 | :cell/anon ||               || ds.NodeId{ |    || -object/ne |                      |        |      |                        +············v| str |<············++································+| s.infra.id |+····^| classify |<··························+
                 |   ymous    |^               v|   :uuid    |    v| twork-slot |^·····················++       |      |                                      +-----++············++································>| s.NodeId@8 |v····++----------+                           |
                 +------------+|                |   #uuid    |    ||    :car]   ||                     ||       |      |                                         <+               ||                                 |  115b977   |                                             |
                               |                | "7dcfae05- |    |+------------+|                     ||       |      |                                         ||               ||                                 +------------+                                             |
                               |                | 3654-3d30- |    |              |                     ||       |      |                                         ||               ||                                                                                            |
                               |                | b182-df2e1 |    |              |                     ||       |      |                                         ||               ||                                                                                            |
                               |                | 281f771"}] |    |              |                     ||       |      |                                         ||               ||                                                                                            |
                               |                +------------+    |              |                     ||       |      |                                         ||               ||                                                                                            |
                               +·······················+··········+              |                     ||       |      |                                         ||               ||                                                                                            |
                                                       |                         |                     ||       |      |                                         ||               ||                                                                                            |
                                                       |                         |                     ||       |      |                                         ||               ||                                                                                            |
                                                       |                         |                     ||       |      |                                         ||               ||                                                                                            |
                                                       |                         |                     ||       |      |                                         ||               ||                                                                                            |
                                                       |                         |                     ||       |      |                                         ||               ||                                                                                            |
                                                       |                         |                     ||       |      |                                         ||               ||                                                                                            |
                                                       |                         |                     ||       |      |                                         ||               ||                                                                                            |
                                                       |                         |                     ||       |      |                                         ||               ||                                                                                            |
                                                       |                         |                     ||       |      |                                         ||               ||                                                                                            |
                                                       |                         |                     ||       |      |                                         ||               ||                                                                                            |
                                                       |                         |                     ||       |      |                                         ||               ||                                                                                            |
                                                       |                         |                     ||       |      |                                         ||               ||                                                                                            |
                                                       |                         |                     ||       |      |                                         ||               ||                                                                                            |
                                                       |                         |                     ||       |      |                                         ||               ||                                                                                            |
                                                       |                         |                     ||       |      |                                         ||               ||                                                                                            |
                                                       |                         |                     ||       |      |                                         ||               ||                                                                                            |
                                                       |                         |                     ||       |      |                                         ||               ||+------------+                                                                              |
                                                       |                         |                     ||       |      |                                         ||               ||| [:compiler |                                                                              |
                                                       |                         |                     ||       |      |                                         ||               ||| -2/definit |                                                                              |
                                                       |                         |                     ||       v      |                                         ||               |||    ion     |                                                                              |
                                                       |                         |                     ||+------------+|          +------------+                 ||               ||| #propagato |                                                                              |
                                                       |           +------------+|                     ||| propagator ||          | propagator |                 ||               ||| rs.infra.i |                   +------------+         +---+                               |+----------+                        +------------+
                                                       |           | :cell/anon ||                     ||| s.infra.id ||          | s.infra.id |                 ||               ||| ds.NodeId{ |                   | :cell/anon |        || x |···············+               || classify |<··+                    | :cell/anon |
                                                       |           |   ymous    |<+····················+v| s.NodeId@1 ||         || s.NodeId@c |·················++···············+>|   :uuid    ||                +>|   ymous    |        |+---+               |                +----------+   |       +············|   ymous    |
                                                       |           +------------+||                    | |  8bab73c   |          ||  ff4d36a   |                 ||               |||   #uuid    ||                ||+------------+        |  <·······+         |                               |       |            +------------+
                                                       |                         ||                    | +------------+          |+------------+                 ||               ||| "e3f2509e- ||                ||                      |  |       |         |                               |       |
                                                       |                         |+····················+··+    +>   +············+·······>                       ||               ||| 6224-3da0- ||                ||                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||| b990-841cb ||                ||                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||| be07aee"}] ||                ||                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||+------------+|                ||                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      +·······+················+|                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |       v
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               |+------------+
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               || [:compiler |
                                                       |                         |                     |  |    ||   |            |                               ||               ||      |       |                 |                      |  |       |         |                               || -2/definit |
                                                       |                         |                     |  |    ||   |            |                               +>               ||      |       |                 |                      |  |       |         |                               ||    ion     |
                                                       |                         +·····················+··+····>+   |            |                         +------------+         ||      <·······+·················+                      |  |       |         |                               || #propagato |
                 +------------+                        |            +----------+                       |  |+-------+|            |                         | propagator |         ||   +-----++···+········································+··+       |         |                               || rs.infra.i |
                 | :cell/anon |                        +···········>| first-of |               +·······+··>| apply |<············+                         | s.infra.id |         ||  ^| add |^···+········································+          |         |                               || ds.NodeId{ |
              +·>|   ymous    |                                    |+----------+               |       |   +-------+|                       +·············>| s.NodeId@a |         ||  |+-----++···+····································+              |         |                               ||   :uuid    |
              | |+------------+                                    |                           |       |       ^    |                       |             ||  3fd16da   |         ||  |   <+······+···································+|              |         |                                |   #uuid    |
              | |                                                  |                           |       |       |    |                       |             |+------------+         ||  |   ||      |                                   ||              |         |                                | "083a28e7- |
              | |                                                  |                           |       |       +····+·······················+·············+······+   +············++··+   ||      |                                   ||              |         |                                | 13d4-3a84- |
              | |                                                  |                           |       |            |                       |             |      |   |            ||      ||      |                                   ||              |         |                                | 92c3-7b094 |
              | |                                                  |                           |       |            |                       |             |      |   |            ||      ||      |                                   ||              |         |                                | 9536c36"}] |
              | |                                                  |                           |       |            |                       |             |      |   |            ||      ||      |                                   ||              |         |                                +------------+
              | |                                                  |                           |       |            |                       |             |      |   |            ||      ||      |                                   ||              |         |
              | |                                                  |                           |       |            |                       |             |      |   |            ||      ||      |                                   ||              |         |
              | |                                                  |                           |       |            |                       |             |      |   |            ||      ||      |                                   ||              |         |
              | |                                                  |                           |       |            |                       |             |      |   |            ||      ||      |                                   ||              |         |
              | |                                                  |                           |       |            |                       |             |      |   |            ||      ||      |                                   ||              |         |
              | |                                                  |                           |       |            |                       |             |      |   |            ||      ||      |                                   ||              |         |
              | |                                                  |                           |       |            |                       |             |      |   |            ||      ||      |                                   ||              |         |
              | |                                                  |                           |       |            |                       |             |      |   |            ||      ||      |                                   ||              |         |
              | |                                                  |                           |       |            |                       |             |      |   |            ||      ||      |                                   ||              |         |
              | |                                                  |                           |       |            |                       |             |      |   |            ||      ||      |                                   ||              |         |
              | |                                                  |                           |       |            |                       |             |      |   |            ||      ||      |                                   ||              |         |
              | |                                                  |                           |       |            |                       |             |      |   |            ||      ||      |                                   ||              |         |
              | |                                                  |                           |       |            |                       |             |      |   |            ||      ||      |                                   ||              |         |
              | |                                                  |                           |       |            |                       |             |      |   |            ||      ||      |                                   ||              |         |
              | |                                                  |                           |       |            |                       |             |      |   |            ||      ||      |                                   ||              |         |
              | |                                                  |                           |       |            |                       |             |      |   |            ||      ||      |                                   ||              |         |
              | |                                                  |                           |       |            +·······················+·············+··+   |   |            ||      +>      |                                   ||              |         |
              | |                                                  |                           |       | +------------+                     |             |  |   |   |            ||+------------++························>          ||              |         |
              | |+------------+                                    |                  +-------+|       | | propagator |               +----+|             |  |+-----+|            ||| propagator |                      +-----+       ||+------------+|         |                                +------------+
              | || :cell/anon |                                    |                  | apply ||       | | s.infra.id |+············+>| |> |<·············+  ^| add ||            ||| s.infra.id |+····················^| sum |       ||| :cell/anon ||         |                                | :cell/anon |
              |+>|   ymous    ||                                   |                  +-------+        | | s.NodeId@b |v············+++----+|                |+-----+            ++>| s.NodeId@c |++                   |+-----+       +>|   ymous    ||         |   +···························>|   ymous    |
              |||+------------+|                                   |                                   | |  5517922   |             |    ···+·············+  |                   ||||  f7d07f0   |||                   |                +------------+|         |   |                           |+------------+
              |||              |                                   |                                   | +------------+             |       |             |  |                   |||+------------+||                   |                              |         |   |                           |
              |||              |                                   |                                   |        +···················+·······+·············+··+                   |||              ||                   |                              |         |   |                           |
              |||              |                                   |                                   |        |                   |       |             |                      |||              ||                   |                              |         |   |                           |
              |||              |                                   |                                   |        |                   |       |             |                      |||              ||                   |                              |         |   |                           |
              |||              |                                   |                                   |        |                   |       |             |                      |||              ||                   |                              |         |   |                           |
              |||              |                                   |                                   |        |                   |       |             |                      |||              ||                   |                              |         |   |                           |
              |||              |                                   |                                   |        |                   |       |             |                      |||              ||                   |                              |         |   |                           |
              |||              |                                   |                                   |        |                   |       |             |                      |||              ||                   |                              |         |   |                           |
              |||              |                                   |                                   |        |                   |       |             |                      |||              ||                   |                              |         |   |                           |
              |||              |                                   |                                   |        |                   |       |             |                      |||              ||                   |                              |         |   |                           |
              |||              |                                   |                                   |        |                   |       |             |                      |||              ||                   |                              |         |   |                           |
              |||              |                                   |                                   |        |                   |       |             |                      |||              ||                   |                              |         |   |                           |
              |||              |                                   |                       +···········+········+···················+····+  |             |                      |||              ||                   |                              |         |   |                           |
              |||              |                                   |                       |      +····+········+···················++   |  |             |                      |||              ||                   |                              |         |   |                           |
              |||              |                                   |                       |      |    | +------------+             ||   |  |             |                      |||              ||                   |                              |         |   |                           |
              |||              |                                   |                       |      |    | | [:compiler |             ||   |  |             |                      |||              ||                   |                              |         |   |                           |
              |||              |                                   |                       |      |    | | -2/definit |             ||   |  |             |                      |||              ||                   |                              |         |   |                           |
              |||              |                                   |                       v      |    | |    ion     |             ||   |  |             |                      |||              ||                   |                              |         |   |                           |
              |||              |                                   |                +------------+|    | | #propagato |             ||   |  |             |                      |||+------------+||                   |                              |         |   <···························+
              |||+------------+|                                   |                | propagator ||    | | rs.infra.i |             ||+----+|             |+------------+        |||| propagator |||                   |                              |         |+----+                              +----+
              |||| :cell/anon ||                                   |                | s.infra.id ||    | | ds.NodeId{ |             |v| |> |^             || :cell/anon |        |||| s.infra.id |||                   |                              +·········v| -> |<·····························| -> |
              ||||   ymous    ||                                   |               || s.NodeId@2 ||    +>|   :uuid    |             ||+----++·············v|   ymous    |        |||| s.NodeId@3 |||                   |                                         +----+|                             +----+
              |||+------------+|                                   |               ||  ede8181   |       |   #uuid    |             ||+··^+ |              +------------+        ||||  d5edf2a   |||                   |                                            <··+·······+
              ||++     +>      |                                   |               |+------------+       | "5d599c23- |             |||  || |                                    |||+------------+||                   |                                               |       |
              ||||     |      ++···································+···············+·······>             | 34df-3ab9- |             |||  || |                                    +++···+   <+ +···++···················+                                               |       |
              ||||     |      ||                                   |               |                     | 9c34-bfc27 |             |||  || |                                     ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |                     | 5585796"}] |             |||  || |                                     ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |                     +------------+             |||  || |                                     ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |                            +···················++|  || |                                     ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |                            |  +················+ |  || |                                     ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |              +·············+··+··················+··+| |                                     ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |              |         +···+··+··················+···+·+                                     ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |              |         |   |  |                  |   |                                       ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |              |         |   |  |                  |   |                                       ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |              |         |   |  |                  |   |                                       ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |              |         |   |  |                  |   |                                       ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |              |         |   |  |                  |   |                                       ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |              |         |   |  |                  |   |                                       ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |              |         |   |  |                  |   |                                       ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |              |         |   |  |                  |   |                                       ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |              |         |   |  |                  |   |                                       ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |              |         |   |  |                  |   |                                       ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |              |         |   |  |                  |   |                                       ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |              |         |   |  |                  |   |                                       ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |              |         |   |  |                  |   |                                       ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |              |         |   |  |                  |   |                                       ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |              |         |   |  |                  |   |                                       ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |       +······+·········+···+··+··················+···+                                       ||   |   || |   ||                                                                   |       |
              ||||     |      ||                                   |               |       v      |         |   +··+··················+···········································++···+···>+ |   ||                                                                   |       |
              ||||     |      ||                +------------+     |               |+------------+|         |+----+|                  |                                           ||   |+----+|   ||                                                                   |       |+------------+
              ||||     |      ||                | :cell/anon |     |               || :cell/anon ||         || |> |+··················+···········································++···+| |> |<···++                                                                   |       || :cell/anon |
              ||||     |+·····++···············^|   ymous    |     |               ||   ymous    |+·········++----+|                  |                                           ||   |+----++···+·························+                                          +·······>|   ymous    |
              ||||     ||     ||               |+------------+     |               |+------------+|             |  |                  |                                           ||   |   <··+···+·················+       |                                                   +------------+
              ||||     ||     ||               |                   |               |              |             |  |                  |                                           ||   |      |   |                 |       |
              ||||     ||     ||               |                   |               |              |             |  |                  |                                           ||   |      |   |                 |       |
              ||||     ||     ||               |                   |               |              |             |  |                  |                                           ||   |      |   |                 |       |
              ||||     ||     ||               |                   |               |              |             |  |                  |                                           ||   |      |   |                 |       |
              ||||     ||     ||               |                   |               |              |             |  |                  |                                           ||   |      |   |                 |       |
              ||||     ||     ||               |                   |               |              |             |  |                  |                                           ||   |      |   |                 |       |
              ||||     ||     ||               |                   |               |              |             |  |                  |                                           ||   |      |   |                 |       |
              ||||     ||     ||               |                   |               |              |             |  |                  |                                           ||   |      |   |                 |       |
              ||||     ||     ||               |                   |               |              |             |  |                  |                                           ||   |      |   |                 |       |
              ||||     ||     ||               |                   |               |              |             |  |                  |                                           ||   |      |   |                 |       |
              ||||     ||     ||               |                   |               |              |             |  |                  |                                           ||   |      |   |                 |       |
              ||||     ||     ||               |                   |               |              |             |  |                  |                                           ||   |      |   |                 |       |
              ||||     ||     ||               |                   |               |       <······+·············+··+··················+                                           ||   |      |   |                 |       |
              ||||     ||     ||               |                   |               |+------------+|             |  +······························································++···+···>  |   |                 |       v                                                   +------------+
              ||||     ||     ||               |                   |               || propagator ||             |                +···++----+                      +···············++···++----+|   |                 |+------------+                                             | propagator |
              ||||     ||     ||               |                   |               || s.infra.id ||             +················+··+v| |> |^                     |      +········++·++>| |> |+···+·················+| :cell/anon |                                             | s.infra.id |
              ||||     ||     ||               |                   |               || s.NodeId@c ||                    +·········+··+++----+|                     |      |        || |||+----+|   |                 ||   ymous    |                                            ^| s.NodeId@2 |
              ||||     ||     ||               |                   |               ||  993b9cb   |                     |         |  ||  +<+ |                     |      |        || |||   <··++  |                 |+------------+                                            ||  7f51927   |
              ||||     ||     ||               |                   |               |+------------+                     |         |  ||  ||| |                     |      |        || |||   +··++··+·················+··························································++------------+
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  |+················+···································································
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     ||     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        || |||   |  ||  ||                |
              ||||     +v     ||               |                   |               |                                   |         |  ||  ||| |                     |      |        ++·+++···>  ||  ||                |+------------+
              ||||+----------+++···············+                   |               |                     +------------+|         |  ||  ||| |                     |      |         | |||+----+||  ||                || propagator |
              +++v| first-of |<+···································+···············+                     | :cell/anon ||         |  ||  ||| |                     |      |         +·++v| |> |<+··+|                || s.infra.id |
                  +----------++····································+                                     |   ymous    |<·········+··+|  ||| |                     |      |         +·+| +----+ +···+················v| s.NodeId@6 |
                                                                                                         +------------+          |   |  ||| |                     |      |         |  |    <·······+                 |  c83e238   |
                                                                                                                                 |   |  ||| +·····················+······+·········+··+·····························++------------+
                                                                                                                                 |   |  |||                       |      |         |  |                             |
                                                                                                                                 |   |  |||                       |      |         |  |                             |
                                                                                                                                 |   |  |||                       |      |         |  |                             |
                                                                                                                                 |   |  |||                       |      |         |  |                             |
                                                                                                                                 |   |  |||                       |      |         |  |                             |
                                                                                                                                 |   |  |||                       |      |         |  |                             |
                                                                                                                       +·········+···+  +>+·······················+······+·········+··+·····························+·······>
                                                                                                         +------------+|         |+------------+           +------------+|         |  +····>                        |+------------+
                                                                                                         | propagator ||         || propagator |           | propagator ||         |+------------+                  || propagator |
                                                                                                         | s.infra.id ||         || s.infra.id |           | s.infra.id ||         || :cell/anon |                  || s.infra.id |
                                                                                                         | s.NodeId@7 |v·········+| s.NodeId@1 |           | s.NodeId@e |v         ||   ymous    |                  || s.NodeId@2 |
                                                                                                         |  1990b20   |           |  a719ec4   |           |  9159574   |           +------------+                   |  a50142e   |
                                                                                                         +------------+           +------------+           +------------+                                            +------------+
```

</details>

Run `lain run examples/guide/expressions.lain`. The console emits values
`5`, `8`, `7`, `:freezing`, and `available`. Enter `(session:quit)` to finish.

## Compose directional and multidirectional relationships

`->` connects the cells in a chain. `|>` feeds one cell into successive unary
stages. `compose` returns a stage and applies its arguments right to left.
Use `(switch freezing?)` to filter a stream of numbers. When the input carries
several fields, compose a field accessor with the filter to select what it
tests. [Filtering example](tutorial.md#filter-readings)

`<->` wires a pair in both directions. To infer an input from an arithmetic
result, provide the reverse operations explicitly. Here `relate-sum` runs the
addition and both subtractions on the same three ports. The output list
exposes the ports to callers that need them. [Relations example](../examples/guide/relations.lain)

```lain
(define relate-sum
  (network [a b total]
    (-> (+ a b) total)
    (-> (- total b) a)
    (-> (- total a) b)
    (list a b total)))

(define infer-right
  (network [left total]
    (let-cell [right]
      (relate-sum left right total)
      right)))

(define infer-total
  (network [left right]
    (let-cell [total]
      (relate-sum left right total)
      total)))

(define infer-left
  (network [right total]
    (let-cell [left]
      (relate-sum left right total)
      left)))

(define mirror
  (network [right]
    (let-cell [left]
      (<-> left right)
      left)))

(define answer (infer-right 2 5))

(|> answer console:out)
(|> (infer-total 2 3) console:out)
(|> (infer-left 3 5) console:out)
(|> (mirror 9) console:out)

(|> (tracer:network answer)
    (visualize)
    console:out)
```

Captured from `relations.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                                                                                                                               +------------+       +------------+
                                                                                                                               | infer-tota |       | :cell/anon |
                                                                    +··························································|     l      |^      |   ymous    |
                                                                    |                                                          +------------+|      +------------+
                                                                    |                                                                        |             |
                                                                    |                                                                        |             |
                                                                    |                                                                        |             |
                                                                    |                                                                        |             |
                                                                    |                                                                        |             |
                                                      +------------+|                                                                        |             |                                      +------------+
                                                      | infer-tota ||                                                                        |             |                                      | :cell/anon |
                                                   +·>|     l      |v+································+                                      |             |                          +···········|   ymous    |
                                                   | |+------------+++··········+                     |                                      |             |                          |           +------------+
                                                   | |       <+     ||          |                     |                                      |             |                          |
                                                   | |       ||     ||          |                     |                                      |             |                          |
                                                   | |       ||     ||          |                     |                                      |             |                          |
                                                   | |       ||     ||          |                     |                                      |             |                          |
                                                   | |       ||     ||          |                     |                                      |             |                          |
                                                   | |       ||     ||          |                     |                                      |             |                          |
                                                   | |       ||     ||          |                     |                                      |             |                          |
                                                   | |       ||     ||          |                     |                                      |             |                          |
                                                   | |       ||     ||          |                     |                                      +·············v                          v
                                                   | |       ||     ||          |                     |                                             +------------+             +------------+
                                                   | |       ||     ||          |                     |                                             | [:compiler |             | [:compiler |
                                                   | |       ||     ||          |                     |                                             | -2/definit |             | -2/definit |
                                                   | |       ||     ||          |                     |                                             |    ion     |             |    ion     |
                                                   | |       ||     ||          |                     |                                             | #propagato |             | #propagato |
                                                   | |       ||     ||          |+------------+       |                                             | rs.infra.i |             | rs.infra.i |
                                                   | |       ||     ||          || :cell/anon |       |                                             | ds.NodeId{ |             | ds.NodeId{ |
                                                   | |       ||     |+··········v|   ymous    |       |                                             |   :uuid    |            ||   :uuid    |
                                                   | |       ||     |            +------------+       |                                             |   #uuid    |            ||   #uuid    |
                                                   | |       ||     |                                 |                                             | "083a28e7- |            || "8db1ebe9- |
                                                   | |       ||     |                                 |                                             | 13d4-3a84- |            || de91-386a- |
                                                   | |       ||     |                                 |                                             | 92c3-7b094 |            || 9d4e-99c2f |
                                                   | |       ||     |                                 |                                             | 9536c36"}] |            || 60c8358"}] |
                                                   | |       ||     |                                 |                                             +------------+            |+------------+
                                                   | |       ||     |                                 |                                                                       |
                                                   | |       ||     |                                 |                                                                       |
                                                   | |       v+     |                                 |                                                                       |
                                                   | |+------------+|                                 | +------------+                                +--------+              |                   +------------+
                                                   | || :cell/anon ||                                 | | :cell/anon |+·······························| mirror |<·············+                   | :cell/anon |
                                                   | ||   ymous    ||                                 | |   ymous    ||                               +--------+                                 ^|   ymous    |
                                                   | |+------------+|                                 | +------------+|                                                                          |+------------+
                                                   | |              |                                 |        ^      |                                                                          |       |
                                                   | |              |                                 |        |      |                                                                          |       |
                                                   | |              |                                 |        |      |                                                                          |       |
                                                   | |              |                                 |        |      |                                                                          |       |
                                                   | |              |                                 |        |    +·+····························+                                             |       |
                                                   | |              |                                 |        v    | |        +------------+      |                                             |       |
                                     +------------+| |              |                                 |   +--------+| |        | propagator |      |+------------+                               |       |           +------------+
                                     | :cell/anon || |              |                                 |+··| mirror |<·+        | s.infra.id |      || :cell/anon |                               |       |           | :cell/anon |
                                     |   ymous    |<·+              |                                 ||  +--------+| |        | s.NodeId@b |      v|   ymous    |                               |       |      +···>|   ymous    |
                                     +------------+                 |                                 ||            | |        |  5517922   |      |+------------+                               |       |      |   |+------------+
                                                                    |                                 ||            | |        +------------+      |                                             |       |      |   |
                                                                    |                                 ||            | |               ^··+         |                                             |       |      |   |
                                                                    |                                 ||            +·+···············+··+·········+                                             |       |      |   |
                                                                    |                                 ||              |               |  |                                                       |       |      |   |
                                                                    |                                 ||              |               |  |                                                       |       |      |   |
                                                                    |                                 ||              |               |  |                                                       |       |      |   |
                                                                    |                                 ||              |               |  |                                                       |       |      |   |
                                                                    |                                 ||              |               |  |                                                       |       |      |   |
                                                                    |                                 ||              |               |  |                                                       |       |      |   |
                                                                    |                                 ||              |               |  |                                                       |       |      |   |
                                                                    |                                 ||              |               |  |                                                       |       |      |   |
                                                                    |                                 ||              |               |  |                                                       |       |      |   |
                                                                    |                                 ||+------------+|               |  |          +------------+                               |       v      |   |
                                                                    |                                 ||| propagator ||            +----+|          | propagator |                               |+------------+|   |+------------+
                                                                    |                                 ||| s.infra.id |+···········^| |> |v          | s.infra.id |+······························>| infer-left |^···+| :cell/anon |
                                                                    +·································+>| s.NodeId@a |v···········++----+           | s.NodeId@6 |<······························++------------++···>|   ymous    |
                                                                                                       ||  3fd16da   ||           |  +^             |  a9cb014   |                                       <······+···++------------+
                                                                                                       |+------------+|           |  ||             +------------+                                              |
                                                                                                       |              |           |  ||                    ^··+                                                 |
                                                                                                       |              |           |  ||                    |  |                                                 |
                                                                                                       |              |           |  ||                    |  |                                                 |
                                                                                                       |              |           |  ||                    |  |                                                 |
                                                                                                       |              |           |  ||                    |  |                                                 |
                                                                                                       |              |           |  ||                    |  |                                                 |
                                                                                                       |              |           |  ||                    |  |                                                 |
                                                                                                       |              |           |  ||                    |  |                                                 |
                                                                                                       |              |           |  ||                    |  |                                                 |
                                                                                                       |              |           |  ||                    |  |                                                 |
                                                                                                       |              |           |  ||                    |  |                                                 |
                                                                                                       |              |           |  ||                    |  |                                                 |
                                                                                                       |              |           |  ||                    |  |                                                 |
                                                                                                       |              |           |  ||                    |  |                                                 |
                                                                                                       |              |           |  ||                    |  |                                                 |
                                                             ··········································+··············+···········+··+|                    |  |                                   +------------+|
                                                      +------------++··································+··············+···········++----+               +----+|                                   | propagator ||
                                                      | :cell/anon ||                      +···········+··············+············| |> |+·············>| |> |^··································+| s.infra.id ||
                                                      |   ymous    |v                      |           |              |            +----+|              +----++··································v| s.NodeId@6 ||
                                                      +------------+                       |           |              |               |  |                 ^··························+           |  c83e238   ||
                                                                                           |           |              |               |  |                 +·····+                    |           +------------+|
                                                                                           |           |              |               |  |                       |                    |                         |
                                                                                           |           |              |               |  |                       |                    |                         |
                                                                                           |           |              |               |  |                       |                    |                         |
                                                                                           |           |              |               |  |                       |                    |                         |
                                                                                           |           |              |               |  |                       |                    |                         |
                                                                                           |           |              |               |  |                       |                    |                         |
                                                                                           |           |              |               |  |                       |                    |                         |
                                                                                           |           |              |               |  |                       |                    |                         |
                                                                                           |           |              |               |  |                       |                    |                         |
                                                                                           |           |              |               |  |                       |                    |                         |
                                                                                           |           |              |               |  |                       |                    |                         |
                                                      +------------++···················>  |           |+------------+|               v  |                 <·····+····················+······+                  |
                                                      | propagator ||+··············++----+|           || propagator ||            +----+|              +----+   |                    |      |                  |    +------------+
                                                      | s.infra.id |++··············>| |> |v           || s.infra.id |+···········^| |> |^·············>| |> |<·++············+       |      |                  +····| infer-left |
                                                      | s.NodeId@f |<+··············++----+            v| s.NodeId@7 |v···········++----+|              +----+| ||            |       |      |                       +------------+
                                                      |  64eb297   |||          +···+···>+              |  1990b20   |+···········+···+  |                 +··+·++············+·······+······+···+                          ^
                                                      +------------+||          |   |   ||              +------------+|       +···+   |  |                 |  | ||            |       |      |   |                          |
                                                                    ||          |   |   ||                            |       |       |  |                 |  | ||            |       |      |   |                          |
                                                                    ||          |   |   ||                            |       |       |  |                 |  | ||            |       |      |   |                          |
                                                                    ||          |   |   ||                            |       |       |  |                 |  | ||            |       |      |   |                          |
                                                                    ||          |   |   ||                            |       |       |  |                 |  | ||            |       |      |   |                          |
                                                                    ||          |   |   ||                            |       |       |  |                 |  | ||            |       |      |   |                          |
                                                                    ||          |   |   ||                            |       |       |  |                 |  | ||            |       |      |   |                          |
                                                                    ||          |   |   ||                            |       |       |  |                 |  | ||            |       |      |   |                          |
                                                                    ||          |   |   ||                            |       |       |  |                 |  | ||            |       |      |   |                          |
                                                                    ||          |   |   ||                            |       |       |  |                 |  | ||            |       |      |   |                          |
                                                                    ||          |   |   ||                            |       |       |  |                 |  | ||            |       |      |   |                          |
                                                                    ||          |   |   ||                            |       |       |  |                 |  | ||            |       |      |   |                          |
                                                                    ||          |   |   ||                            |       |       |  |                 |  | ||            |       |      |   |                          |
                                                                    ||          |   |   ||                            |       |       |  |                 |  | ||            |       |      |   |                          |
                                                                    ||          |   |   ||                            |       |       |  |                 |  | ||            |       |      |   |                          |
                                                                    ||          |   |   ||                            |       |       |  |                 |  | ||            |       |      |   |                          |
                                                                    ||          |   |   ||                            |       |       |  |                 |  | ||            |       |      |   |                   +------------+
                                                                    ||          |   |   ||                            |       |       |  |                 |  | ||            |       |      |   |                   | [:compiler |
                                                                    ||          |   |   ||                            |       |       |  |                 |  | ||            |       |      |   |                   | -2/definit |
                                                             <······++··········+···+   <+                            |       |       |  |                 |  | ||            |       |      |   |                   |    ion     |
                                                      +------------+||          |+------------+                       |       |       |  |                 |  | ||            |       v      |   |                   | #propagato |
                                     +------------+   | propagator |||          || propagator |                       |       |       |  |                 |  | ||            |+------------+|   |+------------+     | rs.infra.i |      +------------+
                                     | infer-righ |   | s.infra.id |||          || s.infra.id |                       |       |       |  |                 |  | ||            || :cell/anon ||   || :cell/anon |     | ds.NodeId{ |      | :cell/anon |
                           +········>|     t      ||  | s.NodeId@3 |++··········+| s.NodeId@c |                       |       |       |  |                 |  | |+············+|   ymous    |+···v|   ymous    |     |   :uuid    |<·····|   ymous    |
                           |         +------------+|  |  5195db7   |||           |  db674a3   |                       |       |       |  |                 |  | |             |+------------+     +------------+     |   #uuid    |      +------------+
                           |                       |  +------------+||           +------------+                       |       |       |  |                 |  | |             |                                      | "e3f2509e- |
                           |                       |                ||                                                |       |       |  |                 |  | |             |                                      | 6224-3da0- |
                           |                       |                ||                                                |       |       |  |                 |  | |             |                                      | b990-841cb |
                           |                       |                ||                                                |       |       |  |                 |  | |             |                                      | be07aee"}] |
                           |                       |                ||                                                |       |       |  |                 |  | |             |                                      +------------+
                           |                       |                ||                                                |       |       |  |                 |  | |             |
                           |                       |                ||                                                |       |       |  |                 |  | |             |
                           |                       |                ||                                                |       |       |  |                 |  | |             |
                           |                       |                ||                                                |       |       |  |                 |  | |             |
                           |                       |                ||                                                |       |       |  |                 |  | |             |
                           |                       |                ||                                                |       |       |  |                 |  | |             |
                           |                       |                ||                                                |       |       |  |                 |  | |             |
                           |                       |                ||                                                |       |       |  |                 |  | |             |
                           |                       |                ||                                                |       |       v··+                 |  | |             |
                           |                       +················++··········+                                     |       |+------------+              v··+ |             |+------------+
   +------------+          |                          +------------+||          |+------------+         +------------+|       || propagator |         +--------+|             || propagator |
   | :cell/anon |          |                          | :cell/anon |||          || infer-righ |         | :cell/anon ||       || s.infra.id |        ^| answer ||             || s.infra.id |
   |   ymous    |··+       |                          |   ymous    |<+·········+^|     t      |^·······+|   ymous    |v·······+| s.NodeId@1 |        |+--------++·············v| s.NodeId@3 |
   +------------+  |       |                          +------------+|          ||+------------+|       |+------------+         |  a719ec4   |        |                         |  d5edf2a   |
                   |       |                       +················+··········++      +^      |       |                       +------------+        |                         +------------+
                   |       |                       |                |          ||      ||      |       |                                             |
                   |       |                       |                |          ||      ||      |       |                                             |
                   |       |                       |                |          ||      ||      |       |                                             |
                   |       |                       |                |          ||      ||      |       |                                             |
                   |       |                       |                |          ||      ||      |       |                                             |
                   |       |                       |                |          ||      ||      |       |                                             |
                   |       |                       |                |          ||      ||      |       |                                             |
                   |       |                       |                |          ||      ||      |       |                                             |
                   |       |                       |                |          ||      ||      |       |                                             |
                   |       |                       |                |          ||      ||      |       |                                             |
                   |       |                       |                |          ||      ||      |       |                              ···············+
                   |       |                       |                |          ||      ||      |       |                       +------------+
                   |       |                       |                |          ||      ||      |       |                       | [:compiler |
                   |       |                       |                |          ||      ||      |       |                       | -2/definit |
                   |       |                       |                |          ||      ||      |       |                       |    ion     |
                   |       |                       |                |          ||      ||      |       |+------------+         | #propagato |
                   |       |         +------------+|                |          ||      ||      |       || propagator |         | rs.infra.i |
                   |       |         | :cell/anon ||                |          ||      ||      |       || s.infra.id |         | ds.NodeId{ |
                   |       |         |   ymous    |v················+··········++      ||      +·······v| s.NodeId@5 |········>|   :uuid    |
                   |       |         +------------+                 |          |       ||               |  f7da66d   |         |   #uuid    |
                   |       |                                        |          |       ||               +------------+         | "b55a3de8- |
                   |       |                                        |          |       ||                                      | 75f6-3676- |
                   |       |                                        |          |       ||                                      | b8f9-467d0 |
                   |       |                                        |          |       ||                                      | 3fce284"}] |
                   |       |                                        |          |       ||                                      +------------+
                   |       |                                        |          |       ||
                   |       |                                        |          |       ||
                   |       |                                        |          |       ||
                   |+------------+                                  |          |       ||
                   || [:compiler |                                  |          |       ||
                   || -2/definit |                                  |          |       ||
                   ||    ion     |                                  |          |       ||
                   || #propagato |                                  |          |       +>
                   || rs.infra.i |                    +------------+|          | +------------+
                   || ds.NodeId{ |                    | :cell/anon ||          | | :cell/anon |
                   v|   :uuid    |                    |   ymous    |<··········+ |   ymous    |
                    |   #uuid    |                    +------------+             +------------+
                    | "7dcfae05- |
                    | 3654-3d30- |
                    | b182-df2e1 |
                    | 281f771"}] |
                    +------------+
```

</details>

Run `lain run examples/guide/relations.lain`. The three instances infer
`b = 3`, `total = 5`, and `a = 2` from different known endpoints. The final
wire emits `9` from right to left. The terminal library also supplies
`constraint:+`. This is the same composition of addition and subtraction
used in the constraint-propagation example in SICP.
[SICP §3.3.5](https://sarabander.github.io/sicp/html/3_002e3.xhtml#g_t3_002e3_002e5)

## Structures and partial lists

The fields of a `struct` are live cells named by symbols. A
quoted symbol supplies each field name. Use `(slot 'key)` in a pipe to observe
a field, or `(p:slot 'key cell object)` to connect a cell to the field in both
directions. `(quote key)` spells out the same literal as `'key`. A structure can gain fields as information arrives. If a
downstream operation needs several fields, make those fields its inputs.

```lain
(define fill-temperature
  (network [partial]
    (let-cell [reading]
      (p:slot 'temperature reading partial)
      (-> 12 reading)
      reading)))

(define reading
  (struct
    'temperature -4
    'unit 'celsius))

(define partial
  (struct
    'unit 'celsius))

(|> reading (slot 'temperature) console:out)

(define measured (fill-temperature partial))

(|> measured console:out)

(|> (tracer:network measured)
    (visualize)
    console:out)
```

Captured from `structure.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                                                                                                    +------------+         +------------+           +------------+
                                                                                                    | :cell/anon |         | :cell/anon |           | :cell/anon |
                                                                                                    |   ymous    |<+     +>|   ymous    ||+········^|   ymous    |
                                                                                                    +------------+||     | +------------+||        |+------------+
                                                                                                                  ||     |               ||        |
                                                                                                                  ||     |               ||        |
                                                                                                                  ||     |               ||        |
                                                                                                                  ||     | +------------+||        |
                                                                                                                  ||     | | propagator |||        |+------------+
                                                                                                                  ||     | | s.infra.id |||        || :cell/anon |
                                                                                                                  ||     ||| s.NodeId@d |||        ||   ymous    |<·····+
                                                                                                                  ||     |||  ce9513f   |||        |+------------+|     |
                                                                                                                  ||     ||+------------+||        |              |     |
                                                                                                                  ||     ++·+    +>    +·++········+              |     |
                                                                                                                  ||      | |    ||    | ||                       |     |
                                                                                                                  ||      | |    ||    | ||                       |     |
                                                                                                                  ||      | |    ||    | ||                       |     |
                                                                                                                  ||      | |    ||    | ||                       |     |
                                                                                                                  ||      | |    ||    | ||                       |     |
                                                               <··················································++······+ |    ||    | ||                       |     |
                                                        +------------+                                            ||        |    ||    | ||                       |     |
                                                        | [:compiler |                                            ||        |    ||    | ||                       |     |
                                                        | -2/definit |                                            ||        |    ||    | ||                       |     |
                                                        |    ion     |                                            ||        |    ||    | ||                       |     |
                                                        | #propagato |         +------------+                     ||        |    +v    | ||                       |     |
                                     +------------+     | rs.infra.i |         | propagator |                     |+········++--------+| ||                       |     |+--------+             +------------+   +------------+
                                     | :cell/anon |     | ds.NodeId{ |         | s.infra.id |                     +·········>| struct |<·++·······················+·····+| struct |             | :cell/anon |   | :cell/anon |
                                     |   ymous    ||    |   :uuid    ||        | s.NodeId@1 |··············+                 +--------+                           |     |+--------++···········^|   ymous    |+·>|   ymous    |
                                     +------------+|    |   #uuid    ||        |  5c72123   |              |                                                      |     |    +·    |           |+------------+| |+------------+
                                            ^      |    | "083a28e7- ||        +------------+              |                                                      |     |    |     |           |              | |
                                            |      |    | 13d4-3a84- ||               <················+   |                                                      |     |    |     |           |              | |
                                            |      |    | 92c3-7b094 ||                                |   |                                                      |     |    |     |           |              | |
                                            |      |    | 9536c36"}] ||                                |   |                                                      |     |    |     |           |              | |
                                            |      |    +------------+|                                |   |                                                      |     |    |     |           |              | |
                                            |      |                  |                                |   |                                                      |     |    |     |           |              | |
                                            |      |                  |                                |   |                                                      |     |    |     |           |              | |
                                            |      |                  |                                |   |                                                      |     |    |     |           |              | |
                                            |      |                  |                                |   |                                                      |     |    |     |           |              | |
                                            |      |                  |                                |   |                                                      |     |    |     |           |              | |
                                            |      |                  |                                |   |                                                      |     |    |     |           |              | |
                                            |      |                  |                                |   |                                                      |     |    |     |           |              | |
                                            |      |                  |                                |   |                                                      |     |    |     |           |              | |
                                            |      |                  |                                |   |                                                      |     |    |     |           |              | |
                    +------------+          |      |                  |                                |   |                                                      |     |    |     |           |              | |+------------+
                    | :cell/anon |          |      +···········+      |                                |   |                                                      |     |    |     |           |              | || :cell/anon |
                    |   ymous    |^·········+·············+    |      |                                |   |                                                      |     |    |+····+···········+··············++>|   ymous    |
                    +------------+|         |             |    |      |                                |   |                                                      |     |    ||    |           |              |||+------------+
                                  |         |             |    |      |                                |   |                                                      |     |    ||    |           |              |||
                                  |         |             |    |      |                                |   |                                                      |     |    ||    |           |              |||
                                  |         |             |    |      |                                |   |                                                      |     |    ||    |           |              |||
                                  |         |             |    |      |                                |   |                                                      |     |    ||    |           |              |||
                                  |         |             |    |      |                                |   |                                                      |     |    ||    |           |              |||
                                  |         |             |    |      |                                |   |                                                      |     |    ||    |           |              |||
                                  |         |             |    |      |                                |   |                                                      |     |    ||    |           |              |||
                                  |         |             |    |      |                                |   |                                                      |     |    ||    |           |              |||
                                  |         |             |    |      |                                |   |                                                      |     |    ||    |           |              |||
                                  |         |             |    |      |                                |   |                                                      |     |    ||    |           |              |||
                                  |         |             |    |      |                                |   |                                                      |     |    ||    |           |              |||
                                  |         |             |    |      |                                |   |                                                      |     |    ||    |           |              |||
                                  |         |             |    |      |                                |   |                                                      |     |    ||    |           |              |||
                                  |         |             |    |      |                                |   |               +------------+                         |     |    ||    |           |              |||
                                  |         |             |    |      |                                |   |               | [:compiler |                         |     |    ||    |           |              |||
                                  |         |             |    |      |                                |   |               | -2/definit |                         |     |    ||    |           |              |||
                                  |         |             |    |      |                                |   |               |    ion     |                         |     |    ||    +···········+              |||
                                  |         +·············+····v      |                                |   |               | #propagato |                         |     |    +v····+··························++|
   +------+                       +·······················++------+   |                                |   |               | rs.infra.i |                         +·····++--------++··························+ |+------------+
   | slot |···············································v| slot |   |                                |   |               | ds.NodeId{ |                         +·····>| struct |v····························+| :cell/anon |
   +------+                                                +------+   |                                |   |               |   :uuid    |^                        |     |+--------++····························^|   ymous    |
                                                              +^      |                                |   |               |   #uuid    ||                        |     |     ··································++------------+
                                                              ||      |                                |   |               | "7dcfae05- ||                        |     |
                                                              ||      |                                |   |               | 3654-3d30- ||                        |     |
                                                              ||      |                                |   |               | b182-df2e1 ||                        |     |
                                                              ||      |                                |   |               | 281f771"}] ||                        |     |
                                                              ||      |                                |   |               +------------+|                        |     |
                                                              ||      |                                |   |                     +·      |                        |     |
                                                              ||      |                                |   |                     |       |                        |     |
                                                              ||      |                                |   |                     |       |                        |     |
                                                              ||      |                                |   |                     |       |                        |     |
                                                              ||      |                                |   |                     |       |                        |     |
                                                              ||      |                                |   |                     |       |                        |     |
                                                              ||      |                                |   |                     |       |                        |     |
                                                              ||      |                                |   |                     |       |                        |     |
                                                              ||      |                                |   |                     |       |                        |     |
                                                              ||      |                                |   |                     |       |                        |     |
                                                              ||      |                                |   |                     |       |                        |     |
                                                              ||      |                                |   |                     |       |                        |     |
                                                              ||      |                                |   |                     |       |                        |+····+
                                                              ||      |                                |   |                     |       |                        ||   +------------+
                                                              ||      |                                |   |                     |       |                        ||   | [:compiler |
                                                              ||      |                                |   |                     |       |                        ||   | -2/definit |
                                                              ||      |                                |   |                     |       |                        ||   |    ion     |
                                                              ||      |                                |   |                     v       |          +------------+||   | #propagato |
                                     +------------+           ||      |         +---------+            |   |                +---------+  |          | propagator |||   | rs.infra.i |
                                     | fill-tempe |           ||      +········>| partial |            |   |  +············>| reading |  |          | s.infra.id |||   | ds.NodeId{ |
                           +········>|   rature   |···········++··············+ +---------+            |   |  |            |+---------+  +··········| s.NodeId@7 |<+  ||   :uuid    |
                           |         +------------+           ||              |      <+                |   |  |            |                        |  4299099   |    ||   #uuid    |
                           |                                  ||              |      ||                |   |  |            |                        +------------+    || "8db1ebe9- |
                           |                                  ||              |      ||                |   |  |            |                                          || de91-386a- |
                           |                                  ||              |      ||                |   |  |            |                                          || 9d4e-99c2f |
                           |                                  ||              |      ||                |   |  |            |                                          || 60c8358"}] |
                           |                                  ||              |      ||                |   |  |            |                                          |+------------+
                           |                                  ||              |      ||                |   |  |            |                                          |       ^
                           |                                  ||              |      ||                |   |  |            |                                          |       |
                           |                                  ||              |      ||                |   |  |            |                                          |       |
                           |                                  ||              |      ||                |   |  |            |                                          |       |
                           |                                  ||              |      ||                |   |  |            |                                          |       |
                           |                                  ||              |      ||                |   |  |            |                                          |       |
                           |                                  ||              |      ||                |   |  |            |                                          |       |
                           |                                  ||              |      ||                |   |  |            |                                          |       |
                           |                                  ||              |      ||                |   |  |            |                                          |       |
                    +------------+                            ||              |      ||                |   |  |            |                                          |       |
                    | [:compiler |                            ||              |      ||                |   |  |            |                                          |       |
                    | -2/definit |                            ||              |      ||                |   |  |            |                                          |       |
                    |    ion     |                            +>··············+······++················+   |  |            |                                          |       |
                    | #propagato |                      +------------++·······+······+>················+···v  |            |                                          |+------------+
+------------+      | rs.infra.i |                      | propagator ||       |+------------+          |+----+|            |                                          || propagator |
| :cell/anon |      | ds.NodeId{ |                      | s.infra.id ||       || fill-tempe | +········^| |> |<············+                                          || s.infra.id |
|   ymous    |·····>|   :uuid    |                      | s.NodeId@5 ||       v|   rature   |||        |+----+                                                        ^| s.NodeId@c |
+------------+      |   #uuid    |                      |  abb16ca   |        |+------------+++········+···^··························································+|  98930b7   |
                    | "5d599c23- |                      +------------+        |       ^·······+········+···+··························································++------------+
                    | 34df-3ab9- |                                            |       |       |        |   |                                                          |
                    | 9c34-bfc27 |                                            |       |       |        |   |                                                          |
                    | 5585796"}] |                                            |       |       |        |   |                                                          |
                    +------------+                                            |       |       |        |   |                                                          |
                                                                              |       |       |        |   |                                                          |
                                                                              |       |       |        |   |                                                          |
                                                                              |       |       |        |   |                                                          |
                                                                              |       |       |        |   |                                                          |
                                                                              |       |       |        |   |                                                          |
                                                                              |       |       |        |   |                                                          |
                                                                              |       |       |        |   |                                                          |
                                                                              |       |       |        |   |                                                          |
                                                                              |       |       |        |   |                                                          |
                                                                              |       |       |        |   |                                                          |
                                                                              |       |       |        |   |                                                          |
                                                                              |       |       |        |   |                                                          |
                                                                              |       |       |        |   |                                                          |
                                                                              |       |       |        |   |                                                          |
                                                                              |       |       |        |   |                                                          |
                                                                              |       |       |        |   |                                                          |                                          +------------+
                                                                              |+------------+ |        |   |                                         +----------+     |                                          | propagator |
                                                                              || :cell/anon | |        |   |                                         | measured |<····+                                          | s.infra.id |
                                                                              v|   ymous    | |        |   |                                         +----------++··············································+| s.NodeId@c |
                                                                               +------------+ |        |   |                                                     |                                              ||  993b9cb   |
                                                   +··········································+········+···+                                                     |                                              |+------------+
                                                   |                                          |        |                                                         |                                              |       ^··+
                                                   |                                          |        |                                                         |                                              |       |  |
                                                   |                                          |        |                                                         |                                              |       |  |
                                                   |                                          |        |                                                         |                                              |       |  |
                                                   |                                          |        |                                                         |                                              |       |  |
                                                   |+·········································+        |                   +------------+                        +··············································+·······+  |
                                                   ||                              +----+              |                   | propagator |                                                       +------------+  |    +----+|
                                                   ||                              | |> |+·············+                   | s.infra.id |                                                       | :cell/anon |  +···>| |> |v
                                                   ||                              +----+|                 +··············>| s.NodeId@d |                                                       |   ymous    |<·····++----+
                                                   ||                                 |  |                 |              ||  63cfa78   |                                                       +------------++·········^
                                                   ||                                 |  |                 |              |+------------+                                                                               |
                                                   ||                                 |  +·················+··············+·····························································································+
                                                   ||                                 |                    |              |
                                                   ||                                 |                    |              |
                                                   ||                                 |                    |              |
                                                   ||                                 |                    |              |
                                                   ||                                 |                    |              |                                            +------------+
                                                   ||                                 |                    |+·············+                                            | :cell/anon |
                                                   ||                                 |                    || +·······················································^|   ymous    |
                                                   ||                                 |                    ||++·······················································++------------+
                                                   ||                                 |                    ||||
                                                   ||                                 |                    ||||
                                                   ||                                 |                    ||||
                                                   ||                                 |                    ||||
                                                   ||                                 |                    ||||
                                                   ||                                 |                    ||||
                                                   ||                                 |                    ||||
                                                   ||                                 |                    ||||
                                                   ||                                 |                    ||||+···········································>
                                                   ||                                 |                    <++||           +------------+           +------------+
                                     +------------+||                                 |                 +----+||           | propagator |           | propagator |
                                     | :cell/anon |||                                 +················>| |> |<+··········+| s.infra.id |           | s.infra.id |
                                     |   ymous    |<+                                                   +----++···········>| s.NodeId@3 |          || s.NodeId@6 |
                                     +------------+                                                        ^               |  d5edf2a   |          ||  8f5a8f5   |
                                                                                                           |               +------------+          |+------------+
                                                                                                           +·······································+
```

</details>

Run `lain run examples/guide/structure.lain`. It emits `-4` and `12`.
Lists also carry partial information. `(list)` supplies a known end.
`(cons head tail)` can expose the head while the tail is still pending.
`car` and `cdr` observe those ports. Use `(list)` when constructing
a known empty tail.

## Lazy branches, delayed calls, and tail recursion

A `network` declares a callable before its body is needed. Application can
connect to open argument cells. A lazy `if` waits to declare the selected
branch. Keep recursive calls inside that branch so a pending condition
doesn't expand the next invocation. The eager `select` operator chooses
between already constructed input cells.

```lain
(define sum-to
  (network [n total]
    (if (<= n 0)
      total
      (sum-to (- n 1) (+ total n)))))

(define answer (sum-to 5 0))

(|> answer console:out)

(|> (tracer:network answer)
    (visualize)
    console:out)
```

Captured from `recursion.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                                                                        +------------+                          +--------+
                                                                        | :cell/anon |                         || sum-to |
                                                                        |   ymous    |                         |+--------+
                                                                        +------------+                         |     ^
                                                                               ^                               |     |
                                                                               |                               |     |
                               +·········································+     |                               |     |
                               |  +------------+                         |     v                               |     |
                 +------------+|  | propagator |                         |+--------++··························+     |
                 | :cell/anon ||  | s.infra.id |                       +·v| sum-to |<·+                              |
                 |   ymous    |^  | s.NodeId@b |                       | |+--------+  |                              |
                 +------------+|  |  80f7aec   |                       | |    +^      |                              |
                               |  +------------+                       | |    ||      |                              |
                               |         ^··+                          | |    ||      |                              |
                               +·········+··+··························+·+    ||      |                              |
                                         |  |                          |      ||      |                              |
                                         |  |                          |      ||      |                              |
                                         |  |                          |      ||      |                              |
                                         |  |                          |      ||      |                       +------------+
                                         |  |                          |      ||      |                       | [:compiler |
                                         |  |                          |      ||      |                       | -2/definit |
                                         |  |                          |      ||      |                       |    ion     |
                                         |  |        +------------+    |      +>      |                       | #propagato |
       +·····························++----+|        | propagator |    |+------------+|                       | rs.infra.i |
       |      +······················>| |> |v·······+| s.infra.id |    || :cell/anon ||                       | ds.NodeId{ |
       |      |                      |+----++·······v| s.NodeId@1 |    ||   ymous    ||                      ^|   :uuid    |
       |      |                +·····+···^           |  5c72123   |    |+------------+|                      ||   #uuid    |
       |      |                |     |   |           +------------+    |              |                      || "5d599c23- |
       |      |                |     |   |                             |              |                      || 34df-3ab9- |
       |      |                |     |   |                             |              |                      || 9c34-bfc27 |
       |      |                |     |   |                             |              |                      || 5585796"}] |
       |      |                |     |   |                             |              |                      |+------------+
       |      |                |     |   |                             |              |                      |
       |      |                |     |   |                             |              |                      |
       |      |                |     |   |                             |              |                      |
       |      |                |     |   |                             |              |                      |
       |      |                |     |   |                             |              |                      |
       |      |                |     |   |                             |              |                      |
       v      |                |     |   |                             |              |                      |
+------------+|                |     |   |                             |+------------+|                      |
| propagator ||                |     |   |           +------------+    || propagator ||                      |
| s.infra.id ||                |     |   |           | :cell/anon |    || s.infra.id ||                      |
| s.NodeId@5 ||                |     |   |           |   ymous    |    v| s.NodeId@7 ||                      |
|  abb16ca   |                 |     |   |           +------------+     |  4299099   ||                      |
+------------+                 |     |   |              +···^           +------------+|                      |
                               |     |   |              |   |                         |                      |
                               |     |   |              |   |                         |                      |
                               |     |   |              |   |                         |                      |
                               |     |   |              |   |                         |                      |
                               |     |   |              |   |                         +···········>          |
                               |     |   |              |   |                              +------------+    |
                               |     |   |              |   |                              | [:compiler |    |
                               |     |   |              |   |                              | -2/definit |    |
                               |     |   |              |   |                              |    ion     |    |
                               |     |   |              |   |                              | #propagato |    |
                 +------------+|     |+----+            |+----+                            | rs.infra.i |    |
                 | :cell/anon ||     || |> |············v| |> |^+······+                   | ds.NodeId{ |    |
                 |   ymous    |v·····++----+             +----+||      |                  ||   :uuid    |    |
                 +------------+                             |  ||      |                  ||   #uuid    |    |
                                                            |  ||      |                  || "7dcfae05- |    |
                                                            |  ||      |                  || 3654-3d30- |    |
                                                            |  ||      |                  || b182-df2e1 |    |
                                                            |  ||      |                  || 281f771"}] |    |
                                                            |  ||      |                  |+------------+    |
                                                            |  ||      |                  |                  |
                                                            |  ||      |                  |                  |
                                                            |  ||      |                  |                  |
                                                            |  ||      |                  |                  |
                                                            |  ||      |                  |                  |
                                                            |  ||      |+------------+    |                  |
                                                            |  ||      || propagator |    |                  |
                                                            |  ||      || s.infra.id |    |                  |
                                                            |  |+······v| s.NodeId@1 |    |                  |
                                                            |  |        |  2c85887   |    |                  |
                                                            |  |        +------------+    |                  |
                                                            |  |                          |                  |
                                                            |  |                          |                  |
                                                            v··+                          |                  |
                                                       +--------+                         |+------------+    |
                                                       | answer |<························+| :cell/anon |    |
                                                       +--------+                          |   ymous    |····+
                                                                                           +------------+
```

</details>

Run `lain run examples/guide/recursion.lain`. The console emits `15` for the supplied `5`. Each recursive call waits
inside the nonterminal branch. The recursive call is the
final expression of its branch, so it is in tail position. Each invocation can
still contribute retained graph structure. Tail position gives no constant
space guarantee. A branch that has already been declared can remain in the
network after a condition changes.

For reuse across files, see [imports and project extensions](projects.md#import-source-and-host-extensions).
Manifest sources load during project startup. An explicit `load-lain`
inside a lazy branch waits until the branch is selected.

## Reactivity and temporal truth maintenance

A clock publishes new events into a persistent network. The event identity
and epoch distinguish equal payloads arriving at different times. Use a bounded
`history` for recent publications. With an ordinary scalar cell, another
publication of a different scalar may instead produce contradiction.
[Event window and live clock examples](tutorial.md#maintain-a-bounded-window)

Temporal truth maintenance (TTMS) keeps track of why a value is supported. A premise can
support an input and the results derived from it. Updating that premise at a
newer epoch changes which supported candidates are current. Two active
incompatible candidates can cause contradiction. Withdrawing one of their
premises can leave the other as the supported answer. Pending information can
become usable after the first supported contribution arrives.

```lain
(define estimate
  (let-cell [reading]
    (premise-input 10 'early-reading 0 reading)
    (premise-input 20 'revised-reading 0 reading)
    (premise-retract 'early-reading 1 reading)
    reading))

(when (= estimate 20)
  (|> "revised estimate accepted" console:out))

(|> (tracer:network estimate)
    (visualize)
    console:out)
```

Captured from `alternatives.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
+------------+   +------------+                          +------------+                                             +------------+
| :cell/anon |   | :cell/anon |                          | premise-re |                                             | :cell/anon |
|   ymous    |<+ |   ymous    |<·········+               |   tract    ||                                            |   ymous    |<·························+
+------------+|| +------------+|         |               +------------+|                                            +------------+|                         |
              ||               |         |                             |                                                          |                         |
              ||               |         |                             |                                                          |                         |
              ||               |         |                             |                                                          |                         |
              ||               |         |                             |                                                          |                         |
              ||               |         |                             |                                                          |                         |
              ||               |         |                             |                                                          |                         |
              ||               |         |                             |                                                          |                         |
              ||               |         |                             |                                            +------------+|                         |
              ||               |         |                             |                                            | :cell/anon ||                         |
              ||               |         |                             |                      +····················^|   ymous    ||                         |
              ||               |         |                             |                      |                    |+------------+|                         |
              ||               |         |                             |                      |                    |              |                         |
              ||               |         |                             |                      |                    |              |                         |
              ||               |         |                             |                      |                    |              |                         |
              ||               |         |                             |                      |                    |              |                         |
              ||               |         |                             |               ·······+····················+              |                         |
+------------+||               |         |                             |        +------------+|    +------------+                 |                         |
| :cell/anon |||               |         |                             |        | premise-re ||    | :cell/anon |                 |                         |
|   ymous    |<++··············+·+       |                             +·······^|   tract    |v···>|   ymous    |                 |                         |
+------------+|||              | |       |                                     |+------------+|    +------------+                 |                         |
              |||              | |       |                                     |       ^+     |                                   |                         |
              |||              | |       |                                     |       ||     |                                   |                         |
              |||              | |       |                                     |       ||     |                                   |                         |
              |||              | |       |                                     |       ||     |                                   |                         |
              |||              | |       |                                     |       ||     |                                   |                         |
              |||              | |       |                                     |       ||     |                                   |                         |
              |||              | |       |                                     |       ||     |                                   |                         |
              |||              | |       |                                     |       ||     |                                   |                         |
              ||+··············+·+·······>                                     |       <+     |                                   |                         |
              ||               | |+------------+                               |+------------+|                                   |                         |
              |+···············+·+| premise-in |                               || :cell/anon ||                                   |                         |
              +················+·^|    put     |<·····························+||   ymous    ||                                   |                         |
              +··················++------------+|                             ||+------------+|                                   |                         |
              |                  |       ^      |                             ||              |                                   |                         |
              |                  |       |      |                             ||              |                                   |                         |
              |                  |       |      |                             ||              |                                   |                         |
              |                  |       |      |                             ||              |                                   |                         |
              |                  |       |      |                             ||              |                                   |                         |
              |                  |       |      |                             ||              |                                   |                         |
              |                  |       |      |                             ||              |                                   |                         |
              |                  |       |      |                             ||              |                                   |                         |
              |                  |       |      |                             ||              |                                   |                         |
              |                  |       |      |                             ||              |    +------------+                 |                         |
              |                  |       |      |                             ||              |    | [:compiler |                 |                         |
              |                  |       |      |                             ||              |    | -2/definit |                 |                         |
              |                  |       |      |                             ||              |    |    ion     |                 |                         |
              |                  |       |      |                             ||              |    | #propagato |                 +························+|
+------------+|                  |       |      |                             || +---------+  |    | rs.infra.i |                      +----------+        ||
| :cell/anon ||                  |       |      +·····························++>| reading |<·+    | ds.NodeId{ |+····················>| estimate |<·····+ ||
|   ymous    |v··················+       |                      +···············++---------++·····>|   :uuid    ||                     +----------+|     | ||
+------------+                           |                      |      +··············>            |   #uuid    |                                  |     | ||
                                         |                      |      |                           | "5d599c23- |                                  |     | ||
                                         |                      |      |                           | 34df-3ab9- |                                  |     | ||
                                         |                      |      |                           | 9c34-bfc27 |                                  |     | ||
                                         |                      |      |                           | 5585796"}] |                                  |     | ||
                                         |                      |      |                           +------------+                                  |     | ||
                                         |                      |      |                                                                           |     | ||
                                         |                      |      |                                                                           |     | ||
                                         |                      |      |                                                                           |     | ||
                                         |                      |      |                                                                           |     | ||
                                         |                      |      |                                                                           |     | ||
                                         |                      |      |                                                                           |     | ||
                                         |                      |      |                                                                           |     | ||
                                         |                      |      |                                                                           |     | ||
                                         |                      |      |                                                                           |     | ||
                                         |                      |      |                                                                           |     | ||
                                         |                      |      |                                                                           |     | ||
                                         |                      |      |                                                                           |     | ||
                                         |                      |      |                                                                           |     | ||
                                         |                      v      |                                                                           |     | +>                           +------------+
                                  +------------+         +------------+|        +------------+                                            +---+    |     |+---+                         | propagator |
                                  | premise-in |         | premise-in ||        | :cell/anon |                                            | = |    +·····>| = |^·······················+| s.infra.id |
                                  |    put     |········>|    put     |^·······^|   ymous    |                                            +---+           +---++·······················v| s.NodeId@8 |
                                  +------------++·······++------------++·······++------------+                                              ················>+                         ||  8db5c91   |
                                                |       |       ^·····++··························+                                                         ||                         |+------------+
                                                |       |       |     ||                          |                                                         ||                         |
                                                |       |       |     ||                          |                                                         ||                         |
                                                |       |       |     ||                          |                                                         ||                         |
                                                |       |       |     ||                          |                                                         ||                         |
                                                |       |       |     ||                          |                                                         ||                         |
                                                |       |       |     ||                          |                                                         ||                         |
                                                |       |       |     ||                          |                                                         ||                         |
                                                |       |       |     ||                          |                                                         ||                         |
                                                |       |       |     ||                          |                                                         ||                         |
                                                |       |       |     ||                          |                                                         ||                         |
                                                |       |       |     ||                          |                                                         +>                         |
                                                |       |       |     ||                          |                                                   +------------+                   |
                                                |       |       |     ||                          |                                                   | :cell/anon |                   |
                                                |       |       |     ||                          |                                                   |   ymous    |                   |
                                                |       |       |     ||                          |                                                   +------------+                   |
                                                |       |       |     ||                          |                                                                                    |
                                                |       |       |     ||                          |                                                                                    |
                                                |       |       |     ||                          |                                                                                    |
                                                |       |       |     ||                          |                                                                                    |
                                                |       |       |     ||                          |                                                                                    |
                                  +------------+|       |       |     ||                          |+------------+                                                                      |
                                  | :cell/anon ||       |       |     ||                          || :cell/anon |                                                                      |
                                  |   ymous    |v·······+       |     |+··························v|   ymous    |                                                                      |
                                  +------------+                |     |                            +------------+                                                                      |
                                                                |     |                                                                                                                |
                                                                |     |                                                                                                                |
                                                                |     |                                                                                                                |
                                                                |     |                                                                                                                |
                                                                |     +····················································>                                                           |
                                                                |                                                   +------------+                                     +------------+  |
                                                                |                                                   | :cell/anon |                                     | :propagato |  |
                                                                +···················································|   ymous    |                                     | r/anonymou |<·+
                                                                                                                    +------------+                                     |     s      |
                                                                                                                                                                       +------------+
```

</details>

Run `lain run examples/reference/alternatives.lain`. It emits
`revised estimate accepted`. In a running clock project, use
`(session:retract 'clock-1-enabled)` and `(session:assert 'clock-1-enabled)` to change the activity of
a premise while the program stays open. For operators that preserve input
content or attach support across a callable, see the
[premise reference](reference/language.md#premises-and-retraction).

## Dependency-directed backtracking

Dependency-directed backtracking (DDB) uses a failed result's support to decide
which choices to revisit. A search can record a no-good for the combination of
assumptions that caused a failure, withdraw one contributing choice, and try
another at a fresh epoch. For example, if a failed target depends on choosing
a route and a time window but has no dependency on vehicle color, revisiting
the color would leave the failure in place.

The terminal preview provides premise-supported propagation and retraction.
Heuristic and the companion research experiments build choice, learning, and
repair operators on top of that. The companion experiments supply `amb`, `learn`, and `backtrack` through
their research environment. The experimental World library provides explicit
branches, observations, and replay for reasoning about candidate actions.

In the companion research checkout, this example tries two procedures against
the same target. The first returns `6` and fails the requirement for `15`.
The failure evidence identifies the active choice. Repair tries the second
procedure, which returns `15`, and the driver reports `:decision 2` and the
surviving support.

```bash
clojure -M -m examples.lain.amb.file-premise-selection
```

[World API](world-api.md) · [DDB research examples](https://github.com/Semi-0/datalog-research/blob/2bcdc5093f45d9a0c1d35bf9080ec33e848623fa/propagators/doc/dependency-directed-backtracking.md)

Continue with [inspection and rendering](reference/inspection.md) and
[dependency-aware host extensions](reference/host.md#extend-dependency-tracking-and-cell-merge).
