;; From examples/hypotheses run clojure -Srepro -M ../reference/triggered-steps.clj
(load-file "../reference/ttms-host.clj")

(let [[n id] (load-example (or (first *command-line-args*) "../guide/ttms-counter.lain"))
      events [[1 3] [2 3] [2 3] [1 3] [3 -2]]
      states (reductions (fn [n [rev v]] (publish-event n (id 'reading) rev v)) n events)
      counts (samples states (id 'counter))
      doubled (samples states (id 'doubled))
      stamps (revisions states (id 'counter))]
  (assert (= [1 7 13 13 13 9] counts))
  (assert (= [2 14 26 26 26 18] doubled))
  (assert (= [7 8 9 9 9 10] stamps))
  (assert (= (support states (id 'counter)) (support states (id 'doubled))))
  (prn 'counter counts)
  (prn 'doubled doubled)
  (prn 'revisions stamps))

(let [[n id] (load-example "../guide/ttms-commands.lain")
      run (fn [events]
            (reductions (fn [n [revision name]]
                          (publish-event n (id 'incoming) revision (net/network-cell-strongest n (id name))))
                        n events))
      states (run '[[1 advance] [2 double-it] [2 double-it]
                    [3 advance] [1 advance] [4 advance]])
      values (samples states (id 'counter))
      stamps (revisions states (id 'counter))]
  (assert (= [1 2 4 4] (samples (run '[[1 double-it] [2 double-it] [2 double-it]]) (id 'counter))))
  (assert (= [1 2 4 4 5 5 6] values))
  (assert (= [0 1 2 2 3 3 4] stamps))
  (assert (apply = (map #(set (keys (net/net-env %))) states)))
  (prn 'commands values)
  (prn 'revisions stamps))
