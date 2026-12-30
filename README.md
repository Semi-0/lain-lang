# Lain

**An experimental programming language and a slightly excessive love letter.**

What if programming was less about telling a computer what to do next, and
more about describing a world in which computation continuously takes place?

Lain is an exploration of a different way of thinking about computation. Lain
expresses computation through networks of evolving information, relationships,
and dependencies.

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

## Quickstart

### Install

The first research preview targets **Linux x86_64 and ARM64**. The first
release is pending. Once `v0.1.0-alpha.1` appears on
[GitHub Releases](https://github.com/Semi-0/lain/releases), install the compiler
and runtime together. Use Bash, `curl`, `tar`, GNU coreutils, and `flock`.
The archive includes Java.

```bash
curl -fLO https://github.com/Semi-0/lain/releases/download/v0.1.0-alpha.1/install.sh
bash install.sh v0.1.0-alpha.1
export PATH="$HOME/.local/bin:$PATH"
lain --version
```

[Run from the pinned source build](examples/README.md#run-from-source) while the installer release is pending.

### 1. Print to the console

In a terminal, run:

```bash
lain
```

Paste these forms at the `lain>` prompt:

```lain
(define pulse (time:forever))

(-> pulse
    (console:echo "let's all love lain"))
```

The clock prints the greeting and its premise:

```text
let's all love lain
 [source: clock-1, premises: clock-1-enabled]
```

### 2. Draw the network

For a drawing, start `lain` with `lain-renderer` on `PATH`. After the
greeting is running, paste this separately at the prompt:
[Renderer setup](docs/reference/inspection.md#load-a-visualization-helper)

```lain
(|> (tracer:network pulse)
    (visualize)
    console:out)
```

`tracer:network` draws the connected top-level network around `pulse`
and filters out the trace and visualization calls.
<details>
<summary>Full CLI drawing</summary>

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
                                 |                               | |+------------+   +------------+
                                 |                               | || console:ec |   | :cell/anon |
                                 |                               +·v|     ho     |<·>|   ymous    |
                                 |                                  +------------+   +------------+
                                 |                                         ^
                                 |                                         |
                                 |                                         v
                                 |                                  +------------+
+------------+                   |+------------+                    | propagator |
| :cell/anon |                   || time:forev |                    | s.infra.id |
|   ymous    |^··················>|     er     |                    | s.NodeId@8 |
+------------++··················++------------+                    |  9db372e   |
                                 |       ^                          +------------+
                                 |       |                                +>
                                 |       |                                ||
                                 |       |                                ||
                                 |       |                                ||
                                 |       |                                ||
                                 |+------------+                          +v
                                 || propagator |                        +----+
                                 || s.infra.id |                        | -> |<······················+
                                 v| s.NodeId@4 |                        +----++·············+        |
                                  |  9f33027   |                          +<········+       |        |
                                  +------------+                          ||        |       |        |
                                         |                                ||        |       |        |
                                         |                                ||        |       |        |
                                         |                                ||        |       |        |
                                         |                                ||        |       |        |
                                         |                                <+        |       |        |
                                         |                            +-------+     |       |        |+----+
                                         |                           ^| pulse |     |       |        || -> |
                                         |                           |+-------+     |       |         +----+
                                         |                           |              |       |
                                         |                           |              |       |
                                         v···························+              |       |
                                  +------------+                                    |       |
                                  | [:compiler |                                    |       |
                                  | -2/definit |                                    |       |
                                  |    ion     |                                    |       |
                                  | #propagato |                                    |       v
                                  | rs.infra.i |                                    |+------------+
                                  | ds.NodeId{ |                                    || :cell/anon |
                                  |   :uuid    |                                    ||   ymous    |
                                  |   #uuid    |                                     +------------+
                                  | "5d599c23- |
                                  | 34df-3ab9- |
                                  | 9c34-bfc27 |
                                  | 5585796"}] |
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
- [Language, libraries, and host API reference](docs/reference/README.md)
- [Inspection and project extensions](docs/projects.md)
- [World API and situation calculus](docs/world-api.md)
- [Architecture and research status](docs/architecture.md)
- [Open problems and research questions](docs/open-problems.md)

## Project

Lain is an independently maintained research preview for experimentation.
Production use is outside the scope of this preview. Language and tooling
interfaces can change between previews.

Lain draws on Alexey Radul and Gerald Jay Sussman's
[*The Art of the Propagator*](https://dspace.mit.edu/entities/publication/295b4ade-7ab5-4787-b5d1-417905fe7ab0).


## Where to contribute

Researchers, artists, and programmers are welcome to [contribute](CONTRIBUTING.md).
Open your issue or pull request in the repository that owns the area:

| Repository | What belongs there |
| --- | --- |
| [lain](https://github.com/Semi-0/lain) | Public docs, tutorials, examples, project templates, and installation or release reports. |
| [lain-compiler](https://github.com/Semi-0/lain-compiler) | Language syntax, the reader and its diagnostics, and lowering programs to propagator networks. |
| [lain-runtime-clojure](https://github.com/Semi-0/lain-runtime-clojure) | The terminal CLI, live sessions, built-in project operators, Clojure extensions, the World API, and release build and installer code. |
| [lain-infrastructure](https://github.com/Semi-0/lain-infrastructure) | Cells, propagators, the network runner, and truth-maintenance primitives. |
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
