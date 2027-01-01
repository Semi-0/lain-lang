# Language

## Forms

A Lain source file contains expressions. A literal supplies a value and a
symbol refers to a cell. Application connects argument cells to an operator.
Use `list` for linked lists and the terminal library's `struct` for named
slots. Source maps written with braces are outside this preview's grammar.

| Form | Meaning |
| --- | --- |
| `'name`, `(quote name)` | Supply a literal symbol. |
| `(define name expression)` | Bind a name to the result of an expression. |
| `(let [name expression …] …)` | Introduce derived bindings within a body. |
| `(let-cell [name …] …)` | Allocate local open cells before connecting constraints in the body. |
| `(network [argument …] …)` | Make a callable network. Its last body expression supplies the main result. Use `& rest` for a linked list of extra arguments. |
| `(operator argument …)` | Apply an operator, including a network stored in a cell. |
| `(if condition then else)`, `(when condition …)` | Install the selected topology when the condition is usable. |
| `(cond [condition expression … else expression])` | Install a branch selected by conditions in order. The optional `else` comes last. |

## Quoted names and source migration

Write `'field` or `(quote field)` to pass a symbol as data. The reader
rejects a bare token such as `:field`. A source definition takes both a
name and a value expression. Use `let-cell` inside a network when an open
port is part of the network's interface.

From the matching compiler checkout, the migration tool scans `.lain`
files and Markdown code fences tagged `lain`. It ignores strings, comments,
prose, and fenced host code or output.

```bash
clojure -M:quote-literals --check path/to/project
clojure -M:quote-literals --write path/to/project
```

[Compiler migration tool](https://github.com/Semi-0/lain-compiler/blob/5b79e7733543d61601334d6b9f4a6a62b7f36236/dev/propagators/compiler/dev/quote_literals.clj)

## Calculate a fare from partial inputs

[fare.lain](../../examples/reference/fare.lain) collects surcharges as a
linked list, applies addition to the resulting inputs, and enforces a minimum
fare. The two calls supply different numbers of inputs.

```lain
(define fare
  (network [distance & surcharge]
    (let [base (apply + (cons (* 2 distance) surcharge))]
      (cond [(< base 10) 10
             else base]))))

(define standard-fare (fare 3))

(|> standard-fare console:out)
(|> (apply fare (list 8 3)) console:out)

(|> (tracer:high-level standard-fare)
    (visualize)
    console:out)
```

Captured from `fare.lain`.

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

```bash
printf '(session:quit)\n' | lain run examples/reference/fare.lain
```

The value lines are `10` and `19`, each followed by console metadata.

## Default compiler primitives

| Group | Symbols and behavior |
| --- | --- |
| Arithmetic, comparison, and text | `+`, `-`, `*`, `/`, `<`, `<=`, `>`, `>=`, `=`, `not`, and `str`. |
| Cell connections | `(-> a b …)` connects adjacent cells left to right. `(<-> a b …)` connects each pair in both directions. Arithmetic operators need their inputs. Use an explicit relation such as `constraint:+` when you want to solve for different ports. |
| Routing | `(switch value condition [out])` forwards a value when the condition permits it. `(select condition then else [out])` forwards the chosen input. `(branch condition then-in then-out else-in else-out)` provides separate output cells. The terminal library also provides a one-argument `switch` stage constructor. |
| Linked lists | `list`, `cons`, `car`, and `cdr`. `p:cons`, `p:car`, and `p:cdr` also support explicit cell wiring. `(apply operator arguments)` applies a callable to a linked list of arguments. |
| Compound slots | `((slot 'field) collection)` reads a named field. `(-> value ((slot 'field) collection))` supplies it. See [explicit propagators](../language-guide.md#explicit-propagators) for bidirectional wiring. |
| Predicates | `nothing?`, `contradiction?`, `value?`, `symbol?`, `string?`, `number?`, `boolean?`, `cell?`, `network?`, `closure?`, `behavior?`, and `tms?`. A pending input generally leaves the predicate result pending. |
| Compiler-level topology | `call-graph` / `p:call-graph` inspect a callable, and `execute-sub-env` evaluates in a child environment. See the compiler reference for those operator contracts. |

Square brackets in signature descriptions mark optional arguments when they
enclose a single argument like `[out]`. In a fenced Lain program, brackets
appear exactly as the reader expects them.

## Premises and retraction

`premise-input` contributes a value supported by a premise.
`premise-content-input` preserves the full upstream cell content in the
contribution. Each form takes a value, premise, epoch, and optional output
cell. `(premise-believe premise epoch out)` and
`(premise-retract premise epoch out)` update the activity of that premise.
Newer epochs determine the current state. `tms-closure` preserves distributed
input state across a callable. `premise-closure` and
`distributed-premise-closure` attach definition support to a callable.

[alternatives.lain](../../examples/reference/alternatives.lain) contributes
two readings to the same cell. The higher epoch retracts the early reading and
the guard can use the surviving estimate.

```lain
(define estimate
  (let-cell [reading]
    (premise-input 10 'early-reading 0 reading)
    (premise-input 20 'revised-reading 0 reading)
    (premise-retract 'early-reading 1 reading)
    reading))

(when (= estimate 20)
  (|> "revised estimate accepted" console:out))

(|> (tracer:high-level estimate)
    (visualize)
    console:out)
```

Captured from `alternatives.lain`.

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

```bash
printf '(session:quit)\n' | lain run examples/reference/alternatives.lain
```

The value line is `revised estimate accepted`. See the pinned
[compiler syntax guide](https://github.com/Semi-0/lain-compiler/blob/5b79e7733543d61601334d6b9f4a6a62b7f36236/doc/syntax-design.md)
and [primitive bindings](https://github.com/Semi-0/lain-compiler/blob/5b79e7733543d61601334d6b9f4a6a62b7f36236/src/propagators/compiler/compiler/basis.clj)
for the detailed implementation.
