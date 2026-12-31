# Changelog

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
- Include a separate [TTMS source project](examples/ttms/README.md) with
  `ttms:init`, `ttms:scan`, numeric events and network-valued transitions.
- Check documented programs in their declared runtime environments and
  [inspect unresolved operators](docs/projects.md#find-a-missing-import).
