# Lain

**An experimental programming language and a slightly excessive love letter.**

> **Research preview.** Expect bugs and inconsistencies in the language,
> tooling and documentation. Interfaces may change between previews.
> [Report a problem](https://github.com/Semi-0/lain-lang/issues) with a small example and what you expected.

[Install on Linux](#install) · [Download v0.1.0-alpha.4](https://github.com/Semi-0/lain-lang/releases/tag/v0.1.0-alpha.4) · [CLI guide](docs/cli.md)

What if programming was less about telling a computer what to do next, and
more about describing a world in which computation continuously takes place?

In Lain, everything is a network. A **cell** holds what we know so far.
A **propagator** connects cells and draws conclusions as information
arrives. If two cells hold a price and a quantity, for instance, a
multiplication propagator can fill in the total as soon as both are known.
The directions come from the connections you make. `(* price 3)` computes
the total. If you know the total and need the price, wire the reverse
operation too, `(-> (/ total 3) price)`. The [constraints guide](docs/language-guide.md#compose-directional-and-multidirectional-relationships)
shows how to combine several directions in one network.

Built upon the propagator model introduced by Alexey Radul and Gerald Jay
Sussman, Lain explores how partial information, multidirectional computation,
and dynamically evolving computational structures can become fundamental
elements of a programming language.

The project is motivated by an interest in computational systems that can remain
alive, open to modification, and responsive to changing circumstances — systems
that can accommodate multiple perspectives, reason with incomplete knowledge,
and evolve without necessarily starting over.

Possible directions include decentralized computation, experimental media and
live coding, interactive simulations, reactive knowledge systems, and reflective
programming environments. In these areas, Lain's computational model might
offer something different.

[Explore a running network in the browser editor](docs/editor.md).

Lain is an ongoing experiment. It is an invitation to explore what programming
might become when we begin with a different set of computational assumptions.

And ofc, let’s all love lain.

## Quickstart

### Install

The preview bundles the compiler, runtime, libraries and Java for
**Linux x86_64 and ARM64**. You need Bash, `curl`, `tar`, GNU coreutils and
`flock`. On NixOS, [enable nix-ld](docs/install.md) first.

```bash
curl -fLO https://github.com/Semi-0/lain-lang/releases/download/v0.1.0-alpha.4/install.sh
echo 'ce0e280e372ebffb737d270e97a442f2e288286c969b8650e69946342a7b2a8b  install.sh' | sha256sum -c - &&
  bash install.sh v0.1.0-alpha.4
export PATH="$HOME/.local/bin:$PATH"
lain version
lain help
```

Already have Lain? Run `lain update v0.1.0-alpha.4`. Your project stays
in its own directory. [Install and update](docs/install.md)

### Give Lain a few hypotheses. Let her choose.

You know the input is **5**. You know the output is **41**.
Somewhere in between, three little networks did the work.
You remember two possible definitions for each one. Which ones fit?

Start `lain` and paste the following forms, or save them as `choose.lain`
and run `lain run choose.lain`. The first line loads the search library
into this session. You can connect the question and its listeners before
any of the candidate definitions exist.

```lain
(load-lain "lain:ddb")

(define result
  (c (b (a 5))))

(<-> result 41)

(define report
  (ddb:solve result))

(|> report (slot 'value) console:out)

(|> report (slot 'premises) console:out)

(define a
  ((hypo-net 'plus-one) [x]
    (+ x 1)))

(define a
  ((hypo-net 'plus-ten) [x]
    (+ x 10)))

(define b
  ((hypo-net 'double) [x]
    (* x 2)))

(define b
  ((hypo-net 'triple) [x]
    (* x 3)))

(define c
  ((hypo-net 'minus-one) [x]
    (- x 1)))

(define c
  ((hypo-net 'minus-four) [x]
    (- x 4)))
```

Each `hypo-net` is a **hypothetical network**, one possible definition.
The wire fixes the target. The two listeners print the verified result and
the choices that support it. Their lines can arrive in either order.

```text
[[a plus-ten 1] [b triple 1] [c minus-four 1]]
41
```

Read left to right. Lain chose `plus-ten`, `triple` and `minus-four`.
The final `1` on each premise is its revision. Follow the [whole chain](examples/hypotheses/README.md#log-the-whole-chain)
from the answer back to the input, `[41 45 15 5]`.

The [complete example](examples/hypotheses/upstream.lain) also draws the
network. Try [a later hypothesis](examples/hypotheses/README.md#give-lain-another-hypothesis)
or [watch the list of answers grow](examples/hypotheses/README.md#watch-the-answer-list-grow).
Enter `(session:quit)` when you are done.

## The language at a glance

### Grow a Fibonacci list on demand

How long is the list? That depends on how much of it you read.

A Lain function is a **network that returns a cell**. Here that cell
holds a linked list. The first number is ready immediately. The rest
of the list waits for a reader.

Start a fresh `lain` session and paste these blocks in order. Everything
here comes with the terminal.

<!-- lain: session=lazy-fibonacci -->
```lain
(define fibonacci
  (network [a b]
    (let-cell [more]
      (when more
        (-> (fibonacci b (+ a b)) more))
      (cons a more))))

(define numbers (fibonacci 0 1))

(|> numbers car console:out)
```

```text
0
```

`let-cell` creates an empty cell called `more`. `cons` pairs the first
number `a` with that cell as its tail. `car` reads the number. Try
`(cdr numbers)` at the prompt. The tail is still `<pending>`.

Now ask for the first number **in the tail**.

<!-- lain: session=lazy-fibonacci -->
```lain
(|> numbers cdr car console:out)
```

```text
1
```

That’s `(car (cdr numbers))` written as a pipeline. Asking for a head
tells Lain the tail must be a pair. That’s enough to wake `when more`.
The recursive call builds the next pair from `b` and `a + b`, and `->`
connects it to the waiting tail.

### Read five numbers, then eight

`show-first` formats a prefix for the console. When only one number
remains to be printed, `car` is enough. For a longer prefix, it asks
for the next head before passing the tail to the recursive call.

<!-- lain: session=lazy-fibonacci -->
```lain
(define show-first
  (network [n xs]
    (cond [(<= n 0) ""
           (= n 1) (car xs)
           else (when (car (cdr xs))
                  (str (car xs) " " (show-first (- n 1) (cdr xs))))])))

(|> (show-first 5 numbers) console:out)

(|> (show-first 8 numbers) console:out)

(|> (show-first 3 numbers) console:out)
```

```text
0 1 1 2 3
0 1 1 2 3 5 8 13
0 1 1
```

All three readers use the same `numbers`. The second grows the list by
three pairs. The third reuses the start. The pairs you’ve requested stay
in the network.

The network `show-first` and the primitive `car` both return cells. You
can use either in an expression, just as you can use a constraint. See how
[`constraint:+` finds a missing Fibonacci number](docs/language-guide.md#the-missing-fibonacci-number).

### See the readers share the list

Ask Lain for the graph around `numbers`. The trace itself is a value
you can pass to another network.

<!-- lain: session=lazy-fibonacci -->
```lain
(|> (tracer:high-level numbers)
    (visualize)
    console:out)
```

The terminal prints the graph as EDN. The optional
[renderer](docs/reference/inspection.md#load-a-visualization-helper)
draws it in the console. Look for three `show-first` calls sharing the
same `numbers` cell. This view hides the recursion inside each call.

The drawing below comes from the file. Extra expressions you try at the
prompt add their own connections to the graph.

<details>
<summary>Full CLI drawing</summary>

```text
                                  +------------+                      +---+                                           +-----+
                                  | console:ou |                +·····| 0 |                                     +····>| car |
                                  |     t      |                |     +---+                                     |     +-----+
                                  +------------+                |                                               |        ·+
                                         ^                      |                                               |         |
                                         |                      |                                               |         |
                                         |                      |                                               |         |
                                         |         +-----------+|                           +---+               |         |
                                         |         | fibonacci |<···························| 1 |               |         |
                                         |         +-----------+                            +---+               |         |
                                         |               |                                                      |         |
                                         |               |                                                      |         |
                                         |               |                                                      |         |
    +---+                         +------------+         |                                               +-----+|         |
    | 8 |························>| show-first |<··+     |     +········································>| cdr ||         |
    +---+                         +------------+   |     |     |                                         +-----+          |
                                                   |     |     |                                                          |
                                                   |     |     |                                                          |
                                                   |     |     |                                                          |
                                                   |     |     |                                                          |
                                                   |     |     |                                                          |
                                                   |     |     |                                                          |
                                                   |     v     |                                                          v
                                                   |+---------+|              +-----+                              +------------+
                               +···················+| numbers |+·············>| car |··+                           | console:ou |
                               |                    +---------+               +-----+  |                           |     t      |
                               |                         |                             |                           +------------+
                               |                         |                             |
                               |                         |                             |
                               |                         |                             |
                               |                         |                             |
                               |                         +>                            |
                 +------------+|                   +------------+                      |
              +··| show-first |v                  || show-first |^                     |
              |  +------------+                   |+------------+|                     |
              |         ^                         |              |                     |
              |         |                         |              |                     |
              |         |                         |              |                     |
              |         |                         |              |                     |
              |        ·+                         |              |                     |
+------------+|      +---+                        |              |                     |+------------+
| console:ou ||      | 5 |                        |              |                     || console:ou |
|     t      |v      +---+                        |              |                     v|     t      |
+------------+                                    |              |                      +------------+
                                                  |              |
                                                  |              |
                                                  |              |
                                  +------------+  |              |                          +---+
                                  | console:ou |  |              +··························| 3 |
                                  |     t      |<·+                                         +---+
                                  +------------+
```

</details>

[Run the whole file](examples/guide/lazy-fibonacci.lain) with
`lain run examples/guide/lazy-fibonacci.lain` from this checkout.
[Full output](examples/rendered.md#a-lazy-fibonacci-list) ·
[Lists and slots](docs/language-guide.md#structures-and-partial-lists) ·
[Primitives and libraries](docs/reference/libraries.md) ·
[Inspect a network snapshot](docs/reference/inspection.md#inspect-a-frozen-network-snapshot)

## Live session

The terminal already provides the clock, console, combinators and tracer.
Use `(load-lain "lain:ttms")` for [state updates](examples/ttms/README.md)
and `(load-lain "lain:reflection")` for [network snapshots](docs/reference/inspection.md#inspect-a-frozen-network-snapshot).
[Run any example](examples/README.md) with `lain run PATH`, or continue
interactively with `lain repl PATH`.

### 1. Print to the console

Start a live session.

```bash
lain
```

Paste these forms at the `lain>` prompt.

<!-- lain: session=greeting -->
```lain
(define pulse (time:forever))

(-> pulse
    (console:echo "let's all love lain"))
```

The clock prints the greeting, its logical timestamp, and its supporting premise.

```text
let's all love lain
 [source: clock-1, timestamp: 1, premises: clock-1-enabled]
```

### 2. Draw the network

For a drawing, start `lain` with `lain-renderer` on `PATH`. After the
greeting is running, paste this separately at the prompt.
[Renderer setup](docs/reference/inspection.md#load-a-visualization-helper)

<!-- lain: session=greeting -->
```lain
(|> (tracer:high-level pulse)
    (visualize)
    console:out)
```

`tracer:high-level` draws how the clock and the greeting feed into
`console:echo`.
<details>
<summary>Full CLI drawing</summary>

```text
                                              +------------+
                                              |   "let's   |
                                           +··|  all love  |
                                           |  |   lain"    |
                                           |  +------------+
                                           |
                                           |
                                           |
                             +------------+|
                             | console:ec ||
                          +·>|     ho     |v
                          |  +------------+
                          |
                          |
                          |
                 +-------+|
                ^| pulse ||
                |+-------+
                |
                |
                |
+------------+  |
| time:forev |  |
|     er     |··+
+------------+
```

</details>

[CLI walkthrough](docs/cli.md#2-draw-the-network)

Enter `(session:pause)` or `(session:resume)` to control the clock.
`(session:help)` lists the other calls, and `(session:quit)` ends the session.
[Language and library API](docs/reference/libraries.md) · [Combined example file](examples/hello.lain) · [Rendered examples](examples/rendered.md)

- [Install and update](docs/install.md)
- [Language and runtime tutorial](docs/tutorial.md)
- [How to write Lain](docs/language-guide.md)
- [Run the examples](examples/README.md)
- [Turn a reading into a state update](docs/data-structures.md#turn-a-ttms-reading-into-a-state-update) with [versioned inputs](examples/ttms/README.md)
- [Language, libraries, and host API reference](docs/reference/README.md)
- [Load a library](docs/reference/libraries.md#load-a-library) or [find a missing import](docs/projects.md#find-a-missing-import)
- [Inspection and project extensions](docs/projects.md)
- [Choosing hypotheses and inspecting the search tree](examples/hypotheses/README.md)
- [Experimental World API and situation calculus](docs/world-api.md)
- [Architecture and research status](docs/architecture.md)
- [Living capability catalog](docs/capabilities.md)
- [Can a cell learn where to search?](docs/2027-01-02-choice-cells.md) — concurrent search experiments and benchmarks
- [When should Lain split a search?](docs/2027-01-02-concurrent-search.md) — concurrent cell updates and adaptive partitioning
- [Research agenda and open problems](docs/open-problems.md), including [Computation as Data](docs/open-problems.md#computation-as-data)

## Project

Lain is independently maintained. This preview is intended for experiments
and is unsuitable for production use.

Lain draws on Alexey Radul and Gerald Jay Sussman's
[*The Art of the Propagator*](https://dspace.mit.edu/entities/publication/295b4ade-7ab5-4787-b5d1-417905fe7ab0).


## Where to contribute

Researchers, artists, and programmers are welcome to [contribute](CONTRIBUTING.md).
Join the [Lain Discord](https://discord.gg/VnGD9TZZE) to ask questions and share what you're building.

Open your issue or pull request in the repository that owns the area:

| Repository | What belongs there |
| --- | --- |
| [lain-lang](https://github.com/Semi-0/lain-lang) | Public docs, tutorials, examples, project templates, and installation or release reports. |
| [lain-compiler](https://github.com/Semi-0/lain-compiler) | Language syntax, the reader and its diagnostics, and lowering programs to propagator networks. |
| [lain-runtime-clojure](https://github.com/Semi-0/lain-runtime-clojure) | The terminal CLI, live sessions, built-in project operators, Clojure extensions, DDB, the World API, and release build and installer code. |
| [lain-infrastructure](https://github.com/Semi-0/lain-infrastructure) | Cells, propagators, the network runner, and truth-maintenance primitives. |
| [datalog-research](https://github.com/Semi-0/datalog-research) and [Heuristic](https://github.com/Semi-0/heuristic) | Research experiments on structural inference and World search. The installed solver lives in the runtime. |
| [lain-editor](https://github.com/Semi-0/lain-editor) | The editor interface, interactive inspection, and editor integration. |
| [lain-renderer](https://github.com/Semi-0/lain-renderer) | The optional terminal graph renderer. Its standalone source release is in preparation. |

The runtime's dependency manifest pins the compiler and infrastructure
revisions. The [release workflow](docs/releasing.md) packages them into one
installable bundle.

### Maintainer and contributors

- [Semi-0](https://github.com/Semi-0) maintains and contributes to Lain.

## License

The independently implemented code in this repository is [MIT licensed](LICENSE).
See the [distribution terms](docs/releasing.md#distribution-terms) for the
core bundle and optional renderer.
