# Preparing a release

[Verify preview](https://github.com/Semi-0/lain/actions/workflows/preview.yml)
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
The first preview uses a local `v0.1.0-alpha.0` fixture built from an
earlier runtime commit. The Ubuntu test checks both revision IDs, the
active launcher, the new help aliases and the original project files.
It runs a project extension after the upgrade. The NixOS test also
checks the new commands. For the next release, use the published preview
as the older fixture.

The full infrastructure, compiler and runtime suites run against a fresh
installation. Each repository supplies its pinned test runner and fixtures.
The JRE and production classpath come from the installed archive. The
session-extension template must also print its greeting through `lain run`.
A missing or empty suite, a failing assertion or a test error fails the job.
This check runs in a clean NixOS VM on KVM hosts. On hosted ARM64 runners
without nested KVM it runs directly in the Ubuntu runner VM with a fresh
home directory. The installation and rebuild tests still run inside NixOS
on both architectures.

A separate guest rebuilds the terminal and the TTMS companion using the
prefetched dependencies. The companion build runs both examples from
the extracted archive and compares the archive byte for byte with the
host build. Each architecture uploads only its candidate directory after
all deployment checks pass. Check all three jobs before selecting artifacts.

To reproduce the deployment checks on Linux, use Git, Bash, GNU tools,
curl, Java 21 with `JAVA_HOME` set, Clojure CLI 1.12.4.1618 and Nix.
The staging script builds the committed checkout at `HEAD`.

```bash
stage="$(mktemp -d)/preview"
scripts/stage-preview "$stage"
scripts/check-upgrade "$stage/assets"
scripts/verify-preview "$stage" suite  # requires KVM
scripts/verify-preview "$stage" install
scripts/verify-preview "$stage" rebuild
```

## Assemble and verify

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
[Semi-0/lain](https://github.com/Semi-0/lain/releases) at the verified commit. Verify the
public installer and both download/checksum URLs from a clean environment
before announcing it.

See the [audited bundle inventory](distribution-inventory.md) for the released
artifact versions, source references, and license evidence.

## Stage the TTMS companion

From the public repository at the release commit, use Bash, GNU tar,
Git, Java 21 and Clojure CLI. The script packages an explicit set of
committed source files and runs both examples from an extracted copy.
It writes the archive and checksum only after both exit successfully.

```bash
scripts/build-ttms-preview v0.1.0-alpha.1 dist
```

Include `lain-ttms-v0.1.0-alpha.1.tar.gz` and the matching `.sha256` file
with the terminal archives at publication. This project has its own
[dependency pin](../examples/ttms/deps.edn). Its source archive excludes
the JVM, dependency caches, compiler and runtime implementations.
