# Lain v0.1.0-alpha.1 distribution

[First research preview](https://github.com/Semi-0/lain-lang/releases/tag/v0.1.0-alpha.1) · [SHA256SUMS](https://github.com/Semi-0/lain-lang/releases/download/v0.1.0-alpha.1/SHA256SUMS) · [Third-party notices](https://github.com/Semi-0/lain-lang/releases/download/v0.1.0-alpha.1/THIRD_PARTY_NOTICES.md)

[Release build 52980313602](https://github.com/Semi-0/lain-lang/actions/runs/52980313602)
tested the [tagged source](https://github.com/Semi-0/lain-lang/tree/v0.1.0-alpha.1).
On Linux x86_64 and ARM64, 601 tests and 2,232 assertions passed against
the installed libraries. The workflow upgraded from an earlier runtime
revision on Ubuntu and NixOS and verified the TTMS source archive by
rebuilding it. Both terminal archives include the same installer and
exclude the optional renderer.

| Download | SHA-256 |
| --- | --- |
| `install.sh` | `be9b89814e28b046da02308342ffa4a8681543ca2fc340963e9da90fee782cb8` |
| `OpenJDK17U-jdk-sources_17.0.21.1_2.tar.gz` | `8f1f079f28e006318c4f79f0736dbc1300cb4a07f8b7e3ff4d8efc3ef914ea73` |
| `lain-ttms-v0.1.0-alpha.1.tar.gz` | `b43a30b7b06e4e94f86d12e306ef668e6bd611c7638fc0ee5718827769d8cdf3` |
| `lain-v0.1.0-alpha.1-linux-aarch64.tar.gz` | `3e1229b172b7d73d40d61487ec7cee18133315b66039c1ddc1dcae149544efba` |
| `lain-v0.1.0-alpha.1-linux-x86_64.tar.gz` | `5a65cc15de8861e6e3cb59bedc436a5ce5555fe4c448a1ef22d66a2b86d15274` |
| `THIRD_PARTY_NOTICES.md` | `b5f29ea791349ac62cf934f081e7f63f1c5bbf0af960ddfb49171185aab9ecee` |

| Component | Version | Source |
| --- | --- | --- |
| Lain runtime | `990c8ca074c2bdd60316341ec9820c2b2da085af` | [Runtime source](https://github.com/Semi-0/lain-runtime-clojure/commit/990c8ca074c2bdd60316341ec9820c2b2da085af) |
| Lain compiler | `9f4630af0ef9ecb4baccc7bd823cfeab3f8313b3` | [Compiler source](https://github.com/Semi-0/lain-compiler/commit/9f4630af0ef9ecb4baccc7bd823cfeab3f8313b3) |
| Lain infrastructure | `a560530545393aa41887a07f5c3da8e3fa48bdd1` | [Infrastructure source](https://github.com/Semi-0/lain-infrastructure/commit/a560530545393aa41887a07f5c3da8e3fa48bdd1) |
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
