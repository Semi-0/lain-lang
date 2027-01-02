# How to write Lain

> **Research preview.** Expect bugs and inconsistencies in the language,
> tooling and documentation. Interfaces may change between previews.
> [Report a problem](https://github.com/Semi-0/lain-lang/issues) with a small example and what you expected.

> There is no past or future for Lain.
>
> Everything is a network. Everything is in the present.

Try calling a function you haven’t written yet. In a [live session](cli.md),
enter these two forms.

<!-- lain: session=late -->
```lain
(define answer (later 41))

(|> answer console:out)
```

The call is already there. So is the connection to the console. The only
thing missing is the meaning of `later`. Give it one in the same session.

<!-- lain: session=late -->
```lain
(define later
  (network [value]
    (+ value 1)))
```

```text
42
```

You never called `later` a second time. The original call was still part
of the network when its definition arrived. That’s **late binding**.
[Inspect the waiting call and its graph](reference/inspection.md#inspect-a-late-bound-call).

**Lazy evaluation** answers a related question. When does Lain need to
build a computation? A [lazy branch](#bind-a-function-through-a-lazy-branch)
can wait for a condition before building the selected function. You can
even [sum the beginning of a list](#sum-an-unfinished-list) while its
tail is unknown. Try [growing a Fibonacci list on demand](../README.md#grow-a-fibonacci-list-on-demand).

The present still carries history. Clocks tick, effects happen in order,
and [truth maintenance](#reactivity-and-temporal-truth-maintenance)
records which version of a premise supports a value.

## Think in relationships

**Everything is a network** means that writing an expression builds
connections between cells. A call such as `(+ price tax)` connects two
inputs to a sum. A constraint can give the same three cells more ways
to inform one another. Try this in a fresh terminal session.

```lain
(constraint:+ price tax total)
(-> 3 tax)
(-> 12 total)
price
```

The last line prints `9`. When you declared the constraint, none of the
three cells had a value. Once `tax` and `total` were known, the constraint
could infer `price`. In a fresh session, supply `price` and `tax` instead
and the same constraint infers `total`.
[Build that constraint from three arrows](#compose-directional-and-multidirectional-relationships).

Start with the relationship you want the network to maintain. For a sum, ask
which of its three ports can supply information and what can be inferred from
the other two. For a clock, ask which ticks count, which premises support them,
and what should happen when a premise is withdrawn. The same network can
receive information after its declarations have settled.

This guide adapts the relationship-first approach to the compiler and
libraries in the terminal preview. Start with the clock tutorial for a first
run. [How to Think in Lain](https://github.com/Semi-0/heuristic/blob/main/docs/how-to-think-in-lain.md) · [Clock tutorial](tutorial.md)

### Connect cells with `->` and `<->`

Which end of a connection can supply information? Use `(-> source target)`
when information should flow from `source` to `target`. Use `(<-> left right)`
when either cell can tell the other what it knows. Both connections stay in
the network, so you can wire the cells before any values arrive.

Try both in a fresh terminal session. Give only the **right-hand** cell of
each pair a value, then inspect all four cells.

```lain
(-> source target)
(<-> left right)

(-> 42 target)
(-> 42 right)

source
target
left
right
```

The last four expressions print these values in order.

```text
<pending>
42
42
42
```

`source` stays pending because the arrow points toward `target`. The two-way
wire lets `42` travel from `right` back to `left`. It also works in the other
direction. Try changing `(-> 42 right)` to `(-> 42 left)` in a fresh session.

The arrows connect cells. They do not give arithmetic an inverse.
`(<-> (* price 3) total)` lets `total` supply information to the product
cell, but `*` still needs `price`. To infer the price, add the reverse
calculation `(-> (/ total 3) price)`.

### What does `if` switch?

`if` selects which branch supplies its result. When a branch builds a
wire, changing the condition later leaves that wire in the network.
This applies to both the `then` and `else` branches. If each branch wires
a different source directly to the same target, both sources can end up
connected and disagree about the target's value.

Compare these two placements of `->` in a fresh terminal session.
First enable the connection, then withdraw that premise and supply
`false`. Only then give `source` a value.

```lain
(define enabled (let-cell [port] port))
(define source (let-cell [port] port))
(define wired (let-cell [port] port))
(define selected (let-cell [port] port))

(if enabled (-> source wired) false)
(-> (if enabled source 0) selected)

(premise-input true 'mode 1 enabled)
(premise-retract 'mode 2 enabled)
(premise-input false 'off 3 enabled)
(premise-input 9 'reading 1 source)

wired
selected
```

The last two reads show which relationship each expression built.

| Expression | Result after the late reading | Why |
| --- | --- | --- |
| `(if enabled (-> source wired) false)` | `wired` receives `9` | The true branch installed a direct wire. The `false` result belongs to the `if` expression itself. |
| `(-> (if enabled source 0) selected)` | `selected` receives `0` | The wire carries the current result of `if`, which now selects the fallback. |

With `(<-> source wired)` inside the branch, both directions persist.
Try supplying the late reading to `wired` and inspecting `source`.
When the output should follow a changing condition, **wire the result
of `if` to the output**. A `switch` can leave a previously forwarded
value visible. [Compare the two with changing premises](#conditions-and-changing-inputs).

## Expressions, cells, and scope

| Expression | What it connects or returns |
| --- | --- |
| `42`, `"sample"`, `'ready`, `true`, `false`, `nil` | A cell containing a literal. `nil` and `false` are concrete values. |
| `'field`, `(quote field)` | A cell containing the symbol `field`, independent of any lexical binding with that name. |
| `x` | The cell for the lexical binding. A binding can exist before any value arrives. |
| `(-> a b c)` | Connect `a` to `b` and `b` to `c`. Information flows left to right. |
| `(<-> a b c)` | Connect each adjacent pair in both directions. Information can reach all three cells from any one of them. |
| `(define x expression)` | Bind a name to an expression. Inspect `x` to see the cell's value. |
| `(let [x expression] body…)`, `(let-cell [x y] body…)` | Introduce local bindings or open cells. Their bodies return the final expression. |
| `(network [x y] body…)`, `(network [head & tail] body…)` | Declare a callable network. A rest parameter receives a linked list. |
| `(operator x y)`, `(apply operator (list x y))` | Apply an operator directly or through a linked argument list. |
| `(when input body…)` | Wait for usable information, including a usable `false`, before declaring the body. |
| `(if condition then else)`, `(cond [test value else fallback])` | Declare only the selected branch. A pending condition leaves the result pending. |
| `(list x y)`, `(cons head tail)` | Construct a complete linked list or a prefix whose tail can arrive later. |
| `(struct 'key x)`, `((slot 'key) object)` | Construct a compound value and read a named cell within it. |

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

(|> (tracer:high-level sum)
    (visualize)
    console:out)
```

Captured from `expressions.lain`.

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

Run `lain run examples/guide/expressions.lain`. The console emits values
`5`, `8`, `7`, `:freezing`, and `available`. Enter `(session:quit)` to finish.

### Sibling calls and lexical scope

A network remembers the cells in the scope where you defined it. Here
`make-adder` returns a network. Each call gives its parameter `x` a
separate cell. The three returned networks all receive the same input,
which we’ve also called `x` to show which name each expression uses.

In a fresh `lain` session, enter these forms.

<!-- lain: session=lexical-scope -->
```lain
(define make-adder
  (network [x]
    (network [y]
      (+ x y))))

(define add-two (make-adder 2))

(define add-eight (make-adder 8))

(define add-later (make-adder later))

(define x 4)

(|> (add-two x) console:out)

(|> (add-eight x) console:out)

(|> (add-later x) console:out)
```

```text
6
12
<pending>
```

At the prompt, `x` is `4`. Inside `(+ x y)`, `y` receives that `4` and
`x` comes from the particular call to `make-adder`. The third call has
its own `x` even while `later` is missing. Give it a value in the same session.

<!-- lain: session=lexical-scope -->
```lain
(define later 30)
```

```text
34
```

Trace the shared input to see the three readers.

<!-- lain: session=lexical-scope -->
```lain
(|> (tracer:high-level x)
    (visualize)
    console:out)
```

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
```

</details>

Try `(add-two x)` and `(add-eight x)` again. They still give `6` and `12`.

Each call creates a **frame**, a scope with its own identity. The compiler
uses the frame ID and the name to find the binding’s cell. Here are the
four addresses for `x`, using readable names for the frame IDs.

| Frame | Name | Value before `(define later 30)` | Value after |
| --- | --- | --- | --- |
| Session | `x` | 4 | 4 |
| `(make-adder 2)` | `x` | 2 | 2 |
| `(make-adder 8)` | `x` | 8 | 8 |
| `(make-adder later)` | `x` | Pending | 30 |

Sibling frames can share storage. Lookup starts locally and follows
enclosing scopes, never siblings. A declared local shadows an outer
binding even before its value arrives. A known binding connects directly
to its cell. An unresolved name can wait for a later definition in the
captured scope.

[Run the file](../examples/guide/lexical-scope.lain) ·
[Full console output](../examples/rendered.md#sibling-calls-and-lexical-scope) ·
[Compiler tests for lexical lookup and reflection](https://github.com/Semi-0/lain-compiler/blob/5b79e7733543d61601334d6b9f4a6a62b7f36236/test/propagators/compiler/live_environment_test.clj#L142-L222)

### Explain a contradiction

**Experimental console reports.** Two ordinary definitions can disagree
without naming any premises. Try this in a fresh session.

```lain
(define a 1)

(define a 2)

(console:out a)
```

```text
Contradiction in a
  1
  2
```

Both definitions still belong to the network. With named premises, you
can see which claim depends on each source and withdraw one.

Run `lain run examples/guide/contradiction.lain`. The first reading comes
from the east sensor at revision 3. Attach a listener, add a conflicting
reading, then withdraw just the west sensor's premise at revision 4.

```lain
(define reading
  (premise-input 10 'east 3))

(console:out reading)

(premise-input 20 'west 2 reading)

(premise-retract 'west 4 reading)
```

```text
10
 [premises: east@3]
Contradiction in reading
  10 [premises: east@3]
  20 [premises: west@2]
10
 [premises: east@3]
```

The listener stays connected. The east reading survives because its support
is still active. Enter `(premise-believe 'west 5 reading)` to bring back
the conflict with `west@5`. The revision belongs to its own premise. A higher
revision on one sensor cannot overrule another sensor.

An unfilled cell shows `<pending>` at the prompt. A contradiction means the
cell has incompatible information. `(contradiction? reading)` tests for that
state. Direct definitions can supply conflicting values without named
premises. Where the network retains only the conflict marker, the terminal
reports the contradiction without guessing its causes.
[Source](../examples/guide/contradiction.lain) · [Full graph](../examples/rendered.md#explaining-a-contradiction)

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

(|> (tracer:high-level answer)
    (visualize)
    console:out)
```

Captured from `relations.lain`.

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

Run `lain run examples/guide/relations.lain`. The three instances infer
`b = 3`, `total = 5`, and `a = 2` from different known endpoints. The final
wire emits `9` from right to left. The terminal library also supplies
`constraint:+`. This is the same composition of addition and subtraction
used in the constraint-propagation example in SICP.
[SICP §3.3.5](https://sarabander.github.io/sicp/html/3_002e3.xhtml#g_t3_002e3_002e5)

## Structures and partial lists

A **`struct`** groups live cells by name. Each line in the constructor
pairs a quoted symbol with a value or cell. A **`slot`** gives you access
to one field. In a pipe, `(slot 'temperature)` takes the incoming struct.
You can also apply it directly as `((slot 'temperature) partial)`.

Here `reading` already has a temperature. The second struct, `partial`,
starts with just a unit. The arrow connects `12` to its temperature
field. Reading that field through `partial` now gives `12`.

```lain
(define reading
  (struct
    'temperature -4
    'unit 'celsius))

(define partial
  (struct
    'unit 'celsius))

(|> reading (slot 'temperature) console:out)

(-> 12 ((slot 'temperature) partial))

(|> partial (slot 'temperature) console:out)

(|> (tracer:high-level partial)
    (visualize)
    console:out)
```

Run [structure.lain](../examples/guide/structure.lain) with
`lain run examples/guide/structure.lain`. The console prints `-4` and `12`.
The high-level drawing shows the two slot accesses on `partial`. It
omits the literal feeding the first access.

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

[Connect whole structs](data-structures.md#connecting-two-structs)
to see how `->` and `<->` affect shared and missing fields.

Lists also carry partial information. `(list)` supplies a known end.
`(cons head tail)` can expose the head while the tail is still pending.
`car` and `cdr` observe those ports. Use `(list)` when constructing
a known empty tail.

### Explicit propagators

The prefix **`p:` means propagator**. Use `slot` when you want a reusable
field accessor. Use `p:slot` when you need to connect an existing cell to
a field in both directions. Here are all five `p:` names in the pinned
compiler basis. The order of the arguments matters.

| Propagator | Expression form | Explicit wiring form |
| --- | --- | --- |
| `p:slot` | `(p:slot 'samples station)` reads the field. | `(p:slot 'samples samples station)` connects the field to `samples`. |
| `p:cons` | `(p:cons 7 (list 5))` builds a pair. | `(p:cons 7 (list 5) samples)` connects both parts to `samples`. |
| `p:car` | `(p:car samples)` reads the head. | `(p:car first-reading samples)` connects the head to `first-reading`. |
| `p:cdr` | `(p:cdr samples)` reads the tail. | `(p:cdr rest-readings samples)` connects the tail to `rest-readings`. |
| `p:call-graph` | `(p:call-graph increment)` produces the callable's graph. | `(p:call-graph increment graph)` sends it to `graph`. |

For instance, the station below has a name before it has any samples.
`p:slot` connects the open cell `samples` to the station. When `p:cons`
supplies the pair, both the station and the list operations can see it.

```lain
(define station
  (struct
    'name 'west))

(p:slot 'samples samples station)

(p:cons 7 (list 5) samples)

(|> (p:slot 'samples station) p:car console:out)

(p:car first-reading samples)

(p:cdr rest-readings samples)

(|> (+ first-reading (p:car rest-readings)) console:out)

(|> (tracer:high-level station)
    (visualize)
    console:out)
```

Run [propagators.lain](../examples/guide/propagators.lain). The console
prints `7` for the first reading and `12` for the sum.
[Full CLI graph](../examples/rendered.md#explicit-propagators)

To inspect a callable, try this in a fresh session with the renderer on
your path. The call prints `42`. The drawing shows the call to `+`.

```lain
(define increment
  (network [value]
    (+ value 1)))

(|> (increment 41) console:out)

(p:call-graph increment graph)

(|> graph (visualize) console:out)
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

## Sum an unfinished list

From the repository root, use the [terminal setup](../examples/README.md#run-from-source)
and run [partial-sum.lain](../examples/guide/partial-sum.lain).

```bash
lain run examples/guide/partial-sum.lain
```

<!-- lain: session=sum -->
```lain
(define reading
  (struct
    'station 'west
    'value 7))

(define readings
  (cons reading more))

(define sum-first
  (network [xs n total]
    (if (= n 0)
      total
      (sum-first (cdr xs)
                 (- n 1)
                 (+ total ((slot 'value) (car xs)))))))

(|> (sum-first readings 1 0) console:out)

(|> (sum-first readings 2 0) console:out)
```

The first fact is a reading from the west station. We represent it as an
ordinary struct. A fact here means something we know about the world.
The quoted symbols name its fields and the station. The `more` binding is
still open, so the network knows the first item without knowing the length.

The first call prints `7`. The second call has the same head but needs
one more reading. With the session still open, enter this definition.

<!-- lain: session=sum -->
```lain
(define more
  (list
    (struct
      'station 'east
      'value 5)))
```

The second call now prints `12`.

| Call | What the network needs |
| --- | --- |
| `(sum-first readings 1 0)` | Read 7, then return the total at zero. The open tail can stay open. |
| `(sum-first readings 2 0)` | Read 7, then wait for the next head. When 5 arrives, return 12. |

For a nonnegative count, the recursive call is in tail position. It passes
the new total directly to the next call. The lazy `if` builds only the
selected branch, so at zero the network never asks for another head.
An unknown tail and a known empty list carry different information.

With [Lain Renderer](https://github.com/Semi-0/lain-renderer) on `PATH`,
inspect both calls from their shared list in the same session.

<!-- lain: session=sum -->
```lain
(|> (tracer:high-level readings)
    (visualize)
    console:out)
```

<details>
<summary>Full CLI drawing after the second reading</summary>

```text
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

End the session with `(session:quit)`.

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

(|> (tracer:high-level answer)
    (visualize)
    console:out)
```

Captured from `recursion.lain`.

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

Run `lain run examples/guide/recursion.lain`. The console emits `15` for the supplied `5`. Each recursive call waits
inside the nonterminal branch. The recursive call is the
final expression of its branch, so it is in tail position. Each invocation can
still contribute retained graph structure. Tail position gives no constant
space guarantee. A branch that has already been declared can remain in the
network after a condition changes.

For reuse across files, see [imports and project extensions](projects.md#import-source-and-host-extensions).
Manifest sources load during project startup. An explicit `load-lain`
inside a lazy branch waits until the branch is selected.

## The missing Fibonacci number

The [lazy Fibonacci list](../README.md#grow-a-fibonacci-list-on-demand)
builds each pair on request. Here we’ll use just two seeds and a
constraint. Can we find Fibonacci term 9 without calling `(fib 9)`?
Count from zero.

In a fresh `lain` session, give the list its first seed, `0`. Leave
its tail, `more`, open. All the primitives here come with the terminal.

<!-- lain: session=fibonacci -->
```lain
(define seeds (cons 0 more))

(define advance
  (network [n a b]
    (if (= n 0)
      a
      (advance (- n 1) b (+ a b)))))

(define fib
  (network [n]
    (advance n (car seeds) (car (cdr seeds)))))

(|> (fib 0) console:out)

(constraint:+ (fib 8) ninth (fib 10))

(|> ninth console:out)
```

```text
0
<pending>
<pending>
```

`(fib 0)` prints `0` right away. The two other expressions are waiting
on the second seed. Give the list a tail.

<!-- lain: session=fibonacci -->
```lain
(define more (list 1))
```

```text
34
```

A Lain function is a **network that returns a cell**. You can use
`(fib 8)` in an expression just as you use the primitive `(+ a b)`.
Each call gives you a cell you can connect before its value is known.

Here `cons` joins `0` to an unfinished list. `car` reads its head and
`cdr` reads its tail. Each recursive step moves from `a, b` to `b, a + b`.
At zero, `if` returns `a`. Once the second seed arrives, `(fib 8)` supplies
`21` and `(fib 10)` supplies `55`.

`constraint:+` is itself [a network written in Lain](https://github.com/Semi-0/lain-runtime-clojure/blob/1fc9abed89a67d89de7d3a0088e9fe316b52b853/src/propagators/runtime/terminal.lain#L7-L12).
It wires addition and both subtractions between three cells. This time
`ninth` is missing, so the subtraction `55 - 21` supplies `34`. The listener
you attached earlier prints the answer.

Run the [complete example](../examples/guide/fibonacci.lain) from this
checkout with `lain run examples/guide/fibonacci.lain`.
[Primitives and libraries](reference/libraries.md) · [Named slots, structs and lists](#structures-and-partial-lists)

### Inspect the network that found 34

A trace is data that another network can use. In the same session, ask
for the graph around `ninth` and send it to the console.

<!-- lain: session=fibonacci -->
```lain
(|> (tracer:high-level ninth)
    (visualize)
    console:out)
```

The terminal prints the graph as EDN. With the optional
[renderer](reference/inspection.md#load-a-visualization-helper)
on `PATH`, it draws the two calls to `fib` and the constraint between them.
Each `fib` call appears as one node. The arrows show which cells the calls
use. Information can flow back to `ninth` through the [reverse wires](#compose-directional-and-multidirectional-relationships).

<details>
<summary>Full CLI drawing</summary>

```text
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
```

</details>

[Full output](../examples/rendered.md#the-missing-fibonacci-number) ·
[Follow a connection from a cell to its producer and back in Lain](reference/inspection.md#inspect-a-frozen-network-snapshot)

## Bind a function through a lazy branch

Run `lain run examples/guide/lazy-binding.lain` for the complete example,
or paste these blocks into a fresh `lain` session. The conditional leaves
`strategy` open until `use-increment` receives information. The application
is already connected to `strategy`.

<!-- lain: session=lazy -->
```lain
(define use-increment (let-cell [flag] flag))

(define strategy
  (if use-increment
    (network [value]
      (+ value 1))
    (network [value]
      (missing-fallback value))))

(define answer (strategy 41))

(|> answer console:out)
```

Enter these expressions. The first scan lists `strategy` as waiting for its
operator. The `true` input makes the first branch supply a closure and the
existing call prints `42`. The second scan prints `[]`. The alternate
closure is unselected, so there is no installed `missing-fallback` call
for the scanner to report.

<!-- lain: session=lazy -->
```lain
(session:undefined)
(-> true use-increment)
(session:undefined)
(|> (tracer:high-level answer)
    (visualize)
    console:out)
```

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

Use `(session:undefined)` to check a pending top-level application. The
scanner can miss unresolved calls inside a closure body. See
[late binding and callable graphs](reference/inspection.md#inspect-a-late-bound-call)
for the same scan before and after a named definition arrives.

## Reactivity and temporal truth maintenance

A clock publishes new events into a persistent network. The event identity
and epoch distinguish equal payloads arriving at different times. Use a bounded
`history` for recent publications. With an ordinary scalar cell, another
publication of a different scalar may instead produce contradiction.
[Event window and live clock examples](tutorial.md#maintain-a-bounded-window)

The following example uses **distributed truth maintenance (TMS)**. A premise can
support an input and the results derived from it. Use a newer epoch to change whether that premise is active. Two active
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

Run `lain run examples/reference/alternatives.lain`. It emits
`revised estimate accepted`. In a running clock project, use
`(session:retract 'clock-1-enabled)` and `(session:assert 'clock-1-enabled)` to change the activity of
a premise while the program stays open. For operators that preserve input
content or attach support across a callable, see the
[premise reference](reference/language.md#premises-and-retraction).

### Conditions and changing inputs

The [two-input TTMS example](data-structures.md#temporal-truth-maintenance)
changes either side of a comparison. `if` and `cond` publish the value
of the current branch together with the evidence that selected it. This
also works when a branch returns a constant.

A wire is different. Once a branch installs `->` or `<->`, the connection
can still deliver information after the guard changes. Keep long-lived
wires outside the branch and let the guard select what travels through
them. [Run the wire experiment](data-structures.md#what-survives-a-branch-change)

#### Does closing a `switch` withdraw its last value?

In alpha.4, **a closed gate can leave a stale value visible**. Use
`(switch reading enabled)` to control forwarding. Use
`(if enabled reading 0)` when the result should follow the guard and
become `0` while disabled.

Enter these forms in order in a fresh terminal session. Each pair of
reads checks `gated` first and `selected` second.

```lain
(define enabled (let-cell [port] port))
(define reading (let-cell [port] port))
(define gated (switch reading enabled))
(define selected (if enabled reading 0))

(premise-input true 'on 1 enabled)
(premise-input 9 'first 1 reading)
gated
selected

(premise-retract 'first 2 reading)
gated
selected
(premise-input 12 'second 3 reading)
gated
selected

(premise-retract 'on 2 enabled)
gated
selected
(premise-input false 'off 3 enabled)
gated
selected

(premise-retract 'second 4 reading)
(premise-input 15 'third 5 reading)
gated
selected

(premise-retract 'off 4 enabled)
(premise-input true 'again 5 enabled)
gated
selected
```

| After the change | `gated` (`switch`) | `selected` (`if`) |
| --- | --- | --- |
| Enable and supply `9` | `9` | `9` |
| Withdraw the first reading while enabled | Pending | Pending |
| Supply `12` | `12` | `12` |
| Withdraw the true guard | `12` | Pending |
| Supply a false guard | `12` | `0` |
| Withdraw `12` and supply `15` while disabled | `12` | `0` |
| Enable again | `15` | `15` |

Look at the premises printed with `12`. The `if` result carries both
`on@1` and `second@3`. The `switch` output carries only `second@3`.
While the gate is closed, even the withdrawal of `second` fails to reach
that output. A consumer reading `gated` cannot tell whether the gate is open.

The example uses a distinct premise for each replacement reading.
In a separate alpha.4 session, supplying `9` and then `12` under the same
premise at epochs 1 and 2 produced a contradiction in the input itself.
A newer epoch alone does not guarantee scalar replacement.

**Proposed behavior for a future release.** Both operators should
invalidate results that lose their justification. For `switch`, carry the
guard's support and propagate withdrawals even while forwarding is
disabled. For `if`, preserve the branch selection behavior above. A
change should withdraw only the affected derivation, leaving independent
support for the same value intact. Neither operator should retract a
shared input premise on behalf of other consumers.

## Propagate truth-maintained values in both directions

Run `lain run examples/guide/bidirectional-ttms.lain` for the whole example,
or enter the next two blocks in a new `lain` session. The two cells share
information through a bidirectional connection.

<!-- lain: session=premises -->
```lain
(define west (let-cell [port] port))

(define east (let-cell [port] port))

(<-> west east)
```

Enter the forms in order. The first sample reads `east`, which receives the
value supported by the west premise. Epoch `4` withdraws the west premise.
The next input starts from `east` under a different premise, and the second
sample reads the resulting value from `west`.

<!-- lain: session=premises -->
```lain
(premise-input 20 'west-reading 3 west)
(|> east console:out)
(premise-retract 'west-reading 4 west)
(premise-input 25 'east-reading 7 east)
(|> west console:out)
(|> (tracer:high-level west)
    (visualize)
    console:out)
```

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

## Dependency-directed backtracking

In [the canonical DDB example](../examples/hypotheses/README.md#upstream-structural-facts),
each `hypo-net` supplies an alternative definition under a named premise.
The wire `(<-> result 41)` constrains the chain. `(ddb:solve result)` asks
which alternatives jointly support that observation. The first match
settles the question. Use [`ddb:solve-all`](../examples/hypotheses/README.md#watch-the-answer-list-grow)
to collect multiple answers. Run
`lain run examples/hypotheses/upstream.lain` from the checkout to try it.

The upstream solver uses structural facts about possible inputs and outputs
to rule out choices before creating child worlds. When a contradiction
still occurs, dependency-directed backtracking (DDB) identifies which
choices supported the failure. A **nogood** records a combination that
cannot work under the current evidence. If only a route and a time window
caused the conflict, changing the vehicle color cannot repair it.

### Compare premise retraction

Compare two ways to revisit an assumption. With
[distributed truth maintenance](#propagate-truth-maintained-values-in-both-directions),
withdrawing a premise changes the active support in the live network.
With `(load-lain "lain:ddb")`, each search step can test a decision in
an immutable child world and return to its parent.

Run `lain run examples/file-premises/main.lain`. The [first definition](../examples/file-premises/one.lain)
returns 6 and fails the requirement for 15. The conflict identifies the
assumption `shift=one`. The [second definition](../examples/file-premises/ten.lain)
returns 15 and the report supplies `[[shift ten 1]]`.
[Choosing between source files](../examples/file-premises/README.md) · [World API](world-api.md)

Continue with [inspection and rendering](reference/inspection.md) and
[dependency-aware host extensions](reference/host.md#extend-dependency-tracking-and-cell-merge).
