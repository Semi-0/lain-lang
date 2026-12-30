# Lain CLI

Run `lain` from your terminal to open a live session. With the installer
release still pending, define the source-build command in your shell first.
[Run from the pinned source build](../examples/README.md#run-from-source) · [Install and update](install.md)

| Command | What it opens |
| --- | --- |
| `lain` | An interactive session in the current directory. Paste Lain expressions and enter session commands at the same prompt. |
| `lain repl FILE` | Load an entry file, then continue typing Lain forms and session commands. |
| `lain run FILE` | Load an entry file, then accept Lain forms and show their console effects. Use `repl` to also see each expression’s result. |
| `lain --help` | Print the CLI usage. |
| `lain --version` | Print the installed release version. A source build prints `dev`. |
| `lain update VERSION` | With the installed launcher, select a published release. |

A bare session looks for `lain.edn` in the current directory. Opening a file
looks for it alongside the file. The manifest can load Lain sources and
host extensions before you start typing. [Project extensions](projects.md#extend-a-project)

## 1. Print to the console

Run `lain` and paste these forms. `lain>` awaits a new form, and `...>`
continues a form across lines.

```lain
(define pulse (time:forever))

(-> pulse
    (console:echo "let's all love lain"))
```

```text
let's all love lain
 [source: clock-1, premises: clock-1-enabled]
```

Enter `(session:retract 'clock-1-enabled)` to withdraw that clock's premise,
then `(session:assert 'clock-1-enabled)` to restore it. Forms entered at the
prompt live for the duration of the session.

## 2. Draw the network

Set up the renderer on `PATH` before starting `lain`. In the same session
as the greeting, paste this form to draw the connected top-level network
around `pulse`. The `tracer:network` preset filters out the tracing and
visualization calls.
[Renderer setup](reference/inspection.md#load-a-visualization-helper)

```lain
(|> (tracer:network pulse)
    (visualize)
    console:out)
```

This REPL run sent **14 nodes and 21 edges** to the renderer.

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

The [combined clock example](../examples/hello.lain) uses the same preset.
[Complete drawing from the file](../examples/rendered.md#greeting-clock)

For the whole program's current semantic graph, enter `(session:topology)`.
[Graph scope and renderer settings](reference/inspection.md#graph-scope-and-renderer-settings)

## Session expressions

These are ordinary Lain calls. Quote a name passed as data, and use a string
for a file path.

| Expression | Effect |
| --- | --- |
| `(session:help)` | List the terminal control calls. |
| `(session:pause)`, `(session:resume)` | Pause or resume delivery from the session's clocks. |
| `(session:status)` | Show the paused flag and current clock premises. |
| `(session:assert 'name)`, `(session:retract 'name)` | Set a known clock premise active or inactive. |
| `(session:topology)`, `(session:topology 'pulse)` | Show the full network or the graph connected to a named root. |
| `(session:calls 'name)` | Show the call graph for a named callable. |
| `(session:undefined)` | List unresolved operator applications. |
| `(session:replay 'history 0)` | Display a stored trace frame. Index zero is the first frame in that history window. |
| `(session:export-topology "topology.edn")` | Write the topology as EDN to a new file. |
| `(session:extend)` | Install newly added source or extension entries from `lain.edn`. |
| `(session:restart)` | Reload the entry file and manifest in a fresh session through the installed launcher. With the source-build function, run the command again when it exits. |
| `(session:quit)` | End the session. |

With the optional renderer on `PATH`, the terminal can draw inspection
graphs directly. It can also export the topology to a separate renderer
process. [Trace and call-graph examples](reference/inspection.md)

## Evaluate expressions from a shell

A non-interactive input stream can submit forms to bare `lain` as well:

```bash
printf '%s\n' '(define answer 41)' '(+ answer 1)' '(session:quit)' | lain
```

```text
42
```
