# Can a cell learn where to search?

Research notes · 2 January 2027

We started by asking whether two workers could search a propagator network
faster than one. We ended up asking how much of dependency-directed
backtracking (DDB) could live in the cells themselves.

**With contextual exclusions, the cells found every expected answer on
the six original problems and proved the impossible case unsatisfiable.** Structural inference then saved most of the work on some
arithmetic problems. Bayesian ranking helped on one targeted test. It also
gave us a counterexample to the idea that an experienced worker always
makes a good adviser.

The [released examples](../examples/hypotheses/README.md) already use
bounded structural inference. The concurrent runner and the choice cells
described here are research prototypes. This work did not change the preview.

The [follow-up study](2027-01-02-concurrent-search.md) compares concurrent
cell updates with fixed partitions and programmable choice policies.

## From concurrent workers to local decisions

The [runner experiment](https://github.com/Semi-0/lain-infrastructure/blob/ca49cd1d81e8999a39ca1c5a61067934460c5369/doc/concurrent-runner.md)
evaluates eligible propagators against immutable snapshots on two threads.
It commits their updates in queue order and rechecks work whose inputs
changed. The caller must identify pure, retryable activations and declare
their reads. An effect such as writing to a file cannot safely be retried
just because another cell changed.

The [first worker experiment](https://github.com/Semi-0/lain-runtime-clojure/blob/0d0d26a36446bd254db408a25e480cb5024cf2f5/dev/workers/README.md)
split a question into four partitions. Two workers searched the first
pair. Their result cells carried proven incompatible combinations of
assumptions, called *nogoods*, to the second pair. On one impossible
question, sharing halved conflict recoveries from 28 to 14. It barely
changed elapsed time. On other questions the workers received thousands
of proofs that never applied to their own choices.

Could they exchange preferences instead? In a [first-answer experiment](https://github.com/Semi-0/lain-runtime-clojure/blob/0d0d26a36446bd254db408a25e480cb5024cf2f5/dev/workers/ranking.md)
with 20 candidates for the last choice, a Bayesian preference reduced
second-wave World updates from 44 to 7 when the same candidate won again.
When the winner changed from last to first, updates rose from 6 to 20.
[Updating scores during propagation](https://github.com/Semi-0/lain-runtime-clojure/blob/c81fa972329b57bb3a6e50662ecb06cc25ff8095/dev/workers/online.md)
also showed why a shuffle control matters. Simply changing an unlucky
initial order can look like learning.

In the [autonomous experiment](https://github.com/Semi-0/lain-runtime-clojure/blob/8fffa3d244abf5ee0f975e188ac0175dd8e19030/dev/workers/cells.md),
each cell retained every candidate and exposed one winner. Local feedback
could make two choices change together forever. Peer feedback broke that
symmetry on one problem, but prevented convergence on a chain of
hypothetical procedures. No bias-only variant proved the impossible case.

## When a choice runs out of alternatives

Suppose A is in 1 through 4, B is unrelated, C is either 1 or 2, and
A + C must exceed 9. With A fixed at 1, both C values fail. Each failure
depends on A and C. Once C has a witness against every option, it can
eliminate its own decision from the explanation and report that A = 1
cannot work. B never needs to change. When A changes, the old exclusions no longer match.

In the [exhaustion experiment](https://github.com/Semi-0/lain-runtime-clojure/blob/0348fb91e2961b1359cac79334713ea3d49172a1/dev/workers/hard.md),
C skipped B eight times. Recording the whole prefix took 56 World updates.
Keeping just the supporting choices took 32. Structural inference could
rule out the entire question before creating a child world.

Each choice cell stores its own exclusions. No worker broadcasts a learned
table or maintains a central search stack. An upstream rejection still
carries the logical information of a nogood to the implicated ancestor.
Choices within a partition follow a dependency order. A closed domain can
be exhausted. An open family may still receive a new definition, so its
missing answer stays pending.

## How structural inference works today

Consider the [Pythagorean triples example](../examples/hypotheses/pythagorean.lain).
Instead of creating a speculative world for every triple, the runtime can
first ask which intermediate results could lead to a true equality.

1. The [runtime relation builder](https://github.com/Semi-0/lain-runtime-clojure/blob/5b0b8686bd96994eb728ef9208657f32fb113359/src/propagators/runtime/ddb/relations.clj)
   follows the compiled calls. For supported operations it samples the
   installed primitive activation on finite inputs. Each row relates
   input values, an output value and the decisions that produced it.
2. [The Lain network `ddb:regress`](https://github.com/Semi-0/lain-runtime-clojure/blob/5b0b8686bd96994eb728ef9208657f32fb113359/src/propagators/runtime/ddb/search.lain)
   starts at the required result and follows compatible rows backwards.
   A decision can be excluded only if none of its rows can reach a required
   result. Losing correlations can leave extra candidates to check.
3. The ordinary network evaluates surviving candidates. A surviving row
   alone cannot certify an answer.

This generalizes across compositions of a small set of operations. The
builder recognizes root-bound `+`, `-`, `*`, `<`, `<=`, `>`, `>=` and
`=`, with bounded integer and Boolean values where supported. It can also
analyze a one-argument hypothetical implementation whose body applies a
supported primitive to its argument and an integer literal. The same
backward pass handles different chains of these implementations.

The builder currently requires a single supported check, limits traversal
depth and reserves at most 4,096 intermediate rows. That budget counts
candidate combinations before some filters run. A recursive body, an
opaque extension or a large join can force ordinary World search. Running
the recursive examples successfully does not mean the relation builder
understands recursion.

## What the benchmarks measured

### Scaling the original solver

These runs enumerated all answers. Each of three choices had 20
alternatives, giving 8,000 possible triples. Each row is a single exploratory
pair, with the single solver timed first. Partitioning, warmup and parallel
execution all affect the result.

| Question | Single solver | Two workers | Structural inference |
|---|---:|---:|---|
| Pythagorean triples | 337.5 s | 102.9 s | Fell back |
| Hypothetical chain | 360.6 s | 111.2 s | Fell back |
| Impossible inequality | 121.1 s | 22.5 s | Active |

At ten alternatives the single solver was faster on both satisfiable
questions. At 20 the chain generated 7,999 conflict recoveries either way
and pruned no branches. Its single solve allocated about 1.07 TB over
time, while the entire benchmark job peaked at 913 MiB. Garbage collection
allowed memory to be reused. [Scaling data and limits](https://github.com/Semi-0/lain-runtime-clojure/blob/599b07a3838845827b44d7a4f01da994859140a0/dev/workers/scaling.md)

### Combining the three mechanisms

In the final experiment, merge receives structural exclusions and learns
contextual exclusions from failed observations. A new rejection also gives
the receiving option a loss of 1/k for k supporting choices. Strongest
orders candidates by their Bayesian score and skips any with an applicable
exclusion. A preference can change the order. Only evidence can rule out
a candidate.

This comparison sought the first valid answer per partition. The 12 fixed
problems included all six original questions, backjumping, arithmetic,
hypothetical chains and a test designed to distinguish penalty weights.
The [13 earlier reasoning cases](https://github.com/Semi-0/lain-lang/tree/9b725285671ef21a1883b6e22e319c8d46e28b5f/research/hypothetical-computation)
covered partial information, recursive and nested hypotheses, shared
choices, compound data and simulated agent proposals. Two stages awaited
initial proposals. The remaining 26 were searchable. The historical
receipt example now selects the relay route, satisfying both its time
and energy constraints.

All 800 timed searches passed the outcome checks. Each row sums the
per-question medians, with eight samples per fixed problem and four per
searchable stage. World updates count committed child situations.
Allocations are cumulative decimal MB across the driver and worker threads.

| Fixed problems | Wall ms | CPU ms | Allocated MB | World updates |
|---|---:|---:|---:|---:|
| Concurrent DDB | 1,618 | 2,953 | 4,458 | 223 |
| Cell-local hard exclusion | 436 | 627 | 508 | 531 |
| Hard exclusion + structural inference | 240 | 301 | 301 | 227 |
| Both + Bayesian ranking | 246 | 305 | 300 | 223 |

| Searchable stages | Wall ms | CPU ms | Allocated MB | World updates |
|---|---:|---:|---:|---:|
| Concurrent DDB | 2,485 | 4,311 | 6,290 | 182 |
| Cell-local hard exclusion | 454 | 718 | 767 | 201 |
| Hard exclusion + structural inference | 432 | 672 | 764 | 183 |
| Both + Bayesian ranking | 440 | 677 | 764 | 183 |

Structural inference cut one hypothetical chain from 85 World updates to
four. On a smaller numerical question it saved no updates and more than
doubled elapsed time. Bayesian ordering reduced updates only on the
targeted diagnostic, from 36 to 32. The evidence favors studying when
to apply each technique before making either a universal default.

The prototype uses JVM cell handlers, a smaller trace and one structural
regression per question. Concurrent DDB uses Lain search continuations
and runs regression per partition. The timing gap includes these differences.
Compilation and relation construction were outside the timer. Each stage
started from its own snapshot with fresh evidence. These runs cannot tell
us how much learning survives an edit. See the [complete tables and reproduction instructions](https://github.com/Semi-0/lain-runtime-clojure/blob/adcd9bd772f3c47386821813922f71e41e19b840/dev/workers/combined.md).

## Can structural inference generalize?

A promising next step is to let a propagator describe a safe approximation
of its relation. An addition propagator could narrow ranges for any of its
three cells. A table lookup could expose just the rows matching a known
key. An opaque propagator could decline to narrow anything. These descriptions
could compose as information flows through the existing network.

The essential test is whether every solution of the original network
remains possible after narrowing. A resource limit must leave uncertainty
intact. For arbitrary recursive or effectful programs, exact prediction
of every outcome before execution is not generally possible.

### Questions for the next experiments

- Can descriptions be derived from ordinary Lain networks and inspected
  through the same reflection API? What must a custom primitive supply?
- Can intervals, lazy joins or demand-driven expansion avoid the 4,096-row
  cliff while preserving correlations between repeated uses of a choice?
- Can the runtime explain which premises justified each exclusion and
  invalidate exactly those exclusions when a TTMS reading changes?
- Can a new hypothesis reopen an exhausted family without discarding
  unrelated work? When is an apparently quiet network still waiting?
- Can cells choose concurrently within one partition without oscillating?
  What proves completion when messages can arrive late or out of order?
- Can preferences transfer across related questions without penalizing a
  valid choice in a new context? How should the network bound its history?
- How much of the measured gain survives equal tracing, identical regression
  reuse and a serial control using the same partitions?

## Could the network do the inference itself?

**Research proposal.** Can ordinary multidirectional propagators narrow
possibilities through cell merge and strongest selection? The benchmarks
above supplied structural evidence separately. They did not test this design.

Consider a bidirectional sum with a known total of 7. Both inputs initially
admit 1 through 4. Subtracting either input domain from 7 gives 3 through 6.
Intersecting that result with the other input's domain leaves 3 and 4.
A second pass makes no change. No decision was needed to get this far.

The remaining relation matters. Only (3, 4) and (4, 3) work. Two independent
sets would also admit (3, 3) and (4, 4). Can we carry a shared choice identity
and compatible supporting premises through each operation, so that consuming
the same choice twice preserves the correlation? A tentative preference
must remain distinguishable from a proven value. If propagation stalls,
search may still be necessary.

For example, three cells with domains {0, 1} constrained to be pairwise
different have no solution. Each individual inequality still supports both
values. Local stability alone cannot certify a solution.

### From possible values to distributed facts

There is a useful duality. Within a fixed, closed domain we gain information
by **removing impossible candidates**. In a positive fact relation we gain
information by **adding proved tuples**. Both can wake a propagator when
information grows. They need different merge operations.

A first target is positive Datalog over a finite set of nodes. These rules
describe reachability by a path of at least one edge. They are Datalog
notation for the proposal.

```text
reach(X, Y) :- edge(X, Y).
reach(X, Z) :- reach(X, Y), edge(Y, Z).
```

Imagine one worker knows edge(A, B) and another knows edge(B, C).
Route both relations by the shared node Y. At B, a join propagator can
derive reach(A, C) whichever fact arrives first. Feed that result back
into the reach relation. If edge(C, D) arrives later, the same rule
derives reach(A, D). No worker needs a copy of the entire graph.

A relation cell could merge by union and expose all established tuples
through strongest. An incremental join would process new tuples against
the known opposite input. A duplicate message adds no new fact. An
independent proof of an existing fact still matters for later retraction.

Two earlier experiments give us a starting point.

- The [transitive reasoning experiment](https://github.com/Semi-0/datalog-research/blob/0638758d2a6dd31db67bb76774bb86bc10f37514/experiments/amb/TRANSITIVE_REASONING_REPORT.md)
  already used one-step composition, union and network feedback. A four-node
  chain yielded six reachable pairs. A three-node cycle yielded nine.
  That experiment separated inference from search over the resulting relation.
- The [alternative proof experiment](https://github.com/Semi-0/datalog-research/blob/0638758d2a6dd31db67bb76774bb86bc10f37514/experiments/relational_datalog/PROOFS_REPORT.md)
  tracked two routes to the same endpoint with TTMS support and detected
  incompatible middle nodes through cell merge.

Neither establishes distributed recursive inference under live edits.
A missing tuple is unknown while messages or proposals can still arrive.
An empty open family is pending. Declaring the family exhausted requires
evidence that the relevant domain is complete.

### A test that would connect facts and hypotheses

Let two competing implementations supply different edges. If A reaches B
only under one implementation and B reaches C only under its mutually
exclusive alternative, joining on B alone invents a path. Require a
compatible joint support before publishing reach(A, C). Then introduce
a second, independent path and withdraw it. The unsupported path must
disappear even if a cycle could keep repeating it.

Compare against exhaustive reachability in each consistent world. Vary
partitioning, delivery order, duplicates and delayed updates. Check answers
and surviving supports after every completed revision. Measure messages,
activations, proof storage, allocation and time against the single-network
case. Can we bound proof growth in cycles, expose each justification to the
tracer and establish completion without centralizing the search?
