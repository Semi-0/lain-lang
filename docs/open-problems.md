# Open problems

Lain is an experimental programming language exploring computation through
propagator networks: partial information, multidirectional relationships, and
the continuous evolution of computational structure.

This document is an invitation to investigate questions that remain open.
The proposed mechanisms are research directions. Researchers, programmers,
artists, and curious experimenters are welcome to contribute ideas,
counterexamples, prototypes, and experiments. Disagreement with the proposed
directions is equally welcome.

The progress notes include search, concurrency, live editing and
contradiction repair results from 2 January 2027.
They distinguish preview features from research prototypes. A successful
fixture narrows a question and identifies what to test next.

## 1. Computational model and runtime

### Concurrency

How can a propagator network support concurrent execution without compromising
its information semantics?

- Identify which propagator activations can safely execute independently.
- Investigate scheduling, determinism, shared cells, and the merging of
  concurrently produced information.
- Separate concurrent information propagation from concurrent stateful effects,
  which require explicit ordering, cancellation, and resource ownership where
  appropriate.

The current runtime does not yet support concurrent propagator execution. A
related usability problem is the boilerplate required to introduce stateful
operations through effectful operators and effect interpreters.

**Progress.** A research runner evaluated independent activations in the
same logical network against a shared immutable snapshot. The prototype
used declared read/write footprints and committed each batch's patches
once in FIFO order. Its tests checked actual worker overlap and agreement
with serial search on choices and learned evidence. The measured fixture
showed no clear speedup. The preview has a separate session effect-handler
boundary. [Concurrent propagation experiment](https://github.com/Semi-0/datalog-research/blob/2bcdc5093f45d9a0c1d35bf9080ec33e848623fa/experiments/amb_search/CONCURRENT_REPORT.md) · [Session effect-handler tests](https://github.com/Semi-0/lain-runtime-clojure/blob/d7b5e9412b3f828d382654cef7e655e09daae6e1/test/propagators/runtime/session_extension_test.clj)

A [two-thread follow-up](2027-01-02-choice-cells.md#from-concurrent-workers-to-local-decisions)
tested choice propagators on immutable snapshots with ordered commits.
Partitioning sometimes reduced elapsed time while increasing total CPU.
Asynchronous commits and independent choices within a partition remain open.

**Open.** Infer complete footprints for dynamic reads and declarations,
then verify determinism and ownership under richer workloads. Ordering,
cancellation, and resource ownership for concurrent effects still need
their own guarantees.

### Can wiring a network cost as little as recording its facts?

For `(+ a a)`, a single row could record the operator, two ordered
occurrences of the same input and the output. Could the runtime use
that row directly to propagate information, answer a reflective query
and draw the graph? Which additional data needs to exist before the first
activation?

- **Cells.** Can we separate topology from evolving cell contents,
  strongest values and their supporting premises? Can a child world share
  unchanged state while preserving independent writes and snapshots?
- **Operators.** When can many instances share one implementation? How
  should a row refer to a captured environment or a late-bound operator
  cell so a child sees a replacement immediately?
- **Connections.** Can dense local indices coexist with globally meaningful
  identities? How can compact adjacency tables preserve repeated arguments,
  multiple outputs, reverse writes and newly installed connections?
- **Reflection.** Which descriptions can stay as facts until first use?
  Can a program inspect or change a dormant connection without forcing
  unrelated evaluation? What must a tracer or a Datalog query see?
- **Implementation.** How far can Clojure get with private construction
  buffers, packed arrays and immutable publication? Would a lower-level
  implementation improve on the same representation and algorithm?

**Progress.** On one four-choice question, packing already constructed
plans saved about 1.5% of retained plan memory. Reusing the prepared plans
on the identical root reduced cumulative allocation from roughly 109 MB
to 29 MB. A shortcut that read activations directly from the packed graph
could still run a parent's implementation after a child replaced it.
[Topology measurements and counterexample](https://github.com/Semi-0/datalog-research/blob/77cf28d4210ddd09956b40ab54dd7b917c2e92f0/propagators/doc/2026-12-31-ddb-topology.md)

**Open.** Compare direct construction of executable rows with ordinary
network construction for a literal, repeated input, closure and search.
Measure build cost, activation cost, retained memory and allocation
separately. Check observable behavior after a late binding, a reverse
write and a change confined to one child world.

### Transparent network hibernation and memory reclamation

Can memory residency and reclamation be entirely removed from the language-level
abstraction? The proposed runtime distinguishes between networks that are
resident in RAM and networks that are hibernated. A network reclaimed from active
memory is treated as hibernated and may be restored or reconstructed when needed.
The experiment asks whether this could take the place of language-level garbage
collection.

Ideally, hibernation and reactivation are automatic. Programs should not need
explicit hibernation instructions, nor should computational rules depend on
whether a network is currently resident in memory. Treating the disappearance
of a resident network as the loss of a logical fact could introduce non-monotonic
behavior. The intended separation is between the evolution of information and
the physical representation of that information.

- How can the runtime automatically decide when a network can hibernate and when
  it must become active again?
- What information must remain available or reconstructible to preserve the
  intended semantics, including pending dependencies and provenance?
- Can hibernation and reactivation be made observationally transparent to
  ordinary Lain programs, apart from operational costs?
- How should references, clocks, history, and external effects behave across
  hibernation?
- How can memory and persistent storage be managed without introducing implicit
  semantic retraction?

The present implementation has incomplete collection of dynamically generated
topology, which limits its scalability. Transparent hibernation is a proposed
research direction for addressing that limitation.

**Progress.** Completed-`when` pruning retires a narrowly defined class of
inert controls while preserving waiting controls and cell evidence.
Separately, a Heuristic worker prototype reconstructs an evicted
continuation from its original source and ordered observations, with tests
for retaining earlier inputs and invalidating stale evidence.
[Control pruning experiment](https://github.com/Semi-0/lain-compiler/blob/17aac44e8da139232b15dac7f28d8f0296a81099/doc/completed-when-pruning.md) · [Continuation reconstruction](https://github.com/Semi-0/heuristic/blob/9237a3d2e4c0b007467f6ca912edeb61c2fe2d1f/experiments/world-search/docs/combinators.md)

**Open.** Generalize residency decisions and prove equivalence before and
after restoration across retraction, references, clocks, history, and
effects. The pruning prototype assumes persistent completion marks.
Continuation reconstruction applies to an explicit replayable workflow.

### Automatically inferred network boundaries

Can networks act as implicit module and resource-lifecycle boundaries, without
requiring a new module abstraction at the language surface? Ideally, the
compiler and runtime discover or establish these boundaries from the structure
of computation.

A one-time network is a possible special case: a locally generated computational
structure whose continued residency may be unnecessary once its relevant results
are established. Investigate the criteria for inferring boundaries, tracking
dependencies that cross them, and preserving multidirectional relationships.

Can the runtime automatically manage a network's lifecycle while retaining its
logical identity and relevant information? How do such boundaries interact with
concurrency, hibernation, and incremental compilation? The research question is
whether modularity can emerge from computational topology and let the runtime
manage the creation, destruction, or residency of network modules.

**Progress.** The compiler has an explicit disposable runner that
evaluates a closure against a frozen snapshot and returns a projection.
The infrastructure tracks parent and child topology with
network-qualified identities. These are building blocks for an explicit
lifetime and for following links across scopes.
[One-time network implementation](https://github.com/Semi-0/lain-compiler/blob/17aac44e8da139232b15dac7f28d8f0296a81099/src/propagators/compiler/lowering/one_time_network.clj) · [Qualified topology relationships](https://github.com/Semi-0/lain-infrastructure/blob/acd9720bcf8b7a9a8fd6824027c8b98299b1e070/src/propagators/infra/relationship.clj)

**Open.** Infer a safe lifetime boundary from ordinary source and graph
structure. Escaping references, bidirectional links, late dependencies,
and effects need rules for keeping a region live or reconstructing it.

### Reducers

How should reduction be expressed within a network of partial and evolving
information? Investigate the semantics of reduction when inputs arrive
incrementally, when additional information changes an earlier result, and when
supporting premises are withdrawn. Consider how reductions interact with
dependency tracking, network composition, and concurrent execution. The goal is
to establish a clear reduction abstraction.

**Progress.** Infrastructure reducer cells separate slot merging from
the strongest-result projection, with tests for conflicts, idempotent
updates, dependence metadata, and epochs. The terminal includes bounded
history. A separate TTMS history reducer tested withdrawal and restoration
while retaining earlier observations and distinguishing current support.
[Reducer-cell tests](https://github.com/Semi-0/lain-infrastructure/blob/acd9720bcf8b7a9a8fd6824027c8b98299b1e070/test/propagators/infra/reducer_cell_test.clj) · [Terminal history](reference/terminal.md#compose-stages-and-record-values) · [TTMS history experiment](https://github.com/Semi-0/datalog-research/blob/2bcdc5093f45d9a0c1d35bf9080ec33e848623fa/test/propagators/experimental/ttms_reducer_test.clj)

**Open.** Specify a common Lain-level contract for arbitrary incremental
reductions, including revised or retracted supports, composition, and which
parallel merges preserve the projected answer.

### Language-native generic procedures and dependency tracking

Can generic procedures and dependency tracking be defined within Lain itself,
without requiring extensions written in the host language? Investigate how
Lain programs can express extensible generic dispatch, method selection,
dependency relationships, and the propagation of provenance using the existing
network and language abstractions.

- Can generic procedures be constructed and extended directly in Lain?
- Can dependencies and their justifications be expressed, inspected, and
  composed from Lain source?
- What minimal kernel primitives are necessary, and which mechanisms can be
  implemented as Lain libraries?
- How do generic dispatch and dependency tracking interact with partial
  information, contradictions, and changes to the set of available methods or
  premises?

The aim is greater computational self-sufficiency by moving these mechanisms
into the language wherever possible.

**Progress.** The preview can compose premise-tagged values in Lain and
recover a supported alternative after retraction. The Clojure extension
example shows dependency tags surviving a Lain arithmetic network. A
research generic-procedure implementation represents method registration
as slot propagation and method selection as a result-bank reduction.
[Premise example](reference/language.md#premises-and-retraction) · [Dependency tags and cell merge](reference/host.md#extend-dependency-tracking-and-cell-merge) · [Generic dispatch experiment](https://github.com/Semi-0/datalog-research/blob/2bcdc5093f45d9a0c1d35bf9080ec33e848623fa/propagators/doc/generic-cell-protocol-and-intensity.md)

**Open.** Make method registration, provenance queries, and dispatch
available as a general Lain library with a small host interface. The
generic prototype identifies an unresolved case where a late method needs
to refine an already published default.

## 2. Knowledge, reasoning, and search

### Situation calculus

Can situation calculus provide a principled way to reason about the evolution
of propagator networks? Investigate how situations, actions, preconditions, and
changing facts can be represented in conjunction with the [World API](projects.md#world-api-and-situation-calculus).
Explore branching computational worlds, the consequences of hypothetical
actions, and the relationship between action histories and network state.

A longer-term question is whether a Lain program can reason about possible
transformations of its own computational world before applying them.

**Progress.** The pinned preview source build includes the opt-in Lain
World library. Its tests cover immutable branches, preconditions,
supported observations, replay and checked joins, and isolated source
rewrites. A Heuristic fixture also tests successive candidate changes
against a scripted score while keeping accepted history.
[World API guide](world-api.md) · [World regression tests](https://github.com/Semi-0/lain-runtime-clojure/blob/d7b5e9412b3f828d382654cef7e655e09daae6e1/test/propagators/runtime/world_test.clj) · [Controlled self-improvement fixture](https://github.com/Semi-0/heuristic/blob/9237a3d2e4c0b007467f6ca912edeb61c2fe2d1f/experiments/world-search/docs/self-improvement.md)

**Open.** Extend the tested action vocabulary and determine when
speculation can safely interact with effects and live revision. The
scripted score verifies branch acceptance and recovery semantics.
General self-modification with independently verified improvement
remains open.

### When can workers share a learned contradiction?

The [upstream structural DDB example](../examples/hypotheses/README.md#upstream-structural-facts)
places exclusions at the inputs that can use them. Suppose two workers
search different values of `a`. If a failure depends only on `b` and `c`,
can the second worker avoid discovering it again? If the first worker
merely ran out of values for `a`, the other worker may still have an answer.

**Progress.** In a two-process experiment on one host, propagators
exchanged learned facts between staggered searches. On one unsatisfiable
question this reduced child worlds from eight to four. A control that
depended on the partitioned input kept all nine valid answers. The
single-worker structural solver remained cheaper on these small questions.
[Peer learning experiment](https://github.com/Semi-0/datalog-research/blob/77cf28d4210ddd09956b40ab54dd7b917c2e92f0/propagators/doc/2026-12-31-ddb-peer-learning.md)

**Open.** Can a running search incorporate a proof from a peer without
restarting? What evidence establishes coverage of a complete domain?
How should the network handle delayed facts, retracted premises and
missing workers before concluding that an answer is impossible?

### Can each propagator describe its own relation?

The [January experiments](2027-01-02-choice-cells.md#how-structural-inference-works-today)
used a common backward pass over finite relations. The runtime still has
to recognize the operations that produce those relations. Can an ordinary
Lain network or a project extension supply a description that safely narrows
its inputs and outputs? A useful counterexample would be a repeated choice
whose correlations a proposed description loses.

Can these descriptions remain inspectable and useful when a join exceeds
the row budget, a definition arrives late or a supporting premise changes?
See the [benchmarks and remaining questions](2027-01-02-choice-cells.md#can-structural-inference-generalize).

### Can the network itself infer possibilities and facts?

Can multidirectional constraints narrow candidate domains while recursive
rules accumulate facts across workers? A path inferred from two mutually
exclusive hypotheses would be a false conclusion. How can cell merge and
strongest selection preserve compatible proofs through joins, cycles and
late revisions? See the [proposal and counterexamples](2027-01-02-choice-cells.md#could-the-network-do-the-inference-itself).

### AI-guided dependency-directed backtracking

Can an AI system guide search through a space of hypotheses while the propagator
network maintains the dependencies that justify or invalidate those hypotheses?
Investigate how learned heuristics or language models can propose alternatives,
select promising branches, and interpret conflicts, while dependency-directed
backtracking identifies the assumptions relevant to a failure.

An important research boundary is the distinction between heuristic guidance
and the validity of the underlying computation. AI-generated suggestions
should be tested against the network's evidence. How does this architecture
compare with conventional planning and execution, search, or agent orchestration
systems under controlled experiments?

**Progress.** The DDB experiment learns exclusions from a failure's
support and retries a contributing choice. In Heuristic's scripted
model-interface test, a rejected proposal caused a supported backjump,
the verified sibling survived, and the replacement joined successfully.
Later controls tested recovery over declared checks. The December 28
review records the gap between those controls and a live, evolving plan.
[Dependency-directed solver](https://github.com/Semi-0/datalog-research/blob/2bcdc5093f45d9a0c1d35bf9080ec33e848623fa/propagators/doc/dependency-directed-backtracking.md) · [Guided search control](https://github.com/Semi-0/heuristic/blob/9237a3d2e4c0b007467f6ca912edeb61c2fe2d1f/docs/2026-12-23-guided-search.md) · [Goal-driven DDB review](https://github.com/Semi-0/heuristic/blob/9237a3d2e4c0b007467f6ca912edeb61c2fe2d1f/docs/2026-12-28-ddb-evidence.md#where-the-current-design-departs-from-the-goal)

**Open.** Show live agents discovering a useful check and its dependencies,
then selectively revising a plan after a behavioral failure. A matched
comparison with deterministic ordering or another system still needs
verified solutions and comparable budgets.

### The propagator network as a database

What if the network is itself the database? Explore persistent network
representations that retain facts, relationships, rules, partial information,
and their dependencies. Investigate querying, indexing, incremental derivation,
provenance, retraction, and synchronization across peers.

Consider the conditions under which distributed replicas can merge information,
and how the model should handle conflicting facts, access control, and
operations that cannot be treated as monotonic. The research question is whether
storage and computation can share a meaningful abstraction.

**Progress.** Net facts encode an executable graph, its environment,
dictionary, and relationships as triples. A checked reconstruction path
can round-trip a Net or rebuild supported rewrites. The codec keeps
functions and nested networks as opaque in-process values. Separately,
an opt-in relational Datalog network incrementally derived paths when
new edges arrived and tested multiple insertion orders.
[Executable Net triples](https://github.com/Semi-0/lain-infrastructure/blob/cc5c706ebea1656a39bcccfb3e2da3cdc70e0213/doc/net-facts.md) · [Relational Datalog experiment](https://github.com/Semi-0/datalog-research/blob/2bcdc5093f45d9a0c1d35bf9080ec33e848623fa/experiments/relational_datalog/README.md)

**Open.** Define portable persistence and query integration, and carry
provenance and retraction across storage and synchronization. Replication,
access control, and non-monotone operations remain separate design work.

## 3. Compilation and computational reflection

### Incremental compilation

Can compilation itself be an incrementally maintained propagator computation?
Investigate how source edits can update the affected parts of the semantic graph
while preserving unaffected runtime state. Explore stable identities and
invalidation of obsolete declarations. What does incremental compilation mean
when the compiler and the running program can both be inspected as networks?

**Progress.** The preview extends a live session with new source. Its
editor-facing runtime also tests versioned edits that retract prior
definition support, reactivate existing callers, and preserve unrelated
propagation within the tested cases. The compiler emits declaration
effects for new topology.
[Incremental source and block installation](https://github.com/Semi-0/lain-runtime-clojure/blob/d7b5e9412b3f828d382654cef7e655e09daae6e1/src/propagators/runtime/session/input.clj) · [Versioned edit tests](https://github.com/Semi-0/lain-runtime-clojure/blob/d7b5e9412b3f828d382654cef7e655e09daae6e1/test/propagators/runtime/session/versioned_commit_test.clj) · [Compiler declaration effects](https://github.com/Semi-0/lain-compiler/blob/17aac44e8da139232b15dac7f28d8f0296a81099/doc/declaration-effects.md)

**Pause, edit and resume.** A separate [editor experiment](https://github.com/Semi-0/lain-editor/tree/8a7f64a0ea813fdb88be844d66d7368dbfce208a/lab/extensions/incremental)
used CodeMirror and session extensions with the unmodified alpha.4
compiler and runtime. It changed one named network body in a running
[TTMS counter](https://github.com/Semi-0/lain-editor/blob/8a7f64a0ea813fdb88be844d66d7368dbfce208a/lab/extensions/incremental/counter.lain).
When the counter reached `2`, we changed the increment from `1` to `5`.
The timing of the edit mattered.

| Where propagation paused | Output after resuming | Which rule ran? |
| --- | --- | --- |
| Between ticks | `7 → 12` | The next tick used the new rule. |
| One propagator into the next tick, with three tasks waiting | `3 → 8 → 13` | The pending tick finished under the old rule. The new rule took effect before the following tick. |

The [state checks](https://github.com/Semi-0/lain-editor/blob/8a7f64a0ea813fdb88be844d66d7368dbfce208a/lab/extensions/incremental/tests.clj)
verified that the counter kept its binding ID and active TTMS fact across
the edit. Clock epochs and subscriptions survived. The runtime recorded
one new block commit and zero full rebuilds. In a separate test a live
trace stayed registered and an unrelated input accepted its next update.

The prototype controls one clock and steps between outer propagator
activations. Setup and the edited network's signature stay fixed. Passing
the versioned network directly to `ttms:scan` failed on the second tick.
The experiment's `revision:current` extension looks up the active definition
inside each fresh reducer call. The stepped edit retained the old graph
entries and increased the count from 851 to 965.

**Open.** How should the compiler identify affected cells when a definition
moves, changes its parameters or disappears? Can ordinary higher-order
networks follow a revision without an explicit lookup? Which revision
should own work already in flight across several inputs or external
effects? When can the runtime reclaim retired topology while preserving
the evidence, history and identities that live computations still need?

**How should an edit affect a repair?** Suppose a user withdraws the second
of two conflicting local bindings, then moves that line while the network
is paused. A clause number alone could now refer to the wrong claim.
Can the editor match the original binding across a move, give a changed
initializer fresh support and retire only the old claim? A useful test
would pause with a TTMS update in flight, reorder two bindings, resume,
and compare the answer, active premises and unaffected cell identities
against a fresh evaluation. The editor and compiler experiments described
here have only been tested separately.

### Can a contradiction explain itself and be repaired in place?

When two local claims disagree, can a downstream observer show where
each value came from and let the user withdraw either claim? What should
the observer show if a missing input simply leaves a cell waiting?

**Experiment.** In alpha.4, observing the sum in
`(let [x 1 x 2] (+ x 1))` reports a contradiction without naming the two
clauses. A [compiler prototype](https://github.com/Semi-0/lain-compiler/blob/719d2396af996a8151bad422057fb35fc569dbbc/examples/lain/let-repair.lain)
gave each initializer its own premise. The sum carried both premises.
Withdrawing the second claim produced `2`. Restoring it brought the
conflict back. Withdrawing the first instead produced `3`. All three
updates reached the same output cell. A second call to the same network kept
its own evidence.

**Open.** An `if` with a contradictory guard still waits. In the experiment
the guard could explain the conflict, but the waiting result could not.
Can a general explanation layer trace that distinction across control
flow, closures and compound values? How can it show a small sufficient
set of causes when several independent explanations exist? Which claims
may a user retract, and how should a later edit affect that choice?

**Cost and compatibility.** The compiler installed fewer nodes, yet the
cost of carrying evidence grew with the chain. For eight dependent
bindings, compiling and settling used 5.49 MB of cumulative allocation
versus 4.81 MB in alpha.4. Propagation alone used 3.80 MB versus 2.33 MB.
A runtime test still expects a plain number where the prototype returns a
value with support. The experiment remains on a separate branch.
[Compiler issue #4](https://github.com/Semi-0/lain-compiler/issues/4) · [Benchmark report and reproduction steps](https://github.com/Semi-0/lain-compiler/blob/a8ca6b3dc4a9524a91287072d908ff8ac7125e10/doc/let-premises.md)

### Reflective static and dynamic analysis

Can a self-reflective compiler serve as the basis for analyzing Lain programs?
Explore static analysis of possible network structure, dynamic analysis of
realized computations, and hybrid analyses that combine the two. A central
question is which properties can be established before execution and which
require observation of the running network.

Potential targets include dependencies, unreachable or inactive topology,
information availability, effects, and resource usage. Investigate the
soundness, precision, and termination of such analyses.

**Progress.** The preview's compiler call graph exposes potential and
realized calls. The runtime can report applications waiting for an
operator. Trace views inspect realized topology around a cell, include
values, and retain frames for replay. These views offer different
evidence about a program whose topology grows as it runs.
[Compiler call-graph tests](https://github.com/Semi-0/lain-compiler/blob/17aac44e8da139232b15dac7f28d8f0296a81099/test/propagators/compiler/call_graph_test.clj) · [Runtime trace reference](reference/inspection.md)

**Open.** Specify soundness and coverage when calls and effects are
resolved dynamically. Combine potential topology and observed traces into
analyses with measurable precision, resource bounds, and termination.

### A self-reflective programming environment

Inspired by environments such as Pharo, investigate a programming environment
in which programs can inspect, navigate, and modify their own computational
structures. Can the compiler, runtime, inspector, and development tools
participate in the same live computational environment?

Explore how reflection interacts with the World API, version history, network
hibernation, and user-defined tools. An open challenge is providing meaningful
reflective access while preserving the invariants of the computational kernel.

**Progress.** The preview provides live terminal inspection and source
extension, alongside opt-in isolated World rewrites. Heuristic's editor
integration published an experiment in which a Lain session inspected a
retained result and admitted new source in its own lexical child.
[Live session controls](projects.md) · [World source evaluation](world-api.md#evaluate-a-candidate-definition) · [Heuristic editor experiment](https://github.com/Semi-0/heuristic/blob/bef820eca1eed9c513b28c12c1c832d4f4c7eded/docs/2026-12-01-context-attention.md)

**Open.** Extend those scoped observations and edits into a coherent
reflective environment with defined authority. Specify how version
history, World identity, and resource lifetimes behave under live edits.

### Computation as Data

Lain starts from “Everything is a network.” Can an evolving computation itself
become a first-class value? The [capability catalog](capabilities.md) records
what has been implemented and verified.

Lisp made it possible to manipulate code as data. What would it take to
pass a running computation to another computation? The value might include
executable topology, the information in each cell, pending tasks,
continuations, dependencies, logical time, and execution history. Another
network could inspect it, compose it with a second computation, suspend
and resume it, transform it, or explore several branches.

Imagine capturing a network after a clock ticks but before a pending
console write. Two branches resume from that point. Which branch, if
either, owns the write? What should each branch see on the next tick?

**Progress.** The compiler retains representations of applications.
One-time networks can inspect frozen snapshots. An experimental runner
uses continuations to pause, fork execution history, and resume while
rejecting stale continuations. The [World API](world-api.md) supports
isolated branches and observations. These experiments establish pieces
of the model. A general resumable computation remains an open question.
[Snapshot and one-time network tests](https://github.com/Semi-0/lain-runtime-clojure/blob/886e9ac21f954b062f506f8eb5c7298f7b8d186a/test/propagators/runtime/network_observation_test.clj) · [Controlled execution tests](https://github.com/Semi-0/lain-infrastructure/blob/9d585e9883285851ca9645c052d523d84ad527ed/test/propagators/infra/experimental/runner_constructor_test.clj#L190-L230)

**Open.** Could a common abstraction describe a program, its runtime
state, and the executable worlds it can inhabit?

- What is the smallest representation from which a computation can resume?
- Can a Lain program receive a continuation as a first-class value and
  decide when to invoke it?
- Can an entire computation, including its pending work, be a hypothesis?
- Which transformations preserve what the network knows and the evidence
  supporting it?
- How should suspension, branching, and replay handle external effects,
  resource ownership, and logical time?
- Can a computation keep its logical identity when the runtime
  [moves it out of memory](#transparent-network-hibernation-and-memory-reclamation)?

#### What the implementations already represent

| Mechanism | Data already available | Remaining boundary |
|---|---|---|
| Callable networks and retained compiler representations | Definitions, captured lexical bindings and application records are inspectable at their documented surfaces. | Applying a callable starts a computation. Its definition does not describe the active scheduler, pending work or effect authority. |
| World snapshots and Situation actions | Settled values, active support, lineage and checked action histories can be observed and replayed. | Clocks and mutable external resources need a separate contract. The preview has Lain World operators, while the audited runtime default branch exposes its current World port through Clojure. |
| One-time runners, explicit continuations and controlled execution | A one-time boundary can return an observation. Controlled runner experiments retain frames for cooperative pause, resume, back and fork. | A saved frame does not establish a portable representation for all continuations or for unfinished asynchronous effects. |
| Frozen Net snapshots and executable relational facts | Topology, graph relationships, cells and supported rewrites can be checked and reconstructed. | Some functions, stored values and nested networks remain opaque host payloads. Graph reconstruction alone does not resume a running computation. |

See the catalog entries for [reflection](capabilities.md#computational-reflection),
[Worlds and runners](capabilities.md#worlds-and-computation-lifecycle) and
[Net facts](capabilities.md#knowledge-systems-and-integration).
Continuation reconstruction has scoped experiments. Its general contract
remains open.

Whatever interface emerges should build on the existing World, network, and
continuation operations. Specify when computations may be composed, serialized
or reconstructed, and which identities and effects survive those operations.
Memory residency and garbage collection can remain implementation details when
the restored computation preserves its observations, support and authority.

#### Independent experiments

1. **Pure replay.** Use the [preview World examples](world-api.md) and
   the [current host capture and replay examples](https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/doc/world-api.md)
   as baselines. Take a pure controlled-runner checkpoint before a transition.
   Compare the original with a reconstructed copy. Require equal settled values,
   pending inputs and support. State which fresh IDs may differ and how to map
   them. Try a deliberately unresolved input as a negative control.
2. **Computation as hypothesis.** Use the [finite hypothesis examples](../examples/hypotheses/README.md)
   to compare two pure runner strategies with explicit behavioral predicates.
   Branch the history before giving one strategy a new premise. Verify that only
   conclusions using that premise change and that independent evidence survives.
3. **Effects and ownership.** Extend a World fixture with a fake effect port and
   a receipt ledger. Restore before and after the receipt. Acknowledged receipts
   should replay without duplicating external actions, while ambiguous outcomes
   stay explicit. A similar fixture can compare retained and reconstructed Nets
   before investigating physical hibernation.

Each experiment can stand alone. Record counterexamples and supported scopes
in the catalog before proposing a wider interface.

### Program evolution as computation

Can the evolution of a program itself become programmable?

Editing source, running a program, managing versions, testing changes, and
collaborating on them usually involve separate tools. Building on
[computation as data](#computation-as-data), could a Lain program describe
the conditions under which another program may evolve? Versions,
transformations, behavioral requirements, dependencies, and alternative
implementations would all become objects of computation.

Suppose two contributors independently fix a temperature display. One
converts Fahrenheit to Celsius at the sensor. The other does the conversion
at the display. Each change passes the same test in isolation. The edits
touch different files, yet combining them converts the reading twice.
Could the network explain the conflict and identify the assumptions
under which either change works?

**Progress.** [Hypothetical networks](../examples/hypotheses/README.md)
let a search consider alternative definitions. The World API can
[evaluate a candidate definition](world-api.md#evaluate-a-candidate-definition)
in isolation. [Situation calculus](#situation-calculus) records how a
branch arose, and [computational reflection](#reflective-static-and-dynamic-analysis)
offers ways to inspect the resulting network.

**Open.** How far can program evolution become part of the computation
itself, alongside existing version control systems?

- Can program transformations compose as computational operations?
- Can each alternative implementation run in a hypothetical world?
- Can behavioral constraints guide which changes to accept or reject?
- Can dependency tracking identify what needs revision while preserving
  unaffected computational state?
- How can independently developed changes be merged according to their
  semantic compatibility, even when textual comparison misses a conflict?
- Can a program inspect and change the rules governing its own evolution?

In a collaborative experiment, human programmers or AI agents could
propose transformations independently. The environment would check their
consequences, investigate compatibility, and retain the evidence for each
decision. How could participants coordinate without a central authority?
Whose evidence should they trust, what must they verify again after
concurrent edits, and when can they safely
[share a learned contradiction](#when-can-workers-share-a-learned-contradiction)?

### Test framework

What should a test framework for propagator programming look like? Beyond
conventional input-output assertions, investigate tests for partial information,
contradictions, dependency retraction, multidirectional relationships, topology
growth, and the eventual results of propagation.

Can a test itself be expressed as a network or a set of constraints? Can failing
tests expose the dependencies and assumptions responsible for a failure? How
can tests verify equivalent outcomes under different valid scheduling orders?

**Progress.** Existing component tests assert lazy network expansion,
contradictions, retained support, and observable results after replay
and edits. The relational prototype checked every insertion order of a
small fact chain. Heuristic's finite-search studies include separate
controls and checked candidate outcomes.
[Lazy topology tests](https://github.com/Semi-0/lain-compiler/blob/17aac44e8da139232b15dac7f28d8f0296a81099/test/propagators/compiler/lazy_conditionals_test.clj) · [World support tests](https://github.com/Semi-0/lain-runtime-clojure/blob/d7b5e9412b3f828d382654cef7e655e09daae6e1/test/propagators/runtime/world_test.clj) · [Insertion-order checks](https://github.com/Semi-0/datalog-research/blob/2bcdc5093f45d9a0c1d35bf9080ec33e848623fa/experiments/relational_datalog/README.md#verified-results--2026-10-09)

**Open.** Turn these scoped checks into a reusable Lain test vocabulary
for pending values, contradictions, retraction, and quiescence. It should
explain failures with supporting premises and explore valid schedules
systematically.

## Contributing to these questions

A small experiment, a well-defined counterexample, a comparison with an
existing system, a runnable example, or a proposed semantics may be as valuable
as changes to the compiler or runtime. When proposing an investigation,
consider describing:

- The question or limitation being addressed.
- The intended behavior and relevant semantic assumptions.
- A minimal example or experimental method.
- How the outcome could be evaluated, including possible failure cases.

These questions are open to collective exploration. Some may have several
useful answers, and which directions will become part of Lain remains open.
