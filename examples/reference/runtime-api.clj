(require '[propagators.runtime.api :as lain])

(def session (lain/create-session {}))
(lain/load-program session "(+ (* 7 6) 3)")
(def graph (lain/inspect session {:kind :semantic-graph}))

(println (:schema-version graph))
(println (boolean (some #(= "*" (:label %)) (vals (:nodes graph)))))
