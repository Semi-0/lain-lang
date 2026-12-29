# Session extension template

Copy this directory into your own project and run `lain run main.lain` inside
it. It prints `hello from the project`. Enter `:quit` to exit.

- `main.lain` connects the custom primitive to the console.
- `src/messages.lain` supplies a project binding through `:sources`.
- `greeting.clj` registers `project:greet` using the Clojure session extension API.
- `lain.edn` gives the factory symbol and project-relative script path.

To use a JVM library, place the JAR and any required runtime dependency JARs
in the project and add their paths to `:jars` on the extension entry. Lain loads
these files for the project. Build or fetch the JARs with your project's usual
tools before running Lain.

Use `:extend` for additional manifest entries and `:restart` for changes to
existing entries or files. `lain update VERSION` leaves this directory and its
libraries in place. The extension runs as host code with your account's
permissions, so use projects and libraries you trust.
