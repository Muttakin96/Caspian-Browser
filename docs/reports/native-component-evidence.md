# Native component evidence — libtorrent4j 2.1.0-39

## Scope

This report correlates the exact published libtorrent4j Android ABI JARs with the pinned upstream Android build recipe and retained license/source evidence. It does not claim an exact object-file map or that these third-party binaries have already been packaged into an Caspian APK.

Primary binary evidence: [libtorrent4j 2.1.0-39 ABI inspection](libtorrent4j-2.1.0-39-abi-inspection.md). The three Maven Central ABI JARs contain `libtorrent4j.so`; the report records JAR/ELF SHA-256 values, build IDs, architectures and ELF dynamic dependencies. The shared libraries are not stripped and dynamically depend only on Android system libraries `libdl.so`, `libm.so` and `libc.so`.

## Component evidence and confidence

| Component | Evidence in published ABI/build recipe | License evidence | Disposition |
|---|---|---|---|
| libtorrent | 3,678 matching libtorrent/torrent symbols in each ABI; exact source revision is pinned by the wrapper | BSD-style 3-clause | Strong evidence of static inclusion; retain libtorrent notice and file-specific notices below. |
| Boost | 462 symbol matches in armeabi-v7a; 466 in arm64-v8a and x86_64; pinned build uses Boost 1.90.0 | Boost Software License 1.0 | Strong evidence of static inclusion; retain BSL text. |
| OpenSSL | 42 OpenSSL-related matches in armeabi-v7a/arm64-v8a; 74 in x86_64; source-path strings identify OpenSSL 3.5.5; recipe selects OpenSSL crypto | Apache-2.0 | Strong evidence of static inclusion; retain exact OpenSSL 3.5.5 license. |
| libjuice | 38 matching symbols in each ABI; source-path strings and libdatachannel recipe identify the pinned libjuice tree | MPL-2.0 | Strong evidence of inclusion; include in the corresponding-source scope. |
| usrsctp / SCTP | 182 usrsctp and 520 SCTP symbol matches per ABI; pinned libdatachannel recipe links usrsctp statically | BSD-style 3-clause | Strong evidence of inclusion; retain BSD notice. |
| libdatachannel | Source-path strings identify the source tree; pinned libtorrent4j/libtorrent recipe enables WebTorrent and statically links libdatachannel | MPL-2.0 | Strong recipe plus binary-path evidence; include in corresponding-source scope. Exact object-level mapping remains unproven. |
| try_signal | Pinned Android recipe links it statically; symbol search found zero matches on armeabi-v7a and one on each 64-bit ABI | BSD-3-Clause | Build-recipe evidence; do not claim per-ABI object-level confirmation. Retain notice conservatively. |
| plog | Pinned libdatachannel build supplies plog through headers | MIT | Build-input evidence; retain MIT notice if included by the shipped build. |
| libsrtp | Present as a recursive submodule, but the pinned Android recipe disables libdatachannel media support | BSD-style 3-clause | Do not classify as linked based on submodule presence; no evidence that it is enabled in this build. |
| nlohmann/json | Recursive submodule used by upstream examples; no Android wrapper source-list evidence establishes inclusion | MIT | Do not classify as shipped without further build evidence. |

## libtorrent file-specific notices

The pinned libtorrent Jamfile lists `puff`, `sha1` and `sha256` in its main source list. The Android wrapper selects the static torrent target. DHT is enabled by default and the related `ed25519` sources are included in the configured Kademlia source list. Preserve these notices in the consolidated native notice set, subject to final binary/source correlation:

- `puff.c`: Mark Adler attribution and the associated puff header notice.
- `ed25519`: Orson Peters' permissive license notice.
- `sha1.cpp`: Steve Reid implementation identified as public domain.
- `sha256.cpp`: LibTomCrypt-derived implementation identified as public domain.

The Python binding Boost notice and Apple APSL/BSD notice for `include/libtorrent/_aux/route.h` are not in the Android wrapper's declared source list. Do not attribute those files to the Android binary solely because they occur in the broader source repository.

## Pinned build inputs

- libtorrent4j: `da7d2403f06a0939bc2c51a88e67a6c4a85512ef`
- libtorrent: `24a3adf35d3e689bde700371337aad61b160bafa`
- libdatachannel: `a4d3211da33bc1114ae50d2dd12f4186b67aaba4`
- libjuice: `5948a4162d37bc213d6051b67ee2876ccc5a99a6`
- OpenSSL: 3.5.5
- Boost: 1.90.0
- Android NDK: r29

The expanded corresponding-source candidate includes the parent libtorrent4j Android Docker/build scripts, Jamfiles, ABI configurations and recursive source submodules. It passed independent archive checksum and structure verification. The candidate release is in a private repository and is not recipient-accessible. No Caspian APK has been built, so exact shipped-binary correspondence and final source delivery remain open.

## Conclusion and limits

The ABI evidence supports a conservative native component inventory centered on libtorrent, Boost, OpenSSL, libdatachannel, libjuice and usrsctp, with try_signal/plog retained as build-input candidates. It does not establish every object file, precise MPL-covered binary boundary, or final APK contents. The provisional Caspian SPDX inventory therefore references this report rather than representing every candidate as a separately confirmed linked package.

No Android/Rust compilation, APK packaging or application tests were run for this review.
