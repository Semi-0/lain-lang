(ns lab
  "Drive the published Lain program in the same session API as its DDB tests.
  Run single-threaded. The temporary Var bindings implement laboratory controls."
  (:require [clojure.edn :as edn]
            [clojure.java.io :as io]
            [clojure.string :as str]
            [propagators.runtime.ddb.language :as ddb]
            [propagators.runtime.ddb.relations :as relations]
            [propagators.runtime.project :as project]
            [propagators.runtime.session.file-loader :as loader]))

(def modes '[exhaustive chronological ddb upstream])
(def cases (edn/read-string (slurp "../cases.edn")))
(def import-ddb "(load-lain \"lain:ddb\")")

(defn check [condition msg data]
  (when-not condition (throw (ex-info msg data))))

(defn replace-once [s from to]
  (check (and (str/includes? s from)
              (= (str/index-of s from) (str/last-index-of s from)))
         "Expected exactly one occurrence" {:from from})
  (str/replace-first s from to))

(defn stages [{:keys [id file stages]}]
  (let [source (slurp (or file (str id ".lain")))
        body (replace-once source import-ddb "")
        marker #"(?m)^;; --- ([\w-]+)$"
        names (cons 'start (map (comp symbol second) (re-seq marker body)))]
    (check (= names (map first stages)) "Stage mismatch" {:case id :found names})
    (mapv vector stages (str/split body marker))))

;; The stock file is pinned by run.py. Both controls keep the same Lain
;; continuation, child-world propagation, inspections, report and DFS order.
(defn search-source [stock mode]
  (check (some #{mode} modes) "Unknown control" {:mode mode})
  (cond-> stock
    (#{'chronological 'exhaustive} mode)
    (replace-once "'nogoods (data:add (data:get s 'nogoods) (data:get s 'proof))"
                  "'nogoods (data:get s 'nogoods)")
    (= mode 'exhaustive)
    (replace-once "(data:pick (data:get facts 'failed?) ddb:learn
                                   (data:pick complete leaf ddb:descend))"
                  "(data:pick complete
                                   (data:pick (data:get facts 'failed?) ddb:learn leaf)
                                   ddb:descend)")))

(defn- prepare [mode]
  (let [session (project/open-project {})
        stock (slurp (io/resource "propagators/runtime/ddb/search.lain"))
        source (search-source stock mode)
        load! loader/load-source!
        hits (atom 0)]
    (try
      (if (= stock source)
        (load! session import-ddb)
        (with-redefs [loader/load-source!
                      (fn [s text & args]
                        (apply load! s (if (= stock text)
                                         (do (swap! hits inc) source)
                                         text) args))]
          (load! session import-ddb)
          (check (= 1 @hits) "Control installation failed" {:mode mode})))
      (check (get-in @session [:session/extensions :lain/ddb])
             "Missing DDB library" {:mode mode})
      @session
      (finally (project/close! session)))))

(def prepared (memoize prepare))

(defn with-session [mode f]
  (let [output (atom [])
        session (atom (assoc-in (prepared mode) [:runtime/options :console-writer]
                                #(swap! output conj (:value %))))]
    (try
      (if (= 'upstream mode)
        (f session output)
        (with-redefs [relations/describe (constantly nil)] (f session output)))
      (finally (project/close! session)))))

(defn submit! [session text]
  (let [result (project/submit-source! session {:source text :client-id "lab"})]
    (check (not (:error result)) "Input rejected" (:error result))
    (check (empty? (:runtime/errors @session)) "Runtime failure" {})
    (let [data (vals (:ddb/queries @session))]
      (check (<= (count data) 1) "Multiple questions" {})
      (first data))))

(defn paths [report status]
  (mapv #(mapv second (:path %)) (filter #(= status (:status %)) (:tree report))))

(defn verify-result [id [stage status answers pending] {:keys [report query] :as data}]
  (let [found [(or (:status report) 'waiting) (vec (:answers report)) (paths report 'pending)]
        expected [status answers (vec pending)]]
    (check (= expected found) "Unexpected solution"
           {:case id :stage stage :expected expected :found found})
    (when data
      (check (and (:all? query) (nil? (:limit query)) (= answers (paths report 'answer)))
             "Incomplete enumeration" {:case id :stage stage}))))

(defn signature [{:keys [report query]}]
  ;; Compare instrumented, timed and cold runs without process-local IDs.
  (let [shape [(mapv (juxt :name :values) (:choices query))
               (count (:checks query)) (boolean (:relation query))
               (mapv (or report {}) [:status :answers :tree :nogoods :tells :recoveries :pruned])]
        bytes (.getBytes (pr-str shape) "UTF-8")]
    (.formatHex (java.util.HexFormat/of)
                (.digest (java.security.MessageDigest/getInstance "SHA-256") bytes))))

(defn csv! [writer row]
  (.write ^java.io.Writer writer (str (str/join "," row) "\n"))
  (.flush ^java.io.Writer writer))

(defn selected [id]
  (let [items (if id (filterv #(= (:id %) (symbol id)) cases) cases)]
    (check (seq items) "No such case" {:case id})
    items))
