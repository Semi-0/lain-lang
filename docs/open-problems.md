# Open problems

Lain is an experimental programming language exploring computation through
propagator networks: partial information, multidirectional relationships, and
the continuous evolution of computational structure.

This document is an invitation to investigate questions that remain open.
The proposed mechanisms are research directions. Researchers, programmers,
artists, and curious experimenters are welcome to contribute ideas,
counterexamples, prototypes, and experiments. Disagreement with the proposed
directions is equally welcome.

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

### Reducers

How should reduction be expressed within a network of partial and evolving
information? Investigate the semantics of reduction when inputs arrive
incrementally, when additional information changes an earlier result, and when
supporting premises are withdrawn. Consider how reductions interact with
dependency tracking, network composition, and concurrent execution. The goal is
to establish a clear reduction abstraction.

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

## 2. Knowledge, reasoning, and search

### Situation calculus

Can situation calculus provide a principled way to reason about the evolution
of propagator networks? Investigate how situations, actions, preconditions, and
changing facts can be represented in conjunction with the [World API](projects.md#world-api-and-situation-calculus).
Explore branching computational worlds, the consequences of hypothetical
actions, and the relationship between action histories and network state.

A longer-term question is whether a Lain program can reason about possible
transformations of its own computational world before applying them.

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

### The propagator network as a database

What if the network is itself the database? Explore persistent network
representations that retain facts, relationships, rules, partial information,
and their dependencies. Investigate querying, indexing, incremental derivation,
provenance, retraction, and synchronization across peers.

Consider the conditions under which distributed replicas can merge information,
and how the model should handle conflicting facts, access control, and
operations that cannot be treated as monotonic. The research question is whether
storage and computation can share a meaningful abstraction.

## 3. Compilation and computational reflection

### Incremental compilation

Can compilation itself be an incrementally maintained propagator computation?
Investigate how source edits can update the affected parts of the semantic graph
while preserving unaffected runtime state. Explore stable identities and
invalidation of obsolete declarations. What does incremental compilation mean
when the compiler and the running program can both be inspected as networks?

### Reflective static and dynamic analysis

Can a self-reflective compiler serve as the basis for analyzing Lain programs?
Explore static analysis of possible network structure, dynamic analysis of
realized computations, and hybrid analyses that combine the two. A central
question is which properties can be established before execution and which
require observation of the running network.

Potential targets include dependencies, unreachable or inactive topology,
information availability, effects, and resource usage. Investigate the
soundness, precision, and termination of such analyses.

### A self-reflective programming environment

Inspired by environments such as Pharo, investigate a programming environment
in which programs can inspect, navigate, and modify their own computational
structures. Can the compiler, runtime, inspector, and development tools
participate in the same live computational environment?

Explore how reflection interacts with the World API, version history, network
hibernation, and user-defined tools. An open challenge is providing meaningful
reflective access while preserving the invariants of the computational kernel.

### Test framework

What should a test framework for propagator programming look like? Beyond
conventional input-output assertions, investigate tests for partial information,
contradictions, dependency retraction, multidirectional relationships, topology
growth, and the eventual results of propagation.

Can a test itself be expressed as a network or a set of constraints? Can failing
tests expose the dependencies and assumptions responsible for a failure? How
can tests verify equivalent outcomes under different valid scheduling orders?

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
