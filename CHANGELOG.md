# Changelog

## Unreleased · alpha.4 candidate

- Declare an input with `(console:in)`. The [editor](docs/editor.md) shows a field for that declaration. Ordinary empty cells remain free of UI controls.

- `(session:undefined)` returns a snapshot of unresolved applications through
  its output cell. In files, print the result with
  `(|> (session:undefined) console:out)`. In the REPL, a bare query displays
  its result. Repeat the query after adding a definition.
- Load `(load-lain "lain:sequence")` before the computation to collect
  changes to observed cells. Use
  `(|> (tracer:sequence answer) (visualize:sequence) console:out)`
  to inspect the recorded order. The journal keeps the latest 4,096 changes
  per project. This is an observation of execution order, not a timing profile.

## v0.1.0-alpha.3 (research preview)

- Upstream DDB skips temporary networks for absent fields. Reflected slots
  keep their live cells, and derived node IDs stay stable across upgrades.
- A live `ddb:solve-all` query accepts a true clocked predicate and clears
  the previous answer and its premises when the evidence changes.
- Conflicts follow named bindings. Conditional readings retain the current
  branch's premises and source revisions. Repeating an unchanged revision
  around a feedback loop no longer advances its clock.
- Hypothetical networks can return finite recursive lists, supported record
  fields and callable networks. An implicitly delayed list tail behind a
  premise can still remain pending.
- After an append to a closed composition of pure calls, DDB can reuse
  justified answers and exclusions. Changes to the question or an input
  can require a fresh search.

## v0.1.0-alpha.2 (research preview)

- See incompatible definitions and the active premises for conflicting
  claims in `console:out` and at the prompt. A listener stays connected
  through retraction and recovery.
- Start the terminal quietly. Meander still rewrites versioned blocks
  and loads on the first such edit.
- Keep each console listener on its latest revision when a nested
  computation settles during output delivery.
- Run the examples with `lain run PATH` and continue interactively with
  `lain repl PATH`. The installed compiler resolves lexical references in
  a live frame, including calls waiting for definitions in a captured scope.
- Import `lain:world`, `lain:ddb`, `lain:ttms` and `lain:reflection` using
  `load-lain`. Files resolve sibling imports from their entry directory.
- Use named hypothetical networks, finite domains, upstream choice and
  situation-based search without a separate project compiler.
- Inspect nested calls with `(session:undefined)`. Follow the answer,
  selected premises and pruned or conflicting branches in the examples.
- Keep conditional values responsive to both timestamped inputs. A wire
  installed by a branch still persists when the condition changes.
- Migrate World projects by replacing the old manifest flag with
  `(load-lain "lain:world")` in the source. For the previous TTMS
  companion, use `(load-lain "lain:ttms")` and `ttms:send`.
- Run the public programs with the installed command in CI. Compare every
  file in the offline VM rebuild with the staged distribution.

## v0.1.0-alpha.1 (research preview)

Expect bugs and inconsistencies. Please include a minimal example in reports.

- Ship the first integrated terminal preview for Linux x86_64 and ARM64.
- Show commands with `lain help`, `lain -h` or `lain --help` and the installed version with `lain version` or `lain --version`.
- Include the compiler, runtime, clock inputs, truth maintenance, inspection,
  and project-local session extensions.
- Use `time:in` and `time:forever` for periodic inputs and `console:echo` to
  print a message on each arrival.
- Export topology as EDN for the standalone Lain Renderer.
- Add a quickstart, a layered tutorial, and a Clojure extension template.
- Enable the experimental World library in projects with `{:world true}`.
- Include a separate [TTMS source project](https://github.com/Semi-0/lain-lang/tree/v0.1.0-alpha.1/examples/ttms) with
  `ttms:init`, `ttms:scan`, numeric events and network-valued transitions.
- Check documented programs in their declared runtime environments and
  [inspect unresolved operators](docs/projects.md#find-a-missing-import).
