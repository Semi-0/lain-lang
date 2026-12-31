# Lain capability catalog

[Research agenda](open-problems.md) · [Contributing](../CONTRIBUTING.md) · [Language guide](language-guide.md) · [Library reference](reference/libraries.md)

This catalog describes what a reader can use, what a host can embed, and what remains a research result. It covers the public ecosystem audited on 31 December 2026. **Available** refers to the documented preview unless a row specifies a different surface. A repository's default branch may expose a different interface.

### Running the alpha.2 examples

Use `lain run path/to/example.lain` or `lain repl path/to/example.lain`.
The installed [compiler][newframes] handles late lexical references and
`hypo-net` directly. The [runtime][newruntime] supplies the session packages.
A file names the ones it uses with `load-lain`. No separate research checkout
is needed for the [public examples](../examples/README.md).

| Import | Try it | Implementation and checks |
|---|---|---|
| `(load-lain "lain:ddb")` | [Let Lain choose](../examples/hypotheses/README.md) | [Lain search networks][newsearch], [search tests][newsearchtests]. Includes World. |
| `(load-lain "lain:world")` | [Worlds and histories](world-api.md) | [World operators][newworld], [language tests][newworldtests]. |
| `(load-lain "lain:ttms")` | [Send a step to a cell](../examples/ttms/README.md) | [Temporal networks][newttms], [update tests][newttmstests]. |
| `(load-lain "lain:reflection")` | [Inspect a running network](reference/inspection.md) | [Package registration][newruntime], [executable examples](../examples/guide/reflection). |

