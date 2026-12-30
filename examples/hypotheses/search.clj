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
(deftype Goal [session])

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
  (select-keys (search/run (.-session ^Goal goal)) [:status :answers :conflicts :tree :nogoods]))

(defn bundle []
  (let [{:keys [goal session]} (model/prepare-question (search/prepare) (slurp model-file))]
    (extension/extension-bundle
     {:id :example/hypotheses
      :effects []
      :bindings [[goal (Goal. session)]
                 ['ddb:draw-decisions (basis/primitive-operator tree/drawing)]
                 ['ddb:describe-conflicts (basis/primitive-operator explain)]
                 ['ddb:solve-model (basis/primitive-operator (memoize solve))]]})))
