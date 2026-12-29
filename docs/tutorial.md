# Cells, constraints, and live sessions

Use the [installer](install.md) for your architecture. Each example below is
also a file in [`examples/`](../examples/).

## Cells and propagators

Run [`hello.lain`](../examples/hello.lain) with `lain run examples/hello.lain`.

```clojure
(-> (time:forever)
    (console:echo "let's all love lain"))
```

`time:forever` is another name for `time:in`. The clock contributes a tick about
once per second by default. `->` connects its cell to `console:echo`, which emits
the supplied greeting for each arrival. The next line shows the source and
supporting premise.

A cell can begin with no information. A propagator can fill it once its inputs
supply enough information. In [`constraints.lain`](../examples/constraints.lain),
`constraint:+` relates two terms and their sum:

```clojure
(let-cell [a b total]
  (constraint:+ a b total)
  (-> 2 a)
  (-> 5 total)
  (|> b console:out))
```

Run `lain run examples/constraints.lain`. It prints `3` because `a` and `total`
supply enough information to determine `b`. This relation can also infer the
total from both terms. Individual propagators define the directions they
support.

## Compose a filter over structured data

[`cold-readings.lain`](../examples/cold-readings.lain) extracts a reading from
each record and sends freezing readings to the console.

```clojure
(define freezing? (network [temperature] (< temperature 0)))
(define cold-reading (compose (switch freezing?) (slot 'temperature)))

(|> (struct 'temperature -4) cold-reading console:out)
(|> (struct 'temperature 12) cold-reading console:out)
```

Run `lain run examples/cold-readings.lain`. The console prints `-4`. The warm
reading leaves the switch output pending. `struct` creates named slots and
`slot` selects a slot as a stage. `compose` runs the slot stage first and the
switch second. `|>` feeds cells through stages in the order written.

`network` declares a callable behavior. `define` gives it a name, and
`let-cell` introduces local open cells. `list` constructs a sequence.
Lain uses vectors in syntax such as parameter lists. The host-side
`lain.edn` project manifest uses EDN and has its own syntax.

## Maintain a bounded window

Run [`sample-window.lain`](../examples/sample-window.lain) with
`lain run examples/sample-window.lain`.

```clojure
(|> (time:in 500 (struct 'source :sampler 'premises (list :sampling)))
    (event:substitute "sample")
    (history 3)
    console:out)
```

Each tick contributes a sample to a three-entry window. The windows start with
`["sample"]` and `["sample" "sample"]`, then stay at three entries. Repeated
payloads count as separate arrivals. The console prints the window when its
value changes, so the final three-entry window stays on screen. Enter
`:retract sampling` to suspend the source and `:assert sampling` to resume it.

## Withdraw and restore a premise

Run [`clocks.lain`](../examples/clocks.lain) with `lain run examples/clocks.lain`.

```clojure
(define fast (time:in 1000 (struct 'source :fast 'premises (list :fast-enabled))))
(define slow (time:in 1800 (struct 'source :slow 'premises (list :slow-enabled))))

(|> fast (event:substitute "let's all love lain") console:out)
(|> slow (event:substitute "let's all love lain") console:out)
```

The same payload arrives with two different sources and support sets. Type
`:retract fast-enabled` to withdraw the fast clock's premise. Slow-clock
messages continue. Type `:assert fast-enabled` to restore the fast clock.
`:pause` and `:resume` control the whole terminal session. Enter `:quit` to
end it.

Next, read [How to write Lain](language-guide.md) or
[inspect the network and extend a running project](projects.md).