[Verify preview](https://github.com/Semi-0/lain-lang/actions/workflows/preview.yml)
tests the Markdown sessions, runs every source file with the installed command
and runs all three component suites. See the [build pins](../scripts/preview.env)
and [reproduction steps](releasing.md). The earlier audit below records evidence
for its own revisions. Its research and default-branch results are independent
of these release checks.

## How to read the catalog

- **Available** is shipped in the standard preview. **Optional Library** requires an explicit library or extension. **Host-level** exposes a Clojure or other host interface with no general Lain-source entry.
- **Experimental** has a research implementation. **Partial** has essential pieces with an unresolved general contract. **Proposed** has no verified implementation. **Historical** is a superseded or unintegrated earlier path.
- Evidence markers are independent of implementation status. **A** means automated tests passed during this audit. **R** means existing recorded test evidence. **E** means a runnable example is available. **S** means source implementation inspected. **D** means documentation only. **U** means untested or insufficient evidence. An A applies to the cited tested surface, never to the generalizations in its limitations.
- The source column names the repositories responsible for the cited implementation or evidence. Opportunity IDs link experimental, partial and proposed entries to independent first contributions. Entries without an ID can still benefit from better examples and negative tests.

### Source, builder, and host implementation

**Surface** tells you where you call a capability. The implementation note tells
you how its behavior is assembled. For example, a host-facing Clojure API can
install a propagator network. A Lain-source operator can call a Clojure handler.

The [network builder][i104] is Lain's Clojure-embedded DSL for constructing
propagator networks. It is the first layer for expressing computation over
partial information in the host. Callers install cells and propagators, seed
information, and enqueue work for an immutable Net. The builder sits on top of
the cell and propagator constructors and hands work to the [same runner][i27]
used by compiled networks. The historical [quoted
`compile-net` DSL][d105] was a small surface for installing primitive networks.
The current compiler has its own source reader and [lowers source to networks
and application records][c55].

| Implementation note | What to look for |
|---|---|
| **Direct host** | The behavior runs directly in Clojure or another host. Examples include merge policy, runner scheduling, and host effect handlers. The code can operate on Net, World, or other Lain values. |
| **Builder** | Host code uses the builder DSL to wire cells and propagators. The topology is explicit, and activations can contain ordinary Clojure code. See [builder-backed observer construction][i107]. |
| **Direct host with constructors** | Host code reconstructs or installs network entries through lower-level APIs. See the [Net importer][i66]. |
| **Compiled Lain** | The implementation is written as Lain network declarations. The compiler constructs the network and can lower calls to host primitives. See the [preview Situation wrappers][a110]. |

Notes can combine these terms where the pieces have distinct roles. For
example, distributed truth maintenance installs merge and strongest-view
networks with the builder, and those networks call Clojure policy functions.
The [TMS construction source][i108] shows both layers.

## Original audit and component baselines

- **lain** (executable documentation baseline) [`7f0cbcf3f623`](https://github.com/Semi-0/lain-lang/commit/7f0cbcf3f623d5dc7716b69cf910b5a3290fb7a0).
- **lain-infrastructure** (default branch) [`1ab1a252349e`](https://github.com/Semi-0/lain-infrastructure/commit/1ab1a252349e765cfb69493e74fb8dcc546d397b).
- **lain-compiler** (default branch) [`b35a522fcc90`](https://github.com/Semi-0/lain-compiler/commit/b35a522fcc900395961d7cd3a928b4c1f081eaf5).
- **lain-runtime-clojure** (default branch) [`7e7f7dde4c5e`](https://github.com/Semi-0/lain-runtime-clojure/commit/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e).
- **lain-runtime-clojure** (original audit fixture) [`886e9ac21f95`](https://github.com/Semi-0/lain-runtime-clojure/commit/886e9ac21f954b062f506f8eb5c7298f7b8d186a).
- **lain-editor** (default branch) [`f7e3cde53c3b`](https://github.com/Semi-0/lain-editor/commit/f7e3cde53c3b143f569b8b05e81cc3a3a394975c).
- **lain-renderer** (default branch) [`80019b2c96f2`](https://github.com/Semi-0/lain-renderer/commit/80019b2c96f2a4f253f9caf79fb9aece1ad1e1d9).
- **datalog-research** (default branch) [`0638758d2a6d`](https://github.com/Semi-0/datalog-research/commit/0638758d2a6dd31db67bb76774bb86bc10f37514).
- **heuristic** (default branch) [`94ed5a1388fc`](https://github.com/Semi-0/heuristic/commit/94ed5a1388fcef36898125c71cb66a682126cd03).
- **heuristic** (public World-search research branch) [`58631ca383db`](https://github.com/Semi-0/heuristic/commit/58631ca383db771e771e04347c8b88b520aa10c5).

The final agenda was reviewed against [public main `2f9abcd65344`](https://github.com/Semi-0/lain-lang/commit/2f9abcd6534448bf68ee949cfc832c6d9da0a1f2), which adds research questions and leaves the tested examples and release pins unchanged.

The original audit fixture resolves compiler `9f4630af0ef9` and infrastructure `a56053054539` through the preview runtime `886e9ac21f95`. The audited runtime default branch uses compiler `b35a522fcc90` and infrastructure `acd9720bcf8b`. In particular, alpha.1 contains public Lain World and checked-join operators. The audited runtime default branch has an experimental Clojure World API and does not contain those Lain operators. The preview fixture and repository test results below cover those respective code versions.

The documentation checker passed 4 tests and evaluated 89 Lain fences in 71 sessions with zero failed batches on Linux ARM64. The infrastructure suite passed 214 tests, the compiler suite 211, and the runtime suite 180 at the default branch pins above. The renderer CLI passed 3 tests. The editor's server and gateway tests passed 9 and skipped 1 Caddy integration test. These results do not cover the browser suites, installation matrix, full Datalog or Heuristic suites, or every historical branch. A separate [recorded Datalog-research comparison][d103] had 64 failed assertions and one error in experimental tracer and compound demo suites in each tested arm. These failures belong to that research comparison and were not reproduced by this audit. Historical rows cite scoped evidence or record where none was verified.

## Browse the capabilities

[Source, builder, and host](#source-builder-and-host-implementation) · [Language](#language-foundations) · [Propagation](#propagator-infrastructure) · [Knowledge](#dependency-tracking-and-knowledge) · [Reflection](#computational-reflection) · [Hypotheses](#hypothetical-computation) · [Worlds](#worlds-and-computation-lifecycle) · [Environments](#visualization-and-programming-environments) · [Integration](#knowledge-systems-and-integration) · [Contributor opportunities](#contributor-opportunities)


## Language foundations

| Capability | Status | Evidence | Surface, semantics and limits | Source and verification |
|---|---|---|---|---|
| S-expression forms and quoted names | Available | A E S | **Lain.** Lists of forms use Lisp-like syntax. Quote of a name supplies a symbol. General quotation, arbitrary eval and Scheme macro expansion are not implied. | **compiler.** [language reference][p1] · [reader tests][c2] |
| Lexical scope, closures and first-class callable networks | Available | A E S | **Lain and compiler host.** Networks close over lexical bindings and can be passed or returned. Retained definitions and application instances have distinct identities. <br>**Implementation.** Compiled Lain and Clojure compiler. The declared network becomes a callable. The compiler retains its lexical environment and application record. The [current frame layout][newframes] gives each binding a canonical slot on a shared compound object. | **compiler.** [language guide and examples][p3] · [closure values][c4] · [closure tests][c5] · [application records][c6] · [application tests][c7] |
| Higher-order application and composition | Available | A E S | **Lain.** A callable can come from an argument or cell. Unresolved callables can defer topology. Function behavior is still subject to the receiving network and its arity. | **compiler.** [language guide and examples][p3] · [application tests][c7] |
| Recursion and variadic parameters | Available | A E S | **Lain.** Recursive networks and rest parameters are supported. Resource growth and Scheme-style proper tail recursion are separate questions. | **compiler.** [language guide and examples][p3] · [rest parameter tests][c8] |
| Partial information and unresolved bindings | Available | A E S | **Lain.** Outputs may remain pending until premises or arguments arrive. Pending, stale and contradictory observations need distinct handling. | **compiler, runtime.** [language guide and examples][p3] · [block premise operator][c9] · [block premise tests][r10] |
| Lazy conditional topology | Available | A E S | **Lain.** A conditional wires the chosen alternative when the predicate supports it. Results under chosen branches do not establish eager evaluation or global tail-call guarantees. | **compiler.** [language guide and examples][p3] · [lazy conditional tests][c11] |
| Linked lists and partially constructed objects | Available | A E S | **Lain.** List and compound cell operations preserve structural information while some fields are pending. Host collections and Lain compound cells have different observation semantics. | **infrastructure.** [data structures and examples][p12] · [compound merge][i13] · [compound cell tests][i14] |
| Source representation, loading and runtime evaluation | Available | A E S | **Lain project and host session.** Projects load source. Sessions compile source and can extend programs. The supported loader and retained source are distinct from unrestricted Scheme eval. | **runtime.** [language reference][p1] · [project examples][p15] · [live block compiler][r16] · [block compiler tests][r17] |
| Extensible dispatch and generic procedures | Partial | A S | **Host dispatch, scoped Lain research.** Host dispatch and comparator tests exist. A general language-native interface must define how premise changes alter method selection and applications. [Open work](#dispatch-and-upstream). | **infrastructure.** [dispatch tests][i18] |
| Language-native metaprogramming | Partial | A E S | **Lain, optional tools and host.** Quoted symbols, first-class callable values, reflection and source extension provide separate mechanisms. A general macro expander, hygienic rewriting and evaluation contract are open. [Open work](#reflection-and-reconstruction). | **compiler, runtime.** [language reference][p1] · [application records][c6] · [inspection reference and examples][p19] · [session extension source][r20] |

## Propagator infrastructure

| Capability | Status | Evidence | Surface, semantics and limits | Source and verification |
|---|---|---|---|---|
| Network builder | Host-level | A S | **Infrastructure Clojure.** Install and seed cells, install propagators, or enqueue their IDs for a run. Construction returns an updated immutable Net. The execution policy belongs to the runner. <br>**Implementation.** Builder DSL implementation in Clojure. The helpers wrap the cell and propagator installers. | **infrastructure.** [builder helpers][i104] · [builder use in layered networks][i106] · [runner tests][i28] |
| Cells, propagators and scoped child topology | Available | A E S | **Lain and infrastructure.** Information cells are connected by relationships. Applications and branches can introduce scoped network structure. Application identity differs from template identity. <br>**Implementation.** Builder and compiled Lain are two construction routes to an immutable Net. | **infrastructure, compiler.** [language guide and examples][p3] · [cell protocol tests][i21] · [relationship tests][i22] · [application tests][c7] · [builder helpers][i104] · [declaration lowering][c109] |
| Information lattices, merge and contradiction | Available | A E S | **Lain and infrastructure.** Merging information can strengthen a value or expose an incompatibility. Unknown and contradiction are distinct. Merge laws are domain-dependent. | **infrastructure.** [data structures and examples][p12] · [cell merge implementation][i23] · [information merge tests][i24] |
| Compound cells and multidirectional relationships | Available | A E S | **Lain and infrastructure.** Compound structures and relation-specific propagators distribute information across connected cells. Multidirectionality is defined by the particular relations present. <br>**Implementation.** Builder wiring and Clojure merge policy. Compound reducers install accessor topology and a propagator to emit updated source and output content. | **infrastructure.** [data structures and examples][p12] · [compound cell tests][i14] · [relationship tests][i22] · [compound reducer wiring][i111] |
| Custom merge semantics | Host-level | A S | **Infrastructure Clojure.** Cell merge protocols support host value types. A custom type must supply suitable merge behavior and is outside the normal source surface. <br>**Implementation.** Direct host. Clojure multimethods implement merge and strongest-value behavior when messages reach cells. | **infrastructure.** [cell merge implementation][i23] · [cell protocol tests][i21] · [information merge tests][i24] |
| Reducers and incremental aggregation | Partial | A E S | **Host reducer and restricted compiler operators.** Reducer cells and incremental updates exist. A general Lain reducer contract needs defined behavior for unknown, reordered and retracted contributions. [Open work](#aggregators). | **infrastructure.** [reducer cell][i25] · [reducer tests][i26] · [data structures and examples][p12] |
| Scheduler and explicit continuations | Host-level | A S | **Infrastructure Clojure.** Runner boundaries own execution policy and driver state. Callable networks and explicit runner continuations do not establish general language continuation capture. <br>**Implementation.** Direct host. The Clojure runner evaluates propagators and routes patches. The builder can queue work and invoke the runner. | **infrastructure.** [runner][i27] · [runner tests][i28] · [runner port report][i29] · [builder runner bridge][i104] |
| Concurrent propagation | Experimental | A R S | **Infrastructure research runner.** Controlled and async runner fixtures exercise limited execution orders and pause boundaries. General parallel propagation semantics and fairness remain open. [Open work](#concurrent-runners). | **infrastructure.** [controlled runner][i30] · [controlled trace tests][i31] · [runner port report][i29] |

## Dependency tracking and knowledge

| Capability | Status | Evidence | Surface, semantics and limits | Source and verification |
|---|---|---|---|---|
| Truth maintenance, assertion and retraction | Available | A E S | **Lain and infrastructure.** Supported conclusions follow the active premises. When a premise retracts, values may become stale or pending instead of a prior conclusion remaining valid. | **infrastructure.** [TMS implementation][i32] · [TMS tests][i33] · [file premise and AMB examples][p34] |
| Distributed truth maintenance | Host-level | A S | **Infrastructure Clojure, used by the runtime.** The distributed implementation tracks dependencies within the execution model. Cross-process knowledge replication and arbitrary peer merging are separate experiments. <br>**Implementation.** Builder plus host policy. The implementation installs cells and propagators in the merge and strongest-view Nets. Their activations call Clojure slot-merge and support-projection functions. | **infrastructure.** [distributed TMS][i35] · [TMS tests][i33] · [TMS construction source][i108] |
| Temporal truth maintenance and compound support | Optional Library | A E R S | **Bundled `lain:ttms` package.** Observe logical revisions, send step networks and follow updates. The earlier project extension supplies the compound projection research evidence. Evidence covers supported examples and fixtures, including explicit observer boundaries. | **runtime, Datalog research.** [current tests][newttmstests] · [earlier TTMS project][p36] · [compound TTMS report][d37] · [TTMS publication tests][d38] |
| Logical clocks, timestamps and epochs | Partial | A E S | **Preview clock library and host/TTMS state.** Clock events and logical version tracking exist. A single time and epoch contract across independently resumed or branched computations remains open. [Open work](#worlds-and-time). | **runtime.** [library examples][p39] · [clock tests][r40] · [TTMS project][p36] |
| Premise-supported values and callable definitions | Available | A E S | **Lain and runtime versioned sessions.** Supported value claims and versioned definitions can influence already-wired computations. This is scoped to the tested replacement, premise and retraction semantics. | **compiler, runtime.** [block premise operator][c9] · [block premise tests][r10] · [versioned definition operator][c41] · [versioned commit tests][r42] |
| Multiple justifications and evidence propagation | Host-level | A S | **Host TMS with selected evidence projections in Lain.** Supports can be tracked without treating evidence as a Boolean annotation. The laws for reusing a justification across world/project identity must be checked separately. <br>**Implementation.** Builder plus host policy. The strongest-view propagator emits the TMS view, dependency information and epoch computed by Clojure functions. | **infrastructure, runtime.** [distributed TMS][i35] · [TMS tests][i33] · [retraction inspection tests][r43] · [TMS construction source][i108] |
| Contradiction explanations and nogood reuse | Experimental | R E S | **Heuristic search library.** DDB derives support for failures and reuses exclusions when the relevant conditions hold. Scopes and premise versions matter. A failed check alone does not refute an entire approach. [Open work](#search-and-evidence). | **Heuristic research.** [contradiction classifier][s44] · [learned knowledge][s45] · [DDB tests][s46] |
| Dependency-directed backtracking | Optional Library | A E S | **Bundled `lain:ddb` package.** Finite alternatives can skip a matching choice before creating its world. The [alpha.2 traces](../research/hypothetical-computation/README.md) show chronological returns with exclusions. They show no jump over an untried sibling. <br>**Implementation.** Compiled Lain plus host support. Lain composes search and recovery. The host supplies World and proof operations. | **runtime, Heuristic research.** [current search][newsearch] · [current tests][newsearchtests] · [earlier driver][p47] · [earlier library][p48] · [DDB search][s49] · [cross-choice control][s50] · [Heuristic proof bridge][s112] |
| Structural upstream inference | Experimental | A R E S | **Lain finite-search examples and research runner.** An upstream selector can reject a candidate using already-available structural facts. The distributed fixture derives a scoped result. General repair inference and cross-world proof reuse remain open. A covers the preview example. [Open work](#dispatch-and-upstream). | **Datalog research, public guide.** [upstream experiment][d101] · [current examples](../examples/hypotheses/README.md) · [earlier driver][p47] |
| Peer learning and distributed knowledge | Experimental | R S | **Two-process fixture and Heuristic strategy prototypes.** Staggered sharing reduced child worlds from eight to four in one unsatisfiable question and preserved nine valid answers in a partition-dependent control. A single worker was still cheaper on those small questions. Live adoption, trust and versioning remain open. [Open work](#peer-knowledge). | **Datalog research, Heuristic research.** [published peer experiment][d102] · [goal-local context][s52] · [context tests][s53] |

## Computational reflection

| Capability | Status | Evidence | Surface, semantics and limits | Source and verification |
|---|---|---|---|---|
| Retained compiler IR, closures and application records | Host-level | A S | **Compiler Clojure.** Source and compilation records expose callable structure, captured environments and application occurrences. A record is not a serialized active execution. <br>**Implementation.** Direct host. Clojure represents compiled forms and callable metadata. Declaration lowering uses builder helpers to install topology and record its effects. | **compiler.** [compiler API][c55] · [compiler API tests][c56] · [closure values][c4] · [application records][c6] · [application tests][c7] · [declaration lowering][c109] |
| Potential and realized call graphs | Available | A R E S | **Lain `call-graph`, terminal and host inspection.** Static call edges or dynamic application records answer different questions. The tools expose their scoped projections, not a complete analysis of all future topologies. <br>**Implementation.** Builder plus host projection. The [current projection][newcalls] derives realized edges from connected applications when observed. | **compiler, Datalog research.** [call graph projection][c57] · [call graph tests][c58] · [reflective call graph experiment][d59] · [tracer gallery][d60] · [compiler basis reference][p1] |
| Runtime inspection and reflective topology traversal | Available | A E S | **Preview inspection and host graph APIs.** Inspect cells, topology and relationship directions with provenance where recorded. Projected visibility is not authority to change the observed computation. | **runtime.** [inspection reference and examples][p19] · [runtime graph projection][r51] · [network observation tests][r61] |
| Frozen network snapshots | Host-level | A S | **Infrastructure Net and runtime World.** Snapshot/rebuild hooks preserve the selected graph and environment. Settled observations and a frozen Net do not capture all pending host effects. <br>**Implementation.** Direct host. The World wrapper captures an existing immutable network and lexical environment with lineage. | **runtime, infrastructure.** [World source][r62] · [host World tests][r63] · [Net facts contract][i64] · [codec tests][i65] |
| Network transforms and executable reconstruction | Host-level | A R S | **Infrastructure Clojure.** Net export, validation, rewriting and reconstruction preserve supported identities, links and opaque payloads. Runtime adoption is a caller operation. Effects and arbitrary continuations require their own contract. <br>**Implementation.** Direct host with constructors. Clojure validates and rewrites facts, then reinstalls changed propagators through executable recipes and the propagator constructor. | **infrastructure.** [Net facts contract][i64] · [Net importer][i66] · [rewrite policy][i67] · [rewrite tests][i68] |
| Incremental compilation and versioned definition edits | Available | A E S | **Lain project session and host APIs.** The runtime loads or extends source incrementally and supports versioned commits with tested conflicts and replay. Version changes are scoped. Arbitrary replacement while effects run is not established. | **runtime.** [project examples][p15] · [live block compiler][r16] · [block compiler tests][r17] · [version history source][r69] · [version history tests][r70] · [versioned commit tests][r42] |
| Reflective static and dynamic analysis | Experimental | R E S | **Datalog-research example and host extension.** Call-graph and tracer experiments expose useful combined views. Completeness, precision under arbitrary dynamic scope and composable transformation are open. [Open work](#reflection-and-reconstruction). | **Datalog research.** [reflective call graph experiment][d59] · [reflective call graph tests][d71] · [gallery tests][d72] |

## Hypothetical computation

| Capability | Status | Evidence | Surface, semantics and limits | Source and verification |
|---|---|---|---|---|
| Hypothetical networks and alternative procedure definitions | Optional Library | A E S | **Compiler `hypo-net` and `lain:ddb`.** Examples compare candidate definitions and observe behavior in child worlds. The search domain and predicate must be supplied. | **public guide.** [current examples](../examples/hypotheses/README.md) · [earlier driver][p47] · [preview World API and examples][p73] · [example library][p48] |
| Incremental hypotheses, first answer and exhaustive enumeration | Optional Library | A E S | **`ddb:solve` and `ddb:solve-all`.** Examples extend a question with new finite candidates and distinguish first-answer search from enumeration of the declared domain. This is not a general termination result. | **Heuristic research.** [current examples](../examples/hypotheses/README.md) · [earlier driver][p47] · [library examples][p39] · [DDB tests][s46] |
| Higher-order, nested, recursive and partial-information hypotheses | Partial | A R E S | **Lain sample programs and research tests.** The [alpha.2 experiments](../research/hypothetical-computation/README.md) verify nested calls, shared choices, recursive folds and late input. Returning a record or another callable from a hypothesis can leave projections pending. [Open work](#search-and-evidence). | **runtime, Heuristic research.** [current search][newsearch] · [current tests][newsearchtests] · [earlier driver][p47] · [earlier library][p48] · [DDB tests][s46] |
| Behavioral verification | Optional Library | A E S | **Lain world predicates and finite tests.** Verify specified behavior against observations for explicit inputs. Passing finite predicates is insufficient for unrestricted equivalence or production correctness. | **public guide.** [current examples](../examples/hypotheses/README.md) · [earlier driver][p47] · [preview World API and examples][p73] · [World example project][p74] |
| AI-assisted hypothesis construction and repair | Experimental | R S | **Heuristic agent and finite DDB experiments.** The search can classify declared checks and backjump over controlled alternatives. Model-generated tests do not automatically supply verified behavioral predicates or a live goal graph whose dependencies drive repair. [Open work](#search-and-evidence). | **Heuristic research.** [DDB search][s49] · [cross-choice control][s50] · [goal-local context][s52] |

## Worlds and computation lifecycle

The Lain-source World entries below require the preview’s optional library. The host APIs are tracked separately.

| Capability | Status | Evidence | Surface, semantics and limits | Source and verification |
|---|---|---|---|---|
| World snapshots, branching and preconditions | Optional Library | A E S | **Bundled `lain:world` and the Clojure API on runtime main.** Capture, extend and observe independent settled worlds. Actions are limited by accepted inputs and effect rules. Source World operators are preview-pin interfaces. The runtime HEAD host suite covers its own boundary. | **preview runtime, runtime.** [preview World API and examples][p73] · [preview World operators][a75] · [preview World language tests][a76] · [host World contract][r77] · [World source][r62] · [host World tests][r63] |
| World and Situation host API | Host-level | A S | **Runtime Clojure API.** Capture settled sessions, branch supported actions and check replay or joins. Current default-branch source loading inside a World is outside this host port. <br>**Implementation.** Direct host. Clojure manages World and Situation values and applies supported actions to the underlying propagation network. | **runtime.** [host World contract][r77] · [World source][r62] · [host World tests][r63] · [Situation source][r78] |
| Situation calculus, history, replay and checked join | Optional Library | A E S | **Bundled `lain:world` and scoped host API.** Actions and lineage identify alternative histories. The preview checks joins and exposes source replay for supported histories. A checked replay is tied to its initial world and allowed actions. <br>**Implementation.** Compiled Lain plus host. The preview wrappers call Clojure Situation operators, and the host implements lineage, replay and the checked join. | **preview runtime, runtime.** [preview World API and examples][p73] · [preview World operators][a75] · [preview World language tests][a76] · [Situation source][r78] · [World example project][p74] · [preview Situation wrappers][a110] |
| Alternative-world source definition and rewriting | Optional Library | A E S | **Bundled `lain:world` and preview host bridge.** Supported world actions compile compatible alternative source without publishing it into the parent. Arbitrary graph/effect rewriting is outside that checked surface. | **preview runtime.** [preview World API and examples][p73] · [preview World operators][a75] · [preview World language tests][a76] · [World example project][p74] |
| One-time networks | Optional Library | A E S | **Compiler primitive and bundled `lain:reflection`.** Import the package to use `network:once`. One-time execution is scoped to an explicit invocation. | **compiler.** [one-time lowering][c79] · [functional network tests][c80] · [library examples][p39] |
| Continuation-based and controlled execution | Experimental | A R S | **Infrastructure runner/driver APIs.** Explicit continuations support selected cooperative execution. Pause and resume preserve logical runner state at checkpoints, and back/fork navigate retained frames. No arbitrary in-flight host rewind follows. [Open work](#concurrent-runners). | **infrastructure.** [runner][i27] · [controlled runner][i30] · [controlled trace tests][i31] · [runner port report][i29] |
| Continuation reconstruction | Partial | A R S | **Research runner checkpoints and Net reconstruction.** Controlled history and reconstruction preserve selected state on checked examples. General serialization of closures, unfinished continuations, external waiters and effect ownership is unverified. [Open work](#reflection-and-reconstruction). | **infrastructure.** [controlled runner][i30] · [controlled trace tests][i31] · [Net importer][i66] · [codec tests][i65] |
| Hibernation and automatic lifetime/module boundaries | Proposed | D U | **Research agenda.** Lifetime transparency and automatic boundary inference need a semantics of reachability, ownership and observable reactivation. Existing frozen graph or pause is useful evidence of pieces, not a verified hibernation mechanism. [Open work](#lifetime-and-boundaries). | **infrastructure.** [runner port report][i29] · [Net facts contract][i64] |
| External effects, isolation and replay | Partial | A E S | **Runtime boundary and World action checks.** Boundary handlers issue effects and branch APIs reject unsupported boundary changes. A replay ledger for arbitrary effects, clocks and side effects across a fork is still open. [Open work](#effects-and-replay). | **runtime.** [boundary effects][r81] · [effect tests][r82] · [preview World API and examples][p73] · [host World tests][r63] |

## Visualization and programming environments

| Capability | Status | Evidence | Surface, semantics and limits | Source and verification |
|---|---|---|---|---|
| Terminal inspection | Available | A E S | **Preview terminal.** Inspect cells, traces and a live program through an interactive terminal. Graph rendering uses an additional renderer when configured. | **runtime.** [terminal CLI][r83] · [CLI tests][r84] · [inspection reference and examples][p19] |
| Live editor and browser inspection | Host-level | A E S | **Separate editor app and runtime service.** Browser workspaces and graph views attach to compatible runtime sessions. A covers server and gateway tests, while browser acceptance is separate. <br>**Implementation.** Direct host application. The editor attaches to runtime sessions and displays their values and graph views. Network construction lives in the runtime and compiler. | **editor.** [editor source][e85] · [editor workspace tests][e86] · [editor server tests][e87] · [editor gateway tests][e88] |
| Semantic and structural graphs, runtime calls and retained traces | Optional Library | A E R S | **Inspection and tracer libraries.** Semantic views and raw structural/relationship projections preserve different relationships. Trace history gives observed frames. Retention and coverage depend on the configured observer. | **runtime, Datalog research.** [inspection reference and examples][p19] · [trace session][r89] · [composable trace tests][r90] · [tracer gallery][d60] · [gallery tests][d72] |
| Composable visual declarations and alternative views | Optional Library | A E S | **Lain visual libraries and renderer.** Values can be projected into composable declarative views and alternate graph representations. Renderer output and editor observations depend on supported view/transport contracts. | **renderer.** [library examples][p39] · [live dashboard reference][p91] · [renderer CLI and views][v92] · [renderer tests][v93] |
| Reflective programming environment | Experimental | R E S | **Editor/runtime and research gallery.** Source extensions and inspection can drive live reflective workflows. General, safe mutation of another active computation and cross-view ownership are not established. [Open work](#reflective-environment). | **editor, Datalog research, runtime.** [editor source][e85] · [editor workspace tests][e86] · [tracer gallery][d60] · [gallery tests][d72] · [session extension source][r20] |

## Knowledge systems and integration

| Capability | Status | Evidence | Surface, semantics and limits | Source and verification |
|---|---|---|---|---|
| Networks as relational facts | Host-level | A R S | **Infrastructure host extension.** Net topology, dictionary, graph, environment and relationships are exportable as triples, including isolated structure. Functions and selected stored values may remain opaque host values. <br>**Implementation.** Direct host. The exporter traverses Net records and produces triples, including references to opaque host values. | **infrastructure.** [Net facts contract][i64] · [Net exporter][i94] · [codec tests][i65] |
| Executable reconstruction and relational rewriting | Host-level | A R S | **Infrastructure host extension.** Rewrite a supported fact set, validate the ID mapping, and reconstruct a separate Net. This is richer than drawing a graph and narrower than arbitrary portable computation or runtime adoption. <br>**Implementation.** Direct host with constructors. Clojure transforms and checks triples. Recipe factories and propagator constructors restore supported executable entries. | **infrastructure.** [Net facts contract][i64] · [Net importer][i66] · [rewrite policy][i67] · [rewrite tests][i68] |
| Incremental Datalog | Experimental | R E S | **Datalog-research branches and examples.** Relational facts and rule proofs can propagate incrementally in finite fixtures. Complete general-purpose incremental Datalog with safe deletions and cyclic behavior needs more evidence. [Open work](#relational-integration). | **Datalog research.** [relational Datalog experiment and tests][d95] · [proof report][d96] |
| Persistent and distributed network storage | Partial | A R S | **Host serialization/reconstruction and harness stores.** Project and fact representations give storage pieces. Stable cross-process executable identity, opaque values and resume authority remain open. [Open work](#relational-integration). | **infrastructure, Heuristic.** [Net facts contract][i64] · [codec tests][i65] · [harness context source][h54] |
| Project-local source libraries and session extensions | Available | A E S | **Preview project manifest and runtime Clojure.** Named source libraries load locally and extensions can add scoped declarations or host operators. Installation and generation rules matter to live sessions. <br>**Implementation.** Compiled Lain for source libraries. Clojure installs extension-provided bindings and registers host handlers. | **runtime.** [project examples][p15] · [session extension source][r20] · [session extension tests][r97] · [reload tests][r98] |
| Host integration and effect interpreters | Host-level | A E S | **Runtime Clojure extensions and Lain effect requests.** Trusted host adapters interpret boundary requests. Capability depends on configured worker and environment. An exposed operation is not unrestricted execution authority. <br>**Implementation.** Direct host interpreter with network requests. Lain can emit a request and observe a receipt. The registered Clojure handler performs the external operation. | **runtime.** [project examples][p15] · [boundary effects][r81] · [effect tests][r82] |
| Legacy TMS modes and pre-split runtime code | Historical | S | **Infrastructure compatibility facade and pre-split research code.** Some historical entry points still exist for compatibility. Earlier paths are useful for comparisons. Current preview claims use the split compiler and runtime. A feature in the monolith requires migration or separate classification. | **infrastructure, Datalog research.** [legacy TMS implementation][i99] · [distributed TMS][i35] · [tracer gallery][d60] |

## Contributor opportunities

These are independent starting points. Dependencies identify evidence or contracts to reuse and do not imply a release commitment. For the larger questions, see the [research agenda](open-problems.md).

| Starting point | First contribution and dependencies | Observable result |
|---|---|---|
| <a id="dispatch-and-upstream"></a> Dispatch and upstream reasoning | **Language semantics.** Start with the dispatch and relationship tests above. Define a finite example with two applicable methods, one supported by a retractable premise, and a shared upstream value. Depends on scoped support and method selection. | Retraction changes exactly the dependent method and produces an explanation. An unrelated application keeps its value. |
| <a id="aggregators"></a> Reducers | **Engineering.** Extend the reducer cell fixture with duplicate, missing, reordered and retracted inputs. Use documented lattice semantics and test the aggregate independently of the editor. | Equivalent input histories converge where the reducer laws say they should. Unsupported cases have explicit outcomes. |
| <a id="concurrent-runners"></a> Concurrent and controlled runners | **Runtime investigation.** Begin with the controlled trace fixture. Run equivalent schedules and pause only at documented boundaries. Depends on an explicit notion of completed effects and observable traces. | Equal settled values and support across valid schedules. A counterexample includes a minimal differing schedule and trace. |
| <a id="worlds-and-time"></a> Logical time across worlds | **Independent experiment.** Use two branches and deliberately reused names with versioned observations. The TTMS, clock and World fixtures can supply the base cases. | Reuse that depends on a stale timestamp or foreign world is rejected, with a diagnostic identifying the provenance mismatch. |
| <a id="search-and-evidence"></a> Hypotheses, search and learned exclusions | **Documentation and semantics.** Add a small predicate with a nested or pending callable, and an independent alternative. Start with the finite hypothesis examples and cross-choice control. Keep tool receipts distinct from proof of the predicate. | A known failing support is excluded, pending stays inconclusive, and results independent of the failed support remain reusable. Compare with plain enumeration. |
| <a id="peer-knowledge"></a> Sharing learned evidence | **Independent counterexample.** Use the context-scope and DDB fixtures in two disjoint branches. Vary one version and the permitted context. | The recipient accepts an applicable explanation and rejects the same explanation after changing its premise version. |
| <a id="reflection-and-reconstruction"></a> Reflection and reconstruction | **Engineering and semantics.** Round-trip a small scoped Net with a recursive callable and a controlled runner frame. Use existing codec, call graph and runner tests before defining a new representation. | The reconstructed run agrees on values, support, declared continuations and declared graph identities. It rejects or separately requests opaque host authority. |
| <a id="lifetime-and-boundaries"></a> Lifetime and boundaries | **Runtime investigation.** Start with a pure checkpoint. Evict a reconstructible graph in a fixture and track reachable cells and pending obligations using runner and codec evidence. Depends on an observational equivalence for logical computation identity. | First post-restore observation, support, and independent work match the retained run while memory residency may differ. |
| <a id="effects-and-replay"></a> Effects and replay | **Independent experiment.** Put a fake external action behind a receipt ledger. Fork immediately before and after the receipt using the World and boundary tests. | Replaying an acknowledged receipt never repeats the external action. A missing or ambiguous receipt remains visible and unresolved. |
| <a id="reflective-environment"></a> Reflective environment | **Documentation and example.** Show an inspection followed by a scoped live extension using an existing gallery workspace and extension tests. Depends on explicit session ownership. | A reader can inspect the resulting graph and identify which existing connections survived the extension. A stale edit is rejected or repaired explicitly. |
| <a id="relational-integration"></a> Relational proof and storage | **Independent experiment.** Use the public relational Datalog example with reordered insertions and one retraction, then compare to a small oracle. Use portable IDs and keep opaque payloads outside the comparison. | Equal derived facts and provenance across insertion orders, plus a minimal deletion or recursion counterexample where supported semantics diverge. |

## Keeping entries current

Update affected entries when adding, integrating or retiring a capability. Keep evidence and status separate, preserve useful historical references and add a concrete gap for prototypes. Before a release, review the supported environment and re-run the smallest applicable checked example or test for any promotion. See [Contributing](../CONTRIBUTING.md).

[p1]: https://github.com/Semi-0/lain-lang/blob/7f0cbcf3f623d5dc7716b69cf910b5a3290fb7a0/docs/reference/language.md
[c2]: https://github.com/Semi-0/lain-compiler/blob/b35a522fcc900395961d7cd3a928b4c1f081eaf5/test/propagators/compiler/reader_test.clj
[p3]: https://github.com/Semi-0/lain-lang/blob/7f0cbcf3f623d5dc7716b69cf910b5a3290fb7a0/docs/language-guide.md
[c4]: https://github.com/Semi-0/lain-compiler/blob/b35a522fcc900395961d7cd3a928b4c1f081eaf5/src/propagators/compiler/model/closure_value.clj
[c5]: https://github.com/Semi-0/lain-compiler/blob/b35a522fcc900395961d7cd3a928b4c1f081eaf5/test/propagators/compiler/closure_frame_test.clj
[c6]: https://github.com/Semi-0/lain-compiler/blob/b35a522fcc900395961d7cd3a928b4c1f081eaf5/src/propagators/compiler/model/application_value.clj
[c7]: https://github.com/Semi-0/lain-compiler/blob/b35a522fcc900395961d7cd3a928b4c1f081eaf5/test/propagators/compiler/application_runtime_test.clj
[c8]: https://github.com/Semi-0/lain-compiler/blob/b35a522fcc900395961d7cd3a928b4c1f081eaf5/test/propagators/compiler/rest_parameters_test.clj
[c9]: https://github.com/Semi-0/lain-compiler/blob/b35a522fcc900395961d7cd3a928b4c1f081eaf5/src/propagators/compiler/operators/block_premise.clj
[r10]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/test/propagators/runtime/block_premise_test.clj
[c11]: https://github.com/Semi-0/lain-compiler/blob/b35a522fcc900395961d7cd3a928b4c1f081eaf5/test/propagators/compiler/lazy_conditionals_test.clj
[p12]: https://github.com/Semi-0/lain-lang/blob/7f0cbcf3f623d5dc7716b69cf910b5a3290fb7a0/docs/data-structures.md
[i13]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/src/propagators/infra/datastructures/compound_object/merge.clj
[i14]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/test/propagators/infra/compound_object_network_slot_test.clj
[p15]: https://github.com/Semi-0/lain-lang/blob/7f0cbcf3f623d5dc7716b69cf910b5a3290fb7a0/docs/projects.md
[r16]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/src/propagators/runtime/session/block_compiler.clj
[r17]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/test/propagators/runtime/session/block_compiler_test.clj
[i18]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/test/propagators/infra/dispatch_test.clj
[p19]: https://github.com/Semi-0/lain-lang/blob/7f0cbcf3f623d5dc7716b69cf910b5a3290fb7a0/docs/reference/inspection.md
[r20]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/src/propagators/runtime/session/extension.clj
[i21]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/test/propagators/infra/cell_protocol_test.clj
[i22]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/test/propagators/infra/relationship_observer_test.clj
[i23]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/src/propagators/infra/cells/merge.clj
[i24]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/test/propagators/infra/bool4_test.clj
[i25]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/src/propagators/infra/datastructures/reducer_cell.clj
[i26]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/test/propagators/infra/reducer_cell_test.clj
[i27]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/src/propagators/infra/runner.clj
[i28]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/test/propagators/infra/runner_test.clj
[i29]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/doc/continuation-runner-port.md
[i30]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/src/propagators/infra/experimental/runner/controlled.clj
[i31]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/test/propagators/infra/experimental/runner_compound_trace_test.clj
[i32]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/src/propagators/infra/datastructures/tms.clj
[i33]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/test/propagators/infra/tms_test.clj
[p34]: https://github.com/Semi-0/lain-lang/blob/7f0cbcf3f623d5dc7716b69cf910b5a3290fb7a0/examples/file-premises/README.md
[i35]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/src/propagators/infra/datastructures/tms/distributed.clj
[p36]: https://github.com/Semi-0/lain-lang/tree/7f0cbcf3f623d5dc7716b69cf910b5a3290fb7a0/examples/ttms
[d37]: https://github.com/Semi-0/datalog-research/blob/0638758d2a6dd31db67bb76774bb86bc10f37514/experiments/ttms_compound/RESULTS.md
[d38]: https://github.com/Semi-0/datalog-research/blob/0638758d2a6dd31db67bb76774bb86bc10f37514/test/propagators/ttms_publication_test.clj
[p39]: https://github.com/Semi-0/lain-lang/blob/7f0cbcf3f623d5dc7716b69cf910b5a3290fb7a0/docs/reference/libraries.md
[r40]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/test/propagators/runtime/clock_test.clj
[c41]: https://github.com/Semi-0/lain-compiler/blob/b35a522fcc900395961d7cd3a928b4c1f081eaf5/src/propagators/compiler/operators/versioned_definition.clj
[r42]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/test/propagators/runtime/session/versioned_commit_test.clj
[r43]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/test/propagators/runtime/retraction_inspection_test.clj
[s44]: https://github.com/Semi-0/heuristic/blob/58631ca383db771e771e04347c8b88b520aa10c5/experiments/world-search/search/contradiction.lain
[s45]: https://github.com/Semi-0/heuristic/blob/58631ca383db771e771e04347c8b88b520aa10c5/experiments/world-search/search/knowledge.lain
[s46]: https://github.com/Semi-0/heuristic/blob/58631ca383db771e771e04347c8b88b520aa10c5/experiments/world-search/tests/ddb_test.clj
[p47]: https://github.com/Semi-0/lain-lang/blob/7f0cbcf3f623d5dc7716b69cf910b5a3290fb7a0/examples/hypotheses/README.md
[p48]: https://github.com/Semi-0/lain-lang/blob/7f0cbcf3f623d5dc7716b69cf910b5a3290fb7a0/examples/hypotheses/api.lain
[s49]: https://github.com/Semi-0/heuristic/blob/58631ca383db771e771e04347c8b88b520aa10c5/experiments/world-search/search/ddb.lain
[s50]: https://github.com/Semi-0/heuristic/blob/58631ca383db771e771e04347c8b88b520aa10c5/experiments/world-search/observatory/deepswe/check_search_cross.clj
[r51]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/src/propagators/runtime/inspection/graph_projection.clj
[s52]: https://github.com/Semi-0/heuristic/blob/58631ca383db771e771e04347c8b88b520aa10c5/experiments/world-search/observatory/contexts.lain
[s53]: https://github.com/Semi-0/heuristic/blob/58631ca383db771e771e04347c8b88b520aa10c5/experiments/world-search/tests/context_test.clj
[h54]: https://github.com/Semi-0/heuristic/blob/94ed5a1388fcef36898125c71cb66a682126cd03/src/lain_harness/context_runtime.clj
[c55]: https://github.com/Semi-0/lain-compiler/blob/b35a522fcc900395961d7cd3a928b4c1f081eaf5/src/propagators/compiler/api.clj
[c56]: https://github.com/Semi-0/lain-compiler/blob/b35a522fcc900395961d7cd3a928b4c1f081eaf5/test/propagators/compiler/api_test.clj
[c57]: https://github.com/Semi-0/lain-compiler/blob/b35a522fcc900395961d7cd3a928b4c1f081eaf5/src/propagators/compiler/operators/call_graph.clj
[c58]: https://github.com/Semi-0/lain-compiler/blob/b35a522fcc900395961d7cd3a928b4c1f081eaf5/test/propagators/compiler/call_graph_test.clj
[d59]: https://github.com/Semi-0/datalog-research/blob/0638758d2a6dd31db67bb76774bb86bc10f37514/experiments/static_call_graph/README.md
[d60]: https://github.com/Semi-0/datalog-research/blob/0638758d2a6dd31db67bb76774bb86bc10f37514/examples/lain/tracer_gallery/README.md
[r61]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/test/propagators/runtime/network_observation_test.clj
[r62]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/src/propagators/runtime/world.clj
[r63]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/test/propagators/runtime/world_test.clj
[i64]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/doc/net-facts.md
[i65]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/test/propagators/infra/network_facts/codec_test.clj
[i66]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/src/propagators/infra/network_facts/import.clj
[i67]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/src/propagators/infra/network_facts/rewrite.clj
[i68]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/test/propagators/infra/network_facts/rewrite_test.clj
[r69]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/src/propagators/runtime/session/version_history.clj
[r70]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/test/propagators/runtime/session/version_history_test.clj
[d71]: https://github.com/Semi-0/datalog-research/blob/0638758d2a6dd31db67bb76774bb86bc10f37514/test/examples/lain/static_call_graph_test.clj
[d72]: https://github.com/Semi-0/datalog-research/blob/0638758d2a6dd31db67bb76774bb86bc10f37514/editor/test/graph/lain_editor/inspection/tracer_gallery_test.clj
[p73]: https://github.com/Semi-0/lain-lang/blob/7f0cbcf3f623d5dc7716b69cf910b5a3290fb7a0/docs/world-api.md
[p74]: https://github.com/Semi-0/lain-lang/tree/7f0cbcf3f623d5dc7716b69cf910b5a3290fb7a0/examples/worlds
[a75]: https://github.com/Semi-0/lain-runtime-clojure/blob/886e9ac21f954b062f506f8eb5c7298f7b8d186a/src/propagators/runtime/world/language.clj
[a76]: https://github.com/Semi-0/lain-runtime-clojure/blob/886e9ac21f954b062f506f8eb5c7298f7b8d186a/test/propagators/runtime/world_language_test.clj
[r77]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/doc/world-api.md
[r78]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/src/propagators/runtime/situation.clj
[c79]: https://github.com/Semi-0/lain-compiler/blob/b35a522fcc900395961d7cd3a928b4c1f081eaf5/src/propagators/compiler/lowering/one_time_network.clj
[c80]: https://github.com/Semi-0/lain-compiler/blob/b35a522fcc900395961d7cd3a928b4c1f081eaf5/test/propagators/compiler/functional_network_test.clj
[r81]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/src/propagators/runtime/boundary/effects.clj
[r82]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/test/propagators/runtime/functional_network_effects_test.clj
[r83]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/src/propagators/runtime/cli.clj
[r84]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/test/propagators/runtime/cli_test.clj
[e85]: https://github.com/Semi-0/lain-editor/tree/f7e3cde53c3b143f569b8b05e81cc3a3a394975c/src/graph/lain_editor/frontend
[e86]: https://github.com/Semi-0/lain-editor/blob/f7e3cde53c3b143f569b8b05e81cc3a3a394975c/test/graph/lain_editor/frontend/view/workspace_test.cljs
[e87]: https://github.com/Semi-0/lain-editor/blob/f7e3cde53c3b143f569b8b05e81cc3a3a394975c/scripts/dev.test.mjs
[e88]: https://github.com/Semi-0/lain-editor/blob/f7e3cde53c3b143f569b8b05e81cc3a3a394975c/scripts/gateway.test.mjs
[r89]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/src/propagators/runtime/inspection/trace/session.clj
[r90]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/test/propagators/runtime/composable_trace_test.clj
[p91]: https://github.com/Semi-0/lain-lang/blob/7f0cbcf3f623d5dc7716b69cf910b5a3290fb7a0/docs/reference/live-dashboard.md
[v92]: https://github.com/Semi-0/lain-renderer/blob/80019b2c96f2a4f253f9caf79fb9aece1ad1e1d9/src/lain_renderer/main.clj
[v93]: https://github.com/Semi-0/lain-renderer/blob/80019b2c96f2a4f253f9caf79fb9aece1ad1e1d9/test/lain_renderer/main_test.clj
[i94]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/src/propagators/infra/network_facts/export.clj
[d95]: https://github.com/Semi-0/datalog-research/blob/0638758d2a6dd31db67bb76774bb86bc10f37514/experiments/relational_datalog/README.md
[d96]: https://github.com/Semi-0/datalog-research/blob/0638758d2a6dd31db67bb76774bb86bc10f37514/experiments/relational_datalog/PROOFS_REPORT.md
[r97]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/test/propagators/runtime/session_extension_test.clj
[r98]: https://github.com/Semi-0/lain-runtime-clojure/blob/7e7f7dde4c5e7da9ea5ddc0bf516f8c425d81f5e/test/propagators/runtime/reload_options_test.clj
[i99]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/src/propagators/infra/datastructures/tms/legacy.clj
[d101]: https://github.com/Semi-0/datalog-research/blob/77cf28d4210ddd09956b40ab54dd7b917c2e92f0/propagators/doc/2026-12-31-ddb-upstream.md
[d102]: https://github.com/Semi-0/datalog-research/blob/77cf28d4210ddd09956b40ab54dd7b917c2e92f0/propagators/doc/2026-12-31-ddb-peer-learning.md
[d103]: https://github.com/Semi-0/datalog-research/blob/77cf28d4210ddd09956b40ab54dd7b917c2e92f0/propagators/doc/2026-12-31-ddb-topology.md
[i104]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/src/propagators/infra/network_builder.clj
[d105]: https://github.com/Semi-0/datalog-research/blob/0638758d2a6dd31db67bb76774bb86bc10f37514/propagators/doc/core-runtime.md#compiler-surface
[i106]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/test/propagators/infra/layered_procedure_test.clj
[i107]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/src/propagators/infra/relationship_observer.clj
[i108]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/src/propagators/infra/datastructures/tms/core.clj
[c109]: https://github.com/Semi-0/lain-compiler/blob/b35a522fcc900395961d7cd3a928b4c1f081eaf5/src/propagators/compiler/lowering/declaration_effects.clj
[a110]: https://github.com/Semi-0/lain-runtime-clojure/blob/886e9ac21f954b062f506f8eb5c7298f7b8d186a/src/propagators/runtime/world/situation.lain
[i111]: https://github.com/Semi-0/lain-infrastructure/blob/1ab1a252349e765cfb69493e74fb8dcc546d397b/src/propagators/infra/datastructures/compound_object/reduce.clj
[s112]: https://github.com/Semi-0/heuristic/blob/58631ca383db771e771e04347c8b88b520aa10c5/experiments/world-search/search/proof.clj

[newframes]: https://github.com/Semi-0/lain-compiler/blob/26d57a4b79f394a22b03334b4f3e8d89fabe30a4/doc/compiler-environment-api.md
[newcalls]: https://github.com/Semi-0/lain-compiler/blob/26d57a4b79f394a22b03334b4f3e8d89fabe30a4/src/propagators/compiler/operators/call_graph.clj
[newruntime]: https://github.com/Semi-0/lain-runtime-clojure/blob/3700179c3200ef440867c81c7b74c48a0177ce7d/src/propagators/runtime/project.clj
[newsearch]: https://github.com/Semi-0/lain-runtime-clojure/blob/3700179c3200ef440867c81c7b74c48a0177ce7d/src/propagators/runtime/ddb/search.lain
[newworld]: https://github.com/Semi-0/lain-runtime-clojure/blob/3700179c3200ef440867c81c7b74c48a0177ce7d/src/propagators/runtime/world/language.clj
[newttms]: https://github.com/Semi-0/lain-runtime-clojure/blob/3700179c3200ef440867c81c7b74c48a0177ce7d/src/propagators/runtime/ttms.lain
[newsearchtests]: https://github.com/Semi-0/lain-runtime-clojure/blob/3700179c3200ef440867c81c7b74c48a0177ce7d/test/propagators/runtime/ddb_test.clj
[newworldtests]: https://github.com/Semi-0/lain-runtime-clojure/blob/3700179c3200ef440867c81c7b74c48a0177ce7d/test/propagators/runtime/world_language_test.clj
[newttmstests]: https://github.com/Semi-0/lain-runtime-clojure/blob/3700179c3200ef440867c81c7b74c48a0177ce7d/test/propagators/runtime/ttms_test.clj
