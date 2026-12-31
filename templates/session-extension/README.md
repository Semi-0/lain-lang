# Session extension template

From the top of the public Lain repository, copy the template into a fresh
directory and run the project.

```bash
cp -R templates/session-extension my-lain-project
cd my-lain-project
lain run main.lain
```

It prints `hello from the project`. Enter `(session:quit)` to exit.

The entry program reads the project label and calls the custom primitive:

<!-- lain: project=templates/session-extension -->
```lain
(load-lain "src/messages.lain")

(define greeting (project:greet project-label))

(|> greeting console:out)

(|> (tracer:high-level greeting)
    (visualize)
    console:out)
```

Captured from `main.lain`.

<details>
<summary>Full CLI drawing</summary>

```text
                                                 +------------+
                                                 | project-la |
                                              +··|    bel     |
                                              |  +------------+
                                              |
                                              |
                                              |
                                +------------+|
                                | project:gr ||
                               ||    eet     |v
                               |+------------+
                               |
                               |
                               |
                 +----------+  |
                || greeting |<·+
                |+----------+
                |
                |
                |
+------------+  |
| console:ou |  |
|     t      |<·+
+------------+
```

</details>

- `main.lain` connects the custom primitive to the console.
- `src/messages.lain` supplies a project binding through `load-lain`.
- `greeting.clj` registers `project:greet` using the [Clojure session extension API](../../docs/reference/host.md#project-extensions).
- `lain.edn` gives the factory symbol and project-relative script path.

To use a JVM library, place the JAR and any required runtime dependency JARs
in the project and add their paths to `:jars` on the extension entry. Lain loads
these files for the project. Build or fetch the JARs with your project's usual
tools before running Lain.

Use `(session:extend)` for additional manifest entries and `(session:restart)` for changes to
existing entries or files. `lain update VERSION` leaves this directory and its
libraries in place. The extension runs as host code with your account's
permissions, so use projects and libraries you trust.

## Add a project-local Java dependency

In your copy of the template, use a JDK with `javac` and `jar` to build
[`Greeting.java`](java/Greeting.java). The runtime installer already supplies
Java for running the project.

```bash
mkdir -p build/classes lib
javac --release 17 -d build/classes java/Greeting.java
jar --create --file lib/greeting.jar -C build/classes .
```

Replace `lain.edn` with this manifest:

```clojure
{:extensions [{:id :example/greeting
               :script "greeting.clj"
               :factory example.greeting/bundle
               :jars ["lib/greeting.jar"]}]}
```

In `greeting.clj`, change `(message output label)` to:

```clojure
(message output (projectlib.Greeting/format label))
```

Run `lain run main.lain` and enter `(session:quit)` when you are done. The project
prints `Java says: hello from the project`. The manifest loads the JAR before
the Clojure factory. Keep the JAR with the project when upgrading Lain.
