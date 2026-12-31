# Lain CLI

Run `lain help` in your terminal to see all commands without loading a
project. Run `lain` to open a live session, then enter `(session:help)`
to see the available controls.

[Install and update](install.md) · [Run a bundled example](install.md#run-a-bundled-example) · [Optional source build](../examples/README.md#run-from-source)

| Command | What it opens |
| --- | --- |
| `lain` | An interactive session in the current directory. Paste Lain expressions and enter session commands at the same prompt. |
| `lain repl [FILE]` | Optionally load an entry file, then continue typing Lain forms and session commands. |
| `lain run FILE` | Load an entry file, then accept Lain forms and show their console effects. Use `repl` to also see each expression’s result. |
| `lain help`, `lain --help`, `lain -h` | Print commands, options and examples. |
| `lain version`, `lain --version` | Print the installed release version. A source build prints `dev`. |
| `lain update VERSION` | With the installed launcher, select a published release. |

A bare session looks for `lain.edn` in the current directory. Opening a file
looks for it alongside the file. The manifest can load Lain sources and
host extensions before you start typing. [Project extensions](projects.md#extend-a-project)

`(load-lain "math.lain")` looks beside the entry file. Relative paths in
the same session continue to use that directory, including forms submitted
later. A bare `lain` uses the current directory. Use `(load-lain "lain:world")`,
`(load-lain "lain:ddb")`, `(load-lain "lain:ttms")` or
`(load-lain "lain:reflection")` to install a bundled package once per session.
[Import table](reference/libraries.md#load-a-library)

When a cell is waiting for information, the prompt shows `<pending>`.
For incompatible values, enter the cell's name or attach `console:out`.
Lain shows the conflict and the available supporting premises with their
revisions. [Follow a conflict and its resolution](language-guide.md#explain-a-contradiction).

## 1. Print to the console

Run `lain` and paste these forms. `lain>` awaits a new form, and `...>`
continues a form across lines.

<!-- lain: session=greeting -->
```lain
(define pulse (time:forever))

(-> pulse
    (console:echo "let's all love lain"))
```

```text
let's all love lain
 [source: clock-1, timestamp: 1, premises: clock-1-enabled]
```

The timestamp orders events from `clock-1`. It is a logical counter.
For a value supported by explicit TTMS premises, the console lists each active
premise with its own epoch, such as `calibration@3, confirmation@7`. A plain
value prints by itself. [Truth maintenance](reference/libraries.md#truth-maintenance)

Enter `(session:retract 'clock-1-enabled)` to withdraw that clock's premise,
then `(session:assert 'clock-1-enabled)` to restore it. Forms entered at the
prompt live for the duration of the session.

## 2. Draw the network

Set up the renderer on `PATH` before starting `lain`. In the same session
as the greeting, paste this form to draw the source-level flow around
`pulse`. The preset groups runtime wiring under the calls that use it.
[Renderer setup](reference/inspection.md#load-a-visualization-helper)

<!-- lain: session=greeting -->
```lain
(|> (tracer:high-level pulse)
    (visualize)
    console:out)
```

This REPL run sent **4 nodes and 3 edges** to the renderer.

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

The [combined clock example](../examples/hello.lain) uses the same preset.
[Complete drawing from the file](../examples/rendered.md#greeting-clock)

For the whole program's current semantic graph, enter `(session:topology)`.
[Graph scope and renderer settings](reference/inspection.md#graph-scope-and-renderer-settings)

## Search over competing definitions

From the checkout, run `lain run examples/hypotheses/upstream.lain`.
For an interactive question, run `lain` and paste this complete program.
It imports the bundled library and waits for a definition that fits.

```lain
(load-lain "lain:ddb")

(define apply-to
  (network [transform x]
    (transform x)))

(define result
  (apply-to (ddb:choice f) 5))

(<-> result 15)

(define report
  (ddb:solve result))

(|> report (slot 'value) console:out)

(|> report (slot 'premises) console:out)

(define f
  ((hypo-net 'one) [x]
    (+ x 1)))

(define f
  ((hypo-net 'ten) [x]
    (+ x 10)))
```

The result is `15`, supported by `[[f ten 1]]`. `(ddb:choice f)` passes
the chosen network into another network. Try [a live question](../examples/hypotheses/README.md#give-lain-another-hypothesis)
or [enumeration](../examples/hypotheses/README.md#watch-the-answer-list-grow).
Both use the same [DDB library](reference/libraries.md#dependency-directed-backtracking).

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

If a call stays pending, [scan the session and load the missing network](projects.md#find-a-missing-import).
The [library guide](reference/libraries.md#load-a-library) lists which names
are available at startup and which projects supply additional operators.

## Evaluate expressions from a shell

A non-interactive input stream can submit forms to bare `lain` as well:

```bash
printf '%s\n' '(define answer 41)' '(+ answer 1)' '(session:quit)' | lain
```

```text
42
```
