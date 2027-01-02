# Run the Lain browser editor locally

The editor opens a runnable model of a propagator scheduler. Send it a worker
network, watch the bound change, then follow the path back to a caller.
The model simulates a schedule. It does not execute propagators on parallel threads.

This is an experimental **alpha.4 development build**. The steps below use
a pinned editor and matching runtime, independent of the installed alpha.3 CLI.
They were tested on Linux ARM64. Other hosts have not been verified for this setup.

## Start the editor

Use Linux with Git, Bash, JDK 21 (including `jlink` on PATH), the Clojure CLI,
Node.js 22, npm, and Docker with the Compose plugin. The first build needs
internet access to fetch the runtime and dependencies. Use a trusted checkout
and trusted project code. Anyone who can reach the editor can run code and
modify the workspace. Keep it on loopback.

```bash
git clone https://github.com/Semi-0/lain-editor.git
cd lain-editor
git switch --detach af83afdb156650ee9554bcad12b3766780e60460
cd lab
bash prepare
bash local up -d
```

Open [the local editor](http://127.0.0.1:8471/). If the page is still
starting, check `bash local logs`. The two language workers run in separate
containers with networking disabled. The web service listens on the host's
loopback interface. The optional submission button writes to a local outbox.
It does not connect to a Codex account.

## Send a network as input

1. Choose **Start live**. The example initializes `bound` to 12.
2. Find `(define jobs (console:in))`. Enter `worker-a` without quotes,
   leave the first revision at 1, and press **Send**.
3. Look under `(console:out bound)`. The new value is **19**. The input
   submitted `(ttms:send jobs 1 worker-a)`. The existing
   `(ttms:scan jobs dispatch-job bound)` applies the step to the previous
   bound and the incoming worker.
4. Open **Sequence** to inspect observed changes. Hover over
   `cell-strongest` to see callers. Expand a branch with the arrow,
   jump with a line number, or choose **Pin** to keep just that branch
   under the source. A return arrow marks recursion.

The final `(|> (session:undefined) console:out)` displays a list of unresolved
applications. An empty list `[]` means the scan found none among the calls
realized so far. Run the scan again after changing definitions.

**Source callers** follow the current file, including branches that may
never run. **Realized callers** use retained runtime applications. Anonymous
calls and calls through ambiguous aliases can be absent. The
[Console and TTMS API](reference/libraries.md#console-io-and-events)
includes a smaller example using numbers.

## Edit, rerun and stop

Typing keeps earlier views visible. Fold a card with its header or use
**Remove** and **Restore outputs**. **Run** evaluates the buffer in a separate
snapshot. Live inputs continue to target the running project. To rebuild
that project from edited source, choose **Stop live**, then **Start live**.
Stopping discards its in-memory state.

**Save** updates `lab/work/runner.lain` and archives the previous revision in
`lab/work/history/`. Stop the local services from the same directory with
`bash local down`. Saved files remain on disk.
