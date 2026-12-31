(ns example.hypotheses
  (:require [clojure.java.io :as io]
            [clojure.string :as str]
            [propagators.compiler.compiler.basis :as basis]
            [propagators.infra.cells.value :as value]
            [propagators.runtime.session.extension :as extension]
            [search.adapter :as search]
            [search.model :as model]
            [search.tree :as tree]))

(def project-dir (.getParentFile (io/file *file*)))

;; The model owns its compiler-2 cell IDs and immutable checkpoint.
(deftype Goal [session with-branch-limit])

(defn- explain [conflicts]
  (str/join
   "\n"
   (for [{:keys [premises requirement result operands]} conflicts]
     (str (str/join ", " (for [[stage label] (sort-by key premises)] (str stage "=" label)))
          " | " requirement " => " (pr-str result)
          (when (seq operands) (str " with " (pr-str operands)))))))

(defn- solve [goal & budgets]
  (when-not (and (instance? Goal goal) (<= (count budgets) 1))
    (throw (ex-info "Expected a model goal and an optional branch limit" {})))
  (let [g ^Goal goal
        s (if (seq budgets) ((.-with-branch-limit g) (first budgets)) (.-session g))]
    (select-keys (search/run s) [:status :tells :answers :conflicts :tree :nogoods])))

(defn- first-answer [report]
  (if-let [answer (first (:answers report))]
    answer
    value/nothing))

(defn bundle []
  (let [library (search/prepare)
        load-goal (fn [file alias]
                    (let [{:keys [goal session with-branch-limit]}
                          (model/prepare-question library (slurp (io/file project-dir file)))]
                      [(or alias goal) (Goal. session with-branch-limit)]))
        last-result (atom nil)
        cached (fn [& args]
                 (let [[k r] @last-result]
                   (if (= k args) r
                     (let [result (apply solve args)]
                       (reset! last-result [args result])
                       result))))]
    (extension/extension-bundle
     {:id :example/hypotheses
      :effects []
      :bindings [(load-goal "model.lain" nil)
                 (load-goal "choose.lain" 'choice-goal)
                 (load-goal "shared.lain" 'shared-goal)
                 ['ddb:draw-decisions (basis/primitive-operator tree/drawing)]
                 ['ddb:describe-conflicts (basis/primitive-operator explain)]
                 ['ddb:report-field (basis/primitive-operator #(get %1 (keyword %2)))]
                 ['ddb:report-first-answer (basis/primitive-operator first-answer)]
                 ['ddb:solve-model (basis/primitive-operator cached)]]})))
