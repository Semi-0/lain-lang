# Audited preview baseline

For the released archives and checksums, see [v0.1.0-alpha.1](https://github.com/Semi-0/lain/releases/tag/v0.1.0-alpha.1).
This inventory records the earlier dependency audit from
[runtime build 52619812244](https://github.com/Semi-0/lain-runtime-clojure/actions/runs/52619812244).
Both architectures passed fresh install, upgrade, project preservation, graph
export, and corrupt-update tests in clean NixOS guests. Both archives passed
checksum verification and contain the same installer as the separately staged
`install.sh`. The two core archives exclude the optional renderer.

| Candidate archive | SHA-256 |
| --- | --- |
| `lain-v0.1.0-alpha.1-linux-x86_64.tar.gz` | `6a6da85198bb9a88f7c2b9778348ecbd6eaa49a2c2106654d7af1383203a42bb` |
| `lain-v0.1.0-alpha.1-linux-aarch64.tar.gz` | `fc1e0b1272fde79c7181974f6aa3282aefcfce4f71b6284d04118069b06bb7f9` |
| `install.sh` | `be9b89814e28b046da02308342ffa4a8681543ca2fc340963e9da90fee782cb8` |

| Component | Version | Source |
| --- | --- | --- |
| Lain runtime | `fbf92074ac4bf4cde4dff09c5bae51d247621b35` | [Runtime source](https://github.com/Semi-0/lain-runtime-clojure/commit/fbf92074ac4bf4cde4dff09c5bae51d247621b35) |
| Lain compiler | `b35a522fcc900395961d7cd3a928b4c1f081eaf5` | [Compiler source](https://github.com/Semi-0/lain-compiler/commit/b35a522fcc900395961d7cd3a928b4c1f081eaf5) |
| Lain infrastructure | `acd9720bcf8b7a9a8fd6824027c8b98299b1e070` | [Infrastructure source](https://github.com/Semi-0/lain-infrastructure/commit/acd9720bcf8b7a9a8fd6824027c8b98299b1e070) |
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
