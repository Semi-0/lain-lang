# Install and update

The research preview targets Linux x86_64 and ARM64 with Bash, `curl`, `tar`,
GNU coreutils, and `flock`. The archive contains the terminal runtime, compiler,
standard primitives, and a Java runtime. macOS, Windows, and other Linux
architectures are outside the initial support matrix.

On NixOS, enable `programs.nix-ld.enable = true;` for the bundled Java
executable. The automated clean NixOS install test uses this setting.
[Nix-ld setup](https://wiki.nixos.org/wiki/Nix-ld)

After the first preview is published, download `install.sh` from the exact
release you want. For the planned `v0.1.0-alpha.1` tag:

```bash
curl -fLO https://github.com/Semi-0/lain/releases/download/v0.1.0-alpha.1/install.sh
bash install.sh v0.1.0-alpha.1
export PATH="$HOME/.local/bin:$PATH"
lain --version
```

The installer checks the archive against the published SHA-256 checksum before
extracting it and verifies that the bundled JVM can start Lain. It installs
per-user versions under `$XDG_DATA_HOME/lain` or `~/.local/share/lain` and adds
`~/.local/bin` to the Bash startup path. An existing shell needs the `export`
above or a restart.

## Update

Pass the tag of an available release to `lain update`, for example after
`v0.1.0-alpha.1` is published:

```bash
lain update v0.1.0-alpha.1
lain --version
```

The updater downloads and verifies the selected version before switching the
executable link. Your project sources, `lain.edn`, and extension files stay in
your project directory.

Continue with [the first program](tutorial.md).
