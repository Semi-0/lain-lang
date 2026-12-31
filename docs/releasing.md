# Preparing a release

The public repository publishes one integrated research preview per tag.
The runtime's [build and install scripts](https://github.com/Semi-0/lain-runtime-clojure)
and Preview archives workflow own assembly and portability testing. Keep
implementation changes and tests in their component repositories.

## Assemble and verify

1. Select the runtime commit and record it with the compiler and infrastructure
   SHAs from its `deps.edn`. Record the exact Temurin build and the pinned
   Nixpkgs revision from the runtime workflow. The archive's `BUILD-INFO` records
   the runtime commit, dependency pins, and JRE metadata.
2. Run the compiler, infrastructure, and runtime component suites at the
   selected revisions. Use the existing runtime Preview archives workflow for
   the Java extension check, assembly, and checksum generation on both Linux
   architectures. Its local entry points are `release/build.sh` and
   `release/install-test.nix`.
3. Check that the Nix guest installs the earlier archive, preserves the project
   during the update, runs the candidate's live starter, and exports its graph.
   A corrupt update must leave the working install in place. Run the public
   examples and extension template using the candidate runtime. Keep the GitHub
   Actions run IDs with the release record.
4. Review the distribution terms and source material below. Select the exact
   verified archives and their checksum files. Attach `install.sh` from the
   `lain-preview-installer` artifact in the same workflow run. Record the public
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

## Move distribution to this repository

The runtime preview installer already defaults to this repository's release
downloads. The public and runtime repositories currently have no published
release assets. Keep the existing archive names and checksums so the installer
can resolve them. If a previously distributed installer points to a different
host, keep its versioned assets available and give its users the new installer.
`LAIN_RELEASE_BASE` can select an explicit mirror during staged tests or migration.

After explicit approval, create the release under
[Semi-0/lain](https://github.com/Semi-0/lain/releases) as a prerelease. Verify the
public installer and both download/checksum URLs from a clean environment
before announcing it.

See the [audited bundle inventory](distribution-inventory.md) for the baseline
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
