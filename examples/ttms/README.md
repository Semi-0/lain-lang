# Versioned input and state updates

The temporal truth maintenance system (TTMS) keeps evidence about which
revision of each input supports a value. The installed library is available
in files and at the `lain` prompt. The examples import `lain:ttms` themselves.

| Run from this checkout | Experiment |
| --- | --- |
| `lain run examples/guide/ttms-input.lain` | [Change two independent inputs](../../docs/data-structures.md#temporal-truth-maintenance) and watch `if` and `cond` react. |
| `lain run examples/guide/ttms-counter.lain` | [Map a reading to a state transition](../../docs/data-structures.md#turn-a-ttms-reading-into-a-state-update). |
| `lain run examples/guide/ttms-commands.lain` | [Send a network as the message](../../docs/data-structures.md#trigger-a-step-with-a-network). |

To try a short version in a fresh session, enter these forms.

```lain
(load-lain "lain:ttms")

(define reading (ttms:init 7 0))

(console:out reading)

(ttms:send reading 1 9)
```

```text
7
 [source: reading, timestamp: 0]
9
 [source: reading, timestamp: 1]
```

The preview accepts nonnegative integer revisions. Use a new revision
for each new event, even when its value is the same. A repeated delivery
of the same revision does not advance the reducer.
