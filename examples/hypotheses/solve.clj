;; Resolve the pinned research launcher as a file so it can load its Lain siblings.
(require '[clojure.java.io :as io])
(binding [*command-line-args* (or (seq *command-line-args*) ["upstream.lain"])]
  (load-file (.getPath (io/file (io/resource "dev/skills/lain-performance-research/scripts/ddb-default.clj")))))
