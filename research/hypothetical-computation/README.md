# What if the hypothesis is a program?

**Lain can choose a recursive implementation and a policy that calls it,
then revise the set of compatible pairs as new observations arrive.**
There is a sharp limit in the alpha.2 preview. A hypothesis can *take*
another network as an argument and call it. If the hypothesis *returns*
a network for the caller to apply, the same calculation can stay pending.

We tried 13 small programs with the installed `v0.1.0-alpha.2` compiler,
infrastructure and runtime. All search decisions ran through the existing
Lain continuation and World machinery. No solver was added to the language.
The experiment checks finite behavior. A passing example says nothing
about untested inputs or termination in general.

## Try it

[Install the preview](../../docs/install.md), then run these commands from
the repository root. The first is the existing arithmetic demonstration.

```sh
lain run examples/hypotheses/upstream.lain </dev/null
lain run examples/hypotheses/dispatch.lain </dev/null
lain run research/hypothetical-computation/examples/collaboration.lain </dev/null
```

In [dispatch.lain](../../examples/hypotheses/dispatch.lain), Lain chooses
a route and the policy that calls it. A hop adds one and a bypass doubles
the reading. The policy can apply its route once or twice. At input 2,
either two hops or one bypass explains 4. At input 3, only two hops
also explains 5. The surviving pair is `[[hop twice]]`.

