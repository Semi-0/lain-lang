;; Run from the public checkout with the preview runtime on the classpath.
(require '[propagators.compiler.model.env :as env]
         '[propagators.infra.cells.value :as value]
         '[propagators.infra.network :as net]
         '[propagators.runtime :as runtime]
         '[propagators.runtime.api :as lain]
         '[propagators.runtime.project :as project])

(defn binding-status [session name]
  (let [{:keys [program/net program/env]} @session]
    (if-let [id (env/resolve-binding-id net env name)]
      (if (value/unusable? (net/network-cell-strongest net id)) :unusable :ready)
      :absent)))

(defn pending [session]
  (->> (lain/inspect session {:kind :unresolved-operators})
       (map #(select-keys % [:operator :status]))
       (sort-by (juxt (comp str :operator) :status))
       vec))

(let [session (lain/open-project {})]
  (try
    (runtime/extend-source! session {:source "(define answer (later 41))"})
    (doseq [name '[time:in tracer:high-level visualize later world:current]]
      (prn name (binding-status session name)))
    (prn (pending session))
    (runtime/extend-source! session {:source "(define later (network [value] (+ value 1)))"})
    (prn 'later (binding-status session 'later))
    (prn (pending session))
    (finally (project/close! session))))
