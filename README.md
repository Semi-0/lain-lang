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

### Open a live session

Create a project directory and save this as `hello.lain` inside it:

```clojure
(-> (time:forever)
    (console:echo "let's all love lain"))
```

From that directory, run `lain run hello.lain`. Each tick prints a greeting
and an indented line with its source and premise.

```text
let's all love lain
 [source: clock-1, premises: clock-1-enabled]
```

Enter commands in the same terminal while the program runs. Use `:pause` to
stop the clock and `:resume` to continue. Try `:export-topology topology.edn`
to save the network graph and `:quit` to end the session.

- [Install and update](docs/install.md)
- [Language and runtime tutorial](docs/tutorial.md)
- [Language, libraries, and host API reference](docs/reference/README.md)
- [Inspection, project extensions, and the World API](docs/projects.md)
- [Architecture and research status](docs/architecture.md)
- [Open problems and research questions](docs/open-problems.md)

## Project

Lain is an independently maintained research preview for experimentation.
Production use is outside the scope of this preview. Language and tooling
interfaces can change between previews. The [runtime](https://github.com/Semi-0/lain-runtime-clojure),
[compiler](https://github.com/Semi-0/lain-compiler), and
[infrastructure](https://github.com/Semi-0/lain-infrastructure) supply this
release. The [editor](https://github.com/Semi-0/lain-editor) and optional
[renderer](https://github.com/Semi-0/lain-renderer) are separate projects.

Lain draws on Alexey Radul and Gerald Jay Sussman's
[*The Art of the Propagator*](https://dspace.mit.edu/entities/publication/295b4ade-7ab5-4787-b5d1-417905fe7ab0).
Its name and tone come from *Serial Experiments Lain*.

Researchers, artists, and programmers are welcome to [contribute](CONTRIBUTING.md).
The independently implemented code in this repository is [MIT licensed](LICENSE).
See the [distribution terms](docs/releasing.md#distribution-terms) for the
core bundle and optional renderer.
