# Preparing a release

[Verify preview](https://github.com/Semi-0/lain-lang/actions/workflows/preview.yml)
runs on pull requests, pushes to `main` and `ci/preview-*`, and manual
dispatch. A successful run stages downloads for seven days. Publication
requires separate approval.

## Automated checks

The documentation job runs the checker tests and the Markdown programs.
Each Linux job (x86_64 and ARM64) starts with empty dependency caches,
tests a Java extension, and runs the pinned runtime's build scripts. A
NixOS guest with no system Java installs the earlier version and upgrades
to the candidate. It checks project preservation, clock output, pause and
resume, topology export, the REPL, and recovery from a corrupt update.
The previous fixture uses the published runtime revision pinned in
`scripts/preview.env`. The Ubuntu test checks both revision IDs, help
aliases and the original project files, then runs the extension again.
The Ubuntu upgrade check runs a copy of `rewrite.lain` without a project
manifest, an external compiler or any terminal input. It must print `[11 8 10]`
and exit within 60 seconds. The NixOS test checks a conflicting definition
in the live prompt and rejects startup reflection warnings. Meander stays
in the archive for versioned blocks. The block compiler loads it on demand
and omits the single known JVM diagnostic from its ClojureScript value
helper. Recheck that diagnostic when updating Meander.

The installed-file job executes the examples from outside the checkout,
checks selected results and scans for missing calls. The NixOS test
also runs a hypothetical network from the installation.

The full infrastructure, compiler and runtime suites run against a fresh
installation. Each repository supplies its pinned test runner and fixtures.
The JRE and production classpath come from the installed archive. The
infrastructure suite includes two extra round trips through the compiler.
They rebuild an executable network from facts and test late input in
independent copies. The session-extension template must also print its
greeting through `lain run`.
A missing or empty suite, a failing assertion or a test error fails the job.
This check runs in a clean NixOS VM on KVM hosts. On hosted ARM64 runners
without nested KVM it runs directly in the Ubuntu runner VM with a fresh
home directory. The installation and rebuild tests still run inside NixOS
on both architectures.

A separate guest rebuilds the terminal offline with the prefetched
dependencies. It compares all unpacked files with the staged archive.
Tar owner IDs and timestamps can differ. The two Linux jobs upload their
candidate directories after the checks pass. Check all three jobs before
selecting artifacts. TTMS now ships in the same terminal archive.

To reproduce the deployment checks on Linux, use Git, Bash, GNU tools,
curl, Java 21 with `JAVA_HOME` set, Clojure CLI 1.12.4.1618 and Nix.
The staging script builds the committed checkout at `HEAD`.

```bash
stage="$(mktemp -d)/preview"
scripts/stage-preview "$stage"
scripts/check-upgrade "$stage/assets"
scripts/check-examples --assets "$stage/assets" --jobs 2
scripts/verify-preview "$stage" suite  # requires KVM
scripts/verify-preview "$stage" install
scripts/verify-preview "$stage" rebuild
```

## Apple silicon

[Test macOS installation](https://github.com/Semi-0/lain-lang/actions/workflows/macos.yml)
runs on a native ARM64 Mac for pull requests, pushes to `main` and
`ci/macos-*`, and manual runs. The runner checks its architecture before
building. Both public preview tags predate Mac packages. To test an upgrade,
[scripts/stage-macos](../scripts/stage-macos) checks out each pinned runtime
and takes only `release/build.sh` and `release/install.sh` from
`MACOS_PACKAGING_SHA`. The two builds keep their original compiler, runtime,
dependencies and launcher. The Java bundle has its own pinned ARM64 checksum.

The test installs with system tools in a temporary home. It rejects a bad
checksum, upgrades a project with a Clojure extension, opens a fresh zsh
login, checks the Java signature and architecture and runs the standalone
World rewrite.
The job also runs the three component suites and every public Lain file
against fresh installations. It uses a local download directory and
publishes no assets.

## Assemble and verify

In [preview.env](../scripts/preview.env), `VERSION` names the build to test.
`PREVIOUS` and `PREVIOUS_RUNTIME_SHA` identify the upgrade fixture.
Keep `PUBLISHED_VERSION` on the current download while testing a candidate.
The Linux jobs check the URL, installer checksum and version in both
installation guides against that version. Each build uses its own installer.

1. Select the runtime commit and record it with the compiler and infrastructure
   SHAs from its `deps.edn`. Record the exact Temurin build and the pinned
   Nixpkgs revision in [preview.env](../scripts/preview.env). The archive's `BUILD-INFO` records
   the runtime commit, dependency pins, and JRE metadata.
2. Run the compiler, infrastructure, and runtime component suites at the
   selected revisions. Use Verify preview for the Java extension check,
   assembly, and checksum generation on both Linux architectures. Its runtime
   entry points are `release/build.sh` and
   `release/install-test.nix`.
3. Check that the Nix guest installs the earlier archive, preserves the project
   during the update, runs the candidate's live starter, and exports its graph.
   A corrupt update must leave the working install in place. Run the public
   examples and extension template using the candidate runtime. Keep the GitHub
   Actions run IDs with the release record.
4. Review the distribution terms and source material below. Select the exact
   verified archives and their checksum files. Attach `install.sh` from a
   verified candidate in the same workflow run. Record the public
   repo commit, component pins, artifact hashes, and verification runs in the
   release notes.

When building inside NixOS, unpack Temurin into a writable directory as
the runtime workflow does. Passing a read-only Nix store directory directly
to `release/build.sh` preserves its directory permissions in the staging
area and prevents cleanup. The guest needs `programs.nix-ld.enable = true`
to run the bundled Java executable.

## Distribution terms

The independently implemented Lain code is MIT. The core archive should contain
the terminal and EDN graph export. Verify the archive and its classpath for
the absence of renderer source, binaries, or a required renderer dependency.

[Lain Renderer](https://github.com/Semi-0/lain-renderer) retains the customized
Vijual layouts as a separate GPLv3 add-on. The two programs exchange EDN graph
data. Review the renderer's exact packaging and use of Clojure before any
renderer release, and retain the upstream attribution and source terms.
[Vijual upstream license](https://github.com/drcode/vijual/blob/4482882baf9fc657d09629b8235ceb10dfe64d32/README)

Retain Temurin's shipped legal files. Associate its corresponding source and
build references with the exact binaries. Check the names, versions, license
texts, notices, and corresponding source arrangements for the Maven dependencies
in the archive, including transitive dependencies. Use the actual candidate
asset for this review. A root MIT license describes the independent Lain code.

## Publish an integrated release

The runtime preview installer already defaults to this repository's release
downloads. Keep the existing archive names and checksums so the installer
can resolve them. If a previously distributed installer points to a different
host, keep its versioned assets available and give its users the new installer.
`LAIN_RELEASE_BASE` can select an explicit mirror during staged tests or migration.

After explicit approval, create the release under
[Semi-0/lain-lang](https://github.com/Semi-0/lain-lang/releases) at the verified commit. Verify the
public installer and both download/checksum URLs from a clean environment
before announcing it. Once the files are available, set `PUBLISHED_VERSION`
to `VERSION` and update the URL, checksum, install and update commands in
`README.md` and `docs/install.md`. Rerun the same checks.

See the [audited bundle inventory](distribution-inventory.md) for the released
artifact versions, source references, and license evidence.
