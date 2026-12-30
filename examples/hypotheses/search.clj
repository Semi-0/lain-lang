(ns example.hypotheses
  (:require [clojure.string :as str]
            [propagators.compiler.compiler.basis :as basis]
            [propagators.runtime.session.extension :as extension]
            [search.adapter :as search]))

(defn- explain [{:keys [conflicts]}]
  (str/join
   "\n"
   (for [{:keys [premises requirement result operands]} conflicts]
     (str (str/join ", " (for [[stage label] (sort-by key premises)] (str stage "=" label)))
          " | " requirement " => " (pr-str result)
          (when (seq operands) (str " with " (pr-str operands)))))))

(defn- solver []
  (let [library (delay (search/prepare))
        last-query (atom nil)]
    (fn [& args]
      (when-not (and (<= 1 (count args) 2) (every? vector? args))
        (throw (ex-info "ddb:solve expects a vector of clauses and optional vector of output names" {})))
      ;; Topology inspection may wake the primitive again for the same input.
      ;; A project session retains just its most recent pure query and report.
      (let [[previous report] @last-query
            query (cons 'ddb:solve (map #(list 'quote %) args))]
        (if (= query previous)
          report
          (let [result (select-keys (search/run (search/question @library (pr-str query)))
                                    [:status :answers :conflicts :tells :recoveries :pruned :jumps :resolutions])]
            (reset! last-query [query result])
            result))))))

(defn bundle []
  (extension/extension-bundle
   {:id :example/hypotheses
    :effects []
    :bindings [['ddb:explain (basis/primitive-operator explain)]
               ['ddb:solve (basis/primitive-operator (solver))]]}))
