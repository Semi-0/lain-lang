(require '[propagators.runtime :as runtime]
         '[propagators.runtime.api :as lain])

(def session (lain/create-session {}))
(runtime/extend-source!
 session {:source "(define base (let-cell [port] port))

           (define fee (let-cell [port] port))

           (define total (+ base fee))"})

(def world (lain/capture-world session))
(def start (lain/initial-situation world))
(def quote-base (lain/extend-situation start (lain/world-tell 'base 35)))
(def quote-fee (lain/extend-situation start (lain/world-tell 'fee 7)))
(def joined (lain/join-situations start quote-base quote-fee))
(def replayed (lain/replay-situation start (lain/situation-actions joined)))

(println (:status (lain/observe-world world 'total)))
(println (:value (lain/observe-situation joined 'total)))
(println (lain/current-situation-observation?
          replayed (lain/observe-situation joined 'total)))
