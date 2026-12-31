# Which definitions make 41?

## Upstream structural facts

The canonical DDB example uses **upstream structural fact-based search**.
From the public checkout, use Java 21 and the Clojure CLI. The project
[pins both the solver and World driver](deps.edn).

```bash
cd examples/hypotheses
clojure -M:solve
```

This runs [upstream.lain](upstream.lain). The question comes first.
The observation on `result` is fixed. Which hypotheses explain it is
still open. The live driver reads the nested calls from the inside out.
It reserves one choice cell each for `a`, `b` and `c`. Repeating a call
to `a` in the same question uses the same choice.

<!-- lain: runner=solve -->
```lain
(define result
  (c (b (a 5))))

(<-> result 41)

(ddb:solve result)

(console:out result)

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
```

The console waits until a choice of definitions actually yields 41.
Here is the output from that cell.

```text
41
[[a plus-ten 1] [b triple 1] [c minus-four 1] [observation 41 1]]
{:status :satisfied}
```

Each entry contains a source, its value and a logical timestamp. The
observation supports the result from the beginning. The other three
sources appear together in the winning World. You can inspect just one
closure by changing the listener to `(console:out b)` before the definitions.

```text
network
[[b triple 1]]
{:status :satisfied}
```

The solver returns the first successful World. A listener on `a`, `b`
or `c` sees the actual callable in that World and its own premise. Failed
branches never print their tentative choices.

### Log the whole chain

`(console:out result)` logs the answer. To follow the winning chain
backwards, name the two intermediate cells and subscribe to all the
values together. Run `clojure -M:solve chain.lain` or paste
[the complete example](chain.lain) into `clojure -M:solve -`.

<!-- lain: runner=solve -->
```lain
(define after-a
  (a 5))

(define after-b
  (b after-a))

(define result
  (c after-b))

(<-> result 41)

(ddb:solve result)

(console:out (data:vector result after-b after-a 5))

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
```

```text
[41 45 15 5]
[[a plus-ten 1] [b triple 1] [c minus-four 1] [observation 41 1]]
{:status :satisfied}
```

The vector puts the output of `c` first, then the outputs of `b` and
`a`, then the input. Reading back from 41, `minus-four` needed 45,
`triple` needed 15, and `plus-ten` needed 5. The evidence line lists
the chosen definitions and the observation with their logical timestamps.
One subscription keeps the values together even if independent listeners
would run in a different order.

