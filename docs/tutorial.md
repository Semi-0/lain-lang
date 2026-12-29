# From a clock to a constraint

## Cells and propagators

Run [`hello.lain`](../examples/hello.lain) with `lain run examples/hello.lain`.
`time:forever` is another name for `time:in`. The clock contributes a tick about
once per second by default. `->` connects its cell to `console:echo`, which emits
the supplied greeting for each arrival. The next line shows the source and
supporting premise.

A cell can begin with no information. A propagator can fill it once its inputs
supply enough information. In [`constraints.lain`](../examples/constraints.lain),
`constraint:+` relates two terms and their sum. Give it `a = 2` and `total = 5`
and the network can infer `b = 3`. The same relation can infer the total from
both terms. Individual propagators define the directions that they support.

## Composition and behaviors

[`composition.lain`](../examples/composition.lain) defines first-class
behaviors with `network` and names them with `define`. `compose` builds a
callable from two stages, applying the rightmost stage first. `|>` feeds a cell
through stages in the order written. The example prints `42`.

Use `let-cell` for local open cells, `list` for a sequence, and `struct` for
named slots. Lain source supports vectors in syntax such as parameter lists.
The host-side `lain.edn` manifest uses EDN and has its own syntax.

## A live session and its premises

Run [`clocks.lain`](../examples/clocks.lain) with `lain run examples/clocks.lain`.
The two clocks contribute the same message on different schedules. Enter
`:retract fast-enabled` and watch the slow clock continue. Enter
`:assert fast-enabled` to re-enable the fast clock. A shared premise would let
one change affect both configured sources.

The terminal accepts `:pause`, `:resume`, `:status`, and `:quit`. To work on the
network itself, continue with [project sessions and inspection](projects.md).
