# Which definitions make 41?

[Install Lain](../../docs/install.md) or run `lain update v0.1.0-alpha.2`.
Use `lain run examples/hypotheses/upstream.lain` from the checkout.
Every example on this page imports its own libraries. In a new `lain`
session, you can also paste any complete block directly. A file with
relative imports should run beside its dependencies.

## Upstream structural facts

The input is 5, the output 41. Between them are three calls with two
possible definitions each. A `hypo-net` is a hypothetical network.
Each label names a different premise for the same callable cell.

Build the result and constraint first. Attach the listeners to the
report, then supply the definitions. The target 41 on the wire is already
known. The report tells you **when Lain has verified a way to produce it**.

```lain
(load-lain "lain:ddb")

(define result
  (c (b (a 5))))

(<-> result 41)

(define report
  (ddb:solve result))

(|> report (slot 'value) console:out)

(|> report (slot 'premises) console:out)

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

The [entry file](upstream.lain) also draws the graph. The two listeners
produce these lines, in either order.

```text
[[a plus-ten 1] [b triple 1] [c minus-four 1]]
41
```

Read one triple as *family, selected definition, premise revision*.
Every call to `a` shares the same choice. The selected networks remain
callable in the live session. Enter `(a 2)` in `lain repl examples/hypotheses/upstream.lain`
to use the selected definition on a new input.

**Dependency-directed backtracking** (DDB) learns which choices supported
a failure. Such a combination is a *nogood*. A later branch with the
same combination can be skipped. For suitable finite relationships,
upstream structural facts rule out candidates even earlier. They describe
possible transitions through the network. The solver follows them
backwards from the target and checks surviving proposals by propagating
in immutable child worlds.

### Log the whole chain

Run `lain run examples/hypotheses/chain.lain`.
[chain.lain](chain.lain) names the two intermediate cells so you can
listen to them. Its value line is `[41 45 15 5]`. Read it backwards to
see the calculation. The source also draws the connected network.

```lain
(load-lain "lain:ddb")

(define after-a
  (a 5))

(define after-b
  (b after-a))

(define result
  (c after-b))

(<-> result 41)

(define report
  (ddb:solve result))

