(ns example.ttms-steps
  (:require [propagators.cells.value :as value]
            [propagators.compiler-2.model.operator-value :as operator]
            [propagators.compiler-2.runtime.session.extension :as extension]
            [propagators.compiler-2.runtime.one-time-network :as once]
            [propagators.datastructures.layered-value :as datum]
            [propagators.datastructures.value-projection :refer [payload]]
            [propagators.experimental.ttms-primitives :as primitives]
            [propagators.ids :as ids]
            [propagators.message :refer [message]]
            [propagators.network :as net]
            [propagators.network-builder :as nb]
            [propagators.propagator :as prop]
            [propagators.stdlib.source-publication :as publication]))

(def init
  (operator/propagator-operator
   {:name 'ttms:init
    :activate
    (fn [network inputs [out] _]
      (when-not (= 2 (count inputs))
        (throw (ex-info "ttms:init expects a value and a revision" {})))
      (let [[base revision] (mapv #(payload (net/network-cell-strongest network %)) inputs)]
        (cond
          (not (value/nothing? (net/network-cell-content network out))) []
          (some value/nothing? [base revision]) []
          (some value/contradiction? [base revision]) [(message out value/contradiction)]
          (not (nat-int? revision))
          (throw (ex-info "ttms:init requires a nonnegative integer revision" {}))
          :else [(message out (publication/active out revision base))])))}))

(defn apply-step [n context step previous event]
  (let [arg (ids/new-node-id)
        temporary (nb/install-cell n arg event event)
        result (once/run-flat-gur-once temporary context step [arg]
                                       (once/strongest-projection) (ids/new-node-id) previous)]
    (payload (:value result))))

(defn scan-step [n context event step state receipt]
  (let [read-port #(net/network-cell-strongest n %)
        sample (read-port event)
        current (read-port state)
        stamp (datum/support-of sample)]
    (cond
      (some value/unusable? [sample current (read-port step)]) []
      (empty? stamp) (throw (ex-info "Expected a TTMS event" {}))
      (= stamp (payload (read-port receipt))) []
      :else
      (let [revision (inc (:timestamp (first (datum/support-of current))))
            answer (apply-step n context step (payload current) (payload sample))]
        (when (value/unusable? answer)
          (throw (ex-info "Step did not produce a value" {})))
        [(message receipt (publication/active receipt revision stamp))
         (message state (publication/active state revision answer))]))))

(def scan
  (operator/operator-closure
   {:name 'ttms:scan
    :application-installer
    (fn [n args receipt context]
      (when-not (= 3 (count args))
        (throw (ex-info "ttms:scan expects an event, step and state" {})))
      ;; A named binding can be a projection. Wire the actual source for writes.
      (let [[event step binding] args
            target (net/network-cell-strongest n binding)
            support (datum/support-of target)
            state (:source (first support))]
        (when-not (and (= 1 (count support)) (ids/node-id? state)
                       (= target (net/network-cell-strongest n state))
                       (some #(= 'ttms:init (prop/prop-name (net/network-env-lookup n %)))
                             (nb/neighbor-propagator-ids n state)))
          (throw (ex-info "Initialize state with ttms:init before wiring ttms:scan" {})))
        (let [activate (fn [_ _ network] (scan-step network context event step state receipt))
              [id installed] ((prop/construct-propagator 'ttms:scan activate
                                                         [event step state receipt] [state receipt])
                              (nb/ensure-cell n receipt))]
          [installed [id] receipt])))}))

(defn primitive-bindings []
  (into (vec (extension/extension-bindings primitives/session-extension))
        [['ttms:init init] ['ttms:scan scan]]))
