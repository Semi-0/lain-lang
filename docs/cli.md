# Lain CLI

Run `lain` from your terminal to open a live session. With the installer
release still pending, define the source-build command in your shell first.
[Run from the pinned source build](../examples/README.md#run-from-source) · [Install and update](install.md)

| Command | What it opens |
| --- | --- |
| `lain` | An interactive session in the current directory. Paste Lain expressions and enter session commands at the same prompt. |
| `lain repl FILE` | Load an entry file, then continue typing Lain forms and session commands. |
| `lain run FILE` | Load an entry file and accept session commands. Use `repl` to enter additional expressions after loading a file. |
| `lain --help` | Print the CLI usage. |
| `lain --version` | Print the installed release version. A source build prints `dev`. |
| `lain update VERSION` | With the installed launcher, select a published release. |

A bare session looks for `lain.edn` in the current directory. Opening a file
looks for it alongside the file. The manifest can load Lain sources and
host extensions before you start typing. [Project extensions](projects.md#extend-a-project)

## Paste a clock directly into the session

Run `lain` and paste these two forms at the prompt:

```clojure
(define heartbeat (time:in 500))

(-> heartbeat
    (console:echo "let's all love lain"))
```

`lain>` awaits a new form. `...>` means the form spans more than one line.
The clock keeps ticking while the session waits for input. Its output
includes the source and premise:

```text
let's all love lain
 [source: clock-1, premises: clock-1-enabled]
```

Paste another expression to attach a second consumer to the same clock:

```clojure
(|> heartbeat
    (event:substitute "live session extended")
    console:out)
```

Both consumers now receive ticks. Enter `:retract clock-1-enabled` to
withdraw that clock's premise, then `:assert clock-1-enabled` to restore
it. Lain forms entered in the REPL live for the duration of the session.

## Commands at the prompt

| Command | What it does |
| --- | --- |
| `:help` | List the session commands. |
| `:pause`, `:resume` | Pause or resume delivery from the session's clocks. |
| `:status` | Show the paused flag and current clock premises. |
| `:assert NAME`, `:retract NAME` | Set a known clock premise active or inactive. Type its name without the colon. |
| `:topology`, `:topology LABEL` | Show the full network or the graph connected to a named root. Try `:topology heartbeat`. |
| `:calls NAME` | Show the call graph for a named callable. |
| `:undefined` | List unresolved operator applications. |
| `:replay NAME INDEX` | Display a stored trace frame. Index zero is the first frame in that history window. |
| `:export-topology FILE` | Write the topology as EDN to a new file. |
| `:extend` | Install newly added source or extension entries from `lain.edn`. |
| `:restart` | Reload the entry file and manifest in a fresh session through the installed launcher. With the source-build function, run the command again when it exits. |
| `:quit` | End the session. |

With the optional renderer on `PATH`, the terminal can draw inspection
graphs directly. It can also export the topology to a separate renderer
process. [Trace and call-graph examples](reference/inspection.md)

## Evaluate expressions from a shell

A non-interactive input stream can submit forms to bare `lain` as well:

```bash
printf '%s\n' '(define answer 41)' '(+ answer 1)' ':quit' | lain
```

```text
42
```
