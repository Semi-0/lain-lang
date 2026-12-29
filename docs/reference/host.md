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
preview_deps='{:deps {io.github.Semi-0/lain-runtime-clojure {:git/url "https://github.com/Semi-0/lain-runtime-clojure.git" :git/sha "fbf92074ac4bf4cde4dff09c5bae51d247621b35"}}}'
clojure -Sdeps "$preview_deps" -M examples/reference/runtime-api.clj
clojure -Sdeps "$preview_deps" -M examples/reference/component-apis.clj
clojure -Sdeps "$preview_deps" -M examples/reference/worlds.clj
```

## Sessions and inspection

- `create-session` creates a host session with the supplied options.
  `load-program` compiles a string containing one Lain form.
  `propagators.runtime/extend-source!` adds source forms to the existing session.
- `open-project` loads a project entry file, its manifest, and the terminal
  libraries. `control!` handles `:pause`, `:resume`, `:assert`, `:retract`,
  `:extend`, and `:status`. Embedded clients that want clock delivery use
  `propagators.runtime/schedule-clock-subscriptions!` and
  `propagators.runtime/stop-clocks!`.
- `inspect` with `{:kind :semantic-graph}` returns schema version, nodes,
  edges, and aliases. The other kinds are `:call-graph` with `:name`,
  `:trace-frame` with `:name` and `:index`, and `:unresolved-operators`.
- `dispatch-command` takes a request map with a keyword `:op`. It returns
  a result or error envelope. Command groups include cell reads, semantic
  traces, instance export/import, and client block operations. See the
  [pinned command router](https://github.com/Semi-0/lain-runtime-clojure/blob/fbf92074ac4bf4cde4dff09c5bae51d247621b35/src/propagators/runtime/session/commands.clj)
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

```clojure
(require '[propagators.runtime.api :as lain])

(def session (lain/create-session {}))
(lain/load-program session "(+ (* 7 6) 3)")
(def graph (lain/inspect session {:kind :semantic-graph}))

(println (:schema-version graph))
(println (boolean (some #(= "*" (:label %)) (vals (:nodes graph)))))
```

## Project extensions

Copy the [session extension template](../../templates/session-extension/README.md)
and run `lain run main.lain` inside the copy. Its manifest adds a Lain source
and a Clojure-backed operator.

```edn
{:sources ["src/messages.lain"]
 :extensions [{:id :example/greeting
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
[compiler environment API](https://github.com/Semi-0/lain-compiler/blob/b35a522fcc900395961d7cd3a928b4c1f081eaf5/doc/compiler-environment-api.md)
and [infrastructure reference](https://github.com/Semi-0/lain-infrastructure/tree/acd9720bcf8b7a9a8fd6824027c8b98299b1e070/doc).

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
 session {:source "(define base) (define fee) (define total (+ base fee))"})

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

See the pinned [World API guide](https://github.com/Semi-0/lain-runtime-clojure/blob/fbf92074ac4bf4cde4dff09c5bae51d247621b35/doc/world-api.md)
for tell types, evidence, replay constraints, and checked join outcomes.
