# Lain · TTMS research preview

Expect bugs and inconsistencies. This source project explores how a new
observation can change the state of a running network. It runs separately
from the Lain terminal installer.

## Run both experiments

Use Java 21, Git and Clojure CLI. The first run downloads pinned research
code and its dependencies. The Lain library loads trusted Clojure code with
your user permissions. Review the files before running them.

From the public checkout or the root of the extracted companion, run

```bash
cd examples/ttms
clojure -Srepro -M:counter
clojure -Srepro -M:inputs
```

The counter starts at 1. A reading of 3 adds 6. Another reading of 3 at
a new revision adds 6 again. A retry and an older observation leave the
counter alone. A final reading of −2 subtracts 4. The last two lines
show the same mechanism receiving callable networks as messages.

```text
counter [1 7 13 13 13 9]
doubled [2 14 26 26 26 18]
revisions [7 8 9 9 9 10]
commands [1 2 4 4 5 5 6]
revisions [0 1 2 2 3 3 4]
```

The second command checks how two changing inputs affect `if` and `cond`.

```text
[5 8 8 9 8 7]
[10 20 15 10 20 10]
```

## Read the source

From the same directory, open `../guide/ttms-counter.lain`,
`../guide/ttms-commands.lain` and `../guide/ttms-input.lain`.
Each imports `../guide/ttms.lain`, which loads `../reference/ttms-steps.clj`.
The drivers in `../reference` supply test events and check results. Relative
imports use the working directory. Keep the directory layout intact.

Use one ordered event source and one writer per counter. The state records
its current revision. The experiment does not undo prior steps on retraction
or buffer events that arrive faster than the network settles.

[Report a problem](https://github.com/Semi-0/lain/issues) with the command,
observed result, Java version and the commit in the archive's `BUILD-INFO`.
