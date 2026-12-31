# Lain

**An experimental programming language and a slightly excessive love letter.**

> **Research preview.** Expect bugs and inconsistencies in the language,
> tooling and documentation. Interfaces may change between previews.
> [Report a problem](https://github.com/Semi-0/lain-lang/issues) with a small example and what you expected.

[Install on Linux](#install) · [Download v0.1.0-alpha.2](https://github.com/Semi-0/lain-lang/releases/tag/v0.1.0-alpha.2) · [CLI guide](docs/cli.md)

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

Lain is an ongoing experiment. It is an invitation to explore what programming
might become when we begin with a different set of computational assumptions.

And ofc, let’s all love lain.

## Quickstart

### Install

The preview bundles the compiler, runtime, libraries and Java for
**Linux x86_64 and ARM64**. You need Bash, `curl`, `tar`, GNU coreutils and
`flock`. On NixOS, [enable nix-ld](docs/install.md) first.

```bash
curl -fLO https://github.com/Semi-0/lain-lang/releases/download/v0.1.0-alpha.2/install.sh
echo 'ce0e280e372ebffb737d270e97a442f2e288286c969b8650e69946342a7b2a8b  install.sh' | sha256sum -c - &&
  bash install.sh v0.1.0-alpha.2
export PATH="$HOME/.local/bin:$PATH"
lain version
lain help
```

Already have Lain? Run `lain update v0.1.0-alpha.2`. Your project stays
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

### When two answers disagree

What happens if two sources give the same cell different values? Try
this in a fresh `lain` session.

```lain
(define a 1)

(define a 2)

(console:out a)
```

```text
Contradiction in a
  1
  2
```

Both definitions still belong to the network. With named premises, Lain
can also show [which source supports each value](docs/language-guide.md#explain-a-contradiction)
and update the answer when you withdraw one.

### What if the rule itself changed?

Try a different definition in a child world. Start a fresh `lain` session
and paste these forms, or save them as `rewrite.lain` and run
`lain run rewrite.lain </dev/null`.

```lain
(load-lain "lain:world")

(define baseline 10)

(define root (world:current))

(define original
  (world:define root "candidate" "(+ baseline 1)"))

(define revised
  (world:rewrite original "candidate" "(- baseline 2)"))

(|> (data:vector (world:evaluate original "candidate")
                 (world:evaluate revised "candidate")
                 (world:evaluate root "baseline"))
    console:out)
```

```text
[11 8 10]
```

The original rule still gives `11`. The revision gives `8`. Both worlds
share the starting value `10`. [Run the example with its network diagram](docs/world-api.md#evaluate-a-candidate-definition).

## The language at a glance

A fact can be as small as “the west station read 7.” A `struct` gives
the parts of that observation names. A `cons` cell connects a head to a
tail. Here the head is a reading and the tail, `more`, can arrive later.

```lain
(define reading
  (struct
    'station 'west
    'value 7))

(define readings
  (cons reading more))
```

- `define` names a cell. `'west` is a symbol, `7` a number, `"west"` a string
  and `true` a Boolean. [Expressions and values](docs/language-guide.md#expressions-cells-and-scope)
- `(car readings)` gives the first reading. `((slot 'value) reading)` gives
  `7` even while `(cdr readings)` is waiting for the rest.
- A function is a callable `network`. A lazy `if` can
  [choose a function when its input arrives](docs/language-guide.md#bind-a-function-through-a-lazy-branch).
  It can also stop a tail-recursive call as soon as enough data is known.

[Guide to data structures and facts](docs/data-structures.md) · [Try summing an unfinished list](docs/language-guide.md#sum-an-unfinished-list).
The first sum prints immediately. Give the same network a second reading
and the next sum appears.

## Live session

The terminal already provides the clock, console, combinators and tracer.
Use `(load-lain "lain:ttms")` for [state updates](examples/ttms/README.md),
`(load-lain "lain:world")` for [worlds](docs/world-api.md) and
`(load-lain "lain:reflection")` for [network snapshots](docs/projects.md).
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
- [World API and situation calculus](docs/world-api.md)
- [Architecture and research status](docs/architecture.md)
- [Living capability catalog](docs/capabilities.md)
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
