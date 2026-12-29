(require '[propagators.compiler.api :as compiler]
         '[propagators.compiler.compiler.basis :as basis]
         '[propagators.compiler.model.env :as env]
         '[propagators.infra.ids :as ids]
         '[propagators.infra.network :as net]
         '[propagators.infra.network-builder :as nb])

(let [environment (ids/new-node-id)
      root (env/declare-root net/empty-net environment (basis/default-bindings))
      compilation (compiler/compile-source "(* 7 6)"
                                           environment
                                           {:net (:net root)
                                            :environment-props (:props root)})
      network (nb/run-propagators (:network compilation)
                                  (:installed-propagator-ids compilation))]
  (println (net/network-cell-strongest network (:result-cell compilation))))
