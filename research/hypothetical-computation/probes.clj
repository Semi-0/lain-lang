(ns probes
  "Additional controls and characterized alpha.2 limitations. No alternate solver."
  (:require [clojure.java.io :as io]
            [lab :as lab :refer [check]]
            [measure :as measure]
            [observe :as obs]
            [propagators.compiler.model.env :as env]
            [propagators.infra.datastructures.event :as event]
            [propagators.infra.datastructures.compound-object :as obj]
            [propagators.infra.datastructures.tms.core :as tms]
            [propagators.infra.network :as net]
            [propagators.runtime.boundary.effects :as boundary]
            [propagators.runtime.world :as world]))

(defn- parts [id]
  (mapv second (lab/stages (first (lab/selected id)))))

(defn- summarize [{:keys [report]}]
  (select-keys report [:status :answers :tells :recoveries :pruned]))

(defn- lag []
  (lab/with-session
   'upstream
   (fn [s _]
     (doseq [text (parts 'partial)] (lab/submit! s text))
     (let [data (lab/submit! s "(define lag 3)")
           state (:status (world/observe (world/capture s) 'lag))
           pending (lab/paths (:report data) 'pending)]
       (check (= [:contradiction '[[sensor]]] [state pending])
              "Recheck the hidden contradictory input" {})
       {:lag state :downstream-pending pending :search (summarize data)}))))

(defn- stale []
  (lab/with-session
   'upstream
   (fn [s _]
     (let [states (mapv #(:record (obs/trace! s %)) (parts 'clearance))
           fields (mapv :fields states)]
       (check (= '[[[walk] 2]] (:answer (last fields)))
              "Recheck the stale singular answer on this release" {})
       (check (= '[[[] 3]] (:answers (last fields))) "Answers did not clear" {})
       fields))))

(defn- changed-question []
  (lab/with-session
   'upstream
   (fn [s _]
     (doseq [text (parts 'repeated)] (lab/submit! s text))
     (let [{:keys [record data]}
           (obs/trace! s "(require (= (leg 0) 2)) (ddb:close on-time)")]
       (check (and (empty? (:offered record)) (zero? (:carried record))
                   (= 'unsatisfiable (get-in data [:report :status])))
              "Rule change reused an obsolete witness" {})
       (merge (summarize data) (select-keys record [:offered :carried]))))))

(defn- effect [solver]
  (lab/with-session
   'upstream
   (fn [s output]
     (let [staged (atom [])
           child world/extend
           text (str "(define path ((hypo-net 'slow) [n] (+ n 2)))
                      (define path ((hypo-net 'fast) [n] (+ n 1)))
                      (define eta (path 4))
                      (console:out eta)
                      (require (<= eta 6))
                      (define fits (= eta 5))
                      (" solver " fits)")
           data (with-redefs [world/extend
                              (fn [parent action]
                                (let [w (child parent action)
                                      n (.-network ^propagators.runtime.world.World w)
                                      kinds (map :boundary/kind (boundary/outbox-effects n))]
                                  (swap! staged conj [(:value action) (:value (world/observe w 'eta))
                                                      (count (filter #{:terminal/print} kinds))])
                                  w))]
                  (lab/submit! s text))
           delivered @output
           after (lab/submit! s "(require (= eta 6))")]
       (check (= '[[slow 6 1] [fast 5 1]] @staged) "Speculation did not include both effects"
              {:staged @staged})
       (check (= (if (= solver 'ddb:solve) [5] []) delivered)
              "A speculative console effect escaped" {:output delivered})
       (check (= (if (= solver 'ddb:solve) '[[fast]] [])
                 (get-in after [:report :answers])) "Changed commitment behavior" {})
       {:staged @staged :delivered delivered :search (summarize data)
        :after-incompatible-require (summarize after)}))))

(defn- slot-state [^propagators.runtime.world.World w]
  (let [n (.-network w)
        {:keys [cell value status]} (world/observe w 'receipt)
        fields '[minutes energy]
        read-cell #(net/network-cell-strongest n %)]
    {:status status :distributed (tms/distributed-value? (read-cell cell))
     :parents (mapv (fn [k] (mapv read-cell (obj/accessor-parent-ids value k))) fields)
     :via-accessor (mapv #(some-> (obj/existing-slot-cell-id n % cell) read-cell) fields)}))

(defn- example [name]
  (lab/replace-once (slurp (str "../counterexamples/" name ".lain")) lab/import-ddb ""))

(defn- payload [v]
  ;; Inspect the event for the test only. The solver receives the original cell.
  (if (event/event-projection? v)
    (let [events (event/projection-facts v)]
      (check (= 1 (count events)) "Expected one active reading" {})
      (event/event-value (first events)))
    v))

(defn- reading [{:keys [status value]}]
  (if (= :ready status) (payload value) status))

(defn- meter-run [before revisions]
  (lab/with-session
   'upstream
   (fn [s _]
     (let [[start proposals] (parts 'partial)
           first-report (lab/submit! s (str before start proposals
                                            "(define normal (network [n] (+ n lag)))
                                             (define plain (= (normal 5) 7))"))
           scope (:program/env @s)
           ;; Keep the event's source ID available after its value contradicts.
           origin (atom nil)]
       (check (= '[[sensor]] (lab/paths (:report first-report) 'pending))
              "The absent reading should leave the sensor unresolved" {})
       (mapv
        (fn [[source expected]]
          (let [{:keys [data state record]} (obs/trace! s source)
                w (world/capture s)
                lag (world/observe w 'lag)
                _ (when (event/event-projection? (:value lag))
                    (let [id (-> lag :value event/projection-facts first event/source)]
                      (check (= id (or @origin id)) "Input source changed" {})
                      (reset! origin id)))
                source-cell (if @origin (world/observe w @origin) lag)
                visible? (= (:cell lag) (env/resolve-binding-id (:program/net @s) scope 'lag))
                replay (obs/replay-all state (:query data))
                result (ffirst (:checks (second (:steps record))))
                summary [(reading source-cell) (reading lag) visible?
                         (reading (world/observe w 'plain)) result]]
            (check (= expected summary) "Input, lexical scope or predicate changed"
                   {:source source :expected expected :found summary})
            (check (and (= 3 (count replay) (get-in data [:report :tells]))
                        (= (mapv (juxt first second) replay)
                           (mapv (juxt :path :step) (:steps record)))
                        (= (if (true? result) '[[fixed] [sensor]] '[[fixed]])
                           (get-in data [:report :answers]))
                        (= (if (false? result) '[[[estimate sensor]] [[estimate slow]]]
                               '[[[estimate slow]]])
                           (mapv :literals (:nogoods record)))
                        (zero? (:carried record)))
                   "Obsolete answer or invalid proof on revision" {:source source})
            {:input source :readings summary :direct (= (:cell lag) (:cell source-cell))
             :report (summarize data) :nogoods (mapv :literals (:nogoods record))}))
        revisions)))))

(defn- revisions []
  (let [library "(load-lain \"lain:ttms\")"
        initial "(define lag (ttms:init 2 1))"
        yes [2 2 true true true]
        unseen [2 2 false :pending :pending]
        change (fn [setup last-reading]
                 [[setup yes]
                  ["(ttms:send lag 2 3)" [3 3 true false false]]
                  ["(ttms:send lag 3 2)" yes]
                  ["(ttms:send lag 0 4)" yes]
                  ["(ttms:send lag 1 4)" last-reading]])
        port "(define lag (let-cell [port] port))"
        direct [:contradiction :contradiction true true :pending]
        linked [:contradiction 2 true true true]]
    {:premise (meter-run "" [[(str port " (premise-input 2 'meter 1 lag)") yes]
                             ["(premise-retract 'meter 2 lag)" [:stale :stale true :stale :pending]]
                             ["(premise-believe 'meter 3 lag)" yes]])
     :early-import (meter-run library (change initial linked))
     :late-import (meter-run "" [[(str library " " initial) unseen]])
     :late-scalar (meter-run "" [[(str library " (define lag 2)") unseen]])
     :direct (meter-run (str library " " port) (change "(ttms:send lag 1 2)" direct))
     :reserved (meter-run port (change (str library " (ttms:send lag 1 2)") direct))}))

(defn- temporal-clearance []
  (let [source (example "temporal-clearance")
        run (fn [text]
              (lab/with-session
               'upstream
               (fn [s output]
                 (let [{:keys [record data]} (obs/trace! s text)
                       gate (ffirst (:checks (first (:steps record))))]
                   (check (and (some true? @output) (true? (payload gate)))
                          "Clearance was not true" {})
                   [(if (event/event-projection? gate) :event :scalar)
                    (summarize data) (mapv :literals (:nogoods record))]))))
        event-case (run source)
        scalar-case (run (lab/replace-once source "(ttms:init true 1)" "true"))]
    (check (and (= :event (first event-case)) (= :scalar (first scalar-case))
                (= 'unsatisfiable (:status (second event-case)))
                (= '[[[travel walk]] [[travel rail]]] (last event-case))
                (= '[[walk]] (:answers (second scalar-case))))
           "Recheck the comparison of a versioned Boolean with true" {})
    [event-case scalar-case]))

(defn- compound []
  (let [ordinary
        (lab/with-session
         'upstream
         (fn [s output]
           (lab/submit! s "(define route (network [n] (struct 'minutes (+ n 1) 'energy 3)))
                           (define receipt (route 4))
                           (console:out ((slot 'minutes) receipt))
                           (console:out ((slot 'energy) receipt))")
           (check (= [3 5] (sort @output)) "Ordinary projection failed" {})
           (slot-state (world/capture s))))
        candidates
        (lab/with-session
         'upstream
         (fn [s _]
           (let [{:keys [state data]} (obs/trace! s (first (parts 'receipt)))
                 choice (first (get-in data [:query :choices]))
                 root (world/speculative state)]
             (mapv (fn [label]
                     [label (slot-state (world/extend root (world/tell (:cell choice) label)))])
                   (:values choice)))))
        inside
        (lab/with-session
         'upstream
         (fn [s _]
           (summarize (lab/submit! s (example "check-inside")))))]
    (check (and (= [5 3] (:via-accessor ordinary))
                (= [[[5] [3]] [[7] [1]] [[4] [4]]] (mapv (comp :parents second) candidates))
                (every? #(= [nil nil] (:via-accessor (second %))) candidates)
                (= '[[relay]] (:answers inside)))
           "Recheck the compound result boundary" {})
    {:ordinary ordinary :hypothetical candidates :inside inside}))

(defn- returned-list []
  (let [source (example "recursive-list")
        ordinary (str (lab/replace-once source "((hypo-net 'increment)" "(network")
                      "(console:out (car ys)) (console:out (car (cdr ys)))")
        values (lab/with-session 'upstream
                 (fn [s output]
                   (lab/submit! s ordinary)
                   (vec (sort (filter number? @output)))))
        error (lab/with-session 'upstream
                (fn [s _]
                  (try (lab/submit! s source) nil
                       (catch clojure.lang.ExceptionInfo e (ex-message e)))))]
    (check (and (= [3 5] values) (= "Output interface has a non-list tail" error))
           "Recheck list-valued hypothetical calls" {:values values :error error})
    {:ordinary values :hypothetical error}))

(defn- returned-policy []
  (let [factory "(define policy (network [path] (network [t] (path (path t)))))"
        fixed (lab/with-session
               'upstream
               (fn [s output]
                 (lab/submit! s (str factory " (define route (network [t] (+ t 1)))
                                    (define service (policy route))
                                    (console:out (service 2)) (console:out (service 3))"))
                 (vec (sort @output))))
        inner (lab/with-session
               'upstream
               (fn [s _]
                 (summarize
                  (lab/submit! s (str factory " (define route ((hypo-net 'hop) [t] (+ t 1)))
                                       (define route ((hypo-net 'bypass) [t] (* t 2)))
                                       (define service (policy (ddb:choice route)))
                                       (ddb:solve-all (= (service 2) 4))")))))
        outer (lab/with-session
               'upstream
               (fn [s _]
                 (let [data (lab/submit! s (example "returned-policy"))]
                   (assoc (summarize data) :pending (lab/paths (:report data) 'pending)))))]
    (check (and (= [4 5] fixed) (= '[[hop]] (:answers inner))
                (= '[[once] [twice]] (:pending outer)))
           "Recheck returned callables" {})
    {:ordinary fixed :hypothetical-argument inner :hypothetical-factory outer}))

(defn- inherited []
  ;; Two sibling situations differ only in the motor action. Check the
  ;; actual cells in the persistent network, not just equality of their IDs.
  (lab/with-session
   'upstream
   (fn [s _]
     (let [{:keys [data state]} (obs/trace! s (first (parts 'delivery)))
           q (:query data)
           [a b c] (map :cell (:choices q))
           parent (-> (world/speculative state)
                      (world/extend (world/tell a 'tunnel))
                      (world/extend (world/tell b 'compact)))
           siblings (mapv #(world/extend parent (world/tell c %)) '[eco boost])
           read-cell (fn [^propagators.runtime.world.World w name]
                       (net/network-env-lookup (.-network w) (:cell (world/observe w name))))
           shared (mapv (fn [k] (every? #(identical? (read-cell parent k) (read-cell % k)) siblings))
                        '[journey decoding])
           values (fn [w] (mapv #(:value (world/observe w %)) '[journey decoding minutes]))
           outcomes (mapv #(obs/classify (obs/observations % q)) siblings)]
       (check (and (= [true true] shared)
                   (= :pending (:status (world/observe parent 'minutes)))
                   (= '[[7 4 7] [7 4 5]] (mapv values siblings))
                   (= '[conflict answer] outcomes))
              "Sibling revision changed an unaffected cell" {:shared shared :outcomes outcomes})
       {:same-cells shared :values (mapv values siblings) :outcomes outcomes}))))

(defn- arrival [order]
  (lab/with-session
   'upstream
   (fn [s _]
     (let [[start _ delay cy budget] (parts 'collaboration)
           _ (lab/submit! s start)
           sources (concat (map #(str "(load-lain \"agents/" % ".lain\")") order)
                           [delay cy budget])
           run (fn [source]
                 (let [data (lab/submit! s source)]
                   (assoc (summarize data) :pending (lab/paths (:report data) 'pending))))]
       (mapv run sources)))))

(defn- collaboration []
  (let [a (arrival '[ada bo])
        b (arrival '[bo ada])
        compare-as-sets #(mapv (fn [stage] [(:status stage) (set (:answers stage))
                                            (set (:pending stage))]) (rest %))]
    (check (and (= (compare-as-sets a) (compare-as-sets b))
                (= '[[walk connect]] (:answers (last a))))
           "Delivery order changed the solution set" {})
    {:ada-first a :bo-first b}))

(defn- growth! [out]
  ;; Price one tell on a settled, unassigned root. Never time the observer.
  (with-open [writer (io/writer (io/file out "growth.csv"))]
    (lab/csv! writer '[hops hypothesis frames cells propagators applications
                       evidence_sources round ns cpu_ns bytes])
    (doseq [n [0 1 3 6 12 24]]
      (lab/with-session
       'upstream
       (fn [s _]
         (let [source (lab/replace-once (first (parts 'recursive))
                                        "(define hops 3)" (str "(define hops " n ")"))
               {:keys [record state data]} (obs/trace! s source)
               query (:query data)
               cell (get-in query [:choices 0 :cell])
               root (world/speculative state)
               expected (cond-> '[[walk] [flat]]
                          (zero? n) (conj '[over])
                          (= 3 n) (conj '[fare]))]
           (check (= expected (get-in data [:report :answers])) "Depth changed solutions" {:n n})
           (doseq [round (range 6)
                   {:keys [path delta checks]} (if (even? round) (:steps record) (reverse (:steps record)))]
             (let [label (first path)
                   [cells props apps frames] delta
                   sources (-> checks first second first last)
                   action (world/tell cell label)
                   [child stats] (measure/sample #(world/extend root action))]
               (check (and (= checks (obs/observations child query))
                           (= frames sources (if (#{'walk 'over} label) (inc n) 1)))
                      "Recursive support or frame mismatch" {:n n :label label :observed checks})
               (lab/csv! writer (concat [n label frames cells props apps sources round] stats))))))))))

(defn -main [out]
  (growth! out)
  (with-open [writer (io/writer (io/file out "probes.edn"))]
    (doseq [[k test] [[:lag lag] [:stale stale] [:changed changed-question]
                      [:enumeration #(effect 'ddb:solve-all)] [:commit #(effect 'ddb:solve)]
                      [:compound compound] [:returned-list returned-list]
                      [:returned-policy returned-policy] [:inherited inherited]
                      [:collaboration collaboration]
                      [:revisions revisions] [:temporal-clearance temporal-clearance]]]
      (println "Checking" k) (flush)
      (let [result (test)]
        (binding [*out* writer] (prn [k result]) (flush)))))
  (shutdown-agents))
