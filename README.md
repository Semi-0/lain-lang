# Lain

**An experimental programming language and a slightly excessive love letter.**

Lain is a propagator-based language for coordinating live computations. Cells
hold information, and propagators contribute new information as their inputs
change. A single constraint can work in several directions. A clock, a user
input, or a changing premise can refine a network while it is running.

## Quickstart

The first research preview targets **Linux x86_64 and ARM64**. The first
release is pending. Once `v0.1.0-alpha.1` appears on
[GitHub Releases](https://github.com/Semi-0/lain/releases), install the compiler
and runtime together:

```bash
curl -fLO https://github.com/Semi-0/lain/releases/download/v0.1.0-alpha.1/install.sh
bash install.sh v0.1.0-alpha.1
export PATH="$HOME/.local/bin:$PATH"
lain --version
```

Save this as `hello.lain`:

```clojure
(-> (clock:in)
    (console:toggle "let's all love lain"))
```

Run `lain run hello.lain`. Each tick prints the greeting and an indented
line with the source and premise. Type `:pause` or `:resume` in the terminal
to control scheduling, and `:quit` to end the session.

- [Install and update](docs/install.md)
- [Language and runtime tutorial](docs/tutorial.md)
- [Inspection, project extensions, and the World API](docs/projects.md)
- [Architecture and research status](docs/architecture.md)
- [Open problems and research questions](docs/open-problems.md)

## Project

Lain is an independently maintained research preview for experimentation.
Language and tooling interfaces can change between previews. The [runtime](https://github.com/Semi-0/lain-runtime-clojure),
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
