# When should Lain split a search?

Research notes · 2 January 2027

If two workers can narrow the same cell, should they share a network or
explore different hypotheses in separate worlds? We tried both. Splitting
the work into eight fixed partitions was fastest in all nine eight-worker
comparisons. Within one network, concurrent publication helped a chain of
hypothetical functions. It also exposed the cost of competing updates.

This follows [the choice-cell experiments](2027-01-02-choice-cells.md).
The runner modes and three-argument choice policy below are research
prototypes. The installed preview has not changed.

## What must a choice remember?

Suppose x and y can each be 3 or 4 and must sum to 7. Both 3 and 4
survive at each cell. Picking the smallest value independently yields
(3, 3). Keeping the supporting pairs lets both cells agree on (3, 4).

In the [two-cell study](https://github.com/Semi-0/lain-runtime-clojure/blob/8494a694842d526561eb9e8412417fa1554ac425/dev/workers/async_choices.md),
independent minima gave 358 invalid pairs. A common order on complete
support tags matched exhaustive enumeration in 4,608 cases. The
[generic propagation experiment](https://github.com/Semi-0/lain-runtime-clojure/blob/8e7feef074ccb604ace4e2698ccbdb7af28e485b/dev/workers/generic.md) carried these tags
through ordinary primitive operations. All 576 timed solves matched
the expected answers and status. Rebuilding the graph for each temporal
revision left a question open. Which proofs can survive an input change?

## Where concurrency happens

1. [Parallel evaluation](https://github.com/Semi-0/lain-runtime-clojure/blob/8e7feef074ccb604ace4e2698ccbdb7af28e485b/dev/workers/within.md) let workers read immutable
   snapshots and compute messages. A single driver applied every message.
   At 20 candidates per family, all 187 domain merges and 187 strongest
   selections for arithmetic triples ran on that driver at every width.
2. [Transactional publication](https://github.com/Semi-0/lain-runtime-clojure/blob/8e7feef074ccb604ace4e2698ccbdb7af28e485b/dev/workers/async.md) moved merge and strongest
   selection onto workers. Each worker validates the cells it read and
   publishes all outputs atomically. A verifier can consume a witness and
   record the answer together. The driver still schedules wakeups.
3. [Stale-message reuse](https://github.com/Semi-0/lain-runtime-clojure/blob/8e7feef074ccb604ace4e2698ccbdb7af28e485b/dev/workers/stale.md) allowed an old restriction to be
   merged again against the latest content of a shrinking domain. Across
   two eight-worker triples audits, full retries fell from 182 to 82.
   Domain merge attempts only fell from 517 to 500. The elapsed-time
   advantage reversed between runs. Keep strict validation for choices,
   answer publication and evidence whose premises can change.

These tests used fixed, finite questions. A delayed restriction can
incorrectly suppress a valid answer after a premise is withdrawn. See
the [revision counterexample](https://github.com/Semi-0/lain-runtime-clojure/blob/5ce3595e4f8f32c1e26a34a968f7944cfea17837/dev/workers/learning.md).

## Can the program choose how to divide the work?

In the [executable example](https://github.com/Semi-0/lain-runtime-clojure/blob/8e7feef074ccb604ace4e2698ccbdb7af28e485b/dev/workers/choose-partition.lain), each of two
choices offers to split if its share of the search exceeds a budget.
There are 16 pairs. A budget of eight produces two partitions. Raising
it to 16 produces one. Both return all four pairs that sum to five.

The [Lain policy](https://github.com/Semi-0/lain-runtime-clojure/blob/8e7feef074ccb604ace4e2698ccbdb7af28e485b/dev/workers/partition.lain) receives candidates, remaining
combination count and available worker slots. It returns an ordering
and a split priority. The host resolves ties, halves the chosen domain
and asks again for each child. This happens before dispatch. There is
no live rebalancing or work stealing.

## Results at 20 candidates per family

Each problem has 8,000 possible combinations. The objective was to find
all answers. The table gives median elapsed milliseconds for the chain
at each worker count and the other problems at eight workers.

| Runner | Chain 1 | Chain 2 | Chain 4 | Chain 8 | Triples 8 | Impossible 8 |
|---|---:|---:|---:|---:|---:|---:|
| FIFO publication | 127.7 | 114.7 | 137.6 | 135.4 | 113.6 | 10.3 |
| Transactional publication | 145.5 | 106.3 | 98.0 | 93.6 | 107.0 | 9.4 |
| Stale-message reuse | 150.6 | 103.8 | 102.9 | 97.3 | 120.8 | 10.9 |
| Adaptive choice | 151.8 | 88.7 | 80.3 | 79.2 | 55.7 | 32.2 |
| Fixed partitions | 149.9 | 85.9 | 78.8 | 57.8 | 39.7 | 7.6 |

The adaptive chain went from 151.8 to 79.2 ms. At eight workers it
allocated 265.9 MB cumulatively, compared with 233.9 MB for fixed
partitions. A separate profile of the impossible case measured 21.9 ms
of preparation and 4.4 ms of execution. Counting possibilities alone
misses how quickly inference can eliminate them.

The [benchmark report and reproduction steps](https://github.com/Semi-0/lain-runtime-clojure/blob/8e7feef074ccb604ace4e2698ccbdb7af28e485b/dev/workers/partition.md) compare
six timed samples per configuration. Fixed and adaptive partitions ran
in the same study. The three single-network rows come from the earlier
matched study and use different search machinery. The [full measurements](https://github.com/Semi-0/lain-runtime-clojure/blob/8e7feef074ccb604ace4e2698ccbdb7af28e485b/dev/workers/partition-results.txt)
include CPU, cumulative thread allocation, spread and answer counts.
The harness checks answer multiplicities and retained application topology.
It does not establish identical first-answer order, proof histories or
equivalence for arbitrary live networks.

## What to try next

- Let cheap constraints settle before offering a split. Measure the cost
  of preparing the policy separately from the work it saves.
- Send only changes in supported possibilities. Keep independent proofs
  of the same result and test withdrawal before reusing a restriction.
- Let a running worker offer unfinished work to an idle peer. Show that
  no answer is duplicated or lost when their observations arrive late.

The [Heuristic proposal](https://github.com/Semi-0/heuristic/blob/09d4246ecf062c44ed3c40f3e78268e1f9877c1c/docs/2027-01-02-model-first.md)
asks whether agents could first model a problem in Lain and use unresolved
choices to divide an investigation. It is a proposed application. The
measurements above involved no language models.
