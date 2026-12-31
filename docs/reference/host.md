# Clojure host packages

The preview archive supplies a terminal environment. Use the Clojure packages
below when embedding Lain in a host, writing a project extension, or working on
the compiler and propagation kernel directly.

| Package | Entry point |
| --- | --- |
| [Runtime](https://github.com/Semi-0/lain-runtime-clojure) | `propagators.runtime.api` for sessions, inspection, and speculative worlds. `propagators.runtime` exposes host wiring such as incremental source loading and extension installation. |
| [Compiler](https://github.com/Semi-0/lain-compiler) | `propagators.compiler.api` for `compile-form`, `compile-program`, and `compile-source`. |
| [Infrastructure](https://github.com/Semi-0/lain-infrastructure) | `propagators.infra` for cells, values and merge operations, graph primitives, and propagator construction. Leaf namespaces include `network-builder` and `runner` for running networks. |
| Session extensions | Project-local Clojure factories return `propagators.runtime/extension-bundle` values. [Manifest format](#project-extensions). |
| World API and situation calculus | Experimental functions in `propagators.runtime.api`. [Branch and replay](#worlds-and-situations). |

## Run the host examples

From the public checkout, use a Clojure CLI installation and Java. This pins
the host runtime and lets it select its own compiler and infrastructure pins.

```bash
preview_deps='{:deps {io.github.Semi-0/lain-runtime-clojure {:git/url "https://github.com/Semi-0/lain-runtime-clojure.git" :git/sha "cd8111b58a012750e0d2f6dea4a608edd383e87c"}}}'
clojure -Sdeps "$preview_deps" -M examples/reference/runtime-api.clj
clojure -Sdeps "$preview_deps" -M examples/reference/inspect-operators.clj
clojure -Sdeps "$preview_deps" -M examples/reference/component-apis.clj
clojure -Sdeps "$preview_deps" -M examples/reference/worlds.clj
clojure -Sdeps "$preview_deps" -M examples/reference/dependency-merge.clj
```

## Sessions and inspection

- `create-session` creates a host session with the supplied options.
  `load-program` compiles a string containing one Lain form.
  `propagators.runtime/extend-source!` adds source forms to the existing session.
- `open-project` loads a project entry file, its manifest, and the terminal
  libraries. `control!` handles `:pause`, `:resume`, `:assert`, `:retract`,
  `:extend`, and `:status`. Embedded terminals can use `propagators.runtime.project/start!` and
  `close!` for the project resource lifecycle.
- `inspect` with `{:kind :semantic-graph}` returns schema version, nodes,
  edges, and aliases. The other kinds are `:call-graph` with `:name`,
  `:trace-frame` with `:name` and `:index`, and `:unresolved-operators`.
- `dispatch-command` takes a request map with a keyword `:op`. It returns
  a result or error envelope. Command groups include cell reads, semantic
  traces, instance export/import, and client block operations. See the
  [pinned command router](https://github.com/Semi-0/lain-runtime-clojure/blob/cd8111b58a012750e0d2f6dea4a608edd383e87c/src/propagators/runtime/session/commands.clj)
  for that lower-level surface.

[runtime-api.clj](../../examples/reference/runtime-api.clj) loads one form
and checks that its multiplication node is present in the semantic graph. It
prints `1` for the graph schema version and `true` for the node check.

```clojure
(require '[propagators.runtime.api :as lain])

(def session (lain/create-session {}))
(lain/load-program session "(+ (* 7 6) 3)")
(def graph (lain/inspect session {:kind :semantic-graph}))

(println (:schema-version graph))
(println (boolean (some #(= "*" (:label %)) (vals (:nodes graph)))))
```

## Inspect operator bindings

Run [inspect-operators.clj](../../examples/reference/inspect-operators.clj)
with the [pinned command above](#run-the-host-examples). It opens the
late-binding project, queries its lexical environment and checks the same
application records as [`(session:undefined)`](../projects.md#find-a-missing-import).
The script prints stable fields so a new application ID on each run
doesn't change the transcript.

```text
time:in :ready
tracer:high-level :ready
visualize :ready
later :unusable
world:current :absent
[{:operator later, :status :waiting-for-operator}]
later :ready
[]
```

To list pending applications from an open project, use
`(lain/inspect session {:kind :unresolved-operators})`. Keep `:location`
and `:application` when you need to distinguish multiple calls. A row can
say `:undefined-operator` when the name cannot be resolved, or
`:waiting-for-operator` when the application still needs an operator value.

To check a particular name even before anyone calls it, the script uses
`env/resolve-binding-id` on the session's current network and environment.
The script labels a missing binding `:absent` and a pending or contradictory
value `:unusable`. A `:ready` value still needs the right type and arity for
your call. In this example, loading a definition for `later` settles the
application. For `world:current`, open a [World project](../world-api.md#lain-source-api).

## Project extensions

Copy the [session extension template](../../templates/session-extension/README.md)
and run `lain run main.lain` inside the copy. Its entry imports a Lain source with
`(load-lain "src/messages.lain")`. The manifest installs the host operator.

```edn
{:extensions [{:id :example/greeting
               :script "greeting.clj"
               :factory example.greeting/bundle}]}
```

The paths in `:sources`, `:script`, and optional `:jars` are relative to the
project directory. The factory supplies an extension `:id` and its bindings.
Host integrations can call `propagators.runtime/install-session-extension!`
with a bundle and a runtime context. Extensions run host code with the
user's permissions. Load scripts and JARs from projects you trust.

## Compiler and infrastructure

[component-apis.clj](../../examples/reference/component-apis.clj) declares
a compiler environment, compiles one form, then uses the infrastructure
to read the resulting cell. It prints `42`.

```clojure
(require '[propagators.compiler.api :as compiler]
         '[propagators.compiler.compiler.basis :as basis]
         '[propagators.compiler.model.env :as env]
         '[propagators.infra.ids :as ids]
         '[propagators.infra.network :as net]
         '[propagators.infra.network-builder :as nb])

(let [environment (ids/new-node-id)
      root (env/declare-root net/empty-net environment (basis/default-bindings))
      compilation (compiler/compile-source "(* 7 6)"
                                           environment
                                           {:net (:net root)
                                            :environment-props (:props root)})
      network (nb/run-propagators (:network compilation)
                                  (:installed-propagator-ids compilation))]
  (println (net/network-cell-strongest network (:result-cell compilation))))
```

The compiler entry points accept an environment and options. `compile-form`
takes a reader form, `compile-program` takes a sequence of forms, and
`compile-source` reads one form from a string. Their result contains the
network, environment, installed propagator IDs, application metadata, result
cell, and diagnostics. See the
[compiler environment API](https://github.com/Semi-0/lain-compiler/blob/2bd421261e317933326c6f62b3de00e549303cdc/doc/compiler-environment-api.md)
and [infrastructure reference](https://github.com/Semi-0/lain-infrastructure/tree/aba1603d7bab7b8953a7a88695a8c33ee0fa4eac/doc).

## Worlds and situations

| Capability | Host functions |
| --- | --- |
| Capture and inspect a world | `capture-world`, `world?`, `observe-world`, `inspect-world`, `world-lineage`. |
| Test and apply actions | `world-tell` builds an action. `world-possible?` checks its input preconditions. `extend-world` applies it to a child world, and `spawn-world` creates a child with the same network. |
| Work with action history | `initial-situation`, `situation?`, `situation-world`, `situation-parent`, `situation-action`, `situation-actions`, `situation-possible?`, and `extend-situation`. |
| Observe, replay, and join | `observe-situation`, `current-situation-observation?`, `replay-situation`, and `join-situations`. |

A world is a settled network checkpoint. Tells in a child preserve its parent's
observations. Runtime boundary effects are rejected during speculative
propagation. Trusted host extension code runs in the embedding process.

[worlds.clj](../../examples/reference/worlds.clj) joins two compatible price
inputs, then checks that replay preserves the resulting observation. It prints
`:pending`, `42`, and `true`.

```clojure
(require '[propagators.runtime :as runtime]
         '[propagators.runtime.api :as lain])

(def session (lain/create-session {}))
(runtime/extend-source!
 session {:source "(define base (let-cell [port] port))

           (define fee (let-cell [port] port))

           (define total (+ base fee))"})

(def world (lain/capture-world session))
(def start (lain/initial-situation world))
(def quote-base (lain/extend-situation start (lain/world-tell 'base 35)))
(def quote-fee (lain/extend-situation start (lain/world-tell 'fee 7)))
(def joined (lain/join-situations start quote-base quote-fee))
(def replayed (lain/replay-situation start (lain/situation-actions joined)))

(println (:status (lain/observe-world world 'total)))
(println (:value (lain/observe-situation joined 'total)))
(println (lain/current-situation-observation?
          replayed (lain/observe-situation joined 'total)))
```

See the pinned [World API guide](https://github.com/Semi-0/lain-runtime-clojure/blob/cd8111b58a012750e0d2f6dea4a608edd383e87c/doc/world-api.md)
for tell types, evidence, replay constraints, and checked join outcomes.


## Extend dependency tracking and cell merge

**Migration for host extensions.** The compiler resolves names through lexical
frame slots. Remove imports of the retired `scope-source` namespace and read
`(net/network-cell-strongest network id)` directly. Apply the projection for
your value type when you need its payload. For example, `dependency/base-value`
reads the payload and `dependency/sources` reads its justification. A layered
procedure can carry a set of evidence in its `:provenance` layer or supply a
procedure that computes that layer. Ordinary user data may contain keys like
`:scope/source` without participating in lexical selection.

A host extension can publish a dependency-tagged value. Create it with
`propagators.infra.datastructures.dependency/dependency-value` and supply
the set of source identities. Use `dependency/base-value` and
`dependency/sources` when you consume it. Compiler primitives built with
`basis/primitive-operator` carry the union of argument dependency tags.
`basis/contextual-primitive-operator` also attaches a source from the
implicit compiler context. Add these operators with the project extension
bundle API above. Dependency tags describe origin. For premise activity
and retraction, see [distributed TMS and TTMS inputs](../data-structures.md#distributed-truth-maintenance).

[Executable host example](../../examples/reference/dependency-merge.clj)

```clojure
(require '[propagators.compiler.compiler.basis :as basis]
         '[propagators.compiler.model.env :as env]
         '[propagators.infra.cells.merge :as merge]
         '[propagators.infra.cells.value :as value]
         '[propagators.infra.datastructures.dependency :as dependency]
         '[propagators.infra.network :as net]
         '[propagators.infra.runner :as runner]
         '[propagators.infra.runner-constructor :as constructor]
         '[propagators.runtime :as runtime]
         '[propagators.runtime.ids :as ids])

(defn add-reading [content reading source]
  (merge/generic-merge content (dependency/dependency-value reading #{source})
                       net/empty-net))

(let [content (-> value/nothing
                  (add-reading 42 :sensor-a)
                  (add-reading 42 :sensor-b))
      current (merge/strongest-value content net/empty-net)]
  (println (dependency/base-value current))
  (println (vec (sort (dependency/sources current))))
  (println (value/contradiction? (add-reading content 43 :sensor-c))))

(let [session (runtime/new-session)
      tagged-reading (basis/primitive-operator
                      (fn [reading]
                        (dependency/dependency-value reading #{:sensor-a})))
      bundle (runtime/extension-bundle
              {:id :example/tagged-reading
               :bindings [['sensor:reading tagged-reading]]
               :effects []})]
  (runtime/install-session-extension! session bundle {:outbox-id (ids/boundary-outbox-id)})
  (let [result (runtime/extend-source! session {:source "(define total (+ (sensor:reading 42) 1))"})
        {:keys [program/net program/env]} @session
        total (env/resolve-binding-id net env 'total)
        reading (net/network-cell-strongest net total)]
    (assert (nil? (:error result)))
    (println (dependency/base-value reading))
    (println (vec (sort (dependency/sources reading))))))

(let [advance (constructor/network-iterator-constructor
               runner/fifo-task-policy
               runner/evaluate-propagator
               runner/evaluate-patches)]
  (println (advance {:network net/empty-net :tasks []}
                    {:done net/network?
                     :fail (fn [error] (throw error))
                     :continue (constantly :more-work)})))
```

Two equal readings merge into one value whose source set contains both
sensors. A different reading produces contradiction. The installed
`sensor:reading` operator supplies an explicit source tag, and the Lain
addition produces `43` while keeping `[:sensor-a]`. `generic-merge` is
the current alias for `cell-merge`. Keep content and its strongest
projection distinct. The pinned implementation dispatches known semantic
kinds and built-in protocols before its fallback. For custom operators,
use existing value constructors to reuse the merge policies
for dependency values, events, behavior, or TTMS.

The iterator constructor composes task policy, propagator evaluation, and
patch evaluation. Its callbacks distinguish a complete network, an error,
and a next state. Use `runner/run-network` for the normal driver. A host
building its own driver can use the constructor to observe transitions
or supply a task policy. Put dependency meaning in the values and merge
policy so it is preserved regardless of the driver.
[Merge implementation](https://github.com/Semi-0/lain-infrastructure/blob/aba1603d7bab7b8953a7a88695a8c33ee0fa4eac/src/propagators/infra/cells/merge.clj) ·
[Runner constructor](https://github.com/Semi-0/lain-infrastructure/blob/aba1603d7bab7b8953a7a88695a8c33ee0fa4eac/src/propagators/infra/runner_constructor.clj)
