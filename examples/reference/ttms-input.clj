;; Run from examples/hypotheses with its pinned research dependencies.
(require '[propagators.compiler-2.compiler.basis :as basis]
         '[propagators.compiler-2.cps-core :as compiler]
         '[propagators.compiler-2.language.parser :as parser]
         '[propagators.compiler-2.model.env :as env]
         '[propagators.compiler-2.runtime.session.extension :as extension]
         '[propagators.core :as core]
         '[propagators.datastructures.layered-value :as datum]
         '[propagators.datastructures.support-collection :as collection]
         '[propagators.experimental.ttms-primitives :as primitives]
         '[propagators.ids :as ids]
         '[propagators.message :refer [message]]
         '[propagators.network :as net]
         '[propagators.network-builder :as nb])

(defn publish [network id timestamp value]
  (let [support #{{:source id :timestamp timestamp :premises-status :active}}
        update (collection/content {:base value :support support})
        [tasks next-net] (core/eval-cell id (message id update) network)]
    (nb/run-propagators next-net tasks)))

(def a (ids/new-node-id))
(def b (ids/new-node-id))

(def initial
  (-> (nb/install-cells [a b])
      (publish a 1 2)
      (publish b 1 5)))

(defn run-example [source]
  (let [bindings (into (vec (basis/default-bindings))
                       (concat (extension/extension-bindings primitives/session-extension)
                               [['a (env/cell-binding a)] ['b (env/cell-binding b)]]))
        program (compiler/compile-expr-with-bindings
                 (parser/parse-string source) bindings {:net initial})
        start (nb/run-propagators (:net program) (:props program))
        states (reductions (fn [n update] (apply publish n update)) start
                           [[a 2 8] [b 2 8] [b 3 9] [b 4 7] [a 3 3]])]
    (mapv #(datum/layer-value (net/network-cell-strongest % (:cell program)) :base)
          states)))

(prn (run-example "(if (< a b) b a)"))
(prn (run-example "(cond [(< a b) 10 (= a b) 15 else 20])"))
