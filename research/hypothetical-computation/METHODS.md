# Reproducing the hypothetical computation experiments

The unit of comparison is a **live session** receiving a sequence of
source additions. Every strategy gets the same Lain source, declaration
order, observations and stopping rule. Enumerate all consistent assignments
of the declared families at each stage. Keep unresolved leaves visible.
Use no branch limit. Hitting a process limit fails the run.

## Reproduce the data

Use the [installed preview](../../docs/install.md) and Python 3.9 or newer.
The tests run trusted local source. They need no extra Maven packages,
model service or project extension. The measurements here used Linux ARM64.
Use a scratch directory for generated files.

```sh
cd research/hypothetical-computation
lain version
out=$(mktemp -d)
./run.py cli
./run.py verify --out "$out"
./run.py probes --out "$out"
./run.py measure --out "$out"
./run.py peaks --out "$out"
python3 summarize.py "$out"
diff evidence/search.csv "$out/search.csv"
```

Pass `--lain /path/to/lain` to select a particular installation. For a
shorter check use `./run.py verify --case delivery --out "$out"`. Run the
four tasks that produce the comparison tables on the same set of cases.
The additional probes run as a group. Peak RSS requires Linux, GNU time
and `timeout`. The measured timings vary between runs.

`cli` starts the real launcher in an unrelated directory with a fresh
home and checks each file's final answer line. Stage markers are comments.
It also executes the two guide blocks in a live REPL and checks the transcript.
`verify` uses [the terminal project API][project] to submit the parts
separated by `;; ---` in one live session. It prepares the file's
`lain:ddb` import once, as in the [runtime tests][tests]. Remaining
imports, including the proposal modules, run through the normal loader.
Each strategy and case starts with a fresh session over an immutable
prepared graph. [cases.edn](cases.edn) specifies the ordered answers,
pending leaves and status expected after each addition.

## What executes

