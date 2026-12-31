# Data structures and facts

Suppose a weather station sends its name now and its reading later.
Keep a `struct` while the reading is still arriving. When you need a
report to pass to another computation, collect the values into a
`data:record`. The two representations answer different questions.

[Install the preview](install.md). Run each example in a fresh session.
The package imports below work both in `.lain` files and at the prompt.

| What you need | Representation | Where it runs |
| --- | --- | --- |
| A number, truth value, text or name | `7`, `false`, `"west"`, `'west` | Standard terminal |
| A result that may arrive later | A cell | Standard terminal |
| Named fields that can acquire information independently | `struct` and `slot` | Standard terminal |
| A sequence with an unfinished tail | `cons`, `car`, `cdr`, `list` | Standard terminal |
| A callable relationship | `network` | Standard terminal |
| A reading justified by an active premise | `premise-input` | Distributed TMS in the terminal |
| A finite record or ordered collection of values | `data:record`, `data:vector` | `(load-lain "lain:world")` |
| A network snapshot and a history of actions | World and Situation | `(load-lain "lain:world")` |
| A fact with a versioned set of supporting sources | A TTMS observation | `(load-lain "lain:ttms")` |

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

Run `lain run examples/worlds/data.lain`. The first line loads the World library. `reading-fact` is an ordinary Lain network
that gives one kind of fact a consistent shape.

```lain
(load-lain "lain:world")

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
with its history of actions. After `(load-lain "lain:world")`,
the expression `(tell baseline 10)` constructs an action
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

The temporal truth maintenance system (TTMS) associates a value with
its supporting sources and revisions. The terminal prints the revision of
a direct input and the supporting revisions of a derived value. A revision
is a logical timestamp. It need not be a wall-clock time.

Run `lain run examples/guide/ttms-input.lain`. The [example](../examples/guide/ttms-input.lain)
updates one source at a time. Both `if` and `cond` depend on both sources.

```lain
(load-lain "lain:ttms")

(define a (ttms:init 2 1))

(define b (ttms:init 5 1))

(define largest
  (if (< a b) b a))

(define band
  (cond [(< a b) 10
         (= a b) 15
         else 20]))

(console:out largest)

(console:out band)

(ttms:send a 2 8)

(ttms:send b 2 8)

(ttms:send b 3 9)

(ttms:send b 4 7)

(ttms:send a 3 3)
```

Watch how the selected values change. Two independent listeners may
print in either order. The table pairs their values after each update.

| Update | a | b | `if` | `cond` |
| --- | ---: | ---: | ---: | ---: |
| Initial | 2 | 5 | 5 | 10 |
| Change a | 8 | 5 | 8 | 20 |
| Change b to tie | 8 | 8 | 8 | 15 |
| Raise b | 8 | 9 | 9 | 10 |
| Lower b | 8 | 7 | 8 | 20 |
| Lower a | 3 | 7 | 7 | 10 |

At the last update, the largest value is `7` with support
`[dependencies: a@3, b@4]`. If the selected branch is a literal, the
guard still contributes evidence. The previous branch can remain installed,
but its outputs no longer determine the current selected value.
[Actual output and graph](../examples/rendered.md#conditional-ttms-inputs)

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

Run `lain run examples/guide/ttms-counter.lain`. The [counter](../examples/guide/ttms-counter.lain)
starts at value 1, revision 7. A new reading of 3 supplies a delta of 6.
The step is itself a network. It takes the previous value and the latest
delta, then returns the next value.

```lain
(load-lain "lain:ttms")

(define reading (let-cell [port] port))

(define counter (ttms:init 1 7))

(define accumulate
  (network [previous delta]
    (+ previous delta)))

(ttms:scan (* reading 2) accumulate counter)

(define doubled (* counter 2))

(console:out counter)

(console:out doubled)

(ttms:send reading 1 3)

(ttms:send reading 2 3)

(ttms:send reading 2 3)

(ttms:send reading 1 3)

(ttms:send reading 3 -2)
```

| Reading revision | Reading | Counter | Doubled | Counter revision |
| --- | ---: | ---: | ---: | ---: |
| Initial | | 1 | 2 | 7 |
| 1 | 3 | 7 | 14 | 8 |
| 2 | 3 | 13 | 26 | 9 |
| 2 again | 3 | 13 | 26 | 9 |
| 1 again | 3 | 13 | 26 | 9 |
| 3 | −2 | 9 | 18 | 10 |

Each accepted event advances the state's own revision once. The repeated
revision 2 and the stale revision 1 leave it unchanged. A receipt cell
remembers which input evidence was already consumed, so publishing the
next state cannot trigger that same step again.
[Console output and graph](../examples/rendered.md#triggered-reducer)

## Trigger a step with a network

Run `lain run examples/guide/ttms-commands.lain`. This time the message
itself is a network. The file loads [steps.lain](../examples/guide/steps.lain)
from its own directory. The supplied `ttms:apply-step` calls the incoming
network on the previous state.

<!-- lain: project=examples/guide -->
```lain
(load-lain "lain:ttms")

(load-lain "steps.lain")

(define incoming (let-cell [port] port))

(define counter (ttms:init 1 0))

(ttms:scan incoming ttms:apply-step counter)

(console:out counter)

(ttms:send incoming 1 advance)

(ttms:send incoming 2 double-it)

(ttms:send incoming 2 double-it)

(ttms:send incoming 3 advance)

(ttms:send incoming 1 advance)

(ttms:send incoming 4 advance)
```

```text
1
 [source: counter, timestamp: 0]
2
 [source: counter, timestamp: 1]
4
 [source: counter, timestamp: 2]
5
 [source: counter, timestamp: 3]
6
 [source: counter, timestamp: 4]
```

Revision 1 increments, revision 2 doubles, and revisions 3 and 4 increment.
An old revision cannot replay an earlier step. Each accepted step runs in
a temporary network. The state carries its latest revision, with no full
history of the commands. [Complete drawing](../examples/rendered.md#network-messages)

This preview assumes one ordered source, a single payload per revision,
and pure scalar transitions. Use nonnegative integer revisions. An input
can skip intermediate revisions if a sender gets ahead of its consumer.
If every delivery matters, use an ordered log or queue. Concurrent writers,
crash recovery, and retraction of a past transition need separate policies.
