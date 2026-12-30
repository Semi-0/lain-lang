# Which definitions make 41?

Start at 5. Choose one definition for each of three networks, `a`, `b` and
`c`, so that `(c (b (a 5)))` equals 41. The example uses a Boolean goal
cell, a TTMS-supported closure for each choice, and Heuristic’s situation-based
dependency-directed backtracking solver.

## Solve it in the REPL

From the public checkout, start this project with Java 21 and Clojure CLI.
The first launch fetches the pinned dependencies.

```bash
cd examples/hypotheses
clojure -M:repl
```

The project exports `goal` from [model.lain](model.lain). Paste these forms
directly into the prompt.

```lain
(define report
  (ddb:solve goal))

(|> report (slot 'answers) console:out)

(|> (ddb:explain report) console:out)
```

Each slot belongs to an ordinary Lain `struct`. The `'answers` slot holds
the selected values in declaration order. The `'conflicts` slot holds the
failed requirements with operands and supporting premises. The `'tree` slot
holds the traced decision prefixes, and `'status` holds the search outcome.

```text
[[plus-ten triple minus-four]]
<pending>
a=plus-one, b=double, c=minus-one | (= result 41) => false with [11 41]
a=plus-one, b=double, c=minus-four | (= result 41) => false with [8 41]
a=plus-one, b=triple, c=minus-one | (= result 41) => false with [17 41]
a=plus-one, b=triple, c=minus-four | (= result 41) => false with [14 41]
a=plus-ten, b=double, c=minus-one | (= result 41) => false with [29 41]
a=plus-ten, b=double, c=minus-four | (= result 41) => false with [26 41]
a=plus-ten, b=triple, c=minus-one | (= result 41) => false with [44 41]
<pending>
```

The console sink itself returns `<pending>`. The unique winning chain
computes 5 → 15 → 45 → 41.

## The model

These are the contents of [model.lain](model.lain). Each repeated definition
supplies a callable under a different premise. The project extension installs
the goal and its solver before feeding these callable implementations.
The search runs against a settled research-runtime checkpoint.

```lain
(define a
  ((hypo-net 'plus-one) [x]
    (+ x 1)))

(define a
  ((hypo-net 'plus-ten) [x]
    (+ x 10)))

(define b
  ((hypo-net 'double) [x]
    (* x 2)))

(define b
  ((hypo-net 'triple) [x]
    (* x 3)))

(define c
  ((hypo-net 'minus-one) [x]
    (- x 1)))

(define c
  ((hypo-net 'minus-four) [x]
    (- x 4)))

(define result
  (c (b (a 5))))

(define goal
  (= result 41))
```

The same solver accepts ordinary finite domains such as `(domain x (list 1 2 3))`
and can mix numeric choices with hypothetical callables. The REPL extension
exports a reference to the research model’s goal cell. Other terminal cells
belong to a separate runtime. Edit the model and restart the project session
to search a changed model. Each returned report describes one checkpoint.

## Inspect the search tree

![Complete decision tree showing seven conflicts and the successful plus-ten, triple, minus-four branch](search-tree.png)

The tree records the situation solver's decisions. A conflict shows the actual
operands of the failed comparison. For example, with `plus-ten` and `triple`,
choosing `minus-one` gives 44, while `minus-four` satisfies the goal.

Open [the standalone HTML tree](search-tree.html) locally, or regenerate it
from the current model in this directory.

```bash
clojure -M -m search.render model.lain goal search-tree.html
```

## Choose a definition and an input

The two choices can be different kinds of things. This [model](mixed.lain)
chooses a definition of `shift` under a premise, then a numeric input.

```lain
(define shift
  ((hypo-net 'one) [x]
    (+ x 1)))

(define shift
  ((hypo-net 'ten) [x]
    (+ x 10)))

(domain input (list 5 6))

(define goal
  (= (shift input) 15))
```

From `examples/hypotheses`, run the search and write its tree.

```bash
clojure -M -m search.render mixed.lain goal mixed-tree.html
```

```text
{:status :completed, :answers [[ten 5]], :tells 6, :recoveries 3}
6 visited or pruned decision prefixes
```

The pair `[ten 5]` works because adding 10 to 5 gives 15.
[Open the standalone HTML tree](mixed-tree.html).

![Full mixed-choice search tree with three conflicts and one answer](mixed-tree.png)

## Search a finite domain

The [Pythagorean model](pythagorean.lain) uses the same solver with three
integer choices. Each domain includes 1 through 5.

```lain
(domain a (range 1 5))
(domain b (range 1 5))
(domain c (range 1 5))

(define goal
  (= (+ (* a a) (* b b))
     (* c c)))
```

```bash
clojure -M -m search.render pythagorean.lain goal pythagorean-tree.html
```

```text
{:status :completed, :answers [[3 4 5] [4 3 5]], :tells 155, :recoveries 123}
155 visited or pruned decision prefixes
```

Both orders of the legs satisfy the goal. The [full HTML tree](pythagorean-tree.html)
includes the 125 complete assignments and their intermediate decisions.

## Draw the report network

The terminal tracer shows the dataflow from the exported goal through the
report to the console. With the [renderer on PATH](../../docs/reference/inspection.md#load-a-visualization-helper),
paste the final expression from [main.lain](main.lain).

```lain
(|> (tracer:high-level report)
    (visualize)
    console:out)
```

```text
                              +------------+      +----------+
                              | console:ou |     || 'answers |
                              |     t      |     |+----------+
                              +------------+     |
                                     ^           |
                                     |           |
                                     |           |
                                 +------+        |
                                 | slot |<·······+
                                 +------+
                                     ^
                                     |
                                     |
                                +--------+
                        +······>| report |
                        |       +--------+
                        |            |
                        |            |
                        |            |
           +-----------+|            |
        +·>| ddb:solve ||            |
        |  +-----------+             |
        |                            |
        |                            |
        |                            v
+------+|                     +------------+
| goal ||                     | ddb:explai |
+------+                      |     n      |
                              +------------+
                                     |
                                     |
                                     v
                              +------------+
                              | console:ou |
                              |     t      |
                              +------------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "882c60c8-5873-3aee-bf6f-e75ac196e664"}], timestamp: 0]
<pending>
```

## Benchmark

Five measured runs after one warm-up per case, on Linux ARM64 with Java 21
and two JVM processors. Each timing covers model declaration, attachment,
supplying implementations and solving in a prepared research session.
HTML rendering and REPL startup are outside the timed interval.

| Goal | Answers | Tells | Recoveries | Median |
| --- | ---: | ---: | ---: | ---: |
| Full chain equals 41 | 1 | 14 | 7 | 2.921 s |
| Full chain equals 99 | 0 | 14 | 8 | 2.692 s |
| Only the first stage equals 6 | 4 | 8 | 1 | 1.931 s |

```bash
clojure -J-Xmx1300m -J-XX:ActiveProcessorCount=2 -M -m benchmarks.hypotheses 5 model.lain
```
