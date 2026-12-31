# Install and update

The research preview targets Linux x86_64 and ARM64 with Bash, `curl`, `tar`,
GNU coreutils, and `flock`. The archive contains the terminal runtime, compiler,
standard primitives, and a Java runtime.

**Apple silicon** has a [macOS installation test](releasing.md#apple-silicon)
using temporary packages. The published alpha.2 installer and downloads
support Linux only. Intel Macs, Windows, and other Linux architectures
are outside this test matrix.

On NixOS, enable `programs.nix-ld.enable = true;` for the bundled Java
executable. The automated clean NixOS install test uses this setting.
[Nix-ld setup](https://wiki.nixos.org/wiki/Nix-ld)

Download the [installer](https://github.com/Semi-0/lain-lang/releases/download/v0.1.0-alpha.2/install.sh)
from [v0.1.0-alpha.2](https://github.com/Semi-0/lain-lang/releases/tag/v0.1.0-alpha.2). Run these commands in a new directory.

```bash
curl -fLO https://github.com/Semi-0/lain-lang/releases/download/v0.1.0-alpha.2/install.sh
echo 'ce0e280e372ebffb737d270e97a442f2e288286c969b8650e69946342a7b2a8b  install.sh' | sha256sum -c - &&
  bash install.sh v0.1.0-alpha.2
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

Pass a published tag to `lain update`. The following selects the preview that includes source imports. If that version is already installed, Lain reuses it.

```bash
lain update v0.1.0-alpha.2
lain --version
```

The updater downloads and verifies the selected version before switching the
executable link. Your project sources, `lain.edn`, and extension files stay in
your project directory.

If you saved the alpha.1 World example, update your copy too. Remove
`:world true` from `lain.edn` and start the Lain file with
`(load-lain "lain:world")`. The [updated file](../examples/worlds/rewrite.lain)
can run on its own.

Continue with [the first program](tutorial.md).

## Run a bundled example

The installed archive includes a hypothetical network, a TTMS counter
and a World rewrite. These commands work from any directory.

```bash
examples="$(dirname "$(readlink -f "$(command -v lain)")")/examples"
lain run "$examples/choose.lain" </dev/null
lain run "$examples/counter.lain" </dev/null
lain run "$examples/worlds/rewrite.lain" </dev/null
```

The first prints `15` and `[[shift ten 1]]`, in either order. The second prints
`1`, `2` and `3` with revisions `0`, `1` and `2`. The last prints `[11 8 10]`.
It [changes a rule in a child world](world-api.md#evaluate-a-candidate-definition)
and checks that the original answer and baseline survive.
Omit `</dev/null` to continue in the live session.
[Explore the source imports](../examples/README.md).

The separate TTMS source archive belongs to [alpha.1](https://github.com/Semi-0/lain-lang/releases/tag/v0.1.0-alpha.1).
In this version the counter imports `lain:ttms` directly.
