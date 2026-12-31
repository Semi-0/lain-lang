;; From examples/hypotheses run clojure -Srepro -M ../reference/ttms-input.clj
(load-file "../reference/ttms-host.clj")

(let [[n id] (load-example (or (first *command-line-args*) "../guide/ttms-input.lain"))
      source #(-> (net/network-cell-strongest n (id %)) datum/support-of first :source)
      a (source 'a)
      b (source 'b)
      events [[a 2 8] [b 2 8] [b 3 9] [b 4 7] [a 3 3]]
      states (reductions (fn [n update] (apply publish-event n update)) n events)
      largest (samples states (id 'largest))
      band (samples states (id 'band))]
  (assert (and a b (not= a b)))
  (assert (= [5 8 8 9 8 7] largest))
  (assert (= [10 20 15 10 20 10] band))
  (prn largest)
  (prn band))
