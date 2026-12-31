# Lain

**An experimental programming language and a slightly excessive love letter.**

> **Research preview.** Expect bugs and inconsistencies in the language,
> tooling and documentation. Interfaces may change between previews.
> [Report a problem](https://github.com/Semi-0/lain/issues) with a small example and what you expected.

[Install on Linux](#install) · [Download v0.1.0-alpha.1](https://github.com/Semi-0/lain/releases/tag/v0.1.0-alpha.1) · [CLI guide](docs/cli.md)

What if programming was less about telling a computer what to do next, and
more about describing a world in which computation continuously takes place?

In Lain, everything is a network. A **cell** holds what we know so far.
A **propagator** connects cells and draws conclusions as information
arrives. If two cells hold a price and a quantity, for instance, a
multiplication propagator can fill in the total as soon as both are known.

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

And of course, Let’s all love lain.

## Quickstart

### Give Lain a few hypotheses. Let her choose.

You know the input is **5**. You know the output is **41**.
Somewhere in between, three little networks did the work.
You remember two possible definitions for each one. Which ones fit?

Try the [example](examples/hypotheses/upstream.lain) with Git, Java 21
and the Clojure CLI. The first run downloads the pinned project dependencies.

```bash
git clone https://github.com/Semi-0/lain.git
cd lain/examples/hypotheses
clojure -M:solve
```

Build the chain, connect its output to the fact `41`, and attach the solver
and the console. You can do all of that **before** defining `a`, `b`, or `c`.
From the nested calls, Lain knows it needs one choice each for `a`, `b`
and `c`. Each `hypo-net` is a **hypothetical network**, one possible
definition.

<!-- lain: runner=solve -->
```lain
(define result
  (c (b (a 5))))

(<-> result 41)

(ddb:solve result)

(console:out result)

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

Lain stops at the first combination that works. The console prints the
value and the evidence that supports it.

```text
41
[[a plus-ten 1] [b triple 1] [c minus-four 1] [observation 41 1]]
{:status :satisfied}
```

Read the second line from left to right. Lain chose `plus-ten` for `a`,
`triple` for `b`, and `minus-four` for `c`. That takes 5 to 15 to 45 to
**41**, which agrees with your observation. The final number in each
entry is its logical timestamp.

**Dependency-directed backtracking (DDB)** uses the reasons a choice
failed to decide what to change. Here, `minus-one` would need 42 from
`b`. None of the combinations of `a` and `b` can produce 42, so Lain
can rule out that whole branch.

To see the intermediate values from `c` back to the input, run
`clojure -M:solve chain.lain`. The [console example](examples/hypotheses/README.md#log-the-whole-chain)
prints `[41 45 15 5]` and the premises that explain it.

You can also [give her a new hypothesis
in a running session](examples/hypotheses/README.md#give-lain-another-hypothesis)
or [ask for every answer](examples/hypotheses/README.md#watch-the-answer-list-grow).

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

Start in a fresh terminal outside the hypotheses project for the greeting
and drawing below. The solver above has its own project dependencies.

### Install

The [first research preview](https://github.com/Semi-0/lain/releases/tag/v0.1.0-alpha.1) bundles the compiler, runtime and Java for **Linux x86_64 and ARM64**.
Use Bash, `curl`, `tar`, GNU coreutils and `flock`. On NixOS,
[enable nix-ld](docs/install.md) first.

```bash
curl -fLO https://github.com/Semi-0/lain/releases/download/v0.1.0-alpha.1/install.sh
bash install.sh v0.1.0-alpha.1
export PATH="$HOME/.local/bin:$PATH"
lain version
lain help
```

Use `lain help` in your shell and `(session:help)` at the live prompt.
[Install and update](docs/install.md) · [Run from source](examples/README.md#run-from-source)

The first preview also includes a [TTMS source project](examples/ttms/README.md)
for experiments with state updates. Run it from this checkout with Java 21
and Clojure CLI. It has its own dependencies and runs separately from
the terminal installer.

### 1. Print to the console

In a terminal, run:

```bash
lain
```

Paste these forms at the `lain>` prompt:

<!-- lain: session=greeting -->
```lain
(define pulse (time:forever))

(-> pulse
    (console:echo "let's all love lain"))
```

The clock prints the greeting, its logical timestamp, and its supporting premise:

```text
let's all love lain
 [source: clock-1, timestamp: 1, premises: clock-1-enabled]
```

### 2. Draw the network

For a drawing, start `lain` with `lain-renderer` on `PATH`. After the
greeting is running, paste this separately at the prompt:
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
- [Turn a reading into a state update](docs/data-structures.md#turn-a-ttms-reading-into-a-state-update) with the [TTMS companion](examples/ttms/README.md)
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
| [lain](https://github.com/Semi-0/lain) | Public docs, tutorials, examples, project templates, and installation or release reports. |
| [lain-compiler](https://github.com/Semi-0/lain-compiler) | Language syntax, the reader and its diagnostics, and lowering programs to propagator networks. |
| [lain-runtime-clojure](https://github.com/Semi-0/lain-runtime-clojure) | The terminal CLI, live sessions, built-in project operators, Clojure extensions, the World API, and release build and installer code. |
| [lain-infrastructure](https://github.com/Semi-0/lain-infrastructure) | Cells, propagators, the network runner, and truth-maintenance primitives. |
| [datalog-research](https://github.com/Semi-0/datalog-research) and [Heuristic](https://github.com/Semi-0/heuristic) | Structural inference, upstream choice, and the World search driver. |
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
