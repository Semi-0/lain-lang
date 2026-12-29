(ns example.greeting
  (:require [propagators.compiler.model.operator-value :as operator]
            [propagators.infra.message :refer [message]]
            [propagators.infra.network :as net]
            [propagators.runtime.session.extension :as extension]))

(defn bundle []
  (extension/extension-bundle
   {:id :example/greeting
    :effects []
    :bindings [['project:greet
                (operator/propagator-operator
                 {:name 'project:greet
                  :activate (fn [network [input] [output] _]
                              (let [label (net/network-cell-strongest network input)]
                                (when (string? label)
                                  [(message output label)])))})]]}))
