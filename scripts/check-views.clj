;; Run from examples/ttms with the pinned compiler-2 research environment.
(load-file "../reference/ttms-host.clj")
(let [[n id] (load-example (first *command-line-args*))
      view (net/network-cell-strongest n (id 'dashboard))]
  (assert (= :juxtapose (:view/type view)))
  (assert (= 2 (count (:view/children view)))))
