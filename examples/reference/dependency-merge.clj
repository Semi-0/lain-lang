(require '[propagators.compiler.compiler.basis :as basis]
         '[propagators.compiler.model.env :as env]
         '[propagators.infra.cells.merge :as merge]
         '[propagators.infra.cells.value :as value]
         '[propagators.infra.datastructures.dependency :as dependency]
         '[propagators.infra.datastructures.scope-source :as scope]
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
        reading (scope/unwrap (net/network-cell-strongest net total))]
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
