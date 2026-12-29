# Cells, constraints, and live sessions

Use the [installer](install.md) for your architecture. Each example below is
also a file in [`examples/`](../examples/).

## Cells and propagators

Start `lain`, then paste the form below at the prompt. The same form is
available as [`hello.lain`](../examples/hello.lain) for `lain run examples/hello.lain`.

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

## Filter readings

[`cold-readings.lain`](../examples/cold-readings.lain) sends freezing
temperatures to the console.

```clojure
(define freezing?
  (network [temperature]
    (< temperature 0)))

(|> -4 (switch freezing?) console:out)
(|> 12 (switch freezing?) console:out)
```

Paste it into `lain`, or run `lain run examples/cold-readings.lain`. The console
prints `-4`. The warm reading leaves its switch output pending. `|>` feeds
cells through stages in the order written. The
[composition example](../examples/composition.lain) combines two reusable
stages. [Structures and partial lists](language-guide.md#structures-and-partial-lists)
shows how to use named fields when a reading carries more than one value.

## Maintain a bounded window

Run [`sample-window.lain`](../examples/sample-window.lain) with
`lain run examples/sample-window.lain`.

```clojure
(|> (time:in 500)
    (event:substitute "sample")
    (history 3)
    console:out)
```

Each tick contributes a sample to a three-entry window. The windows start with
`["sample"]` and `["sample" "sample"]`, then stay at three entries. Repeated
payloads count as separate arrivals. The console prints the window when its
value changes, so the final three-entry window stays on screen. Enter
`:retract clock-1-enabled` to suspend the source and `:assert clock-1-enabled` to resume it.

## Withdraw and restore a premise

Run [`clocks.lain`](../examples/clocks.lain) with `lain run examples/clocks.lain`.

```clojure
(define fast (time:in 1000))
(define slow (time:in 1800))

(|> fast (event:substitute "let's all love lain") console:out)
(|> slow (event:substitute "let's all love lain") console:out)
```

The runtime names these sources `clock-1` and `clock-2` and gives each its
own premise. The same payload arrives with both support sets. Type
`:retract clock-1-enabled` to withdraw the fast clock's premise. Slow-clock
messages continue. Type `:assert clock-1-enabled` to restore the fast clock.
`:pause` and `:resume` control the whole terminal session. Enter `:quit` to
end it.

Next, read [How to write Lain](language-guide.md) or
[inspect the network and extend a running project](projects.md).
