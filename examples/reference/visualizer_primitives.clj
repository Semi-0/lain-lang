(ns lain-examples.visualizer-primitives
  (:require [propagators.compiler-2.runtime.session.extension :as session]
            [propagators.experimental.visualization.extension :as views]
            [propagators.experimental.visualization.layered-primitives :as primitives]))

(defn primitive-bindings []
  (into (session/extension-bindings views/extension)
        (session/extension-bindings primitives/session-extension)))
