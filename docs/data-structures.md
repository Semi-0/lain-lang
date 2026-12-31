# Data structures and facts

Suppose a weather station sends its name now and its reading later.
Keep a `struct` while the reading is still arriving. When you need a
report to pass to another computation, collect the values into a
`data:record`. The two representations answer different questions.

Use the [pinned terminal setup](../examples/README.md#run-from-source)
from the public checkout. Start a fresh session for each section.
The World project and the research TTMS example have their own launch
instructions below.

| What you need | Representation | Where it runs |
| --- | --- | --- |
| A number, truth value, text or name | `7`, `false`, `"west"`, `'west` | Standard terminal |
| A result that may arrive later | A cell | Standard terminal |
| Named fields that can acquire information independently | `struct` and `slot` | Standard terminal |
| A sequence with an unfinished tail | `cons`, `car`, `cdr`, `list` | Standard terminal |
| A callable relationship | `network` | Standard terminal |
| A reading justified by an active premise | `premise-input` | Distributed TMS in the terminal |
| A finite record or ordered collection of values | `data:record`, `data:vector` | World project |
| A network snapshot and a history of actions | World and Situation | World project |
| A fact with a versioned set of supporting sources | A TTMS observation | Research environment |

## Numbers, Booleans and quote

`reading` looks up a cell. `'reading` supplies the symbol itself. The
long spelling is `(quote reading)`. A string such as `"reading"` is text.
The comparison below produces a Boolean. Both `true` and `false` are
available values. A cell still waiting for information is different
from either of them, and from the literal `nil`.

```lain
(define reading 7)

(|> (+ reading 5) console:out)

(|> (< reading 10) console:out)

(|> 'reading console:out)

(|> (quote reading) console:out)
```

```text
12
true
reading
reading
```

Arithmetic needs its operands. For a relationship that can also find
a missing operand, see [multidirectional constraints](language-guide.md#compose-directional-and-multidirectional-relationships).

## Live compound objects

A Lain compound object is a network of connected fields. Each field
has its own cell. A consumer of the station name can run while a
consumer of its temperature waits.

- `(struct 'unit 'celsius)` starts with one named field.
- `(slot 'temperature)` creates an accessor. Apply it directly or in a pipe.
- `(-> 12 ((slot 'temperature) partial))` feeds the field of `partial`.
- `(p:slot 'temperature sensor partial)` links a named cell to that field
  in both directions. [What `p:` means and all five propagators](language-guide.md#explicit-propagators)

A pair is another compound object. `(cons reading more)` connects the
head and tail. `(car readings)` can produce a reading before
`(cdr readings)` is ready. `(list)` supplies a known end.
[Sum an unfinished list](language-guide.md#sum-an-unfinished-list)

## Connecting two structs

Run `lain run examples/guide/struct-links.lain`. This example gives
`west` two fields and gives `east` a different one.

<!-- lain: session=fields -->
```lain
(define west
  (struct
    'temperature 12
    'unit 'celsius))

(define east
  (struct
    'station 'east))

(-> west east)

(|> east (slot 'temperature) console:out)

(|> east (slot 'unit) console:out)

(|> east (slot 'station) console:out)

(|> (tracer:high-level east)
    (visualize)
    console:out)
```

The value lines are `12`, `celsius` and `east`. The receiving struct
keeps its own station name. [Full terminal drawing](../examples/rendered.md#connecting-two-structs)

Now feed a new field in the same session and ask for the station on
the sending side.

<!-- lain: session=fields -->
```lain
(-> 65 ((slot 'humidity) west))
(|> east (slot 'humidity) console:out)
(|> west (slot 'station) console:out)
```

With `(-> west east)`, the session printed `65` and the station read
stayed pending. In a fresh run, change that one line to
`(<-> west east)`. The same two reads now print `65` and `east`.

**A whole-struct arrow can share live slots.** It carries compound
information, so fields can remain connected after a value arrives. In a
separate test, supplying `17` to a new `wind` slot on `east` made `17`
visible through `west` even with the one-way arrow. Accessing a missing
slot can itself install a connection. Do not rely on a whole-struct
arrow for isolation or assume that every pair of fields is connected
immediately. When direction matters, connect just the scalar fields,
for example `(-> ((slot 'temperature) west) ((slot 'temperature) east))`,
in place of the whole-struct wire.

## Records, vectors and a fact constructor

Run `lain run examples/worlds/data.lain`. Its [manifest](../examples/worlds/lain.edn)
loads the World library. `reading-fact` is an ordinary Lain network
that gives one kind of fact a consistent shape.

<!-- lain: runner=entry project=examples/worlds -->
```lain
(define reading-fact
  (network [station value]
    (data:record
      'station station
      'value value)))

(define reports
  (data:vector (reading-fact 'west 7)
               (reading-fact 'east 5)))

(define first-report (data:first reports))

(|> (data:get first-report 'value) console:out)

(|> (data:count reports) console:out)

(|> (tracer:high-level reports)
    (visualize)
    console:out)
```

The value lines are `7` and `2`. [Full terminal drawing](../examples/rendered.md#world-records-and-vectors)

| | `struct` and `cons` | `data:record` and `data:vector` |
| --- | --- | --- |
| Representation | A network with field cells | A Clojure map or vector carried as one value |
| Arrival | One field can be ready before another | The constructor needs its argument values |
| Access | Apply `slot`, `car` or `cdr` | Use `data:get`, `data:first` or `data:rest` |
| Adding information | Connect a field to a source | Produce another value, for example with `data:add` |
| Missing field | A live read can wait | `data:get` returns the symbol `none` for a missing key |

A record key is supplied as a quoted symbol and stored as a host keyword.
A vector keeps the argument order. The surrounding computation still
runs as a network. Neither constructor asserts its contents in a World
or creates a premise automatically. A DDB nogood is a different kind
of fact, a combination of choices justified by a contradiction.

## Putting a fact in a World

A World holds a network snapshot. A Situation records a World together
with its history of actions. In a project with `{:world true}` in
`lain.edn`, the expression `(tell baseline 10)` constructs an action
for a target cell. `extend` applies that action to a Situation and
returns a child. `observe` reads from that child.

Run [branch.lain](../examples/worlds/branch.lain) with
`lain run examples/worlds/branch.lain`. One baseline supports two
different deltas. The scores are `11` and `8`, while the parent delta
stays pending. See [the complete example and World API](world-api.md#lain-source-api).
For a disposable inspection of a frozen network, use
[`network:once` in the reflection project](reference/inspection.md#inspect-a-frozen-network-snapshot).

## Distributed truth maintenance

In the standard terminal, `premise-input` names a value, a premise, an
epoch and a destination. To replace an assumption, retract its support
at a newer epoch. A second incompatible value can otherwise contradict
the first.

```lain
(define estimate
  (let-cell [reading]
    (premise-input 10 'early-reading 0 reading)
    (premise-input 20 'revised-reading 0 reading)
    (premise-retract 'early-reading 1 reading)
    reading))

(|> estimate console:out)
```

```text
20
 [premises: revised-reading@0]
```

The withdrawal targets `early-reading` only. The other reading retains
its original epoch. [Bidirectional example](language-guide.md#propagate-truth-maintained-values-in-both-directions)

## Temporal truth maintenance

The research TTMS environment tracks the sources, timestamps and
activity behind a value. The following [runnable host example](../examples/reference/ttms-input.clj)
uses the same project dependencies as the open hypothesis solver.
Run it from the public checkout.

```bash
cd examples/hypotheses
clojure -Srepro -M ../reference/ttms-input.clj
```

The [Lain program](../examples/guide/ttms-input.lain) imports the research
library and initializes two independent sources. The host publishes the
updates below to those sources. Both branches observe the same inputs.

<!-- lain: runner=ttms-input -->
```lain
(load-lain "../guide/ttms.lain")

(define a (ttms:init 2 1))

(define b (ttms:init 5 1))

(define largest
  (if (< a b) b a))

(define band
  (cond [(< a b) 10
         (= a b) 15
         else 20]))
```

| Update | a | b | `if` | `cond` |
| --- | ---: | ---: | ---: | ---: |
| Initial | 2 | 5 | 5 | 10 |
| Change a | 8 | 5 | 8 | 20 |
| Change b to tie | 8 | 8 | 8 | 15 |
| Raise b | 8 | 9 | 9 | 10 |
| Lower b | 8 | 7 | 8 | 20 |
| Lower a | 3 | 7 | 7 | 10 |

```text
[5 8 8 9 8 7]
[10 20 15 10 20 10]
```

[Regression tests](https://github.com/Semi-0/datalog-research/blob/5e12bc0a4187370031910adc7e6e915d8f6a728d/test/propagators/ttms_branching_test.clj)
also withdraw and restore an input. A separate three-input test switches
between two readings and checks that only the guard and the selected
reading support the result. The terminal preview's distributed premises
and timestamped events use different paths. The table applies to the
research TTMS environment.

## What survives a branch change?

In a fresh terminal session, enter these declarations.

<!-- lain: session=guard -->
```lain
(define enabled (let-cell [port] port))

(define source (let-cell [port] port))

(define target (let-cell [port] port))

(if enabled (-> source target) false)
```

Now enter these forms in order. The first premise installs the arrow.
The second premise makes the guard false **before** the source gets a value.

<!-- lain: session=guard -->
```lain
(premise-input true 'start 1 enabled)
(premise-retract 'start 2 enabled)
(premise-input false 'stop 3 enabled)
(|> enabled console:out)
(premise-input 9 'later 4 source)
(|> target console:out)
```

```text
false
 [premises: stop@3]
9
 [premises: later@4]
```

The target still receives `9`. The wire stays installed for the life
of this network. Replacing the branch with
`(cond [enabled (<-> source target) else false])` also left the reverse
direction active in a separate run. Changing a selected value and
removing a relationship are distinct operations.

## Turn a TTMS reading into a state update

Open [ttms-counter.lain](../examples/guide/ttms-counter.lain). The import
belongs in the Lain program. The [library](../examples/guide/ttms.lain)
loads [trusted Clojure primitives](../examples/reference/ttms-steps.clj)
in the pinned research environment. The launcher supplies no extension
bundle. Run from `examples/hypotheses` so the relative imports resolve.

<!-- lain: runner=ttms -->
```lain
(load-lain "../guide/ttms.lain")

(define reading (let-cell [port] port))

(define counter (ttms:init 1 7))

(define accumulate
  (network [previous delta]
    (+ previous delta)))

(ttms:scan (* reading 2) accumulate counter)

(define doubled (* counter 2))
```

`(ttms:init 1 7)` starts an ordinary TTMS source at value 1, revision 7.
It waits for both arguments and takes their values once. The initial
revision must be a nonnegative integer. The cell owns its support.

`(ttms:scan event step state)` connects an incoming TTMS value to a
state cell initialized before wiring the scanner. An existing reading
counts as the first event. Each new supported reading triggers one application
of `step` to the previous state and the event payload. Here the network
doubles the reading **before** the step. The first 3 contributes 6, so
the counter becomes 7. A second 3 at a newer revision takes it to 13.
The independent `doubled` consumer follows both updates.

With Java 21 and Clojure CLI, run the [example driver](../examples/reference/triggered-steps.clj)
from the public checkout. It sends readings 3, 3, 3, 3 and −2 at input
revisions 1, 2, 2, 1 and 3. Each row begins with the initial state.

```bash
cd examples/hypotheses
clojure -Srepro -M ../reference/triggered-steps.clj
```

```text
counter [1 7 13 13 13 9]
doubled [2 14 26 26 26 18]
revisions [7 8 9 9 9 10]
```

The counter advances its own revision once per accepted step. The repeated
revision 2 and the stale revision 1 leave it unchanged. State updates
can wake the scanner again. A separate cell records the input support
already consumed, so waking up alone cannot rerun that step.

## Trigger a step with a network

Suppose an input carries the transition itself. A step takes one argument,
a snapshot of the previous state, and returns the next state. For instance,
[these two Lain networks](../examples/guide/steps.lain) increment or double
a number. You can [try them in the terminal](reference/inspection.md#pass-a-transition-as-a-message)
without the research dependencies.

The [same driver](#turn-a-ttms-reading-into-a-state-update) also runs
[ttms-commands.lain](../examples/guide/ttms-commands.lain). The file imports
the two networks and wires `(ttms:scan incoming ttms:apply-step counter)`.
The library defines `ttms:apply-step` in Lain. It receives the previous
state and an incoming network, then calls the network with that state.

```text
commands [1 2 4 4 5 5 6]
revisions [0 1 2 2 3 3 4]
```

| Received revision | Network | State | Reason |
| --- | --- | ---: | --- |
| 1 | `advance` | 2 | Apply to 1. |
| 2 | `double-it` | 4 | Apply to 2. |
| 2 | `double-it` | 4 | Retry of the same publication. |
| 3 | `advance` | 5 | Apply to 4. |
| 1 | `advance` | 5 | Replay of an older publication. |
| 4 | `advance` | 6 | Same callable, new publication. |

The host supplies the external messages. The scan propagator applies each
accepted transition in a temporary network and publishes the answer on
the state cell. Its support records the state's current revision. It
does not retain the full causal history of the steps. The example checks
the values, revisions and unchanged set of permanent network node IDs.

This prototype assumes one ordered source, one payload per revision and
pure numeric transitions. A TTMS cell holds current information. It can
skip intermediate revisions if a sender gets ahead of the consumer. Use
an ordered log or queue if every delivery must be processed. Retractions,
reordering, concurrent writers and recovery after a crash need a policy of
their own. There is no built-in terminal operator for this experiment.