[run.py](run.py) checks `v0.1.0-alpha.2`, its three component pins and
the digest of the installed [search.lain][search]. The classpath uses
the installed JRE and libraries plus this laboratory directory.
The public checkout at [d181a4e](https://github.com/Semi-0/lain-lang/commit/d181a4e44456828d81a5c986750a32d381566039)
supplied the baseline. The [compiler][compiler] installs the competing
closures. A family has one choice cell shared across its call sites.
[World][world] applies decisions to immutable situations, using distributed
TMS support. The [runtime][language] publishes the result as a Lain
compound object. Report field events have their own publication ticks.
These differ from the epochs on the selected premises.

[lab.clj](lab.clj) changes two expressions in memory for the controls.
The substitutions have to match the pinned Lain source exactly once.
No installed file is edited. Temporary Clojure Var bindings run in a
single-threaded experiment process. They must never be installed in a
shared service.

| Mode | Partial failure | Learned exclusions | Structural exclusions and certified reuse |
| --- | --- | --- | --- |
| `exhaustive` | Continue to every full tuple | Off | Off |
| `chronological` | Stop the prefix on the first failure | Off | Off |
| `ddb` | Stock Lain continuation | On | Off |
| `upstream` | Stock Lain continuation | On | On when the runtime recognizes a finite relation |

The first two controls keep the prior nogood list unchanged in
`ddb:learn`. Exhaustive also tests completeness before taking the
failure continuation. It still inspects prefixes and shares parents.
All three controls disable `relations/describe`. Ordinary DDB uses
unchanged search source. The upstream mode is the published behavior.
The same solver checks, continuation frames, world propagation and
report construction apply throughout. This comparison measures the
effect of those switches in the preview. It gives no timing for a
separate, optimized Cartesian product implementation.

[relations.clj][relations] recognizes one acyclic finite check over
bounded integers and Booleans. Its current projection uses the installed
binary primitives `+ - * < <= > >= =` and certain unary hypotheses with
a parameter and integer constant. It guards path depth, limits the
projection to 4,096 rows and bounds integers to ±1,000,000. Unrecognized
queries fall back to World propagation. These are projection guards.
They do not impose those bounds on the programs in this experiment.
[The reuse predicate][reuse] also checks the context, checks, goal,
choice-cell identities and ordered domain prefixes. It only supplies
prior answers and proofs when both queries qualify.

## Independent checks

[observe.clj](observe.clj) observes the actual continuation result and
intercepts each World extension in the untimed pass. It checks the
parent lineage and decision cell, counts each distinct child, reads
the goal's neighbors and inspects the [application topology][topology].
It verifies that the parent choice cells are open after enumeration.
No child snapshot is entered into the live session.

A second pass bypasses the search loop. It constructs every full tuple
in declaration order, replays its actions from the untouched root with
[Situation][situation] and reads the Boolean predicates. A false value
or directly observed contradiction rejects the tuple. All true values
accept it. Otherwise it remains pending. These fixtures use single-cell
Boolean checks. The auditor rejects other check shapes. The public
two-ended wire is tested separately by `scripts/check-examples`.

[verify.clj](verify.clj) checks that each complete tuple has exactly
one terminal prefix, that complete observations agree with replay,
and that every published nogood and structural exclusion rejects only
failed completions. A proof must cover at least one tuple. No exclusion
may cover a pending or accepted tuple. A conflict is checked against
the first failing predicate's decision support or, if absent, the full
prefix. All four strategies must agree on the domains, order, check
count, evidence, answers and pending assignments. These independent
traversals share the compiler, propagation semantics and World observer.
They can agree on the same implementation defect. The small hand-written
expectations and [paired controls](probes.clj) address that limitation.

## Reading the evidence

[search.csv](evidence/search.csv) has one row per program, stage and mode.
The trace files in [evidence](evidence/) are streams of EDN forms, one
per line. A header `[mode stage metadata]` precedes the steps. Each
exhaustive block includes `[replay rows]` for the independently replayed
outcomes. Process-specific IDs are projected to names and ordered paths.

| Field | Meaning |
| --- | --- |
| `combinations` | Product of the current domains. A reserved family with no members has zero combinations and no query yet. |
| `worlds`, `full_worlds` | New child worlds, including prefixes, and the subset at full depth. Roots, audit replays, cached answers and pruned proposals are excluded. |
| `answers`, `pending`, `rejected_tuples` | Counts of complete assignments. A pending query can have zero pending leaves when an open domain has no witness. |
| `conflicts`, `contradiction_worlds` | Failed search steps, and child worlds with at least one predicate cell in contradiction. A Boolean mismatch is a failed check. A single failed prefix may cover multiple tuples. |
| `learned`, `carried`, `prior_hits`, `known_answers` | Newly recorded proofs, old proofs made available, proposals skipped by old proofs and reused complete witnesses. |
| `learned_hits`, `structural_hits`, `early_conflicts` | Prunes from new proofs, prunes from structural facts and failed prefixes above full depth. |
| `returns`, `failure_returns` | Transitions to another proposal after a terminal step, including enumeration after an answer. The second count includes only transitions following a conflict or prune. The final stop has no successor. |
| `backjumps` | Transitions bypassing a deeper frame with a remaining untried sibling. Unwinding exhausted frames is ordinary backtracking. The preview's `recoveries` counter counts conflicts. |
| `rebuilt_prefixes` | Child paths also materialized in the immediately preceding revision, including complete paths. It measures repeated construction at the same labels, irrespective of how much structure is shared. |
| `relation_rows` | Number of finite transition rows, before regression through the wanted observations. |
| `signature` | Digest of ordered domains, check count, relation presence, public results, decisions, proofs and counters. The timing and memory runs must reproduce it. |

In a trace, `:checks` on a step contains one pair per predicate, in
runtime order. The first element is a Boolean or observation state.
The second lists `[family label epoch active? source-count]`. Several
recursive applications can carry the same logical premise through
different support sources. `:on` is the exclusion's decision set.
`:blocked` lists structural exclusions, including ones never reached.
`:fields` records field contents and the tick of the last change.

`:root` and `:delta` give counts of cells, propagators, applications and
application frames at the root and changes from the immediate parent.
`:shared` counts identical cell and propagator objects across that edge.
`:degree` counts incoming and outgoing neighbors of the goal.
Object identity is only evidence about storage sharing in this execution.

The supplemental `:revisions` probe in [probes.edn](evidence/probes.edn)
reuses the first two parts of the missing-reading program. Each entry
includes the submitted expression, all learned decision sets and a
`:readings` vector. In order, the vector gives the source reading, the
reading at the named cell, whether that binding resolves to the same
cell from the original frame, the ordinary predicate and the sensor
predicate in the hypothetical world. `:direct` tells whether the source
and the named cell are identical. The observer retains the original
source ID to inspect it if a conflict removes the event. Every update
is checked by replaying the three choices. The separate
`:temporal-clearance` pair compares an event-valued predicate with its
scalar control. The observer reads the payload for diagnosis only.
Neither probe changes the values that the solver inspects. The controls
characterize the installed preview, including its failures. Revisit
their expectations when those failures are fixed.

## Measurement boundaries

The machine ran the bundled Temurin 17.0.21.1+2 on Linux AArch64.
The JVM used two active processors, a 128 MiB initial heap and a
2,304 MiB maximum. The warm comparison used `taskset -c 16-19`, the
cold and depth runs used `taskset -c 6-9` on the same Cortex-X925
core type. Other verification jobs ran on separate cores. Host load,
JIT compilation and garbage collection can affect timings.

[measure.clj](measure.clj) runs one whole warm-up and three measured
rounds in each of two fresh JVMs. The order alternates by round and
reverses between JVMs. Each trial starts from the same prepared library
state. It includes source submission, question construction, propagation,
search and result publication to an in-memory console. It excludes
JVM startup, library preparation, reading the main file, tracing probes,
independent replay and verification. The dispatch program's own
topology request stays in the timed source. The search-only column wraps
`ddb/evaluate`. It includes regression of structural facts and excludes
their initial description in question construction.

[forward.csv](evidence/forward.csv) and [reverse.csv](evidence/reverse.csv)
contain elapsed nanoseconds, caller CPU nanoseconds and cumulative
caller allocation bytes from JVM counters. CPU and allocation omit
background threads. [summarize.py](summarize.py) checks every signature
and position before summing the stages of each run, removing round
zero and taking six-sample medians. [timing.csv](evidence/timing.csv)
reports milliseconds and decimal MB, with the observed elapsed range.

[peaks.csv](evidence/peaks.csv) records a separate cold JVM per case
and strategy, one sample each. GNU time reports the maximum resident
set in KiB over the whole process, including startup, compilation and
GC. These peaks cannot establish a live graph size or a retention leak.
[growth.csv](evidence/growth.csv) isolates a single decision on a
settled parent at each depth. It excludes search dispatch and varies
the order of four alternative labels. Round zero warms up each depth.
[probes.edn](evidence/probes.edn) records the remaining controls.

The comparison processes have an external 45-minute timeout per warm
JVM, twenty minutes per audit or probe suite, and three minutes per
cold case or CLI example. No timeout or resource failure is classified
as a contradiction. Recursion probes use explicit finite depths.
The laboratory changes no production compiler, kernel or runtime code.

## Repeat measurements

We used [the public installer](../../docs/install.md) with an empty home
and the exact [tested program sources][revision]. The installed files
compared byte for byte with the first installation. The same machine,
CPU sets, JVM configuration and run order were used for both measurements.
The cold processes ran alongside the warm trials on separate cores.
The repeat is a check on sensitivity to run conditions on this machine.
It does not establish portability of the timings.

The independently generated `search.csv`, thirteen case traces and
`probes.edn` were identical, so both passes share those files.
The [repeat directory](evidence/replication/) contains the new samples,
including the per-depth measurements and all 52 cold processes.
For example, the 24-hop recursive child took 297 ms on the repeat and
allocated 293 MB. Its flat counterpart took 8.3 ms and allocated 7.0 MB.
The process peaks across all cases and strategies ranged from 585 to
820 MiB in the first run and 583 to 863 MiB in the second.

To check the repeated measurements against the shared decision traces,
run these commands from this directory. They leave the evidence intact.

```sh
repeat=$(mktemp -d)
cp evidence/search.csv evidence/replication/*.csv "$repeat/"
python3 summarize.py "$repeat"
diff evidence/replication/timing.csv "$repeat/timing.csv"
```

For each matching case and strategy, divide the repeated median by
the first median, subtract one and multiply by 100. The report uses
the median of those percentage changes across the 52 pairs. Within
a run, the reduction from DDB to upstream is the difference of the
two medians divided by the DDB median.

[revision]: https://github.com/Semi-0/lain-lang/tree/30e67e349289d9777202e46fcfedd609ca35e2b5/research/hypothetical-computation

[project]: https://github.com/Semi-0/lain-runtime-clojure/blob/3700179c3200ef440867c81c7b74c48a0177ce7d/src/propagators/runtime/project.clj
[tests]: https://github.com/Semi-0/lain-runtime-clojure/blob/3700179c3200ef440867c81c7b74c48a0177ce7d/test/propagators/runtime/ddb_test.clj
[search]: https://github.com/Semi-0/lain-runtime-clojure/blob/3700179c3200ef440867c81c7b74c48a0177ce7d/src/propagators/runtime/ddb/search.lain
[compiler]: https://github.com/Semi-0/lain-compiler/blob/26d57a4b79f394a22b03334b4f3e8d89fabe30a4/src/propagators/compiler/operators/tms.clj#L267
[world]: https://github.com/Semi-0/lain-runtime-clojure/blob/3700179c3200ef440867c81c7b74c48a0177ce7d/src/propagators/runtime/world.clj
[language]: https://github.com/Semi-0/lain-runtime-clojure/blob/3700179c3200ef440867c81c7b74c48a0177ce7d/src/propagators/runtime/ddb/language.clj
[relations]: https://github.com/Semi-0/lain-runtime-clojure/blob/3700179c3200ef440867c81c7b74c48a0177ce7d/src/propagators/runtime/ddb/relations.clj
[reuse]: https://github.com/Semi-0/lain-runtime-clojure/blob/3700179c3200ef440867c81c7b74c48a0177ce7d/src/propagators/runtime/ddb/language.clj#L125-L155
[topology]: https://github.com/Semi-0/lain-compiler/blob/26d57a4b79f394a22b03334b4f3e8d89fabe30a4/src/propagators/compiler/lowering/application.clj#L109
[situation]: https://github.com/Semi-0/lain-runtime-clojure/blob/3700179c3200ef440867c81c7b74c48a0177ce7d/src/propagators/runtime/situation.clj
