# World API and situation calculus

A World captures a program's network and lexical environment. Applying an
action creates a child that can settle independently. An observation can
report a value, a pending or contradictory cell, and evidence supporting the
result. A situation pairs a world with the action and parent that produced it.

With the installed preview, use `(load-lain "lain:world")` in your file
or at the `lain` prompt. The [bundled rewrite](install.md#run-a-bundled-example)
prints `[11 8 10]` from any directory. From a checkout of this repository,
run `lain run examples/worlds/rewrite.lain </dev/null` for the
[version with a graph](#evaluate-a-candidate-definition). The graph and
the answer can arrive in either order. Leave off the redirection to keep
the session open after it prints.

## Clojure host API

The preview runtime provides the World and situation-calculus API
in `propagators.runtime.api`. A Clojure host can capture a session, apply
`world-tell` actions, observe branches, and join or replay histories.
The [host reference](reference/host.md#worlds-and-situations) includes a
runnable example whose parent stays pending while the joined child derives
`42`.

## Lain source API

Import `lain:world` at the top of a file or in the REPL. The same
library is included by `lain:ddb`. The first use of `(world:current)`
requests a snapshot after the current group of declarations settles.
Later forms share that root. Restart to capture a new one.

[Run the installed examples](../examples/README.md) · [Runtime World library](https://github.com/Semi-0/lain-runtime-clojure/tree/3700179c3200ef440867c81c7b74c48a0177ce7d/src/propagators/runtime/world)

[Branch example](../examples/worlds/branch.lain)

```lain
(load-lain "lain:world")

(define branch-scores
  (network []
    (let-cell [baseline delta]
      (define score (+ baseline delta))

      (define root (world:current))

      (define initial
        (extend (initial-situation root)
          (tell baseline 10)))

      (define left (extend initial (tell delta 1)))

      (define right (extend initial (tell delta -2)))

      (define replayed
        (replay (parent left)
                (data:vector (action left))))

      (data:vector (data:get (observe left (cell:reference score)) 'value)
                   (data:get (observe right (cell:reference score)) 'value)
                   (data:get (observe replayed (cell:reference score)) 'value)
                   (data:get (world:observe root (cell:reference delta)) 'status)
                   (data:count (actions left))))))

(define summary (branch-scores))

(|> summary console:out)

(|> (tracer:high-level summary)
    (visualize)
    console:out)
```

```bash
printf '(session:quit)\n' | lain run examples/worlds/branch.lain
```

```text
[11 8 11 :pending 2]
```

Captured from `branch.lain`. The graph follows the
live observations and their result.

<details>
<summary>Full CLI drawing</summary>

```text
+------------+      +---------+
| branch-sco |     ^| summary ||
|    res     |·····++---------+|
+------------+                 |
                               |
                               |
                               |
                               |
                               |
                               |
                               |  +------------+
                               |  | console:ou |
                               +·>|     t      |
                                  +------------+
```

</details>

The first two values are sibling answers. The third is the replayed answer.
The origin's sum is still pending and the successful history has two actions.

## Evaluate a candidate definition

**Experimental API.** The [rewrite example](../examples/worlds/rewrite.lain)
introduces `candidate` as `(+ baseline 1)` and gives it a new definition,
`(- baseline 2)`, in a child world. The original still gives `11`. The
child gives `8`. Both share the starting value `10`.

```lain
(load-lain "lain:world")

(define baseline 10)

(define root (world:current))

(define parent-world
  (world:define root "candidate" "(+ baseline 1)"))

(define alternate
  (world:rewrite parent-world "candidate" "(- baseline 2)"))

(define summary
  (data:vector (world:evaluate parent-world "candidate")
               (world:evaluate alternate "candidate")
               (world:evaluate root "baseline")))

(|> summary console:out)

(|> (tracer:high-level summary)
    (visualize)
    console:out)
```

```bash
lain run examples/worlds/rewrite.lain </dev/null
```

```text
[11 8 10]
```

Captured from `rewrite.lain`. The graph follows the
live observations and their result.

<details>
<summary>Full CLI drawing</summary>

```text
                                                   +------------+   +------------+   +------------+
                                                   |    "(+     |   | world:defi |   | "candidate |
                                                   |  baseline  |··>|     ne     |^··|     "      |
                                                   |    1)"     |   +------------+|  +------------+
                                                   +------------+          |      +·······················+
                                                                           |                              |
                                                                           |                              |
                                                                           |                              |
                                                                           |                              |
                                                                           |                              |
                                                                           |                              |                 +------------+
                                                                           |                              |                 | world:curr |
                                                                           |                              |                ||    ent     |
                                                                           |                              |                |+------------+
                                                                           |                              |                |
                                                                           |                              |                |
                                                                           v                              |                |
                 +------------+   +------------+                    +------------+   +------------+       |                |
                 |    "(-     |   | world:rewr |                    | parent-wor |   | world:eval |       |+------+        |
                 |  baseline  |··^|    ite     |<···················|     ld     |··^|    uate    |       || root |<·······+
                 |    2)"     |  |+------------+                    +------------+  |+------------+        +------+
                 +------------+  |       |                                          |       |                  |
                                 |       |                                          |       |                  |
                                 |       |                                          |       |                  |
                                 |       |                                          |       |                  |
                                 |       |                                          |       |                  |
                                 |       |                                          |       |                  v
+------------+                   |       |                                          |       |           +------------+      +------------+
| "candidate |                   |       |                                          |       |           | world:eval |+·····| "baseline" |
|     "      |···················+       |                                          |       |      +····|    uate    |v     +------------+
+------------+                           |                                          |       |      |    +------------+
                                         |                                          |       |      |
                                         |                                          |       |      |
                                         |                                          |       |      |
                                         |                                          |       |      |
                                        <+                                          |       v      |
                                  +-----------+                                     |+------------+|
                                  | alternate |                                     || data:vecto ||
                                  +-----------+ +···································>|     r      |v····+
                                        |       |                                   |+------------+     |
                                        |       |                                   |                   |
                                        |       |                                   |                   |
                                        |       |                                   |                   |
                                        |       |                                   |                   |
                                        +>      |                                   |                   |
                                  +------------+|                                   |+------------+     |+---------+        +------------+
                                  | world:eval ||                                   || "candidate |     v| summary ||       | console:ou |
                               +·>|    uate    ||                                   ||     "      |      +---------++······>|     t      |
                               |  +------------+                                     +------------+                         +------------+
                               |
                               |
                               |
                               |
                               |
                 +------------+|
                 | "candidate ||
                 |     "      ||
                 +------------+
```

</details>

## World operations

A World holds a network and lexical environment at a point in the program.
The initial snapshot includes the program declared when the project starts.
Each action can produce a fresh child World. This lets two children draw
different conclusions from the same starting point.

### Capture and branch

| Lain operation | Meaning |
| --- | --- |
| `(world:current)` | Read the initial project snapshot. |
| `world:root` | Read the cell the host uses to publish that snapshot. `world:current` is the accessor for this cell. |
| `(world:spawn world)` | Create a child with the parent's network and a new lineage entry for a spawn. |
| `(world:extend world action)` | Apply an action in a child, settle its network, and return the child. |
| `(world:alternatives world actions)` | Apply each action independently to the same parent and return the children in input order. |
| `(world:branches world actions children)` | The accumulator form of `world:alternatives`. Append the children of the remaining actions to the supplied vector. |
| `(world:join base left right)` | Replay the two descendant histories from `base` and return a combined World if compatible. |
| `(world:run world)` | Return the world already produced by its action. Applying the action is what settled it. |

### Tell, define, and edit

| Lain operation | Meaning |
| --- | --- |
| `(tell cell value)` | Build a tell action using the identity of the input cell. It can name a cell declared without a value. |
| `(cell:reference cell)` | Get a cell's identity so another operator can address it in a snapshot. |
| `(world:tell target value)` | Build a tell action from an explicit reference or a binding name. The tell target must be open when the action is applied. |
| `(world:once world tell-action target)` | Settle a temporary child for a tell and return the supported scalar at `target`. This operation returns a value for further propagation. |
| `(world:action? world action)` | Check whether the runtime can resolve the action's shape and target in that World. Use `possible?` to also test the open-cell precondition for a tell in a situation. |
| `(define-action name expression)` | Build a definition action. `expression` is a string containing one Lain expression. |
| `(rewrite-action name expression)` | Build an action to replace a visible definition in a child. |
| `(load-action source)` | Build an action from a string of Lain source forms. |
| `(world:define world name expression)` | Add a new binding in a child lexical frame. |
| `(world:rewrite world name expression)` | Create a child frame that gives an existing name a replacement expression. |
| `(world:forget world name)` | Shadow a visible binding with an open cell in a child frame. Previously compiled connections in the snapshot still refer to their original cells. |
| `(world:load world source)` | Load source forms into a child frame. The path uses source text and requires fresh names for any top-level definitions it introduces. |
| `(world:evaluate world source)` | Evaluate source in a disposable child frame and return its final settled scalar. |

Use quoted names or strings to look up bindings. Use `cell:reference` when you
need the exact identity of a particular cell, such as a local cell you want to
observe in multiple children. Source actions can use the libraries already
loaded by the host. File imports are session effects and belong in project
setup.

### Observe and inspect

| Lain operation | Meaning |
| --- | --- |
| `(world:observe world target)` | Read the strongest information for a named cell or cell reference, along with its state and evidence. |
| `(world:inspect world target)` | Read the same observation and include neighboring input and output propagator IDs. |

Use `data:get` with quoted field names to read the observation. The equivalent
Clojure API returns an EDN map with keyword fields. Here is what each field
means:

| Lain field | Meaning |
| --- | --- |
| `'cell` | The cell identifier. |
| `'value` | The strongest scalar or data value, or a marker for pending or contradictory information. |
| `'status` | Whether the cell is ready, pending, stale, or contradictory. Stale means the available claims lost their support. |
| `'open?` | Whether the cell can accept a tell. |
| `'evidence` | The cell's support records. |
| `'versions` | Recorded premise states and epochs. |
| `'node/inputs`, `'node/outputs` | Neighboring propagator IDs returned by `world:inspect`. |

### Lineage and source history

| Lain operation | Meaning |
| --- | --- |
| `(world:lineage world)` | Read the world ID, creating action, and parent lineage. The lineage contains history metadata without the captured networks. |
| `(world:release world)` | Project a World to its lineage data. |
| `(world:parent world)` | Read the parent lineage record, or the absence marker at the root. |
| `(world:action world)` | Read the action recorded for the World, or the initial marker at the root. |
| `(world:ancestors world)` | Collect parent lineage records, nearest first. |
| `(world:walk parent-lineage path)` | Accumulate ancestor lineage into the supplied path, starting at `parent-lineage`. |
| `(world:neighbors world)` | Return a record with the parent lineage and creating action. |
| `(world:diff ancestor descendant)` | Return the ordered action suffix from the ancestor to the descendant. An unrelated World has no such suffix. |
| `(world:source world)` | List source-action texts in history order. |
| `(world:bindings world)` | List distinct top-level definition names recorded by the World's source actions as strings. |

### Situations and replay

A Situation tracks a World and an action history rooted at an explicit
starting point. Use it when you want to replay or join histories, rather than
just inspect the lineage metadata of a World.

| Lain operation | Meaning |
| --- | --- |
| `(initial-situation world)`, `(situation:initial world)` | Begin a new history at a World. |
| `(world-of situation)`, `(situation:world situation)` | Read the current World. |
| `(parent situation)`, `(situation:parent situation)` | Read the previous Situation, or the absence marker for the starting point. |
| `(action situation)`, `(situation:action situation)` | Read the creating action, or the initial marker at the starting point. |
| `(extend situation action)`, `(situation:child situation action)` | Settle an action in a descendant Situation. |
| `(observe situation target)` | Observe a cell in the Situation's World. This is the `observe` binding used by World projects. |
| `(possible? situation action)`, `(situation:possible? situation action)` | Check the action and current input preconditions without applying it. |
| `(actions situation)`, `(situation:actions situation)` | Read actions from the starting point to the current Situation in execution order. |
| `(replay situation path)`, `(situation:replay situation path)` | Apply an ordered action sequence from the supplied Situation and return its final descendant. |
| `(situation:root-id situation)` | Read the World ID of the starting Situation. |
| `(situation:failure? situation observation)` | Check that an observation of false or a contradiction still agrees with the current value and evidence. |
| `(situation:join base left right [observations])` | Join two descendants of one Situation, replaying their action suffixes. Optional observations must remain current. |

Joins reject incompatible actions or new contradictions. Equal tells to
the same cell can coalesce. A checked observation must still agree with
its value, evidence, and premise versions after the join. The result is
the joined World or Situation on success, or the incompatibility marker.

### Data helpers

See [records, vectors and a fact constructor](data-structures.md#records-vectors-and-a-fact-constructor)
for a working example and a comparison with live compound objects.

These helpers are installed with the World library. Use quoted field names
for records. Use vectors for histories and collections of alternatives.

| Lain operation | Meaning |
| --- | --- |
| `(data:record key value …)` | Build a World data record from field/value pairs. |
| `(data:get record key)` | Read a field, or return the absence marker if the field is missing. |
| `(data:vector values …)` | Collect values into a vector. |
| `(data:add vector value)` | Append one value to a vector. |
| `(data:count collection)` | Count elements or entries. |
| `(data:empty? collection)` | Check whether a collection has any entries. |
| `(data:first sequence)` | Read the first element. |
| `(data:rest sequence)` | Return the remaining elements as a vector. |
| `(data:reverse sequence)` | Return the elements in reverse order as a vector. |
| `(data:equal? values …)` | Check whether the supplied values are equal. |

### Clojure counterparts

The following names are exported by `propagators.runtime.api`. The two
interfaces use the same World and Situation data. Clojure action records
and observation maps use EDN keyword fields.

| Task | Clojure entry points |
| --- | --- |
| Snapshot and type checks | `(capture-world session)`, `world?`, `situation?` |
| Build and test actions | `world-tell` builds a tell, `world-definition-action` builds a definition or rewrite, and `world-possible?` checks action preconditions |
| Branch and inspect | `spawn-world`, `extend-world`, `observe-world`, `inspect-world` |
| Evaluate and read history | `evaluate-world`, `world-lineage`, `world-diff`, `world-sources`, `world-bindings` |
| Start, step, and replay a Situation | `initial-situation`, `extend-situation`, `replay-situation` |
| Read Situation metadata | `situation-world`, `situation-parent`, `situation-action`, `situation-actions` |
| Inspect or check a Situation | `observe-situation`, `situation-possible?`, `current-situation-observation?` |
| Join descendants | `join-worlds`, `join-situations` |

For graph inspection in a terminal project that enables World, use the
[tracer library](reference/libraries.md#tracer) or the
[terminal session controls](cli.md#session-expressions).

Speculative propagation rejects new runtime boundary requests. Trusted host
extensions can still execute host code. World snapshots support experiments
over network information. Heuristic’s search policy and legacy module linker
belong to its research environment.
