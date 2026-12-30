(require '[examples.lain.amb.file-premise-session :as session]
         '[propagators.compiler-2.runtime.boundary.effects :as effects])

(let [session (session/declare-composition (slurp "main.lain"))
      settled (effects/drain-environment-effects session)
      [delivery] (vals (:environment/effects settled))
      {:keys [status ready? answer support] :as receipt} (:receipt delivery)]
  (when-not (and (= :completed status) ready?)
    (throw (ex-info "File-premise search did not return an answer" {:receipt receipt})))
  (prn {:status status :choice answer :support-count (count support)}))
