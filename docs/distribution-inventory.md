# Audited preview bundle

This inventory describes the x86_64 and ARM64 archives from
[runtime build 52602764608](https://github.com/Semi-0/lain-runtime-clojure/actions/runs/52602764608).
Both archives passed their SHA-256 checks and shipped the same eight dependency
JARs. This is the archived baseline from before the renderer split. Compare
the next core candidate against this inventory and confirm that it excludes
the renderer before publication.

| Candidate archive | SHA-256 |
| --- | --- |
| `lain-v0.1.0-alpha.1-linux-x86_64.tar.gz` | `cd36ca951a16412aace32010be4ca9e13d1ae3aa67c2b9218cd856db25c6a5f6` |
| `lain-v0.1.0-alpha.1-linux-aarch64.tar.gz` | `7169ca35f7fff601e15d9648a8047b8ddc752d60ff7086d402d85b531456436f` |

| Component | Version | Source |
| --- | --- | --- |
| Lain runtime | `14258b9c5b80815738035a8a3ea628ae4ca51919` | [Runtime source](https://github.com/Semi-0/lain-runtime-clojure/commit/14258b9c5b80815738035a8a3ea628ae4ca51919) |
| Lain compiler | `b35a522fcc900395961d7cd3a928b4c1f081eaf5` | [Compiler source](https://github.com/Semi-0/lain-compiler/commit/b35a522fcc900395961d7cd3a928b4c1f081eaf5) |
| Lain infrastructure | `12112d2bd937dd968f143bcd85f9656ed026ddb3` | [Audited source](https://github.com/Semi-0/lain-infrastructure/commit/12112d2bd937dd968f143bcd85f9656ed026ddb3). [MIT license-only successor](https://github.com/Semi-0/lain-infrastructure/commit/acd9720bcf8b7a9a8fd6824027c8b98299b1e070) for the next build. |
| Temurin JRE | `17.0.21.1+2` | [Corresponding upstream source](https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.21.1%2B2/OpenJDK17U-jdk-sources_17.0.21.1_2.tar.gz) and [build scripts](https://github.com/adoptium/temurin-build/commit/8d9fd6fa96e5066571a13823b07c2934e5958d8b) |
| Customized Vijual | Upstream GPLv3 code with Lain modifications | [Conrad Barski's original source](https://github.com/drcode/vijual/blob/4482882baf9fc657d09629b8235ceb10dfe64d32/src/vijual.clj). The [separate renderer](https://github.com/Semi-0/lain-renderer) preserves the customization. |

The two JRE trees match the signed upstream packages, including the
`jre/legal` files and symlinks. The corresponding source archive SHA-256 is
`8f1f079f28e006318c4f79f0736dbc1300cb4a07f8b7e3ff4d8efc3ef914ea73`.
Use Adoptium's published signing key to verify the source and binary
distributions. [Adoptium verification instructions](https://adoptium.net/installation/gpg-verification/)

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
