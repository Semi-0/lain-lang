;; Run from the selected project. One fresh session per independent example.
(require '[clojure.edn :as edn]
         '[clojure.string :as str]
         '[propagators.compiler.lowering.application :as app]
         '[propagators.compiler.model.env :as env]
         '[propagators.compiler.model.env.index :as index]
         '[propagators.infra.cells.value :as value]
         '[propagators.infra.network :as net]
         '[propagators.runtime.api :as api]
         '[propagators.runtime.project :as project]
         '[propagators.runtime.session.file-loader :as loader])

(defn unresolved [session]
  (let [n (:program/net @session)
        names (into (env/binding-names n)
                    (for [[[kind _ label] id] (index/runtime-topology n)
                          :when (= kind :binding)]
                      [id label]))
        pending? #(value/unusable? (net/network-cell-strongest n %))]
    (into (sorted-set)
          (concat
           (for [{:keys [operator]} (api/inspect session {:kind :unresolved-operators})]
             (str (or operator "<anonymous>")))
           ;; The terminal scanner visits top-level applications. Include
           ;; realized nested calls and stages passed as arguments to |>.
           (for [{:keys [operator-id argument-ids]} (app/application-topologies n)
                 id (if (= '|> (names operator-id))
                      (cons operator-id (rest argument-ids)) [operator-id])
                 ;; Generated applications can contain unused anonymous
                 ;; ports. Only a lexical name identifies a missing binding.
                 :when (and (names id) (pending? id))]
             (str (names id)))))))

;; Project entry declarations must settle before world:current is sampled.
;; Put a unique, short-lived entry beside the manifest, just as lain run does.
(defn open-entry [file]
  (let [entry (java.io.File/createTempFile ".check-docs-" ".lain" (java.io.File. "."))]
    (try
      (spit entry (slurp file))
      (project/open-project {:file entry})
      (finally (.delete entry)))))

(defn check [[runner parts]]
  (let [where (str/join ", " (map first parts))]
    (try
      (let [entry? (= "entry" runner)
            session (if entry? (open-entry (second (first parts))) (project/open-project {}))]
        (try
          (doseq [[location file] (if entry? (rest parts) parts)]
            (loader/load-source! session (slurp file) {:client-id location}))
          ;; A failed load is a receipt, even when no later call used the file.
          (let [errors (for [{:keys [status receipt]} (vals (:environment/effects @session))
                             :when (= :failed status)]
                         (or (get-in receipt [:diagnostics 0 :message]) "no diagnostic"))]
            (when (seq errors)
              (throw (ex-info (str "environment effect failed " (str/join ", " (sort errors))) {}))))
          (let [missing (unresolved session)]
            (when (seq missing)
              (throw (ex-info (str "unresolved operators " (str/join ", " missing)) {}))))
          (finally (project/close! session))))
      (println runner where)
      true
      (catch Exception e
        (println "FAILED" where (ex-message e))
        false))))

(let [results (mapv check (edn/read-string (slurp *in*)))]
  (shutdown-agents)
  (when-not (every? true? results) (System/exit 1)))
