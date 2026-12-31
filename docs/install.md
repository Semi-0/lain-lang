# Install and update

The research preview targets Linux x86_64 and ARM64 with Bash, `curl`, `tar`,
GNU coreutils, and `flock`. The archive contains the terminal runtime, compiler,
standard primitives, and a Java runtime. macOS, Windows, and other Linux
architectures are outside the initial support matrix.

On NixOS, enable `programs.nix-ld.enable = true;` for the bundled Java
executable. The automated clean NixOS install test uses this setting.
[Nix-ld setup](https://wiki.nixos.org/wiki/Nix-ld)

Download the [installer](https://github.com/Semi-0/lain/releases/download/v0.1.0-alpha.1/install.sh)
from [v0.1.0-alpha.1](https://github.com/Semi-0/lain/releases/tag/v0.1.0-alpha.1). Run these commands in a new directory.

```bash
curl -fLO https://github.com/Semi-0/lain/releases/download/v0.1.0-alpha.1/install.sh
echo 'be9b89814e28b046da02308342ffa4a8681543ca2fc340963e9da90fee782cb8  install.sh' | sha256sum -c - &&
  bash install.sh v0.1.0-alpha.1
export PATH="$HOME/.local/bin:$PATH"
lain version
lain help
```

The installer checks the archive against the published SHA-256 checksum before
extracting it and verifies that the bundled JVM can start Lain. It installs
per-user versions under `$XDG_DATA_HOME/lain` or `~/.local/share/lain` and adds
`~/.local/bin` to the Bash startup path. An existing shell needs the `export`
above or a restart.

## Update

Pass a published tag to `lain update`. The following selects the first
preview. If that version is already installed, Lain reuses it.

```bash
lain update v0.1.0-alpha.1
lain --version
```

The updater downloads and verifies the selected version before switching the
executable link. Your project sources, `lain.edn`, and extension files stay in
your project directory.

Continue with [the first program](tutorial.md).

## TTMS companion

The separate [source project](../examples/ttms/README.md) runs with
Java 21, Git and Clojure CLI. It includes the library, two drivers and
examples of event-driven state updates. From a public checkout, enter
`examples/ttms` and run `clojure -Srepro -M:counter` or `clojure -Srepro -M:inputs`.

Download `lain-ttms-v0.1.0-alpha.1.tar.gz`
and its `.sha256` file from the same GitHub prerelease. Verify both
filenames before running these commands from the download directory.

```bash
sha256sum -c lain-ttms-v0.1.0-alpha.1.tar.gz.sha256
tar -xzf lain-ttms-v0.1.0-alpha.1.tar.gz
cd lain-ttms-v0.1.0-alpha.1/examples/ttms
clojure -Srepro -M:counter
clojure -Srepro -M:inputs
```

The first invocation fetches dependencies. The terminal installer and
`lain update` leave this directory alone.
