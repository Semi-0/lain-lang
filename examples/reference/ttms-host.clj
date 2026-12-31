;; The Lain files import their own libraries. Only external delivery happens here.
(require '[propagators.compiler-2.model.env :as env]
         '[propagators.compiler-2.runtime.session.file-loader :as loader]
         '[propagators.core :as core]
         '[propagators.datastructures.layered-value :as datum]
         '[propagators.message :refer [message]]
         '[propagators.network :as net]
         '[propagators.network-builder :as nb]
         '[propagators.stdlib.source-publication :as publication])

(defn load-example [file]
  (let [{:keys [session loaded]} (loader/load-server-instance-from-file file)
        {:keys [program/net program/env environment/effects]} @session]
    (when-let [error (:error (:load-result loaded))]
      (throw (ex-info (:message error) {:file file})))
    (doseq [{:keys [status receipt]} (vals effects) :when (= :failed status)]
      (throw (ex-info "Lain import failed" {:file file :diagnostics (:diagnostics receipt)})))
    [net (fn [name]
           (or (env/resolve-binding-id net env name)
               (throw (ex-info "Missing example binding" {:name name :file file}))))]))

(defn publish-event [network input revision base]
  (let [update (publication/active input revision base)
        [tasks updated] (core/eval-cell input (message input update) network)]
    (nb/run-propagators updated tasks)))

(defn samples [states port]
  (mapv #(datum/layer-value (net/network-cell-strongest % port) :base) states))

(defn support [states port]
  (mapv #(datum/support-of (net/network-cell-strongest % port)) states))

(defn revisions [states port]
  (let [evidence (support states port)]
    (assert (every? #(= 1 (count %)) evidence))
    (assert (apply = (map (comp :source first) evidence)))
    ;; The displayed binding and the original source have to agree.
    (let [source (:source (first (first evidence)))]
      (assert (= (samples states port) (samples states source)))
      (assert (= evidence (support states source))))
    (mapv (comp :timestamp first) evidence)))
