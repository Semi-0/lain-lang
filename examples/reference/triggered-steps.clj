;; From examples/hypotheses run clojure -Srepro -M ../reference/triggered-steps.clj
;; One ordered source. Only pure, total scalar transitions are used here.
(require '[propagators.compiler-2.model.env :as env]
         '[propagators.compiler-2.runtime.one-time-network :as once]
         '[propagators.compiler-2.runtime.session.file-loader :as loader]
         '[propagators.core :as core]
         '[propagators.datastructures.layered-value :as datum]
         '[propagators.ids :as ids]
         '[propagators.message :refer [message]]
         '[propagators.network :as net]
         '[propagators.network-builder :as nb]
         '[propagators.stdlib.source-publication :as publication])

(defn publish [network port revision base]
  (let [update (publication/active port revision base)
        [tasks updated] (core/eval-cell port (message port update) network)]
    (nb/run-propagators updated tasks)))

(defn payload [network port]
  (datum/layer-value (net/network-cell-strongest network port) :base))

(defn tick [network environment state input]
  ;; The received callable takes one snapshot, the machine's previous state.
  (let [f (ids/new-node-id)
        step (payload network input)
        temporary (nb/install-cell network f step step)
        result (once/run-flat-gur-once temporary environment f []
                                       (once/strongest-projection) (ids/new-node-id)
                                       (payload network state))
        answer (:value result)]
    (assert (and (:temporary-net-disposed? result) (number? answer)))
    answer))

(let [source (slurp "../guide/steps.lain")
      session (loader/load-session-from-source source)
      {:keys [program/net program/env]} @session
      lookup #(env/resolve-binding-id net env %)
      input (ids/new-node-id)
      state (ids/new-node-id)
      initial (-> net (nb/ensure-cell input) (nb/ensure-cell state)
                  (publish state 0 1))
      deliver-step
      (fn [network [revision name]]
        (let [step (net/network-cell-strongest net (lookup name))
              received (publish network input revision step)]
          (if (= (net/network-cell-strongest network input)
                 (net/network-cell-strongest received input))
            received
            (publish received state revision (tick received env state input)))))
      events '[[1 advance] [2 double-it] [2 double-it]
               [3 advance] [1 advance] [4 advance]]
      checkpoints (reductions deliver-step initial events)
      values (mapv #(payload % state) checkpoints)
      stamps (mapv #(-> (net/network-cell-strongest % state)
                        datum/support-of first :timestamp) checkpoints)]
  ;; Repeat the operation intentionally, then retry the last delivery.
  (let [deliveries '[[1 double-it] [2 double-it] [2 double-it]]]
    (assert (= [1 2 4 4]
               (mapv #(payload % state) (reductions deliver-step initial deliveries)))))
  (assert (= [1 2 4 4 5 5 6] values))
  (assert (= [0 1 2 2 3 3 4] stamps))
  (assert (apply = (map #(set (keys (net/net-env %))) checkpoints)))
  (prn values)
  (prn stamps))
