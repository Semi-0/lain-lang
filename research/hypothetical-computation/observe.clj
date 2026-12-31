(ns observe
  "Read immutable Worlds and the actual Lain continuation tree, off the timer."
  (:require [lab :as lab]
            [propagators.compiler.lowering.application :as app]
            [propagators.infra.cells.cell :as cell]
            [propagators.infra.datastructures.event :as event]
            [propagators.infra.network :as net]
            [propagators.infra.propagator :as prop]
            [propagators.runtime.ddb.language :as ddb]
            [propagators.runtime.session.continuation :as continuation]
            [propagators.runtime.situation :as sit]
            [propagators.runtime.world :as world]))

(defn named [choices assignment]
  (vec (for [{:keys [cell name]} choices :when (contains? assignment cell)]
         [name (assignment cell)])))

(defn- supports [choices {:keys [versions evidence]}]
  (let [origins (frequencies (map :support/premise evidence))]
    (vec (for [{:keys [name target values]} choices
               label values
               :let [p [target label]]
               :when (origins p)
               v versions :when (= p (:tms/premise v))]
           [name label (:tms/epoch v) (:tms/active? v) (origins p)]))))

(defn- reading [w choices id]
  (let [{:keys [status value] :as o} (world/observe w id)]
    [(if (= status :ready) value status) (supports choices o)]))

(defn observations [w {:keys [checks choices]}]
  ;; All comparison fixtures ask Boolean questions. Reject any other shape
  ;; rather than silently treating a two-ended wire as a predicate.
  (mapv (fn [{:keys [left right expected]}]
          (lab/check (and (true? expected) (nil? right)) "Non-Boolean check" {})
          (reading w choices left))
        checks))

(defn classify [readings]
  (let [values (map first readings)]
    (cond (some #(or (false? %) (= :contradiction %)) values) 'conflict
          (every? true? values) 'answer
          :else 'pending)))

(defn- topology [^propagators.runtime.world.World w]
  (let [n (.-network w)
        entries (vals (net/net-env n))
        apps (app/application-topologies n)
        frames (keep :frame-id apps)]
    (lab/check (= (count frames) (count (set frames))) "Application identity collapsed" {})
    [(count (filter cell/cell? entries)) (count (filter prop/propagator? entries))
     (count apps) (count frames)]))

(defn- shared [^propagators.runtime.world.World parent ^propagators.runtime.world.World child]
  (let [newer (net/net-env (.-network child))
        same (keep (fn [[k v]] (when (identical? v (get newer k)) v))
                   (net/net-env (.-network parent)))]
    [(count (filter cell/cell? same)) (count (filter prop/propagator? same))]))

(defn- branch! [log q parent action child]
  (let [old (world/lineage parent)
        tip (world/lineage child)
        path (get-in @log [:lineage (:id old)])
        choice (nth (:choices q) (count path))
        child-path (conj path (:value action))
        observed (world/inspect child (:goal q))]
    (lab/check (and path (= :tell (:op action)) (= (:cell choice) (:cell action))
                    (identical? old (:parent tip)) (= action (:action tip))
                    (not (get-in @log [:worlds child-path])))
               "Unexpected branch or duplicate expansion" {:path path})
    (swap! log (fn [m]
                 (-> m
                     (assoc-in [:lineage (:id tip)] child-path)
                     (assoc-in [:worlds child-path]
                               {:checks (observations child q)
                                :delta (mapv - (topology child) (topology parent))
                                :shared (shared parent child)
                                :degree (mapv #(count (% observed)) [:node/inputs :node/outputs])}))))))

(defn- audited [evaluate log state q prior]
  (lab/check (nil? (:state @log)) "Multiple evaluations in a stage" {})
  (swap! log assoc :state state :prior prior)
  (let [run continuation/run
        child world/extend]
    (with-redefs [world/extend
                  (fn [w action]
                    (let [result (child w action)]
                      (branch! log q w action result)
                      result))
                  continuation/run
                  (fn [n init]
                    (if-let [s (:situation init)]
                      (let [root (sit/world-of s)]
                        (swap! log assoc :lineage {(:id (world/lineage root)) []}
                               :root (topology root))
                        (let [result (run n init)]
                          (swap! log assoc :tree (:tree result))
                          result))
                      (run n init)))]
      (evaluate state q prior))))

(defn- step [choices prior worlds {:keys [status assignment proof]}]
  (let [path (mapv second (named choices assignment))
        snapshot (worlds path)
        kind (cond
               (= status 'pruned)
               (cond (= 'unreachable (:reason proof)) 'structural
                     (some #{proof} (:nogoods prior)) 'prior-proof
                     :else 'learned)
               snapshot status
               :else 'known)]
    (lab/check (or snapshot (= status 'pruned)
                   (and (= 'answer status) (some #{path} (get-in prior [:report :answers]))))
               "Missing child" {:path path :status status})
    (cond-> (merge {:path path :step kind} snapshot)
      (#{'conflict 'pruned} status) (assoc :on (named choices (:literals proof))))))

(defn- field [n id]
  (let [v (net/network-cell-strongest n id)]
    (when (event/event-projection? v)
      (mapv (juxt event/event-value event/timestamp) (event/projection-facts v)))))

(defn trace! [session text]
  (let [log (atom {:worlds {}})
        eval! ddb/evaluate
        data (with-redefs [ddb/evaluate (partial audited eval! log)]
               (lab/submit! session text))
        {:keys [state prior worlds root tree]} @log
        {:keys [query fields report ports]} data
        choices (:choices query)
        network (:program/net @session)]
    (when data
      (lab/check (and (= (count worlds) (:tells report)) (= (count tree) (count (:tree report)))
                      (empty? (:actions data))
                      (every? #(:open? (world/observe (world/speculative @session) (:cell %))) choices))
                 "Unaccounted child worlds or speculative commitment" {}))
    {:data data :state state
     :record
     {:domain (mapv (juxt :name :values) choices)
      :checks (count (:checks query))
      :root root
      :relation (mapv count (get-in query [:relation :layers]))
      :blocked (vec (sort-by pr-str (map #(named choices (:literals %)) (mapcat val ports))))
      :carried (count (:nogoods prior))
      :offered (vec (get-in prior [:report :answers]))
      :steps (mapv (partial step choices prior worlds) tree)
      :nogoods (mapv #(select-keys % [:literals :observed :expected]) (:nogoods report))
      :fields (when fields (into (sorted-map)
                                 (for [k [:answer :answers :status]]
                                   [k (field network (fields k))])))}}))

(defn replay-all
  "Cartesian control independent of the search continuations. Rebuild every
  complete situation from an untouched parent and read its actual predicates."
  [state {:keys [choices] :as query}]
  (let [root (sit/initial (world/speculative state))
        combine (fn [rows c] (for [row rows v (:values c)] (conj row v)))]
    (mapv (fn [row]
            (let [actions (mapv world/tell (map :cell choices) row)
                  s (sit/replay root actions)
                  obs (observations (sit/world-of s) query)]
              (lab/check (= actions (sit/actions s)) "Replay changed an action" {:path row})
              [row (classify obs) obs]))
          (reduce combine [[]] choices))))