(define chain
  (data:vector ((slot 'value) report) after-b after-a 5))

(console:out chain)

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

### Give Lain another hypothesis

Open `lain`. The following two blocks belong to the same live session.
With the original six definitions no path reaches 42. The first-answer
report waits. The REPL may echo 42 from the constraint itself and
`<pending>` for open cells. Neither is a verified answer.

<!-- lain: session=open -->
```lain
(load-lain "lain:ddb")

(define result
  (c (b (a 5))))

(<-> result 42)

(define report
  (ddb:solve result))

(|> report (slot 'value) console:out)

(|> report (slot 'premises) console:out)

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

Now enter the last definition in the same session.

<!-- lain: session=open -->
```lain
(define c
  ((hypo-net 'minus-three) [x]
    (- x 3)))
```

The listeners print `42` and `[[a plus-ten 1] [b triple 1] [c minus-three 1]]`.
[open.lain](open.lain) runs both parts together. A first-answer solve
commits one choice. Start a fresh session to ask a different question.

### Watch the answer list grow

Run `lain` and paste these forms in order. With `ddb:solve-all` the
solver can report several assignments without choosing one in the
parent. When available, an unchanged finite relation lets it reuse
verified assignments on an append. A changed question or an opaque
operation can require a new search.

```lain
(load-lain "lain:ddb")

(define result
  (f 5))

(<-> result 15)

(define report
  (ddb:solve-all result))

(|> report (slot 'answers) console:out)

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

In the REPL the listener sees these answer lists as new definitions arrive.

```text
[]
[[ten]]
[[ten] [triple]]
```

The console adds the logical revision of each report. A file submission
settles its forms together. Running `lain run examples/hypotheses/all.lain`
prints the final list. `(session:undefined)` may still list the unselected
`f` in the live parent as `:waiting-for-operator`. This is expected when
you ask for all assignments without committing one.

### Choose one argument

The [higher-order example](argument.lain) passes a candidate function
to a network that knows nothing about search. Run
`lain run examples/hypotheses/argument.lain`. It finds `15` under
`[[f ten 1]]`.

```lain
(load-lain "lain:ddb")

(define apply-to
  (network [transform x]
    (transform x)))

(define result
  (apply-to (ddb:choice f) 5))

(<-> result 15)

(define report
  (ddb:solve result))

(|> report (slot 'value) console:out)

(|> report (slot 'premises) console:out)

(define f
  ((hypo-net 'one) [x]
    (+ x 1)))

(define f
  ((hypo-net 'ten) [x]
    (+ x 10)))
```

### Compare finite searches

The [finite chain](finite.lain) asks for every assignment. Its table
of transitions eliminates three proposals. [choose-chain.lain](choose-chain.lain)
adds a second observation on an intermediate cell. This uses ordinary
world propagation. These programs have the same winning chain,
with different constraints and search traces.

## Run the model

```bash
lain run examples/hypotheses/main.lain
```

[main.lain](main.lain) imports the [model](model.lain), displays the
decisions and draws the ordinary network around `goal`. The host can
inspect the network and the answer separately.

<!-- lain: project=examples/hypotheses -->
```lain
(load-lain "lain:ddb")

(load-lain "model.lain")

(|> (ddb:tree report) console:out)

(|> (tracer:high-level goal)
    (visualize)
    console:out)
```

## Solve it in the REPL

Run `lain repl examples/hypotheses/model.lain`. Try reading one slot at a
time. This example imports the model explicitly so you can also try it
from a fresh `lain` prompt in `examples/hypotheses`.

<!-- lain: project=examples/hypotheses -->
```lain
(load-lain "model.lain")

(|> report (slot 'tells) console:out)

(|> report (slot 'pruned) console:out)

(|> report (slot 'recoveries) console:out)
```

The three fields are 3, 3 and 0, respectively. A *tell* creates a child
world. A *prune* skips a proposal. A *recovery* follows a contradiction
in an explored world. Independent listeners need not print in source order.

## The model

[model.lain](model.lain) builds a Boolean goal and runs the same library
as the wired example. The report's `'answers` slot contains a vector
of rows, here `[[plus-ten triple minus-four]]`.

```lain
(load-lain "lain:ddb")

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
  (ddb:solve-all goal))

(|> report (slot 'answers) console:out)
```

## Inspect the search tree

The [tree view](search-tree.html) is generated from the lines that
`(console:out (ddb:tree report))` emits. Indentation records ancestry.

```text
a=plus-one  pruned
a=plus-ten  visit
  b=double  pruned
  b=triple  visit
    c=minus-one  pruned
    c=minus-four  answer
```

![Finite choice tree, ending with plus-ten, triple and minus-four](search-tree.png)

The [two-constraint example](choose-chain.lain) explores these branches.
The [full tree](choose-chain-tree.html) makes it easier to follow a path.
Each conflict belongs to a hypothetical world. Its effects stay private.

```text
a=plus-one  conflict
a=plus-ten  visit
  b=double  visit
    c=minus-one  conflict
    c=minus-four  conflict
  b=triple  visit
    c=minus-one  conflict
    c=minus-four  answer
```

## Choose locally and connect outputs

Put the choice on an input and use `<->` to supply a constraint.
The first `choose` supplies the report, so you can listen directly
without adding a separate `ddb:solve`. Run
`lain run examples/hypotheses/choose-numbers.lain`.

```lain
(load-lain "lain:ddb")

(domain x (list 1 2 3))
(domain y (list 1 2 3))

(define report
  (choose x))

(choose y)

(<-> (+ x y) 4)

(|> report (slot 'answer) console:out)

(|> (ddb:tree report) console:out)
```

The selected pair is `[1 3]`. [Numeric tree](choose-numbers-tree.html)

## Find one answer

In [choose.lain](choose.lain), both applications use the same `transform`.
Both constraints hold for `double`.

```lain
(load-lain "lain:ddb")

(define transform
  ((hypo-net 'increment) [x]
    (+ x 1)))

(define transform
  ((hypo-net 'double) [x]
    (* x 2)))

(define report
  (choose transform))

(<-> (transform 5) 10)
(<-> (transform 8) 16)

(|> report (slot 'answer) console:out)

(|> (ddb:tree report) console:out)
```

[Tree of the two decisions](choose-tree.html) ·
[Try a chain](choose-chain.lain) · [See the chain tree](choose-chain-tree.html)

## Share a choice across calls

Use [shared.lain](shared.lain) to enumerate instead of committing.
Both calls must agree on one definition. The only assignment is
`[[double]]`. [Shared-choice tree](shared-tree.html)

```lain
(load-lain "lain:ddb")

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

(define goal
  (= b 16))

(define report
  (ddb:solve-all goal))

(|> report (slot 'answers) console:out)

(|> (ddb:tree report) console:out)
```

[choose-reuse.lain](choose-reuse.lain) combines that shared call with
a numeric choice and finds `[2 double]`. [Tree](choose-reuse-tree.html)

## Can a hypothesis call another hypothesis?

A parcel left at time 2 and arrived at 4. Did it take one bypass or
two hops? Let Lain choose both a route and a policy. The policy takes
a network as its argument. Both calls in `twice` use the same choice.

Run `lain` and paste this first part. The answer columns follow the
order of the families, `[route policy]`.

<!-- lain: session=dispatch -->
```lain
(load-lain "lain:ddb")

(define route
  ((hypo-net 'hop) [t]
    (+ t 1)))

(define route
  ((hypo-net 'bypass) [t]
    (* t 2)))

(define policy
  ((hypo-net 'once) [path t]
    (path t)))

(define policy
  ((hypo-net 'twice) [path t]
    (path (path t))))

(define fits
  (= (policy (ddb:choice route) 2) 4))

(define report
  (ddb:solve-all fits))

(|> report (slot 'answers) console:out)
```

```text
[[hop twice] [bypass once]]
 [source: ddb, timestamp: 1]
```

Now give the same session a second observation. A parcel leaving at
3 arrived at 5.

<!-- lain: session=dispatch -->
```lain
(require (= (policy (ddb:choice route) 3) 5))
```

```text
[[hop twice]]
 [source: ddb, timestamp: 3]
<pending>
```

The listener printed the updated answer. `<pending>` is the REPL's
display for the `require` expression itself. It installs a check and
has no result to print. Adding the listener was also a session change,
so the answer field went from tick 1 to tick 3 in this run.

Two hops give `3 + 1 + 1 = 5`. One bypass gives `3 × 2 = 6`.
The second reading distinguishes the two explanations. Further
observations could still change the answer.

[dispatch.lain](dispatch.lain) loads both readings together and prints
the final answers and topology. For live enumeration, read `answers`
and `status` together. On alpha.2 the singular `answer` can retain an
earlier winner after the answer set empties.

[The experiments](../../research/hypothetical-computation/README.md)
also try recursive proposals, partial lists and definitions from several
contributors. They include cases where a returned network or record
leaves the caller waiting.

## Choose a definition and an input

The two types of choice share one query. Run
`lain run examples/hypotheses/mixed.lain`. The only assignment is `[[ten 5]]`.

```lain
(load-lain "lain:ddb")

(define shift
  ((hypo-net 'one) [x]
    (+ x 1)))

(define shift
  ((hypo-net 'ten) [x]
    (+ x 10)))

(domain input (list 5 6))

(define goal
  (= (shift input) 15))

(define report
  (ddb:solve-all goal))

(|> report (slot 'answers) console:out)

(|> (ddb:tree report) console:out)
```

![Choosing a shift and an input](mixed-tree.png)

[Complete mixed tree](mixed-tree.html)

## Limit the search and connect an answer early

[bounded.lain](bounded.lain) selects a callable through a live struct.
Its `'note` field can remain pending. A reader installed before the
report exists receives `[one]`. The status `branch-limit` means that
the remaining proposals have not been exhausted. [Bounded tree](bounded-tree.html)

```lain
(load-lain "lain:ddb")

(define shift
  ((hypo-net 'one) [x]
    (+ x 1)))

(define shift
  ((hypo-net 'ten) [x]
    (+ x 10)))

(define options
  (struct
    'run shift
    'note (let-cell [pending] pending)))

(define selected
  (|> options (slot 'run)))

(define goal
  (= (selected 5) 6))

(|> report (slot 'answer) console:out)

(define report
  (ddb:solve goal 1))

(|> report (slot 'status) console:out)

(|> (ddb:tree report) console:out)
```

## Search a finite domain

[pythagorean.lain](pythagorean.lain) tries integers from 1 through 5.
The ordered triples are `[[3 4 5] [4 3 5]]`. [Complete tree](pythagorean-tree.html)

```lain
(load-lain "lain:ddb")

(domain a (range 1 5))
(domain b (range 1 5))
(domain c (range 1 5))

(define goal
  (= (+ (* a a) (* b b))
     (* c c)))

(define report
  (ddb:solve-all goal))

(|> report (slot 'answers) console:out)

(|> (ddb:tree report) console:out)
```

## When can DDB skip a branch?

A structural exclusion and a learned contradiction have different
evidence. [choose-backjump.lain](choose-backjump.lain) excludes values
of `x` before considering an irrelevant `spare`. The first answer
is `[3 7 2]`. [Decision tree](choose-backjump-tree.html)

For a learned conflict, [choose between two files](../file-premises/README.md).
The first candidate returns a false predicate. `ddb:explain` displays
the assumption behind that failure. A structurally pruned branch has
no failed child to explain.

[reuse.lain](reuse.lain) changes an independent batch choice. Both
`[1 one]` and `[2 one]` work. A failure supported only by `shift` cannot
be repaired by changing the batch.

## Draw the report network

Use `(tracer:high-level goal)` to see the program's connected cells and
calls. Use `(ddb:tree report)` to see alternative worlds. They answer
different questions. [Complete CLI drawings](../rendered.md#upstream-hypotheses)
and [renderer setup](../../docs/reference/inspection.md#load-a-visualization-helper).

## World trace benchmark

For a reproducible count of this search, inspect `'tells`, `'pruned` and
`'recoveries` as [shown above](#solve-it-in-the-repl). The old
[alpha.1 experiments](https://github.com/Semi-0/lain-lang/blob/v0.1.0-alpha.1/examples/hypotheses/README.md#world-trace-benchmark)
ran a different compiler and driver. Their timings do not measure this build.

[Library reference](../../docs/reference/libraries.md#dependency-directed-backtracking)
