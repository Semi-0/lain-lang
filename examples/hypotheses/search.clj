(ns example.hypotheses
  (:require [clojure.java.io :as io]
            [clojure.string :as str]
            [propagators.compiler.compiler.basis :as basis]
            [propagators.runtime.session.extension :as extension]
            [search.adapter :as search]
            [search.model :as model]
            [search.tree :as tree]))

(def model-file (io/file (.getParentFile (io/file *file*)) "model.lain"))

;; The model owns its compiler-2 cell IDs and immutable checkpoint.
(deftype Goal [model id implementations])

(defn- explain [conflicts]
  (str/join
   "\n"
   (for [{:keys [premises requirement result operands]} conflicts]
     (str (str/join ", " (for [[stage label] (sort-by key premises)] (str stage "=" label)))
          " | " requirement " => " (pr-str result)
          (when (seq operands) (str " with " (pr-str operands)))))))

(defn- solve [goal]
  (when-not (instance? Goal goal)
    (throw (ex-info "Expected a goal cell exported by the project model" {})))
  (let [g ^Goal goal
        attached (model/attach (.-model g) (.-id g))
        ready (reduce model/supply attached (.-implementations g))]
    (select-keys (tree/run (:session ready)) [:status :answers :conflicts :tree])))

(defn bundle []
  (let [source (slurp model-file)
        declared (model/declare-model (search/prepare) source)
        goal (Goal. declared (get-in declared [:ports 'goal]) (model/implementations source))]
    (extension/extension-bundle
     {:id :example/hypotheses
      :effects []
      :bindings [['goal goal]
                 ['ddb:describe-conflicts (basis/primitive-operator explain)]
                 ['ddb:solve-model (basis/primitive-operator (memoize solve))]]})))
