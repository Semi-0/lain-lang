(ns example.reflection
  (:require [propagators.compiler.lowering.one-time-network :as inspection]
            [propagators.runtime.session.extension :as extension]))

(defn bundle []
  (extension/extension-bundle
   {:id :example/reflection
    :bindings (inspection/trace-environment)
    :effects []}))
