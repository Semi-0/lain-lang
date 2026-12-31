# Lain v0.1.0-alpha.2 distribution

[Research preview](https://github.com/Semi-0/lain-lang/releases/tag/v0.1.0-alpha.2) · [SHA256SUMS](https://github.com/Semi-0/lain-lang/releases/download/v0.1.0-alpha.2/SHA256SUMS) · [Third-party notices](https://github.com/Semi-0/lain-lang/releases/download/v0.1.0-alpha.2/THIRD_PARTY_NOTICES.md) · [Earlier inventory for alpha.1](https://github.com/Semi-0/lain-lang/blob/c0ff7e6b6693c37388d6303d1a4f10b6cf110cc2/docs/distribution-inventory.md)

[Release build 53011251100](https://github.com/Semi-0/lain-lang/actions/runs/53011251100)
tested the [tagged source](https://github.com/Semi-0/lain-lang/tree/v0.1.0-alpha.2).
On each of Linux x86_64 and ARM64, 639 tests and 2,488 assertions passed
against the installed libraries. The workflow exercised 66 Lain files,
88 Markdown examples in 74 sessions, upgrades from the previous runtime,
recovery from a corrupt download and offline NixOS rebuilds.
A standalone [World rewrite](../examples/worlds/rewrite.lain) had to
print `[11 8 10]` within 60 seconds after the Ubuntu upgrade.

Both terminal archives include the same installer, compiler, runtime and
libraries. The TTMS, World, DDB and reflection packages load from Lain
source. The [renderer](https://github.com/Semi-0/lain-renderer) is a separate add-on.

| Download | SHA-256 |
| --- | --- |
| `install.sh` | `ce0e280e372ebffb737d270e97a442f2e288286c969b8650e69946342a7b2a8b` |
| `OpenJDK17U-jdk-sources_17.0.21.1_2.tar.gz` | `8f1f079f28e006318c4f79f0736dbc1300cb4a07f8b7e3ff4d8efc3ef914ea73` |
| `lain-v0.1.0-alpha.2-linux-aarch64.tar.gz` | `80862b4aec74748211fb54a475722f1243ed53e7b617765b0ec7d2867036d4ef` |
| `lain-v0.1.0-alpha.2-linux-x86_64.tar.gz` | `a4e3f5611a5f1cf35a8c3bcda5428c3f3a8c7a50231bfbd3945cf5ed526b137e` |
| `THIRD_PARTY_NOTICES.md` | `d561ab68be152ef4c12f33553085c83347c41d240cc8ddde41d8cea16b259d2e` |

| Component | Version | Source |
| --- | --- | --- |
| Lain runtime | `3700179c3200ef440867c81c7b74c48a0177ce7d` | [Runtime source](https://github.com/Semi-0/lain-runtime-clojure/commit/3700179c3200ef440867c81c7b74c48a0177ce7d) |
| Lain compiler | `26d57a4b79f394a22b03334b4f3e8d89fabe30a4` | [Compiler source](https://github.com/Semi-0/lain-compiler/commit/26d57a4b79f394a22b03334b4f3e8d89fabe30a4) |
| Lain infrastructure | `aba1603d7bab7b8953a7a88695a8c33ee0fa4eac` | [Infrastructure source](https://github.com/Semi-0/lain-infrastructure/commit/aba1603d7bab7b8953a7a88695a8c33ee0fa4eac) |
| Temurin JRE | `17.0.21.1+2` | [Corresponding upstream source](https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.21.1%2B2/OpenJDK17U-jdk-sources_17.0.21.1_2.tar.gz) and [build scripts](https://github.com/adoptium/temurin-build/commit/8d9fd6fa96e5066571a13823b07c2934e5958d8b) |

The two JRE trees match the signed upstream packages, including the
`jre/legal` files and symlinks. The corresponding source archive SHA-256 is
`8f1f079f28e006318c4f79f0736dbc1300cb4a07f8b7e3ff4d8efc3ef914ea73`.
Use Adoptium's published signing key to verify the source and binary
distributions. [Adoptium verification instructions](https://adoptium.net/installation/gpg-verification/)

Each architecture has the same eight dependency JARs as the audited
[pre-split baseline](https://github.com/Semi-0/lain-runtime-clojure/actions/runs/52602764608).

| Dependency | Version | License | Source |
| --- | --- | --- | --- |
| Meander epsilon | 0.0.650 | MIT | [Source and license](https://github.com/noprompt/meander/tree/501c7d1d1079cb275f11d0476bab6c31c9b37dc9) |
| Clojure | 1.12.4 | EPL-1.0 | [Release source](https://github.com/clojure/clojure/tree/clojure-1.12.4) |
| edamame | 1.6.42 | EPL-1.0 | [Release source](https://github.com/borkdude/edamame/tree/38e627467daa3f6f1e5a8eb6421f702d2a940b7f) |
| clj-uuid | 0.2.5 | EPL-1.0 | [Release source](https://github.com/danlentz/clj-uuid/tree/a8281b27464b07048eedfa2cc7e43479eba0628e) |
| core.specs.alpha | 0.4.74 | EPL-1.0 | [Release source](https://github.com/clojure/core.specs.alpha/tree/bb3b3ba31cd3250aee37ac6471075b032384e1a5) |
| spec.alpha | 0.5.238 | EPL-1.0 | [Release source](https://github.com/clojure/spec.alpha/tree/360abedca4ab2a471c305f168379db7657b0bcf8) |
| tools.reader | 1.5.2 | EPL-1.0 | [Release source](https://github.com/clojure/tools.reader/tree/d32920f3c7b2d4c40bbd9d6346627857d0574210) |
| primitive-math | 1.0.1 | MIT | [Release source and license](https://github.com/clj-commons/primitive-math/tree/Release-1.0.1) |
