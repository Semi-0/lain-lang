# Cells, constraints, and live sessions

> **Research preview.** Expect bugs and inconsistencies in the language,
> tooling and documentation. Interfaces may change between previews.
> [Report a problem](https://github.com/Semi-0/lain/issues) with a small example and what you expected.

Use [the pinned source build](../examples/README.md#run-from-source) while
the [installer](install.md) is pending. The terminal loads every library
used here at startup. [Library setup](reference/libraries.md#load-a-library)
covers other projects. Each example is also a file in [`examples/`](../examples/).

## Cells and propagators

Start `lain` and paste the two console forms first.

```lain
(define pulse (time:forever))

(-> pulse
    (console:echo "let's all love lain"))
```

After the greeting is running, paste the
[network drawing step](cli.md#2-draw-the-network) in the same session.
[`hello.lain`](../examples/hello.lain) runs the clock and semantic trace
together. [Rendered clock examples](../examples/rendered.md#greeting-clock)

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

(|> (tracer:high-level answer)
    (visualize)
    console:out)
```

Captured from `constraints.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                                        +---+
                                        | 2 |
                                        +---+
                                          ·+
                                           |
                                           |
+------------+                             |
| console:ou |                             |
|     t      |^                            |
+------------+|                            |
              |                            |
              |                            |
              |                            v
              |     +--------+      +------------+
              +·····| answer |<····+| missing-ad |
                    +--------+     ||    dend    |
                                    +------------+
                                           ^
                                           |
                                          ·+
                                        +---+
                                        | 5 |
                                        +---+
```

</details>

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

(|> (tracer:high-level cold)
    (visualize)
    console:out)
```

Captured from `cold-readings.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                                              +----+
                                             || 12 |
                                             |+----+
                                             |
                                             |
                                             |
+------------+                   +--------+  |
| console:ou |+·················^| switch |<·+
|     t      |v                 |+--------+
+------------+                  |
                                |
                                |
                                |
                                |                      +------+
                                |          +··········>| cold |··+
                                |          |           +------+  |
                                |          |                     |
                                |          |                     |
                                |          |                     |
                 +-----------+  |          |                     |
                 | freezing? |+·+          |                     |
                 +-----------+|            |                     |
                              |            |                     |
                              |            |                     |
                              |            |                     |
                              |  +--------+|                     |+------------+
                              +·>| switch ||                     || console:ou |
                                |+--------+                      v|     t      |
                                |                                 +------------+
                                |
                                |
                                |
                    +----+      |
                    | -4 |······+
                    +----+
```

</details>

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

(|> (tracer:high-level samples)
    (visualize)
    console:out)
```

Captured from `sample-window.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
   +------------+                     +---+
   | console:ou |                    || 3 |
   |     t      |                    |+---+
   +------------+                    |
         +>                          |
         |                           |
         <···························+
    +---------+
    | history |<·················+
    +---------+                  |
                                 |
                                 |
                                 |
                                 |+------------+      +----------+
                                 || event:subs |+·····| "sample" |
                                 ||   titute   |v     +----------+
                                  +------------+
                                         ^
                                         |
                                         |
                                         |
                                         |
                                        ·+
                                   +---------+
                                  ^| samples |
                                  |+---------+
                                  |
                                  |
                                  |
      +-----+       +---------+   |
      | 500 |······>| time:in |···+
      +-----+       +---------+
```

</details>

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

(|> (tracer:high-level clocks)
    (visualize)
    console:out)
```

Captured from `clocks.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                            +------------+                    +------------+   +------------+
                            | console:ou |                    | console:ou |   |   "let's   |
                            |     t      |                    |     t      |<·+|  all love  |
                            +------------+                    +------------+  ||   lain"    |
                                   ^                                          |+------------+
                                   |                                          |       |
                                   |                                          |       |
                                   |                                          |       v
+------------+                     |                                          |+------------+
|   "let's   |                     |                                          || event:subs |
|  all love  ||                    |                                     +····>|   titute   |
|   lain"    ||                    |                                     |     +------------+
+------------+|                    |                                     |
              |                    |                                     |
              |                    |                                     |
              |                    |                                     |
              |             +------------+                               |
              |             | event:subs |                               |
              +············>|   titute   |^                              |
                            +------------+|                              |
                                          |                              |
                                          |                              |
                                          |       ·······················+············>
                             +---------+  |   +------+           +------+|        +------+
                            ^| time:in || +···| fast |          ^| slow |+·······>| list |
                            |+---------+|     +------+          |+------+        |+------+
                            |           +·········^·············+                |
                            |                     |                              |
                            |                     |                              |
                            |                     |                              |
                            |                     |                              |
                            |                     |                              |
                            |                     |                              |
                            |                     |                              |
                            |                +---------+        +--------+       |
                            |               ^| time:in |        | clocks |<······+
                            |               |+---------+        +--------+
                            |               |
                            |               |
                            |               |
                 +------+   |  +------+     |
                 | 1800 |···+  | 1000 |·····+
                 +------+      +------+
```

</details>

The runtime names these sources `clock-1` and `clock-2` and gives each its
own premise. The same payload arrives with both support sets. Type
`(session:retract 'clock-1-enabled)` to withdraw the fast clock's premise. Slow-clock
messages continue. Type `(session:assert 'clock-1-enabled)` to restore the fast clock.
`(session:pause)` and `(session:resume)` control the whole terminal session. Enter `(session:quit)` to
end it.

Next, read [How to write Lain](language-guide.md) or
[inspect the network and extend a running project](projects.md).
