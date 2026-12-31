(ns measure
  "No topology probes here. Count the synchronous caller, including every stage."
  (:require [clojure.java.io :as io]
            [lab :as lab]
            [propagators.runtime.ddb.language :as ddb])
  (:import [java.lang.management ManagementFactory]
           [com.sun.management ThreadMXBean]))

(def ^ThreadMXBean counters (ManagementFactory/getThreadMXBean))
(def tid (.getId (Thread/currentThread)))

(defn sample [f]
  (let [bytes (.getThreadAllocatedBytes counters tid)
        cpu (.getCurrentThreadCpuTime counters)
        t (System/nanoTime)
        result (f)
        ns (- (System/nanoTime) t)
        cpu-ns (- (.getCurrentThreadCpuTime counters) cpu)
        allocated (- (.getThreadAllocatedBytes counters tid) bytes)]
    [result [ns cpu-ns allocated]]))

(defn- trial! [writer round position mode {:keys [id] :as fixture}]
  (lab/with-session
   mode
   (fn [session _]
     (doseq [[expected text] (lab/stages fixture)]
       (let [calls (atom [])
             evaluate ddb/evaluate
             [data total]
             (with-redefs [ddb/evaluate
                           (fn [s q prior]
                             (let [[result stats] (sample #(evaluate s q prior))]
                               (swap! calls conj stats)
                               result))]
               (sample #(lab/submit! session text)))]
         (lab/verify-result id expected data)
         (lab/check (= (if data 1 0) (count @calls)) "Unexpected evaluation count"
                    {:fixture id :stage (first expected)})
         (lab/csv! writer (concat [round position mode id (first expected)]
                                  total (or (first @calls) [0 0 0]) [(lab/signature data)])))))))

(defn -main [file order rounds & [id only-mode]]
  (lab/check (and (.isThreadAllocatedMemoryEnabled counters) (.isThreadCpuTimeEnabled counters))
             "JVM counters unavailable" {})
  (let [fixtures (lab/selected id)
        modes (if only-mode [(symbol only-mode)] lab/modes)]
    (with-open [writer (io/writer file)]
      (lab/csv! writer '[round position mode case stage ns cpu_ns bytes
                         search_ns search_cpu_ns search_bytes signature])
      ;; Round zero exercises every case and control before measurement.
      (doseq [r (range (inc (parse-long rounds)))
              fixture fixtures
              :let [reverse? (= (even? r) (= "reverse" order))]
              [i mode] (map-indexed vector (if reverse? (reverse modes) modes))]
        (trial! writer r i mode fixture)
        (println r mode (:id fixture)) (flush))))
  (shutdown-agents))
