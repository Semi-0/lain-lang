(ns verify
  "Audit every decision and every exclusion against complete World replays."
  (:require [clojure.java.io :as io]
            [lab :as lab :refer [check]]
            [observe :as obs]))

(def prunes '#{structural learned prior-proof})

(defn- covers? [domain row literals]
  (let [assignment (zipmap (map first domain) row)]
    (every? (fn [[k v]] (= (assignment k) v)) literals)))

(defn- prefix? [prefix path]
  (= prefix (vec (take (count prefix) path))))

(defn- verify-tree [{:keys [domain steps blocked nogoods carried fields]} oracle report mode]
  (let [children (filter :checks steps)
        leaves (remove #(= 'visit (:step %)) steps)
        failure? #(or (= 'conflict %) (prunes %))
        complete (count domain)]
    (check (= (mapv :path steps) (mapv #(mapv second (:path %)) (:tree report)))
           "Trace and published tree differ" {})
    (check (= (count children) (:tells report)) "Child count" {})
    (check (= (count (filter #(prunes (:step %)) leaves)) (:pruned report)) "Prune count" {})
    (check (= (count (filter #(= 'conflict (:step %)) leaves)) (:recoveries report))
           "Recovery count" {})
    (check (= (count nogoods) (if (#{'ddb 'upstream} mode)
                                (+ carried (:recoveries report)) 0)) "Learned count" {})
    (check (and (= (:answers report) (ffirst (:answers fields)))
                (= (:status report) (ffirst (:status fields))))
           "Published answer set or status diverged" {:fields fields})
    (when (= mode 'exhaustive)
      (check (= (mapv :path leaves) (mapv first oracle)) "Incomplete exhaustive control" {}))
    (doseq [[row result checks] oracle]
      (let [[leaf & others] (filter #(prefix? (:path %) row) leaves)
            {:keys [path step]} leaf]
        (check (and leaf (empty? others)) "Missing or overlapping branch" {:row row})
        (check (if (failure? step) (= result 'conflict)
                   (and (= row path) (= result (if (= step 'known) 'answer step))))
               "Unsound search outcome" {:row row :replay result :leaf leaf})
        (when (and (= path row) (:checks leaf))
          (check (= checks (:checks leaf)) "Different evidence on replay" {:row row}))))
    (doseq [literals (concat (map :literals nogoods) blocked (keep :on leaves))]
      ;; A proof must hold for *all* completions, including choices that
      ;; precede the failure in the search order but don't occur in the proof.
      (let [matches (filter #(covers? domain (first %) literals) oracle)]
        (check (and (seq literals) (seq matches) (every? #(= 'conflict (second %)) matches))
               "Unsound exclusion" {:proof literals :completions matches})))
    (doseq [{:keys [path step checks on]} steps]
      (when checks
        (when (= complete (count path))
          (check (= step (obs/classify checks)) "Misclassified leaf" {:path path}))
        (when (= 'conflict step)
          (check (= 'conflict (obs/classify checks)) "Premature failure" {:path path})))
      (when (= step 'conflict)
        (let [[_ evidence] (first (filter #(= 'conflict (obs/classify [%])) checks))
              literals (mapv #(subvec % 0 2) evidence)
              prefix (mapv vector (map first domain) path)]
          (check (= on (if (seq literals) literals prefix))
                 "Conflict lost support or did not fall back to its prefix" {:path path :on on})))
      (when on
        (check (covers? domain path on) "Proof is unrelated to path" {:path path :proof on})))))

(defn- specific [id stage mode {:keys [carried offered steps relation nogoods]}]
  (check (= (boolean (seq relation))
            (boolean (and (= 'upstream mode) (#{'arithmetic 'repeated} id))))
         "Unexpected structural coverage" {:case id :stage stage :mode mode})
  (when (#{'ddb 'upstream} mode)
    (case [id stage]
      [partial proposals]
      (check (= '[[[estimate slow]]] (mapv :literals nogoods)) "Pending hypothesis rejected" {})
      [recursive start]
      (do (check (= '[[cost over]] (:literals (first nogoods))) "Lost recursive support" {})
          (check (= [4 1 4 1] (mapv #(last (:delta %)) steps)) "Unexpected recursive frames" {}))
      [manifest tail]
      (check (= '[load units 1 true 3] (-> steps second :checks first second first))
             "Lost support from the two input records or recursive base case" {})
      [delivery start]
      (check (some #(and (= 'learned (:step %)) (= '[[route tunnel] [motor eco]] (:on %))) steps)
             "Unrelated unpack choice leaked into the proof" {})
      [nested retry]
      (check (some #(and (= 'learned (:step %)) (= '[[route relay] [policy retry]] (:on %))) steps)
             "Unused motor choice leaked into the proof" {})
      [clearance conflict]
      (check (every? #(= :contradiction (ffirst (:checks %))) steps)
             "Direct contradictory observation lost" {})
      nil))
  (if (and (= mode 'upstream) (= [id stage] '[repeated append]))
    (check (and (= carried 2) (= offered '[[one two]])
                (= 2 (count (filter #(= 'prior-proof (:step %)) steps)))
                (= 1 (count (filter #(= 'known (:step %)) steps))))
           "Lost verified cross-stage reuse" {})
    (check (and (zero? carried) (empty? offered)) "Unexpected cross-stage reuse" {})))

(def columns
  '[case stage mode status combinations checks worlds full_worlds answers pending
    rejected_tuples conflicts contradiction_worlds learned carried prior_hits known_answers
    learned_hits structural_hits early_conflicts returns failure_returns backjumps
    rebuilt_prefixes relation_rows signature])

(defn- jumps [domain steps]
  ;; Returning through exhausted frames is ordinary DFS. A jump bypasses
  ;; a frame which still has a sibling available in the declared order.
  (count
   (for [[a b] (partition 2 1 steps)
         :when (not= 'visit (:step a))
         :let [path (:path a)
               common (count (take-while true? (map = path (:path b))))
               deeper (drop (inc common) (map vector path domain))]
         :when (some (fn [[v [_ alternatives]]] (not= v (last alternatives))) deeper)]
     true)))

(defn- metrics [id stage mode data {:keys [steps domain carried relation]} oracle previous]
  (let [report (:report data)
        counts (frequencies (map :step steps))
        children (filter :checks steps)
        previous-paths (set (map :path (filter :checks (:steps previous))))
        full? #(= (count domain) (count (:path %)))
        ;; A return needs a next proposal. Finishing the search isn't a retry.
        returns (remove #(= 'visit (:step %)) (butlast steps))
        failed? #(or (= 'conflict (:step %)) (prunes (:step %)))]
    [id stage mode (or (:status report) 'waiting) (count oracle) (count (get-in data [:query :checks]))
     (count children) (count (filter full? children)) (count (:answers report)) (get counts 'pending 0)
     (count (filter #(= 'conflict (second %)) oracle)) (get counts 'conflict 0)
     (count (filter #(some (fn [[v]] (= v :contradiction)) (:checks %)) children))
     (- (count (:nogoods report)) carried) carried (get counts 'prior-proof 0) (get counts 'known 0)
     (get counts 'learned 0) (get counts 'structural 0)
     (count (filter #(and (= 'conflict (:step %)) (not (full? %))) children))
     (count returns) (count (filter failed? returns)) (jumps domain steps)
     (count (filter #(previous-paths (:path %)) children))
     (reduce + 0 relation) (lab/signature data)]))

(defn- audit [writer trace mode {:keys [id] :as fixture}]
  (lab/with-session
   mode
   (fn [s _]
     (loop [remaining (lab/stages fixture) previous nil results []]
       (if-let [[[stage :as expected] text] (first remaining)]
         (let [{:keys [data record state]} (obs/trace! s text)
               oracle (when data (obs/replay-all state (:query data)))]
           (lab/verify-result id expected data)
           (when data
             (verify-tree record oracle (:report data) mode)
             (specific id stage mode record))
           (lab/csv! writer (metrics id stage mode data record oracle previous))
           (binding [*out* trace]
             (when (or previous (not= mode 'exhaustive)) (println))
             (prn [mode stage (dissoc record :steps)])
             (doseq [step (:steps record)] (prn step))
             (when (= mode 'exhaustive) (prn ['replay oracle])))
           (recur (next remaining) record
                  (conj results [(:domain record) (:checks record) oracle])))
         results)))))

(defn -main [out & [id]]
  (with-open [writer (io/writer (io/file out "search.csv"))]
    (lab/csv! writer columns)
    (doseq [fixture (lab/selected id)]
      (with-open [trace (io/writer (io/file out (str (:id fixture) ".edn")))]
        (let [results (mapv (fn [mode]
                              (println "Auditing" (:id fixture) mode) (flush)
                              (audit writer trace mode fixture)) lab/modes)]
          (check (apply = results) "Non-equivalent questions or replay evidence"
                 {:case (:id fixture)})))))
  (shutdown-agents))
