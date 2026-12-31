;; Run from the selected project. One fresh session per independent example.
(require '[clojure.edn :as edn]
         '[clojure.string :as str]
         '[propagators.runtime.api :as api]
         '[propagators.runtime.project :as project]
         '[propagators.runtime.session.input :as input]
         '[propagators.runtime.world :as world])

(defn- witness [state {:keys [query report]}]
  ;; Enumeration leaves the live root unassigned. Inspect a private copy
  ;; under a real answer, so a missing function in the selected body still fails.
  (if (and (:all? query) (:answer report))
    (input/apply-program-updates
     state (mapv (fn [choice v] (world/tell-update (world/tell (:cell choice) v)))
                 (:choices query) (:answer report)))
    state))

(defn unresolved [live]
  (let [session (atom (reduce witness @live (vals (:ddb/queries @live))))]
    (into (sorted-set) (map #(str (or (:operator %) "<anonymous>")))
          (api/inspect session {:kind :unresolved-operators}))))

;; Project entry declarations must settle before world:current is sampled.
;; Put a unique, short-lived entry beside the manifest, just as lain run does.
(defn open-entry [file]
  (let [entry (java.io.File/createTempFile ".check-docs-" ".lain" (java.io.File. "."))]
    (try
      (spit entry (slurp file))
      (project/open-project {:file entry})
      (finally (.delete entry)))))

(defn check [parts]
  (let [where (str/join ", " (map first parts))]
    (try
      (let [session (open-entry (second (first parts)))]
        (try
          (doseq [[location file] (rest parts)]
            (let [r (project/submit-source! session {:source (slurp file) :client-id location})]
              (when-let [error (:error r)]
                (throw (ex-info (:message error) error)))))
          (let [missing (unresolved session)]
            (when (seq missing)
              (throw (ex-info (str "unresolved operators " (str/join ", " missing)) {}))))
          (finally (project/close! session))))
      (println "terminal" where)
      true
      (catch Exception e
        (println "FAILED" where (ex-message e))
        false))))

(let [results (mapv check (edn/read-string (slurp *in*)))]
  (shutdown-agents)
  (when-not (every? true? results) (System/exit 1)))
