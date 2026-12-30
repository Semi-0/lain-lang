# Cells, constraints, and live sessions

Use the [installer](install.md) for your architecture. Each example below is
also a file in [`examples/`](../examples/).

## Cells and propagators

Start `lain`, then paste the form below at the prompt. The same form is
available as [`hello.lain`](../examples/hello.lain) for `lain run examples/hello.lain`.

```lain
(define pulse (time:forever))

(-> pulse
    (console:echo "let's all love lain"))

(|> (tracer:network pulse)
    (visualize)
    console:out)
```

Rendered CLI excerpt from `hello.lain`.

```text
+------------+                    +------------+   +------------+
| time:forev |                    | :cell/anon |   | console:ec |
|     er     |··+                 |   ymous    |^·+|     ho     |
+------------+  |                 +------------+| |+------------+
                |                               | |       |
                |                               | |       |
                |                               | |       |
                |                               | |       |
                |                               | |       v
```

`time:forever` is another name for `time:in`. The clock contributes a tick about
once per second by default. `->` connects its cell to `console:echo`, which emits
the supplied greeting for each arrival. The next line shows the source and
supporting premise.

A cell can begin with no information. A propagator can fill it once its inputs
supply enough information. In [`constraints.lain`](../examples/constraints.lain),
`constraint:+` relates two terms and their sum. The named network uses a
local open cell for the missing term.

```lain
(define missing-addend
  (network [known total]
    (let-cell [other]
      (constraint:+ known other total)
      other)))

(define answer (missing-addend 2 5))

(|> answer console:out)

(|> (tracer:network answer)
    (visualize)
    console:out)
```

Rendered CLI excerpt from `constraints.lain`.

```text
                        |     |
                        |     |
                        |     |
                        |     v
                        |+--------+
························>| answer |
                         +--------+
```

Run `lain run examples/constraints.lain`. It prints `3` because `known` and `total`
supply enough information to determine `other`. This relation can also infer the
total from both terms. Individual propagators define the directions they
support.

## Filter readings

[`cold-readings.lain`](../examples/cold-readings.lain) sends freezing
temperatures to the console.

```lain
(define freezing?
  (network [temperature]
    (< temperature 0)))

(define cold (|> -4 (switch freezing?)))

(|> cold console:out)
(|> 12 (switch freezing?) console:out)

(|> (tracer:network cold)
    (visualize)
    console:out)
```

Rendered CLI excerpt from `cold-readings.lain`.

```text
|                     | [:compiler |
|                     | -2/definit |
|                     |    ion     |
|                     | #propagato |
|   +------+          | rs.infra.i |
|   | cold |<········+| ds.NodeId{ |
|   +------+         ||   :uuid    |
|       ^··+          |   #uuid    |
|       |  |          | "7dcfae05- |
|       |  |          | 3654-3d30- |
|       |  |          | b182-df2e1 |
|       |  |          | 281f771"}] |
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

```lain
(define samples (time:in 500))

(|> samples
    (event:substitute "sample")
    (history 3)
    console:out)

(|> (tracer:network samples)
    (visualize)
    console:out)
```

Rendered CLI excerpt from `sample-window.lain`.

```text
                                                 | [:compiler |
                                                 | -2/definit |
                                                 |    ion     |
                                                 | #propagato |
            +---------+                          | rs.infra.i |
+··········>| samples |<························+| ds.NodeId{ |
|          |+---------+                         ||   :uuid    |
|          |                                     |   #uuid    |
|          |                                     | "5d599c23- |
|          |                                     | 34df-3ab9- |
|          |                                     | 9c34-bfc27 |
|          |                                     | 5585796"}] |
```

Each tick contributes a sample to a three-entry window. The windows start with
`["sample"]` and `["sample" "sample"]`, then stay at three entries. Repeated
payloads count as separate arrivals. The console prints the window when its
value changes, so the final three-entry window stays on screen. Enter
`(session:retract 'clock-1-enabled)` to suspend the source and `(session:assert 'clock-1-enabled)` to resume it.

## Withdraw and restore a premise

Run [`clocks.lain`](../examples/clocks.lain) with `lain run examples/clocks.lain`.

```lain
(define fast (time:in 1000))

(define slow (time:in 1800))

(|> fast (event:substitute "let's all love lain") console:out)
(|> slow (event:substitute "let's all love lain") console:out)

(define clocks (list fast slow))

(|> (tracer:network clocks)
    (visualize)
    console:out)
```

Rendered CLI excerpt from `clocks.lain`.

```text
                   +--------+
+·················>| clocks |
|                  +--------+
|
|
|
|
|
```

The runtime names these sources `clock-1` and `clock-2` and gives each its
own premise. The same payload arrives with both support sets. Type
`(session:retract 'clock-1-enabled)` to withdraw the fast clock's premise. Slow-clock
messages continue. Type `(session:assert 'clock-1-enabled)` to restore the fast clock.
`(session:pause)` and `(session:resume)` control the whole terminal session. Enter `(session:quit)` to
end it.

Next, read [How to write Lain](language-guide.md) or
[inspect the network and extend a running project](projects.md).