**Dependency-directed backtracking (DDB)** remembers which assumptions
jointly caused a contradiction. That set of assumptions is a *nogood*.
When those assumptions recur, the solver can skip the combination even
if an unrelated choice has changed. Here the arithmetic shortcut can
also rule out branches before a contradiction occurs. See the [finite
search counters](#compare-finite-searches) for the distinction.

### Give Lain another hypothesis

In the same directory, start the solver with standard input.

```bash
clojure -M:solve -
```

Paste the first block from [open.lain](open.lain) and keep the session
open. This time the observation is **42**.

<!-- lain: runner=solve session=open -->
```lain
(define result
  (c (b (a 5))))

(<-> result 42)

(ddb:solve result)

(console:out result)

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
```

Nothing fits yet. Give the same session one more possibility.

<!-- lain: runner=solve session=open -->
```lain
(define c
  ((hypo-net 'minus-three) [x]
    (- x 3)))
```

```text
42
[[a plus-ten 1] [b triple 1] [c minus-three 1] [observation 42 1]]
{:status :satisfied}
```

The last hypothesis lets `c` turn 45 into 42. The first witness ends
the stream. To run both blocks from a file, use `clojure -M:solve open.lain`.

### Watch the answer list grow

Use `clojure -M:solve all.lain`, or start another `clojure -M:solve -`
and enter [these forms](all.lain) one at a time.

<!-- lain: runner=solve -->
```lain
(define result
  (f 5))

(<-> result 15)

(define report
  (ddb:solve-all result))

(console:out (p:slot 'answers report))

(define f
  ((hypo-net 'one) [x]
    (+ x 1)))

(define f
  ((hypo-net 'ten) [x]
    (+ x 10)))

(define f
  ((hypo-net 'triple) [x]
    (* x 3)))
```

```text
[]
[[ten]]
[[ten] [triple]]
```

The first list is empty. Adding one to 5 still cannot reach 15, so
the list stays quiet. Adding ten works. Tripling also works. The
report collects both tuples without merging incompatible callables
into one cell. In a live session, you can keep adding hypotheses.
See the [DDB API](../../docs/reference/libraries.md#dependency-directed-backtracking)
for how to finish enumeration.

Each new definition extends the same session. Lain keeps the solver,
constraints and cell identities. On this example, adding `triple` leaves
`ten` in the answer list and explores just the new possibility.
The inspector can still see every label. With several families, the
solver can also reuse a contradiction when its supporting choices
and observations still hold.

Use a distinct label for each hypothesis within a family and keep its
arity fixed. The [incremental search
experiment](https://github.com/Semi-0/datalog-research/blob/d21a19ccb948d52f152d0e03c4404b4f4b6444a6/propagators/doc/2026-12-31-ddb-general.md)
covers a subset of value operations in the pinned launcher. Unknown
operations, topology queries and listeners on work counters use a
fresh search. Only run trusted code.
[World driver](https://github.com/Semi-0/heuristic/blob/3f3af141dd9774f1c3e3b67cb5c38fb09302b3f8/docs/2026-12-31-ddb-general.md)

### Choose one argument

Run `clojure -M:solve argument.lain`. In [this question](argument.lain)
the input `5` is fixed. The first argument to `apply-to` is a network
whose definition is still open. Writing `(ddb:choice f)` tells the
driver which argument can vary.

<!-- lain: runner=solve -->
```lain
(define apply-to
  (network [transform x]
    (transform x)))

(define result
  (apply-to (ddb:choice f) 5))

(<-> result 15)

(ddb:solve result)

(console:out result)

(define f
  ((hypo-net 'one) [x]
    (+ x 1)))

(define f
  ((hypo-net 'ten) [x]
    (+ x 10)))
```

```text
15
[[f ten 1] [observation 15 1]]
{:status :satisfied}
```

The driver can recognize a direct call such as `(f 5)`. A bare argument
`f` could instead be an ordinary value that will arrive later. The
marker passes the same family cell to the helper. It does not create
a second search. See the [DDB API](../../docs/reference/libraries.md#dependency-directed-backtracking)
for explicit ordering and the limits of inference.

### Compare finite searches

Run `clojure -M:solve finite.lain`. [The finite version](finite.lain)
uses `(ddb:solve-all result)` with the full set of alternatives available
at the start. Its counters cover a single search.

```text
{:status :completed, :answers [[plus-ten triple minus-four]], :tells 3, :recoveries 0, :pruned 3, :strategy :upstream}
```

A structural fact records which value a candidate can produce from a
particular input. For example, `plus-ten` takes 5 to 15. The solver
checks those facts upstream, at each choice.

The last stage can reach 41 from 42 or 45. The first two
stages together can produce 12, 18, 30 or 45. Only 45 works, so the
solver can discard `minus-one` before trying that definition in a world.
Working back through the remaining stages leaves one path.

```text
5 ── plus-ten ──▶ 15 ── triple ──▶ 45 ── minus-four ──▶ 41
```

The report counts three child worlds in `:tells`, three rejected proposals
in `:pruned` and no observed failures requiring repair in `:recoveries`.
A pruned proposal can exclude several complete chains. If inference leaves
an impossible combination, the World solver can still learn a nogood from
the premises supporting the conflict.

The [research launcher](https://github.com/Semi-0/datalog-research/blob/d21a19ccb948d52f152d0e03c4404b4f4b6444a6/dev/skills/lain-performance-research/scripts/ddb-default.clj)
derives exclusions for bounded arithmetic chains and supported finite
numerical questions. It uses ordinary World search when it cannot
derive useful exclusions. The finite report includes the strategy.

## Run the model

For comparison, `:trace` uses the full World search on the model-file
syntax below. This lets you inspect the failures that the upstream run
avoided. The project REPL and the remaining examples use this comparison
driver. Run `clojure -M:trace finite.lain` to compare the same wired
question, or use `model.lain` below to explore the report and tree.

From the public checkout, run the file with Java 21 and Clojure CLI.
[model.lain](model.lain) defines the alternatives, solves the Boolean goal
with `(ddb:solve goal)`, and draws the decisions with `(ddb:tree report)`. The first launch fetches the pinned dependencies.

```bash
cd examples/hypotheses
clojure -M:trace model.lain
```

```text
{:status :completed, :answers [[plus-ten triple minus-four]], :tells 14, :recoveries 7}
Root situation
├─ a = plus-one · visited
│  ├─ b = double · visited
│  │  ├─ c = minus-one · conflict · nogood {a = plus-one, b = double, c = minus-one}
│  │  └─ c = minus-four · conflict · nogood {a = plus-one, b = double, c = minus-four}
│  └─ b = triple · visited
│     ├─ c = minus-one · conflict · nogood {a = plus-one, b = triple, c = minus-one}
│     └─ c = minus-four · conflict · nogood {a = plus-one, b = triple, c = minus-four}
└─ a = plus-ten · visited
   ├─ b = double · visited
   │  ├─ c = minus-one · conflict · nogood {a = plus-ten, b = double, c = minus-one}
   │  └─ c = minus-four · conflict · nogood {a = plus-ten, b = double, c = minus-four}
   └─ b = triple · visited
      ├─ c = minus-one · conflict · nogood {a = plus-ten, b = triple, c = minus-one}
      └─ c = minus-four · answer
```

## Solve it in the REPL

To inspect the answer and its supporting premises interactively, start the project REPL in the same directory.

```bash
clojure -M:repl
```

The project exports `goal` from [model.lain](model.lain). Paste these forms
directly into the prompt.

The project extension runs the solver in its own World. The surrounding REPL
reads the search report through ordinary slots.

<!-- lain: project=examples/hypotheses session=report -->
```lain
(define report
  (ddb:solve goal))

(|> report (slot 'answers) console:out)

(|> (ddb:explain report) console:out)
```

Each slot belongs to an ordinary Lain `struct`. The `'answers` slot holds
the selected values in declaration order. The `'conflicts` slot holds the
failed requirements with operands and supporting premises. The `'tree` slot
holds the traced decision prefixes. The `'nogoods` slot holds the final
learned exclusions and their fixed support contexts. The `'status` slot
holds the search outcome.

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

<!-- lain: runner=trace -->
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

(define report
  (ddb:solve goal))

(ddb:tree report)
```

The same solver accepts ordinary finite domains such as `(domain x (list 1 2 3))`
and can mix numeric choices with hypothetical callables. The REPL extension
exports a reference to the research model’s goal cell. Other terminal cells
belong to a separate runtime. Edit the model and restart the project session
to search a changed model. Each returned report describes one checkpoint.

## Inspect the search tree

![Complete decision tree showing seven conflicts and the successful plus-ten, triple, minus-four branch](search-tree.png)

The tree follows actual decisions in visit order. At a conflict it displays
the nogood passed to the learner. At a pruned node it displays the earlier
nogood that matched the proposed choice. Resolutions can replace several
earlier nogoods with one stronger exclusion. The report retains the final
set separately in its `'nogoods` slot.

`ddb:tree` is a propagator from a report to printable text. In a terminal
session that already has `report`, send that text to the console.

<!-- lain: project=examples/hypotheses session=report -->
```lain
(|> (ddb:tree report) console:out)
```

To inspect the final learned exclusions as data, enter the following in the same REPL.

<!-- lain: project=examples/hypotheses session=report -->
```lain
(|> report (slot 'nogoods) console:out)
```

The full-chain goal depends on all three choices. A conflict shows the actual
operands of the failed comparison. For example, with `plus-ten` and `triple`,
choosing `minus-one` gives 44, while `minus-four` satisfies the goal.

Open [the standalone HTML tree](search-tree.html) locally, or regenerate it
from the current model in this directory.

```bash
clojure -M:trace model.lain search-tree.html
```

## Choose locally and connect outputs

[choose.lain](choose.lain) asks which implementation fits two observations.
Each call sees the same choice for `transform` in a given situation.

<!-- lain: runner=trace -->
```lain
(define transform
  ((hypo-net 'increment) [x]
    (+ x 1)))

(define transform
  ((hypo-net 'double) [x]
    (* x 2)))

(choose transform)

(<-> (transform 5) 10)
(<-> (transform 8) 16)
```

From `examples/hypotheses`, run the file to generate its [decision tree](choose-tree.html).

```bash
clojure -M:trace choose.lain choose-tree.html
```

```text
{:status :satisfied, :answers [[double]], :tells 2, :recoveries 1}
2 visited or pruned decision prefixes
```

`choose` controls the order of alternatives for one input. Replace
`(choose transform)` with `(choose transform data:reverse)` to try
`double` first. That order finds the answer in one child situation.

Each `<->` connects the computed output to a fixed fact. Before search,
10 is already visible at the first output. It still needs support from
a choice. When `increment` supplies 6, the TTMS strongest handler finds
a contradiction with 10. DDB learns which choice caused it. When
`double` supplies 10, both contributions agree. The second wire also
agrees at 16. This works without a Boolean `require` propagator.

This project currently supports a TTMS-backed result wired to a scalar
literal on either side. A wire can carry information both ways. Computing
an inverse still depends on the propagators inside the network.

In a fresh `clojure -M:repl` session, inspect the search.

<!-- lain: project=examples/hypotheses -->
```lain
(define report
  (ddb:solve choice-goal))

(|> report (slot 'answers) console:out)

(|> (ddb:tree report) console:out)
```

```text
[[double]]
<pending>
Root situation
├─ transform = increment · conflict · nogood {transform = increment} with 1 fixed support(s)
└─ transform = double · answer
<pending>
```

## Find one answer

An explicit `choose` anywhere in a model stops the search at the first
consistent assignment. The report returns `:satisfied` and one tuple.
The order can affect which answer you get. To enumerate the domain,
omit explicit choosers. A successful exhaustive search returns `:completed`.

Try [choose-numbers.lain](choose-numbers.lain).

<!-- lain: runner=trace -->
```lain
(domain x (list 1 2 3))
(domain y (list 1 2 3))

(choose x)
(choose y)

(<-> (+ x y) 4)
```

Run these models from `examples/hypotheses` to see the decision trees.

```bash
clojure -M:trace choose-numbers.lain choose-numbers-tree.html
clojure -M:trace choose-chain.lain choose-chain-tree.html
clojure -M:trace choose-backjump.lain choose-backjump-tree.html
clojure -M:trace choose-reuse.lain choose-reuse-tree.html
```

| Model | First answer | Child situations | What stopped the search |
| --- | --- | ---: | --- |
| [Numbers](choose-numbers-tree.html) | `[1 3]` | 4 | The third pair works. Six other pairs remain untested. |
| [Chain](choose-chain.lain) · [tree](choose-chain-tree.html) | `[plus-ten triple minus-four]` | 8 | The first stage must equal 15, eliminating four full combinations. |
| [Numeric backjump](choose-backjump.lain) · [tree](choose-backjump-tree.html) | `[3 7 2]` | 12 | After exhausting `z`, DDB jumps over the independent `spare` input twice. |
| [Mixed choices](choose-reuse.lain) · [tree](choose-reuse-tree.html) | `[2 double]` | 5 | A conflict learned in batch 1 skips `increment` in batch 2. |

In the numeric backjump model the order is `x`, `spare`, `z`.
Only `x` and `z` contribute to the sum. When both values of `z` fail for
`x = 1`, changing `spare` cannot help. DDB goes straight to `x = 2`,
then repeats the jump to `x = 3`. This skips four complete assignments.

In the chain, remove `(<-> stage 15)` to run a control. The final target
alone takes 14 child situations to reach the same answer. The first
stage constraint lets DDB reject `plus-one` before choosing either
downstream function. In the numeric model, stopping at the first answer
alone accounts for all six untested pairs.

## Share a choice across calls

Which single definition of `transform` sends 5 to 10 and 8 to 16?
In [shared.lain](shared.lain), both applications read the same choice
within each situation.

<!-- lain: runner=trace -->
```lain
(define transform
  ((hypo-net 'increment) [x]
    (+ x 1)))

(define transform
  ((hypo-net 'double) [x]
    (* x 2)))

(define a
  (transform 5))

(define b
  (transform 8))

(require (= a 10))
(require (= b 16))
```

Top-level `require` forms start one World Search when the model runs.
Each requirement has its own evidence. A failed requirement can rule
out a choice while another requirement is still waiting for input.
Use either these forms or an explicit `ddb:solve` in a model file.

From `examples/hypotheses`, run the file and save its [decision tree](shared-tree.html).

```bash
clojure -M:trace shared.lain shared-tree.html
```

```text
{:status :completed, :answers [[double]], :tells 2, :recoveries 1}
2 visited or pruned decision prefixes
```

The chooser for `transform` proposes a premise to World Search. In the
first child situation, `increment` produces 6 and 9. Both requirements
fail on that same premise. The next child uses `double` and satisfies
both. Change the first requirement to `(require (= a 6))` and the model
becomes unsatisfiable. Each call could succeed separately, but the
two calls would need different definitions.

Run `clojure -M:repl` in this directory to inspect the bundled model.

<!-- lain: project=examples/hypotheses -->
```lain
(define report
  (ddb:solve shared-goal))

(|> report (slot 'answers) console:out)

(|> (ddb:tree report) console:out)

(|> (ddb:explain report) console:out)
```

The printed values and decisions are shown below. The REPL also prints
`<pending>` for output sinks.

```text
[[double]]
Root situation
├─ transform = increment · conflict · nogood {transform = increment}
└─ transform = double · answer
transform=increment | (= a 10) => false with [6 10]
transform=increment | (= b 16) => false with [9 16]
```

## Choose a definition and an input

The two choices can be different kinds of things. This [model](mixed.lain)
chooses a definition of `shift` under a premise, then a numeric input.

<!-- lain: runner=trace -->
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

(ddb:solve goal)
```

From `examples/hypotheses`, run the search and write its tree.

```bash
clojure -M:trace mixed.lain mixed-tree.html
```

```text
{:status :completed, :answers [[ten 5]], :tells 6, :recoveries 3}
6 visited or pruned decision prefixes
```

The pair `[ten 5]` works because adding 10 to 5 gives 15.
[Open the standalone HTML tree](mixed-tree.html).

![Full mixed-choice search tree with three conflicts and one answer](mixed-tree.png)

## Limit the search and connect an answer early

`(ddb:solve goal 1)` allows one new child situation. Each published decision
uses one branch, whether it is a premise label or a number. The root and
choices skipped by a known nogood cost zero. At an exact limit, bookkeeping
can still finish the search. If another child is needed, the report returns
`'status` of `:branch-limit` and preserves all solutions proved so far.
Omit the limit for exhaustive finite search.

The report is a compound object. Its `'answer` cell carries the first
proven tuple and stays pending until there is one. The `'answers` cell holds
the collection found by that search, including an empty collection when
appropriate. The `'tells` cell counts the child situations created.

[bounded.lain](bounded.lain) connects to the answer before the report's
definition. The function comes from the object's `'run` field. The unused
`'note` field can stay pending. Run it from this directory.

<!-- lain: runner=trace -->
```lain
(define shift
  ((hypo-net 'one) [x]
    (+ x 1)))

(define shift
  ((hypo-net 'ten) [x]
    (+ x 10)))

(define options
  (let-cell [object note]
    (p:slot 'run shift object)
    (p:slot 'note note object)
    object))

(define selected
  (p:slot 'run options))

(define goal
  (= (selected 5) 6))

(define first-answer
  (p:slot 'answer report))

(define report
  (ddb:solve goal 1))

first-answer
```

```bash
clojure -M:trace bounded.lain
```

```text
{:status :branch-limit, :answers [[one]], :tells 1, :recoveries 0}
[one]
```

The [bounded decision tree](bounded-tree.html) contains the single child visited.

In a fresh project REPL, the following consumer can wait for a goal to be
bound later. The final definition makes the console print
`[plus-ten triple minus-four]`.

<!-- lain: project=examples/hypotheses -->
```lain
(define report
  (ddb:solve delayed 14))

(define answer
  (p:slot 'answer report))

(|> answer console:out)

(define delayed goal)
```

The solver reserves a cell for each declared hypothetical implementation.
A callable can arrive through a field of a partially known object while an
unrelated field remains pending. Each search samples a settled checkpoint.
An unresolved complete assignment yields `:pending`; a confirmed answer
from an earlier assignment remains available. The set of candidate premise
names is declared before the search.

## Search a finite domain

The [Pythagorean model](pythagorean.lain) uses the same solver with three
integer choices. Each domain includes 1 through 5.

<!-- lain: runner=trace -->
```lain
(domain a (range 1 5))
(domain b (range 1 5))
(domain c (range 1 5))

(define goal
  (= (+ (* a a) (* b b))
     (* c c)))

(ddb:solve goal)
```

```bash
clojure -M:trace pythagorean.lain pythagorean-tree.html
```

```text
{:status :completed, :answers [[3 4 5] [4 3 5]], :tells 155, :recoveries 123}
155 visited or pruned decision prefixes
```

Both orders of the legs satisfy the goal. The [full HTML tree](pythagorean-tree.html)
includes the 125 complete assignments and their intermediate decisions.

## When can DDB skip a branch?

The full-chain check needs all three decisions and visits all eight complete
assignments. Change the goal in `model.lain` to `(= (a 5) 6)`. When
`a = plus-ten`, the result is already 15. The learned nogood contains
only that premise. The trace stops at `a` and skips all four combinations
of `b` and `c` beneath it. The four combinations under `a = plus-one` still
succeed. This run issues eight tells, compared with fourteen for the full chain.

[reuse.lain](reuse.lain) shows a different optimization. Two numeric batches
share the same function choice. The first batch learns the bad premise.
The second batch matches it before publishing the decision.

```bash
clojure -M:trace reuse.lain
```

```text
{:status :completed, :answers [[1 one] [2 one]], :tells 5, :recoveries 1}
Root situation
├─ batch = 1 · visited
│  ├─ shift = one · answer
│  └─ shift = ten · conflict · nogood {shift = ten}
└─ batch = 2 · visited
   ├─ shift = one · answer
   └─ shift = ten · pruned · nogood {shift = ten}
```

## Draw the report network

The terminal tracer shows the dataflow from the exported goal through the
report to the console. With the [renderer on PATH](../../docs/reference/inspection.md#load-a-visualization-helper),
return to [the REPL session that defines `report`](#solve-it-in-the-repl)
and paste the final expression from [main.lain](main.lain).

<!-- lain: project=examples/hypotheses session=report -->
```lain
(|> (tracer:high-level report)
    (visualize)
    console:out)
```

```text
           +------------+
           | console:ou |
           |     t      |^
           +------------+|
                         |
                         |
                         |
                         |  +------------+
                         |  | ddb:explai |
                         +··|     n      |<··+
                            +------------+   |
                                             |
                                             |
                                             |
                                             |+--------+       +------+          +----------+
                                         +···>| report |······>| slot |<·········| 'answers |
                                         |    +--------+       +------+|         +----------+
                                         |         |                   |
                                         |         |                   |
                                         |         |                   |
                                         |         |                   |
                                         |         |                   |
                                         |         v                   |
                                         |   +----------+              |        +------------+
                                         |   | ddb:tree |··+           |        | console:ou |
                                         |   +----------+  |           +·······>|     t      |
                                         |                 |                    +------------+
                                         |                 |
                                         |                 |
                                         |                 |
+------+                    +-----------+|                 |+------------+
| goal |···················>| ddb:solve ||                 || console:ou |
+------+                    +-----------+                  v|     t      |
                                                            +------------+
 [source: [:trace/observe #propagators.infra.ids.NodeId{:uuid #uuid "e71f0869-94ca-3c8e-ab3c-11fe810b3158"}], timestamp: 0]
<pending>
```

## World trace benchmark

Five measured runs after one warm-up per case, on Linux ARM64 with Java 21
and two JVM processors. Each timing covers model declaration, attachment,
supplying implementations and solving in a prepared research session.
HTML rendering and REPL startup are outside the timed interval.

| Goal | Answers | Tells | Recoveries | Median |
| --- | ---: | ---: | ---: | ---: |
| Full chain equals 41 | 1 | 14 | 7 | 2.929 s |
| Full chain equals 99 | 0 | 14 | 8 | 2.835 s |
| Only the first stage equals 6 | 4 | 8 | 1 | 1.944 s |

```bash
clojure -J-Xmx1300m -J-XX:ActiveProcessorCount=2 -M -m benchmarks.hypotheses 5 model.lain
```