[Try the two readings in a live session](../../examples/hypotheses/README.md#can-a-hypothesis-call-another-hypothesis).
The file loads the complete question together. The live example shows
the intermediate answer set. The [test driver](METHODS.md) also submits
each group separately in one session, using the ordinary Lain expressions
on either side of `;; ---` comments.

## What the searches found

Each strategy was asked for **all** compatible assignments. A candidate
is one choice of definition per family. An explored world is one actual
child, including a partial assignment. For example, the eight arithmetic
assignments occupy 2 + 4 + 8 = 14 children in the full prefix tree.

| Program | Assignments at successive stages | Exhaustive | Chronological | DDB | Upstream | Upstream conflicts | Upstream returns |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |
| [Arithmetic](evidence/arithmetic.edn) | 8 | 14 | 14 | 14 | 3 | 0 | 3 |
| [Missing reading](evidence/partial.edn) | 0 → 3 → 3 | 6 | 6 | 6 | 6 | 2 | 4 |
| [Clearance](evidence/clearance.edn) | 2 → 2 → 2 | 6 | 6 | 6 | 6 | 4 | 3 |
| [Repeated leg](evidence/repeated.edn) | 4 → 6 | 15 | 15 | 15 | 7 | 2 | 7 |
| [Recursive fare](evidence/recursive.edn) | 4 → 4 | 8 | 8 | 8 | 8 | 3 | 6 |
| [Partial list](evidence/manifest.edn) | 3 → 3 | 6 | 6 | 6 | 6 | 3 | 4 |
| [Delivery](evidence/delivery.edn) | 8 → 8 → 8 | 42 | 38 | 34 | 34 | 10 | 19 |
| [Returned receipt](evidence/receipt.edn) | 3 | 3 | 3 | 3 | 3 | 0 | 2 |
| [Policy argument](evidence/dispatch.edn) | 4 → 4 | 12 | 12 | 12 | 12 | 5 | 6 |
| [Nested policy](evidence/nested.edn) | 8 → 12 | 32 | 32 | 28 | 28 | 8 | 18 |
| [Shared route](evidence/shared.edn) | 2 | 2 | 2 | 2 | 2 | 2 | 1 |
| [Independent routes](evidence/independent.edn) | 4 | 6 | 6 | 6 | 6 | 3 | 3 |
| [Contributors](evidence/collaboration.edn) | 0 → 4 → 4 → 6 → 6 | 30 | 28 | 28 | 28 | 13 | 15 |
| **Total** | **125** | **182** | **176** | **168** | **149** | **55** | **91** |

The middle four columns count children across stages. The last two
count failed inspections and moves to another alternative, including
enumeration after a successful answer. [Per-stage results](evidence/search.csv)
separate failure returns, learned proofs, proof hits, pending assignments,
contradictory cells and repeated work.

Against independent replay, all four modes agreed on **37 answers,
9 pending assignments and 79 rejected assignments**. Repeated assignments
at different stages count separately. A failed prefix can reject more
than one assignment. Two of the upstream mode's 55 failed inspections
saw an actual contradictory predicate. The others saw a Boolean mismatch.

The public [arithmetic example](../../examples/hypotheses/upstream.lain)
commits the first solution and prints 41. For a fair comparison all
four modes use its [enumerating counterpart](../../examples/hypotheses/model.lain),
which finds `[[plus-ten triple minus-four]]`. In this case upstream
inference excludes three prefixes and builds just the three worlds on
the successful path.

### What did the pruning save?

The first four numerical columns give **median elapsed milliseconds**
over six warm runs of each complete sequence of stages. The final
columns describe the shipped upstream mode. CPU and allocated MB cover
the synchronous caller. Peak resident memory is one separate cold JVM
per case, including startup. Allocation is cumulative and can greatly
exceed resident memory.

| Case | Exhaustive | Chronological | DDB | Upstream | CPU ms | Allocated MB | Peak MiB |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| arithmetic | 1,325 | 1,327 | 1,339 | 685 | 674 | 1,265 | 629 |
| partial | 854 | 853 | 859 | 861 | 844 | 1,577 | 692 |
| clearance | 956 | 962 | 966 | 968 | 947 | 1,763 | 664 |
| repeated | 1,551 | 1,549 | 1,562 | 1,406 | 1,374 | 2,615 | 720 |
| recursive | 1,095 | 1,097 | 1,101 | 1,100 | 1,077 | 2,018 | 712 |
| delivery | 3,932 | 3,608 | 3,553 | 3,552 | 3,474 | 6,748 | 787 |
| dispatch | 1,405 | 1,405 | 1,411 | 1,409 | 1,380 | 2,628 | 705 |
| nested | 3,001 | 3,003 | 2,898 | 2,902 | 2,839 | 5,550 | 784 |
| shared | 380 | 382 | 389 | 386 | 378 | 698 | 624 |
| independent | 733 | 734 | 738 | 739 | 724 | 1,374 | 667 |
| collaboration | 3,573 | 3,391 | 3,420 | 3,411 | 3,336 | 6,285 | 774 |
| manifest | 922 | 915 | 925 | 923 | 905 | 1,676 | 690 |
| receipt | 439 | 441 | 439 | 440 | 432 | 801 | 606 |

Only the arithmetic and repeated-leg cases obtained structural tables.
On arithmetic, the upstream mode cut the median from 1,339 to 685 ms
relative to DDB alone. The three delivery observations took 3,553 and
3,552 ms respectively with DDB and upstream. Both performed the same
search. The extra structural pass gave no consistent advantage on
nested, recursive or multi-check programs.

Ordinary DDB saved eight child worlds over chronological backtracking,
four each in delivery and nested policy. All the observed returns
followed depth-first order. **No strategy jumped over an untried
sibling.** DDB avoided work by rejecting specific proposals before
building a child. The benchmark includes variation across runs, including
two collaboration runs above five seconds. See [ranges and search-only
measurements](evidence/timing.csv) and [measurement boundaries](METHODS.md).

### Which findings survived a second run?

We downloaded alpha.2 into an empty home directory and repeated the
experiment using a clean export of the research branch. Every decision
trace, diagnostic result and topology count reproduced. Across the 52
program and strategy pairs, each median allocation changed by less
than 0.1%. Absolute times moved substantially. The median of the
52 percentage changes in elapsed time was +28.4%.

In [the second run](evidence/replication/timing.csv), upstream inference
reduced the arithmetic median from 1,505 to 763 ms, again about 49%.
The repeated leg improved by 14%, compared with 10% initially. Both
cases avoided the same child worlds on each run.

In the collaborative case, DDB and upstream both built 28 children.
The original medians were within 1% of each other. In the repeat,
DDB took 3,842 ms and upstream took 4,481 ms. Their measured
ranges overlapped. These trials establish no general timing advantage
for opaque programs. [Raw samples and reproduction steps](METHODS.md#repeat-measurements)
allow the two runs to be compared separately.

## 1. Missing information can stay missing

[partial.lain](examples/partial.lain) reserves `estimate` and sets up the
question before any proposal exists. There is no search yet. After the
proposals arrive, `fixed` succeeds, `slow` fails, and `sensor` waits
for `lag`. Only `slow` becomes a nogood, a combination of decisions
sufficient to reject a branch under the current observations.
When `lag` becomes 2, the sensor joins the answers. All three worlds
are built again.

[clearance.lain](examples/clearance.lain) puts the missing value directly
in a requirement. With no clearance the walk is pending. With clearance
it succeeds. Asserting both true and false for the same clearance creates
a contradiction. Both candidates fail and the closed question becomes
unsatisfiable. The failed check carries no route evidence. DDB falls
back to the full assigned prefix, which is safe here but tells us little
about the cause.

Two limits stood out in the [control runs](evidence/probes.edn).

* If `lag` itself contradicts, the World observer sees a contradiction at
  `lag`. The arithmetic operation produces no usable value, so the sensor's
  downstream predicate is pending. A pending observation can hide a
  conflicting input.
* After the clearance conflict, `answers` is empty and `status` is
  `unsatisfiable` at tick 3. The singular `answer` still exposes `[walk]`
  from tick 2. Read the plural result and status together. The
  [publisher][publisher] only writes fields present in the new report.

### What happens when the same input changes?

The [revision probes](evidence/probes.edn) run the sensor alongside
an ordinary network with the same calculation. Withdrawing the premise
for a reading of 2 moves the sensor from accepted to pending. Restoring
that premise at a higher epoch restores the answer. The independent
fixed estimate stays valid throughout.

With a versioned input from `lain:ttms`, the readings 2, 3 and 2 at
successive revisions accept, reject and accept the sensor. The nogood
against the sensor disappears when the reading changes back. Each
submission builds all three worlds again. Three details matter here.

* **Scope matters for a late definition.** A session extension introduces
  a [child lexical frame][extension]. After loading `lain:ttms` into an
  existing session, a new definition of `lag` in that frame is invisible
  to both earlier closures. Even a plain 2 leaves both waiting. Import
  first, or define the input cell in the original frame and send readings
  to that cell after the import. Both orders then work.
* **A conflicting revision can be hidden.** A late message for the
  previously unused revision 0 leaves revision 3 in force. Reusing
  revision 1 with a different value [contradicts the source][merge].
  With a directly addressed input cell the sensor becomes pending.
  With `(define lag (ttms:init 2 1))`, `lag` is a separate cell. It
  retains 2 and the sensor remains an answer. The ordinary derived
  predicate still reads true in both runs. Check the original source
  before trusting a retained answer.
* **A versioned Boolean can reject a valid route.** Run
  [temporal-clearance.lain](counterexamples/temporal-clearance.lain).
  The console prints `true`, yet `(require clearance)` rejects both
  routes. Replacing `(ttms:init true 1)` with `true` admits `walk`.
  [World observation][observe] returns the event projection and the
  [predicate check][predicate] compares that whole value with a Boolean.
  Both learned exclusions describe this mismatch. Neither establishes
  that the clearance was false.

These are controls outside the timed comparison. An observation protocol
for versioned predicates needs to say which source revisions support
each result and how an empty, superseded or conflicting set should behave.

### A case where previous work really was reused

[repeated.lain](examples/repeated.lain) uses the same leg twice, with a
pause between the two legs. The total must be 4. The finite structural
description loses some correlation, so World execution still learns
the conflicts `[leg one, pause one]` and `[leg two, pause one]`.

Appending a third leg preserves the two old proofs and the witness
`[one two]`. Both proofs are actually used. Two further exclusions come
from structural inference. Only the two old length-one prefixes are
rebuilt. There are **zero new complete worlds** in this revision.
Adding an incompatible requirement discards the old proofs and witness
and yields no solution. This reuse was confined to a recognized, unchanged
question with an extended domain.

## 2. A recursive hypothesis can call itself

[recursive.lain](examples/recursive.lain) compares a two-unit recursive
walk, multiplication by two, a three-unit recursive walk and a fixed fare
of six. The first reading, three hops for six units, admits `walk`,
`flat` and `fare`. The second, one hop for two units, rejects `fare`.
The walk and the multiplication have different realized structures even
though they agree on both readings.

[manifest.lain](examples/manifest.lain) folds two records in a linked list.
One candidate adds weights, another adds counts, and a third estimates
three units per parcel. With only the first parcel present, the two folds
are pending and the estimate already fails. Adding a parcel of weight
five makes `mass` the only match for eight. The three recursive calls
contribute three support sources for the same `load mass` premise at
epoch 1. There is one family choice throughout the recursion.

The [depth probe](evidence/growth.csv) applies one choice to a settled
root. At 24 hops the walk adds 747 cells, 914 propagators and 25 frames.
The flat computation adds 17 cells, 19 propagators and one frame.
Every recursive frame contributed a distinct source for the same premise.
For one choice on an already built parent at this depth, the median walk took 208 ms and allocated 293 MB.
The flat call took 5.3 ms and allocated 7.0 MB. These figures exclude
the solver loop and include the work of settling the child. The probe
stops at 24 by design. A DDB branch limit bounds child creation
by the solver. It cannot interrupt recursion while a single child settles.

## 3. Several observations can constrain one delivery

[delivery.lain](examples/delivery.lain) chooses a route, an unpacking
method and a motor. Travel must take at most five minutes. Travel plus
unpacking must fit within ten. A later telemetry observation says the
motor saved two minutes. Finally, the payload took six minutes to unpack.
The answer count goes from **4 to 3 to 1**. The survivor is
`[relay raw boost]`.

In the first search, the tunnel with the eco motor already takes seven
minutes. The first violated predicate depends on those two decisions,
so the learned exclusion skips the same pair with another unpacker.
The [two sibling worlds](evidence/probes.edn) for the tunnel and compact
payload share the identical journey and decoding cells. Changing only
the motor changes the observed minutes from seven to five and turns a
rejection into an answer. These cells are shared within a search.
New observations begin a fresh traversal.

### Returning a compound result exposes a gap

[receipt.lain](examples/receipt.lain) asks for at most five minutes and
three energy units. The relay has values `[5 3]`, the tunnel `[7 1]` and
the link `[4 4]`. The relay should fit. **All three remain pending.**
A World read finds a ready receipt. Its underlying field parents contain
the values above. The outer accessor finds neither parent through the
distributed TMS value. The ordinary network exposes both.

[Reading the fields inside the candidate](counterexamples/check-inside.lain)
returns a Boolean and selects `relay`. The [existing slot lookup][slot]
normalizes the strongest value through the [accessor conversion][accessor].
The observations narrow the fault to this boundary. A repair must retain
support when projecting a field, including retraction and updates to either
side of a link. Simply discarding the support wrapper risks unsound proofs.

## 4. Passing, sharing and returning networks

The [dispatch example](../../examples/hypotheses/dispatch.lain) passes a
chosen callable to a chosen policy. A [nested policy](examples/nested.lain)
instead calls the route and motor by name. Its direct implementation never
uses the motor. Changing the motor therefore cannot fix a failed direct
route. After a contributor adds `retry`, which calls the route twice,
three proposals are skipped using learned exclusions. For instance, the
failure of `[relay eco retry]` carries `route relay` and `policy retry`.
The engine skips `[relay boost retry]` without constructing it.

[One family used twice](examples/shared.lain) can only transform 2 to
4 or 8. The closed question asking for 6 is unsatisfiable.
[Two independent families](examples/independent.lain) allow a hop and
then a bypass, producing 6. The distinction is the identity of the
choice cell. Repeated calls do not create fresh independent choices.

There is an asymmetry. An ordinary factory can capture a hypothetical
route in the function it returns. A [hypothetical factory][returned]
returning a function to an ordinary caller leaves both candidates pending,
even with a fixed route. And [returning a recursive list][list] fails
with `Output interface has a non-list tail` on the preview. The ordinary
version gives 3 and 5. The latter file is an intentional error reproducer.
[The probes](probes.clj) check both controls and the exact failure.

## 5. Independent proposals in one live session

[collaboration.lain](examples/collaboration.lain) specifies behavior
before the contributors arrive. A one-hop trip should take four units
and a three-hop trip eight. [Ada](examples/agents/ada.lain) proposes
recursive walking and a direct policy. [Bo](examples/agents/bo.lain)
proposes rail and a connection with an unknown delay.
[Cy](examples/agents/cy.lain) contributes just a taxi implementation.

| Arrival | Verified pairs | What remains unresolved |
| --- | --- | --- |
| Question only | No query yet | Both families lack definitions |
| Ada and Bo | None | Both connections need the delay |
| Delay of two | `[walk connect]` | Nothing in this finite domain |
| Cy | `[walk connect]`, `[taxi direct]` | Both pairs fit the observed times |
| Travel alone may take at most six | `[walk connect]` | The taxi fails before a policy is chosen |

The winning program combines Ada's journey with Bo's policy. The
contributors share a signature and observations. Each independently
supplies executable definitions. Reversing the first two deliveries
changes the intermediate search and preserves the answer sets once
the same proposals are present. All submissions and propagation run
serially. The contributors are deterministic source modules. This test
does not measure concurrent propagation, distributed execution or
autonomous model generation.

The [effect test](evidence/probes.edn) puts a console sink on a candidate
result. Both worlds queue a print. Enumeration delivers neither. Committing
the first valid choice delivers only 5. A later incompatible constraint
removes the enumerated answer, while the committed choice remains in
place. Use `ddb:solve-all` for a revisable set. Keep actual effects behind
a deliberate commitment.

## What to improve next

1. Preserve the active premise and epoch across field selection, returned
   callables and list outputs. Check that callers can inspect the resulting
   topology and withdraw support without leaving an old answer visible.
2. Expose which check failed or stalled, and whether a conflicting input
   was hidden by a pending result. Invalidate singular answer fields when
   the final witness disappears.
3. Reuse an opaque witness only with evidence covering its inputs,
   definitions and observations. Compare every incremental result against
   a clean search. A new definition can change a captured helper.
4. Test proposals with explicit validity intervals, resource ownership and
   effect receipts. Before accepting remote or agent-generated code, define
   which effects it may request and who can commit them. The elapsed times
   in these programs are ordinary modeled values.
5. Keep the arithmetic introduction as the baseline. The verified policy
   example is a candidate for a follow-up because it shows one hypothetical
   structure accepting another and a new observation changing the result.

The [Heuristic World experiments][heuristic] and
[guarded incremental experiments][datalog] use related research drivers.
Their additional reuse rules are outside this preview measurement.
See [methods, versions and raw evidence](METHODS.md) for reproduction.

[extension]: https://github.com/Semi-0/lain-runtime-clojure/blob/3700179c3200ef440867c81c7b74c48a0177ce7d/src/propagators/runtime/session/extension.clj#L244-L289
[merge]: https://github.com/Semi-0/lain-infrastructure/blob/aba1603d7bab7b8953a7a88695a8c33ee0fa4eac/src/propagators/infra/datastructures/event/core.clj#L214-L229
[observe]: https://github.com/Semi-0/lain-runtime-clojure/blob/3700179c3200ef440867c81c7b74c48a0177ce7d/src/propagators/runtime/world.clj#L62-L80
[predicate]: https://github.com/Semi-0/lain-runtime-clojure/blob/3700179c3200ef440867c81c7b74c48a0177ce7d/src/propagators/runtime/ddb/facts.clj#L119-L147
[publisher]: https://github.com/Semi-0/lain-runtime-clojure/blob/3700179c3200ef440867c81c7b74c48a0177ce7d/src/propagators/runtime/ddb/language.clj#L156-L187
[slot]: https://github.com/Semi-0/lain-infrastructure/blob/aba1603d7bab7b8953a7a88695a8c33ee0fa4eac/src/propagators/infra/datastructures/compound_object/network_slot.clj#L55-L76
[accessor]: https://github.com/Semi-0/lain-infrastructure/blob/aba1603d7bab7b8953a7a88695a8c33ee0fa4eac/src/propagators/infra/datastructures/compound_object/merge.clj#L101-L122
[returned]: counterexamples/returned-policy.lain
[list]: counterexamples/recursive-list.lain
[heuristic]: https://github.com/Semi-0/heuristic/blob/3f3af141dd9774f1c3e3b67cb5c38fb09302b3f8/experiments/world-search/docs/ddb.md
[datalog]: https://github.com/Semi-0/datalog-research/blob/805d4a81b5e89eb2b3b7d864907cddf1c0353cc7/propagators/doc/2026-12-31-ddb-general.md
