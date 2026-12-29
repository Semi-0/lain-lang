# World API and situation calculus

A World captures a program's network and lexical environment. Applying an
action creates a child that can settle independently. An observation can
report a value, a pending or contradictory cell, and evidence supporting the
result. A situation pairs a world with the action and parent that produced it.

## Clojure host API

The preview runtime provides the World and situation-calculus API
in `propagators.runtime.api`. A Clojure host can capture a session, apply
`world-tell` actions, observe branches, and join or replay histories.
The [host reference](reference/host.md#worlds-and-situations) includes a
runnable example whose parent stays pending while the joined child derives
`42`.

## Lain source API

The Heuristic-derived Lain library is included in the pinned preview source
build. Put `{:world true}` in `lain.edn` beside the entry file. The runtime
samples `(world:current)` once after the project's initial declarations settle.
Later forms can use that snapshot. Restart to capture a new one.
[Run the pinned build](../examples/README.md#run-from-source) · [Runtime World library](https://github.com/Semi-0/lain-runtime-clojure/tree/d7b5e9412b3f828d382654cef7e655e09daae6e1/src/propagators/runtime/world)

[Branch example](../examples/worlds/branch.lain)

```lain
(define baseline)

(define delta)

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

(|> (data:vector (data:get (observe left (cell:reference score)) :value)
                 (data:get (observe right (cell:reference score)) :value)
                 (data:get (observe replayed (cell:reference score)) :value)
                 (data:get (world:observe root (cell:reference delta)) :status)
                 (data:count (actions left)))
    console:out)
```

```bash
printf ':quit\n' | lain run examples/worlds/branch.lain
```

```text
[11 8 11 :pending 2]
 [source: -, premises: -]
```

The first two values are sibling answers. The third is the replayed answer.
The origin's sum is still pending and the successful history has two actions.

| Task | Use |
| --- | --- |
| Capture a starting point or create an independent child | `world:current`, `world:spawn` |
| Build an action for a live cell | `(tell cell value)` or `(world:tell (cell:reference cell) value)` |
| Test and apply an action | `(possible? situation action)`, `(extend situation action)` |
| Observe a result and inspect support | `(observe situation (cell:reference cell))`, `world:observe`, `world:inspect` |
| Read and replay history | `parent`, `action`, `actions`, `world-of`, `replay` |
| Join independent histories | `world:join`, `situation:join` |
| Try a source definition or rewrite in isolation | `world:define`, `world:rewrite`, `world:evaluate` |

## Evaluate a candidate definition

The [rewrite example](../examples/worlds/rewrite.lain) shows a definition,
a revised candidate, and the original baseline.

```lain
(define baseline 10)

(define root (world:current))

(define parent-world
  (world:define root "candidate" "(+ baseline 1)"))

(define alternate
  (world:rewrite parent-world "candidate" "(- baseline 2)"))

(|> (data:vector (world:evaluate parent-world "candidate")
                 (world:evaluate alternate "candidate")
                 (world:evaluate root "baseline"))
    console:out)
```

```bash
printf ':quit\n' | lain run examples/worlds/rewrite.lain
```

```text
[11 8 10]
 [source: -, premises: -]
```

The Lain library gives `observe` its situation-calculus meaning in
opted-in projects. Use `:topology` for terminal network inspection.

Speculative propagation rejects new runtime boundary requests. Trusted host
extensions can still execute host code. World snapshots support experiments
over network information. Heuristic’s search policy and legacy module linker
belong to its research environment.
