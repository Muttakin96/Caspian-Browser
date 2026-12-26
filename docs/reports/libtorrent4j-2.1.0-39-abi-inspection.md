# libtorrent4j 2.1.0-39 published Android ABI inspection

Generated: 2026-12-26T18:23:24Z
Source: Maven Central exact-version ABI JARs.
Workflow run: https://github.com/Muttakin96/Arcane-Browser/actions/runs/51989224469

This report inspects the published JARs and ELF shared objects. Dynamic dependencies, build IDs, exported symbols and embedded strings are evidence, not a complete reconstruction of statically linked object files. A stripped binary may not retain enough information to prove every source file's inclusion.

## armeabi-v7a (libtorrent4j-android-arm)

JAR SHA-256 and ELF SHA-256:

```text
914157778f514661aabe4d3e72451c1d3004401ce6659407ab7ce94a3f273fbc  /home/runner/work/_temp/libtorrent4j-2.1.0-39/libtorrent4j-android-arm-2.1.0-39.jar
f8fbe9f7ba3703092d05bbd8ea39b75227cbd3b84c43aeefa5798464e018863c  /home/runner/work/_temp/libtorrent4j-2.1.0-39/armeabi-v7a/lib/armeabi-v7a/libtorrent4j.so

ELF file:
/home/runner/work/_temp/libtorrent4j-2.1.0-39/armeabi-v7a/lib/armeabi-v7a/libtorrent4j.so: ELF 32-bit LSB shared object, ARM, EABI5 version 1 (SYSV), dynamically linked, BuildID[sha1]=6fcda53cee52b17a6263e2f55e4885dae4ef2a9e, not stripped

Dynamic section:

Dynamic section at offset 0xd0a0f4 contains 29 entries:
  Tag        Type                         Name/Value
 0x00000001 (NEEDED)                     Shared library: [libdl.so]
 0x00000001 (NEEDED)                     Shared library: [libm.so]
 0x00000001 (NEEDED)                     Shared library: [libc.so]
 0x0000000e (SONAME)                     Library soname: [libtorrent4j.so]
 0x0000001e (FLAGS)                      BIND_NOW
 0x6ffffffb (FLAGS_1)                    Flags: NOW
 0x00000011 (REL)                        0x9ccfc
 0x00000012 (RELSZ)                      34792 (bytes)
 0x00000013 (RELENT)                     8 (bytes)
 0x6fffe000 (Operating System specific: 6fffe000)        0xa54e4
 0x6fffe001 (Operating System specific: 6fffe001)        0x2ba8
 0x6fffe003 (Operating System specific: 6fffe003)        0x4
 0x00000017 (JMPREL)                     0xd19b4
 0x00000002 (PLTRELSZ)                   10016 (bytes)
 0x00000003 (PLTGOT)                     0xd0c17c
 0x00000014 (PLTREL)                     REL
 0x00000006 (SYMTAB)                     0x210
 0x0000000b (SYMENT)                     16 (bytes)
 0x00000005 (STRTAB)                     0x2e084
 0x0000000a (STRSZ)                      453750 (bytes)
 0x6ffffef5 (GNU_HASH)                   0x212e4
 0x00000019 (INIT_ARRAY)                 0xd0b04c
 0x0000001b (INIT_ARRAYSZ)               168 (bytes)
 0x0000001a (FINI_ARRAY)                 0xd0b044
 0x0000001c (FINI_ARRAYSZ)               8 (bytes)
 0x6ffffff0 (VERSYM)                     0x1d7b0
 0x6ffffffe (VERNEED)                    0x21264
 0x6fffffff (VERNEEDNUM)                 3
 0x00000000 (NULL)                       0x0

Displaying notes found in: .note.android.ident
  Owner                Data size 	Description
  Android              0x00000084	NT_VERSION (version)
   description data: 1c 00 00 00 72 32 39 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 31 34 32 30 36 38 36 35 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 

Displaying notes found in: .note.gnu.build-id
  Owner                Data size 	Description
  GNU                  0x00000014	NT_GNU_BUILD_ID (unique build ID bitstring)
    Build ID: 6fcda53cee52b17a6263e2f55e4885dae4ef2a9e
\nSelected dynamic symbols:\n00a5aaf0 T CRYPTO_memcmp
002c5484 T Java_org_libtorrent4j_swig_libtorrent_1jni_abi_1alert_1count_1get
0029e76c T Java_org_libtorrent4j_swig_libtorrent_1jni_accepted_1get
002bbc50 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1all
002bbe7c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1and_1
002bbc88 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1eq
002bc010 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1from_1int
002bbfdc T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1inv
002bbd2c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1ne
002bbc70 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1non_1zero
002bbdcc T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1or_1
002bc000 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1to_1int
002bbf2c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1xor_1
002eea94 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1SWIGUpcast
002cf99c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1alert_1type_1get
002cf9bc T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1category
002cfbec T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1error_1get
002cfbc4 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1error_1set
002cfa38 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1message
002cfbb0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1params_1get
002cfb90 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1params_1set
002cf98c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1priority_1get
002cfa1c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1static_1category_1get
002cf9ac T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1type
002cf9dc T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1what
002ac9d8 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1active_1time_1get
002ac9b8 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1active_1time_1set
002aca68 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1added_1time_1get
002aca48 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1added_1time_1set
002acc68 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1banned_1peers_1get
002acc24 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1banned_1peers_1set
002aced0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1comment_1get
002acce4 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1comment_1set
002aca9c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1completed_1time_1get
002aca7c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1completed_1time_1set
002ad0e8 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1created_1by_1get
002acefc T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1created_1by_1set
002ad134 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1creation_1date_1get
002ad114 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1creation_1date_1set
002abf3c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1dht_1nodes_1get
002abf04 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1dht_1nodes_1set
002ac940 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1download_1limit_1get
002ac920 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1download_1limit_1set
002aca08 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1finished_1time_1get
002ac9e8 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1finished_1time_1set
002ac82c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1flags_1get
002ac808 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1flags_1set
002ad300 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1file_1priorities
002aeb40 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1have_1pieces
002adcb0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1merkle_1tree_1mask
002ad8dc T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1merkle_1trees
002ad5ec T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1piece_1priorities
002ae78c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1renamed_1files
002ae3d8 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1unfinished_1pieces
002ae044 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1verified_1leaf_1hashes
002aef3c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1verified_1pieces
002ac87c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1info_1hashes_1get
002ac840 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1info_1hashes_1set
002acc9c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1last_1download_1get
002acc7c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1last_1download_1set
002acad0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1last_1seen_1complete_1get
002acab0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1last_1seen_1complete_1set
002accd0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1last_1upload_1get
002accb0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1last_1upload_1set
002afa5c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1buffer_1_1SWIG_10
002afd00 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1buffer_1_1SWIG_11
002af338 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1file_1_1SWIG_10
002af6f0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1file_1_1SWIG_11
002aff6c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1native_1buffer_1_1SWIG_10
002b01b0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1native_1buffer_1_1SWIG_11
002b03a4 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1parsed_1_1SWIG_10
002b0640 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1parsed_1_1SWIG_11
002ac8e0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1max_1connections_1get
002ac8c0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1max_1connections_1set
002ac8b0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1max_1uploads_1get
002ac890 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1max_1uploads_1set
002ac13c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1name_1get
002abf50 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1name_1set
002acb04 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1num_1complete_1get
002acae4 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1num_1complete_1set
002acb64 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1num_1downloaded_1get
002acb44 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1num_1downloaded_1set
002acb34 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1num_1incomplete_1get
002acb14 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1num_1incomplete_1set
002ac564 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1part_1file_1dir_1get
002ac378 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1part_1file_1dir_1set
002acc10 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1peers_1get
002acbcc T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1peers_1set
002ac350 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1save_1path_1get
002ac164 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1save_1path_1set
002aca38 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1seeding_1time_1get
002aca18 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1seeding_1time_1set
002ad4d8 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1file_1priorities
002aedb0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1have_1pieces
002adf2c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1merkle_1tree_1mask
002adb8c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1merkle_1trees
002ad7c8 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1piece_1priorities
002aea34 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1renamed_1files
002ad15c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1ti
002ae680 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1unfinished_1pieces
002ae2c0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1verified_1leaf_1hashes
002af1ac T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1verified_1pieces
002ac5ac T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1storage_1mode_1get
002ac58c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1storage_1mode_1set
002ad148 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1ti_1ptr
002ac9a8 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1total_1downloaded_1get
002ac984 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1total_1downloaded_1set
002ac974 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1total_1uploaded_1get
002ac950 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1total_1uploaded_1set
002abef0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1tracker_1tiers_1get
002abeb8 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1tracker_1tiers_1set
002ac7e0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1trackerid_1get
002ac5f4 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1trackerid_1set
002abea4 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1trackers_1get
002abe60 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1trackers_1set
002ac910 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1upload_1limit_1get
002ac8f0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1upload_1limit_1set
002acbb8 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1url_1seeds_1get
002acb74 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1url_1seeds_1set
002ac5e0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1userdata_1get
002ac5bc T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1userdata_1set
002abe50 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1version_1get
002abe30 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1version_1set
00296f38 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1compare
002970d4 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1from_1string
00297368 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1hash_1code
00296c08 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1is_1loopback
00296de8 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1is_1multicast
00296cfc T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1is_1unspecified
00296a60 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1is_1v4
00296a78 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1is_1v6
00296e28 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1op_1lt
00262730 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1first_1get
002626ec T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1first_1set
00262770 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1second_1get
00262744 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1second_1set
0028ef78 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1clear
0028f758 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doAdd_1_1SWIG_10
0028f8b4 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doAdd_1_1SWIG_11
0028f25c T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doCapacity
0028fd68 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doGet
0028fa9c T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doRemove
002901a4 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doRemoveRange
0028f3b4 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doReserve
0028fed8 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doSet
0028f604 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doSize
0028ef5c T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1isEmpty
00296a94 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1to_1string
002c3174 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1all_1categories_1get
002c3158 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1block_1progress_1notification_1get
002c4560 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1add_1torrent_1alert
002c4c68 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1alerts_1dropped_1alert
002c3c18 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1block_1downloading_1alert
002c3bd0 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1block_1finished_1alert
002c3b88 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1block_1timeout_1alert
002c4c20 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1block_1uploaded_1alert
002c4368 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1cache_1flushed_1alert
002c42d8 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1dht_1announce_1alert
002c4440 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1dht_1bootstrap_1alert
002c4a70 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1dht_1direct_1response_1alert
\nSelected embedded strings:\n KMACOpenSSL NIST SP 800-90A DRBG
!"08N10libtorrent3dht11dht_trackerE
(Lorg/libtorrent4j/swig/alert_notify_callback;)V
(Lorg/libtorrent4j/swig/list_files_listener;Ljava/lang/String;)Z
(Lorg/libtorrent4j/swig/set_piece_hashes_listener;I)V
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/basic_socket_acceptor.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/impl/epoll_reactor.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/impl/eventfd_select_interrupter.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/impl/posix_event.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/impl/posix_mutex.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/impl/posix_thread.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/reactive_socket_accept_op.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/reactive_socket_connect_op.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/reactive_socket_recv_op.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/reactive_socket_recvfrom_op.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/reactive_socket_send_op.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/reactive_socket_service.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/impl/io_context.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/ip/detail/impl/endpoint.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/ip/impl/address_v4.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/ip/impl/address_v6.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/ssl/detail/impl/engine.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/ssl/impl/context.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/ssl/impl/host_name_verification.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/core/detail/buffer.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/core/impl/flat_buffer.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/core/impl/flat_static_buffer.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/core/impl/static_buffer.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/detail/basic_parser.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/impl/basic_parser.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/impl/fields.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/impl/message.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/impl/read.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/impl/verb.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/impl/write.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/parser.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/string_body.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/websocket/detail/frame.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/websocket/impl/close.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/websocket/impl/handshake.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/websocket/impl/ping.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/websocket/impl/read.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/websocket/impl/stream_impl.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/websocket/impl/write.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/zlib/detail/deflate_stream.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/zlib/detail/inflate_stream.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/basic_parser_impl.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/detail/impl/string_impl.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/detail/sbo_buffer.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/array.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/null_resource.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/object.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/parse.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/parser.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/pointer.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/static_resource.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/stream_parser.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/string.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/value.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/value.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/multiprecision/cpp_int.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/multiprecision/cpp_int/divide.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/static_string/static_string.hpp
/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/lib/engines-3
/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/lib/ossl-modules
/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/ssl
/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/ssl/cert.pem
/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/ssl/certs
/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/ssl/ct_log_list.cnf
/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/ssl/private
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/addr.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/agent.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/conn.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/conn_mux.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/conn_poll.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/conn_thread.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/ice.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/random.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/server.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/stun.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/tcp.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/turn.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/udp.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/usrsctp/usrsctplib/netinet/sctp_input.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/usrsctp/usrsctplib/netinet/sctp_output.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/usrsctp/usrsctplib/netinet/sctputil.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/usrsctp/usrsctplib/user_socket.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/src/websocket_tracker_connection.cpp
;N10libtorrent13crypto_pluginE
AES for ARMv4, CRYPTOGAMS by <appro@openssl.org>
Attempt to dereference null libtorrent::add_piece_flags_t
Attempt to dereference null libtorrent::address
Attempt to dereference null libtorrent::bdecode_node
Attempt to dereference null libtorrent::client_data_t
Attempt to dereference null libtorrent::create_flags_t
Attempt to dereference null libtorrent::deadline_flags_t
Attempt to dereference null libtorrent::digest32< 160 >
Attempt to dereference null libtorrent::entry
Attempt to dereference null libtorrent::entry::dictionary_type
Attempt to dereference null libtorrent::entry::list_type
Attempt to dereference null libtorrent::error_code
Attempt to dereference null libtorrent::file_flags_t
Attempt to dereference null libtorrent::file_flags_t const
Attempt to dereference null libtorrent::file_progress_flags_t
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint32_t,libtorrent::alert_category_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint32_t,libtorrent::create_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint32_t,libtorrent::peer_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint32_t,libtorrent::picker_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint32_t,libtorrent::save_state_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint32_t,libtorrent::status_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint32_t,libtorrent::write_torrent_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint64_t,libtorrent::torrent_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::add_piece_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::bandwidth_state_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::connection_type_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::deadline_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::file_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::file_progress_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::pause_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::peer_source_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::pex_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::reannounce_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::remove_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::reopen_network_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::resume_data_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::session_flags_tag > const
Attempt to dereference null libtorrent::ip_filter
Attempt to dereference null libtorrent::pause_flags_t
Attempt to dereference null libtorrent::peer_source_flags_t
Attempt to dereference null libtorrent::pex_flags_t
Attempt to dereference null libtorrent::reannounce_flags_t
Attempt to dereference null libtorrent::remove_flags_t
Attempt to dereference null libtorrent::reopen_network_flags_t
Attempt to dereference null libtorrent::resume_data_flags_t
Attempt to dereference null libtorrent::save_state_flags_t
Attempt to dereference null libtorrent::sha1_hash
Attempt to dereference null libtorrent::sha256_hash
Attempt to dereference null libtorrent::status_flags_t
Attempt to dereference null libtorrent::torrent_flags_t
Attempt to dereference null libtorrent::udp::endpoint
Attempt to dereference null libtorrent::web_seed_entry::headers_t
Attempt to dereference null libtorrent::write_torrent_flags_t
Attempt to dereference null std::map< int,libtorrent::bitfield >::iterator
Attempt to dereference null std::map< int,libtorrent::bitfield,std::less< int > >::iterator const
Attempt to dereference null std::map< std::string,libtorrent::entry >::iterator
Attempt to dereference null std::map< std::string,libtorrent::entry,std::less< std::string > >::iterator const
Attempt to dereference null std::vector< libtorrent::create_file_entry >
Attempt to dereference null std::vector< libtorrent::sha1_hash >
Bit-sliced AES for NEON, CRYPTOGAMS by <appro@openssl.org>
CPUINFO: OPENSSL_armcap=0x%x
Calling OPENSSL_DIR_read("%s")
Could not bind usrsctp socket, errno=
ECP_NISTZ256 for ARMv4, CRYPTOGAMS by <appro@openssl.org>
ENGINESDIR: "/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/lib/engines-3"
FNSt6__ndk110shared_ptrIN10libtorrent14torrent_pluginEEERKNS1_14torrent_handleENS1_13client_data_tEE
FNSt6__ndk110unique_ptrIN10libtorrent14disk_interfaceENS_14default_deleteIS2_EEEERN5boost4asio10io_contextERKNS1_18settings_interfaceERNS1_8countersEE
FNSt6__ndk110unique_ptrIN10libtorrent3dht21dht_storage_interfaceENS_14default_deleteIS3_EEEERKNS1_18settings_interfaceEE
FvRKNSt6__ndk112basic_stringIcNS_11char_traitsIcEENS_9allocatorIcEEEES7_RN10libtorrent13storage_errorEE
GF(2^m) Multiplication for ARMv4/NEON, CRYPTOGAMS by <appro@openssl.org>
GHASH for ARMv4/NEON, CRYPTOGAMS by <appro@openssl.org>
```

## arm64-v8a (libtorrent4j-android-arm64)

JAR SHA-256 and ELF SHA-256:

```text
59aa4c32c0dc62c95e24c2e3fdf805624625a1f8214e2442fae492e381ecbbdc  /home/runner/work/_temp/libtorrent4j-2.1.0-39/libtorrent4j-android-arm64-2.1.0-39.jar
6428158f8e012f048f85eb790317e55cf8557ba4018d53e543e86dd9c25cef2f  /home/runner/work/_temp/libtorrent4j-2.1.0-39/arm64-v8a/lib/arm64-v8a/libtorrent4j.so

ELF file:
/home/runner/work/_temp/libtorrent4j-2.1.0-39/arm64-v8a/lib/arm64-v8a/libtorrent4j.so: ELF 64-bit LSB shared object, ARM aarch64, version 1 (SYSV), dynamically linked, BuildID[sha1]=22491fbd72345b18a7397628f92a13954c7809b6, not stripped

Dynamic section:

Dynamic section at offset 0xf0f3b0 contains 29 entries:
  Tag        Type                         Name/Value
 0x0000000000000001 (NEEDED)             Shared library: [libdl.so]
 0x0000000000000001 (NEEDED)             Shared library: [libm.so]
 0x0000000000000001 (NEEDED)             Shared library: [libc.so]
 0x000000000000000e (SONAME)             Library soname: [libtorrent4j.so]
 0x000000000000001e (FLAGS)              BIND_NOW
 0x000000006ffffffb (FLAGS_1)            Flags: NOW
 0x0000000000000007 (RELA)               0xac590
 0x0000000000000008 (RELASZ)             107640 (bytes)
 0x0000000000000009 (RELAENT)            24 (bytes)
 0x000000006fffe000 (Operating System specific: 6fffe000)                0xc6a08
 0x000000006fffe001 (Operating System specific: 6fffe001)                0x2870
 0x000000006fffe003 (Operating System specific: 6fffe003)                0x8
 0x0000000000000017 (JMPREL)             0xc9278
 0x0000000000000002 (PLTRELSZ)           30984 (bytes)
 0x0000000000000003 (PLTGOT)             0xf155a8
 0x0000000000000014 (PLTREL)             RELA
 0x0000000000000006 (SYMTAB)             0x2f8
 0x000000000000000b (SYMENT)             24 (bytes)
 0x0000000000000005 (STRTAB)             0x3d3c8
 0x000000000000000a (STRSZ)              455106 (bytes)
 0x000000006ffffef5 (GNU_HASH)           0x30518
 0x0000000000000019 (INIT_ARRAY)         0xf13250
 0x000000000000001b (INIT_ARRAYSZ)       352 (bytes)
 0x000000000000001a (FINI_ARRAY)         0xf13240
 0x000000000000001c (FINI_ARRAYSZ)       16 (bytes)
 0x000000006ffffff0 (VERSYM)             0x2c980
 0x000000006ffffffe (VERNEED)            0x304b8
 0x000000006fffffff (VERNEEDNUM)         2
 0x0000000000000000 (NULL)               0x0

Displaying notes found in: .note.android.ident
  Owner                Data size 	Description
  Android              0x00000084	NT_VERSION (version)
   description data: 1c 00 00 00 72 32 39 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 31 34 32 30 36 38 36 35 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 

Displaying notes found in: .note.gnu.build-id
  Owner                Data size 	Description
  GNU                  0x00000014	NT_GNU_BUILD_ID (unique build ID bitstring)
    Build ID: 22491fbd72345b18a7397628f92a13954c7809b6
\nSelected dynamic symbols:\n0000000000c11a40 T CRYPTO_memcmp
00000000005405cc T Java_org_libtorrent4j_swig_libtorrent_1jni_abi_1alert_1count_1get
000000000051b21c T Java_org_libtorrent4j_swig_libtorrent_1jni_accepted_1get
0000000000537ad8 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1all
0000000000537ce4 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1and_1
0000000000537b08 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1eq
0000000000537e60 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1from_1int
0000000000537e2c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1inv
0000000000537ba4 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1ne
0000000000537af8 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1non_1zero
0000000000537c40 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1or_1
0000000000537e58 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1to_1int
0000000000537d88 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1xor_1
0000000000568254 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1SWIGUpcast
000000000054a4ac T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1alert_1type_1get
000000000054a4bc T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1category
000000000054a6d0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1error_1get
000000000054a6b4 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1error_1set
000000000054a534 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1message
000000000054a6ac T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1params_1get
000000000054a698 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1params_1set
000000000054a4a4 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1priority_1get
000000000054a528 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1static_1category_1get
000000000054a4b4 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1type
000000000054a4dc T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1what
0000000000528e98 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1active_1time_1get
0000000000528e8c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1active_1time_1set
0000000000528ed4 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1added_1time_1get
0000000000528ec8 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1added_1time_1set
0000000000528ff0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1banned_1peers_1get
0000000000528fb8 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1banned_1peers_1set
0000000000529220 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1comment_1get
0000000000529020 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1comment_1set
0000000000528ee8 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1completed_1time_1get
0000000000528edc T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1completed_1time_1set
0000000000529440 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1created_1by_1get
0000000000529240 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1created_1by_1set
000000000052946c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1creation_1date_1get
0000000000529460 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1creation_1date_1set
0000000000528520 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1dht_1nodes_1get
00000000005284fc T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1dht_1nodes_1set
0000000000528e5c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1download_1limit_1get
0000000000528e50 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1download_1limit_1set
0000000000528eac T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1finished_1time_1get
0000000000528ea0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1finished_1time_1set
0000000000528de4 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1flags_1get
0000000000528dd4 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1flags_1set
0000000000529640 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1file_1priorities
000000000052aeac T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1have_1pieces
000000000052a054 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1merkle_1tree_1mask
0000000000529c64 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1merkle_1trees
0000000000529950 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1piece_1priorities
000000000052ab20 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1renamed_1files
000000000052a794 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1unfinished_1pieces
000000000052a3f4 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1verified_1leaf_1hashes
000000000052b2c8 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1verified_1pieces
0000000000528e0c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1info_1hashes_1get
0000000000528dec T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1info_1hashes_1set
0000000000529004 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1last_1download_1get
0000000000528ff8 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1last_1download_1set
0000000000528efc T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1last_1seen_1complete_1get
0000000000528ef0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1last_1seen_1complete_1set
0000000000529018 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1last_1upload_1get
000000000052900c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1last_1upload_1set
000000000052bdc0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1buffer_1_1SWIG_10
000000000052c030 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1buffer_1_1SWIG_11
000000000052b6e4 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1file_1_1SWIG_10
000000000052ba74 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1file_1_1SWIG_11
000000000052c25c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1native_1buffer_1_1SWIG_10
000000000052c484 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1native_1buffer_1_1SWIG_11
000000000052c678 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1parsed_1_1SWIG_10
000000000052c8e4 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1parsed_1_1SWIG_11
0000000000528e34 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1max_1connections_1get
0000000000528e28 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1max_1connections_1set
0000000000528e20 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1max_1uploads_1get
0000000000528e14 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1max_1uploads_1set
0000000000528728 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1name_1get
0000000000528528 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1name_1set
0000000000528f10 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1num_1complete_1get
0000000000528f04 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1num_1complete_1set
0000000000528f38 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1num_1downloaded_1get
0000000000528f2c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1num_1downloaded_1set
0000000000528f24 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1num_1incomplete_1get
0000000000528f18 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1num_1incomplete_1set
0000000000528b68 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1part_1file_1dir_1get
0000000000528968 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1part_1file_1dir_1set
0000000000528fb0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1peers_1get
0000000000528f78 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1peers_1set
0000000000528948 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1save_1path_1get
0000000000528748 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1save_1path_1set
0000000000528ec0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1seeding_1time_1get
0000000000528eb4 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1seeding_1time_1set
0000000000529838 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1file_1priorities
000000000052b118 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1have_1pieces
000000000052a2d8 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1merkle_1tree_1mask
0000000000529f2c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1merkle_1trees
0000000000529b4c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1piece_1priorities
000000000052ad94 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1renamed_1files
000000000052947c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1ti
000000000052aa08 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1unfinished_1pieces
000000000052a678 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1verified_1leaf_1hashes
000000000052b534 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1verified_1pieces
0000000000528b94 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1storage_1mode_1get
0000000000528b88 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1storage_1mode_1set
0000000000529474 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1ti_1ptr
0000000000528e84 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1total_1downloaded_1get
0000000000528e78 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1total_1downloaded_1set
0000000000528e70 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1total_1uploaded_1get
0000000000528e64 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1total_1uploaded_1set
00000000005284f4 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1tracker_1tiers_1get
00000000005284d0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1tracker_1tiers_1set
0000000000528db4 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1trackerid_1get
0000000000528bb4 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1trackerid_1set
00000000005284c8 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1trackers_1get
0000000000528498 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1trackers_1set
0000000000528e48 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1upload_1limit_1get
0000000000528e3c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1upload_1limit_1set
0000000000528f70 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1url_1seeds_1get
0000000000528f40 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1url_1seeds_1set
0000000000528bac T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1userdata_1get
0000000000528b9c T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1userdata_1set
0000000000528490 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1version_1get
0000000000528484 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1version_1set
0000000000513880 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1compare
0000000000513a64 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1from_1string
0000000000513d00 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1hash_1code
0000000000513610 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1is_1loopback
00000000005136ec T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1is_1multicast
0000000000513680 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1is_1unspecified
0000000000513470 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1is_1v4
0000000000513480 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1is_1v6
0000000000513718 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1op_1lt
00000000004ddc14 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1first_1get
00000000004ddbec T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1first_1set
00000000004ddc34 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1second_1get
00000000004ddc1c T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1second_1set
000000000050b934 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1clear
000000000050c134 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doAdd_1_1SWIG_10
000000000050c28c T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doAdd_1_1SWIG_11
000000000050bbdc T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doCapacity
000000000050c6f4 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doGet
000000000050c47c T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doRemove
000000000050cb3c T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doRemoveRange
000000000050bd58 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doReserve
000000000050c878 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doSet
000000000050bfbc T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doSize
000000000050b924 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1isEmpty
0000000000513490 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1to_1string
000000000053e60c T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1all_1categories_1get
000000000053e600 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1block_1progress_1notification_1get
000000000053f7e8 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1add_1torrent_1alert
000000000053fe28 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1alerts_1dropped_1alert
000000000053efa8 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1block_1downloading_1alert
000000000053ef68 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1block_1finished_1alert
000000000053ef28 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1block_1timeout_1alert
000000000053fde8 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1block_1uploaded_1alert
000000000053f628 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1cache_1flushed_1alert
000000000053f5a8 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1dht_1announce_1alert
000000000053f6e8 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1dht_1bootstrap_1alert
000000000053fc68 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1dht_1direct_1response_1alert
\nSelected embedded strings:\n KMACOpenSSL NIST SP 800-90A DRBG
!"08N10libtorrent3dht11dht_trackerE
(Lorg/libtorrent4j/swig/alert_notify_callback;)V
(Lorg/libtorrent4j/swig/list_files_listener;Ljava/lang/String;)Z
(Lorg/libtorrent4j/swig/set_piece_hashes_listener;I)V
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/basic_socket_acceptor.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/impl/epoll_reactor.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/impl/eventfd_select_interrupter.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/impl/posix_event.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/impl/posix_mutex.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/impl/posix_thread.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/reactive_socket_accept_op.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/reactive_socket_connect_op.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/reactive_socket_recv_op.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/reactive_socket_recvfrom_op.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/reactive_socket_send_op.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/reactive_socket_service.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/impl/io_context.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/ip/detail/impl/endpoint.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/ip/impl/address_v4.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/ip/impl/address_v6.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/ssl/detail/impl/engine.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/ssl/impl/context.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/ssl/impl/host_name_verification.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/core/detail/buffer.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/core/impl/flat_buffer.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/core/impl/flat_static_buffer.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/core/impl/static_buffer.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/detail/basic_parser.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/impl/basic_parser.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/impl/fields.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/impl/message.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/impl/read.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/impl/verb.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/impl/write.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/parser.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/string_body.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/websocket/detail/frame.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/websocket/impl/close.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/websocket/impl/handshake.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/websocket/impl/ping.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/websocket/impl/read.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/websocket/impl/stream_impl.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/websocket/impl/write.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/zlib/detail/deflate_stream.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/zlib/detail/inflate_stream.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/basic_parser_impl.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/detail/impl/string_impl.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/detail/sbo_buffer.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/array.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/null_resource.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/object.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/parse.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/parser.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/pointer.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/static_resource.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/stream_parser.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/string.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/value.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/value.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/multiprecision/cpp_int.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/multiprecision/cpp_int/divide.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/static_string/static_string.hpp
/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/lib/engines-3
/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/lib/ossl-modules
/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/ssl
/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/ssl/cert.pem
/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/ssl/certs
/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/ssl/ct_log_list.cnf
/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/ssl/private
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/addr.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/agent.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/conn.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/conn_mux.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/conn_poll.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/conn_thread.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/ice.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/random.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/server.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/stun.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/tcp.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/turn.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/udp.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/usrsctp/usrsctplib/netinet/sctp_input.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/usrsctp/usrsctplib/netinet/sctp_output.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/usrsctp/usrsctplib/netinet/sctputil.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/usrsctp/usrsctplib/user_socket.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/src/websocket_tracker_connection.cpp
Attempt to dereference null libtorrent::add_piece_flags_t
Attempt to dereference null libtorrent::address
Attempt to dereference null libtorrent::bdecode_node
Attempt to dereference null libtorrent::client_data_t
Attempt to dereference null libtorrent::create_flags_t
Attempt to dereference null libtorrent::deadline_flags_t
Attempt to dereference null libtorrent::digest32< 160 >
Attempt to dereference null libtorrent::entry
Attempt to dereference null libtorrent::entry::dictionary_type
Attempt to dereference null libtorrent::entry::list_type
Attempt to dereference null libtorrent::error_code
Attempt to dereference null libtorrent::file_flags_t
Attempt to dereference null libtorrent::file_flags_t const
Attempt to dereference null libtorrent::file_progress_flags_t
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint32_t,libtorrent::alert_category_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint32_t,libtorrent::create_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint32_t,libtorrent::peer_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint32_t,libtorrent::picker_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint32_t,libtorrent::save_state_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint32_t,libtorrent::status_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint32_t,libtorrent::write_torrent_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint64_t,libtorrent::torrent_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::add_piece_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::bandwidth_state_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::connection_type_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::deadline_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::file_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::file_progress_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::pause_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::peer_source_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::pex_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::reannounce_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::remove_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::reopen_network_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::resume_data_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::session_flags_tag > const
Attempt to dereference null libtorrent::ip_filter
Attempt to dereference null libtorrent::pause_flags_t
Attempt to dereference null libtorrent::peer_source_flags_t
Attempt to dereference null libtorrent::pex_flags_t
Attempt to dereference null libtorrent::reannounce_flags_t
Attempt to dereference null libtorrent::remove_flags_t
Attempt to dereference null libtorrent::reopen_network_flags_t
Attempt to dereference null libtorrent::resume_data_flags_t
Attempt to dereference null libtorrent::save_state_flags_t
Attempt to dereference null libtorrent::sha1_hash
Attempt to dereference null libtorrent::sha256_hash
Attempt to dereference null libtorrent::status_flags_t
Attempt to dereference null libtorrent::torrent_flags_t
Attempt to dereference null libtorrent::udp::endpoint
Attempt to dereference null libtorrent::web_seed_entry::headers_t
Attempt to dereference null libtorrent::write_torrent_flags_t
Attempt to dereference null std::map< int,libtorrent::bitfield >::iterator
Attempt to dereference null std::map< int,libtorrent::bitfield,std::less< int > >::iterator const
Attempt to dereference null std::map< std::string,libtorrent::entry >::iterator
Attempt to dereference null std::map< std::string,libtorrent::entry,std::less< std::string > >::iterator const
Attempt to dereference null std::vector< libtorrent::create_file_entry >
Attempt to dereference null std::vector< libtorrent::sha1_hash >
CPUINFO: OPENSSL_armcap=0x%x
Calling OPENSSL_DIR_read("%s")
Could not bind usrsctp socket, errno=
ECP_NISTZ256 for ARMv8, CRYPTOGAMS by <appro@openssl.org>
ENGINESDIR: "/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/lib/engines-3"
FNSt6__ndk110shared_ptrIN10libtorrent14torrent_pluginEEERKNS1_14torrent_handleENS1_13client_data_tEE
FNSt6__ndk110unique_ptrIN10libtorrent14disk_interfaceENS_14default_deleteIS2_EEEERN5boost4asio10io_contextERKNS1_18settings_interfaceERNS1_8countersEE
FNSt6__ndk110unique_ptrIN10libtorrent3dht21dht_storage_interfaceENS_14default_deleteIS3_EEEERKNS1_18settings_interfaceEE
FvRKNSt6__ndk112basic_stringIcNS_11char_traitsIcEENS_9allocatorIcEEEES7_RN10libtorrent13storage_errorEE
GHASH for ARMv8, CRYPTOGAMS by <appro@openssl.org>
Generating certificate (OpenSSL)
Importing certificate from PEM file (OpenSSL): 
Importing certificate from PEM string (OpenSSL)
Initializing DTLS transport (OpenSSL)
```

## x86_64 (libtorrent4j-android-x86_64)

JAR SHA-256 and ELF SHA-256:

```text
07ed97a0cbffbd8573a838e42549aa139b04d00ae2769eeef1a6a5402aba0cf3  /home/runner/work/_temp/libtorrent4j-2.1.0-39/libtorrent4j-android-x86_64-2.1.0-39.jar
5c48c09033912792451ebe8d0c495b9655ce44c921bed8c78b2e08a7c1d6a399  /home/runner/work/_temp/libtorrent4j-2.1.0-39/x86_64/lib/x86_64/libtorrent4j.so

ELF file:
/home/runner/work/_temp/libtorrent4j-2.1.0-39/x86_64/lib/x86_64/libtorrent4j.so: ELF 64-bit LSB shared object, x86-64, version 1 (SYSV), dynamically linked, BuildID[sha1]=a52fcf16d4a8d335801bf944ada84e2788b66cb6, not stripped

Dynamic section:

Dynamic section at offset 0xf840f8 contains 29 entries:
  Tag        Type                         Name/Value
 0x0000000000000001 (NEEDED)             Shared library: [libdl.so]
 0x0000000000000001 (NEEDED)             Shared library: [libm.so]
 0x0000000000000001 (NEEDED)             Shared library: [libc.so]
 0x000000000000000e (SONAME)             Library soname: [libtorrent4j.so]
 0x000000000000001e (FLAGS)              BIND_NOW
 0x000000006ffffffb (FLAGS_1)            Flags: NOW
 0x0000000000000007 (RELA)               0xacae8
 0x0000000000000008 (RELASZ)             107544 (bytes)
 0x0000000000000009 (RELAENT)            24 (bytes)
 0x000000006fffe000 (Operating System specific: 6fffe000)                0xc6f00
 0x000000006fffe001 (Operating System specific: 6fffe001)                0x28e8
 0x000000006fffe003 (Operating System specific: 6fffe003)                0x8
 0x0000000000000017 (JMPREL)             0xc97e8
 0x0000000000000002 (PLTRELSZ)           31632 (bytes)
 0x0000000000000003 (PLTGOT)             0xf89268
 0x0000000000000014 (PLTREL)             RELA
 0x0000000000000006 (SYMTAB)             0x2f8
 0x000000000000000b (SYMENT)             24 (bytes)
 0x0000000000000005 (STRTAB)             0x3d688
 0x000000000000000a (STRSZ)              455772 (bytes)
 0x000000006ffffef5 (GNU_HASH)           0x30758
 0x0000000000000019 (INIT_ARRAY)         0xf87fb0
 0x000000000000001b (INIT_ARRAYSZ)       328 (bytes)
 0x000000000000001a (FINI_ARRAY)         0xf87fa0
 0x000000000000001c (FINI_ARRAYSZ)       16 (bytes)
 0x000000006ffffff0 (VERSYM)             0x2cb90
 0x000000006ffffffe (VERNEED)            0x306f4
 0x000000006fffffff (VERNEEDNUM)         2
 0x0000000000000000 (NULL)               0x0

Displaying notes found in: .note.android.ident
  Owner                Data size 	Description
  Android              0x00000084	NT_VERSION (version)
   description data: 1c 00 00 00 72 32 39 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 31 34 32 30 36 38 36 35 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 

Displaying notes found in: .note.gnu.build-id
  Owner                Data size 	Description
  GNU                  0x00000014	NT_GNU_BUILD_ID (unique build ID bitstring)
    Build ID: a52fcf16d4a8d335801bf944ada84e2788b66cb6
\nSelected dynamic symbols:\n0000000000bfb230 T CRYPTO_memcmp
000000000044e7d0 T Java_org_libtorrent4j_swig_libtorrent_1jni_abi_1alert_1count_1get
000000000042a7b0 T Java_org_libtorrent4j_swig_libtorrent_1jni_accepted_1get
00000000004468b0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1all
0000000000446a60 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1and_1
00000000004468e0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1eq
0000000000446b90 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1from_1int
0000000000446b60 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1inv
0000000000446960 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1ne
00000000004468d0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1non_1zero
00000000004469e0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1or_1
0000000000446b80 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1to_1int
0000000000446ae0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1piece_1flags_1t_1xor_1
00000000004763c0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1SWIGUpcast
0000000000458a70 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1alert_1type_1get
0000000000458a90 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1category
0000000000458cb0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1error_1get
0000000000458c90 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1error_1set
0000000000458b10 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1message
0000000000458c80 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1params_1get
0000000000458c60 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1params_1set
0000000000458a60 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1priority_1get
0000000000458b00 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1static_1category_1get
0000000000458a80 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1type
0000000000458ab0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1what
0000000000438410 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1active_1time_1get
0000000000438400 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1active_1time_1set
0000000000438470 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1added_1time_1get
0000000000438460 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1added_1time_1set
0000000000438600 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1banned_1peers_1get
00000000004385c0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1banned_1peers_1set
0000000000438850 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1comment_1get
0000000000438650 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1comment_1set
0000000000438490 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1completed_1time_1get
0000000000438480 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1completed_1time_1set
0000000000438a90 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1created_1by_1get
0000000000438890 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1created_1by_1set
0000000000438ae0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1creation_1date_1get
0000000000438ad0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1creation_1date_1set
0000000000437990 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1dht_1nodes_1get
0000000000437960 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1dht_1nodes_1set
00000000004383b0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1download_1limit_1get
00000000004383a0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1download_1limit_1set
0000000000438430 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1finished_1time_1get
0000000000438420 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1finished_1time_1set
00000000004382e0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1flags_1get
00000000004382d0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1flags_1set
0000000000438cb0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1file_1priorities
000000000043a380 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1have_1pieces
00000000004396c0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1merkle_1tree_1mask
00000000004392d0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1merkle_1trees
0000000000438fc0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1piece_1priorities
0000000000439ff0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1renamed_1files
0000000000439c60 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1unfinished_1pieces
0000000000439990 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1verified_1leaf_1hashes
000000000043a6c0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1verified_1pieces
0000000000438330 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1info_1hashes_1get
00000000004382f0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1info_1hashes_1set
0000000000438620 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1last_1download_1get
0000000000438610 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1last_1download_1set
00000000004384b0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1last_1seen_1complete_1get
00000000004384a0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1last_1seen_1complete_1set
0000000000438640 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1last_1upload_1get
0000000000438630 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1last_1upload_1set
000000000043b170 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1buffer_1_1SWIG_10
000000000043b3d0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1buffer_1_1SWIG_11
000000000043aa00 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1file_1_1SWIG_10
000000000043add0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1file_1_1SWIG_11
000000000043b600 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1native_1buffer_1_1SWIG_10
000000000043b810 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1native_1buffer_1_1SWIG_11
000000000043b9f0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1parsed_1_1SWIG_10
000000000043bc50 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1parsed_1_1SWIG_11
0000000000438370 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1max_1connections_1get
0000000000438360 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1max_1connections_1set
0000000000438350 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1max_1uploads_1get
0000000000438340 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1max_1uploads_1set
0000000000437ba0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1name_1get
00000000004379a0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1name_1set
00000000004384d0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1num_1complete_1get
00000000004384c0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1num_1complete_1set
0000000000438510 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1num_1downloaded_1get
0000000000438500 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1num_1downloaded_1set
00000000004384f0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1num_1incomplete_1get
00000000004384e0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1num_1incomplete_1set
0000000000438000 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1part_1file_1dir_1get
0000000000437e00 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1part_1file_1dir_1set
00000000004385b0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1peers_1get
0000000000438570 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1peers_1set
0000000000437dd0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1save_1path_1get
0000000000437bd0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1save_1path_1set
0000000000438450 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1seeding_1time_1get
0000000000438440 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1seeding_1time_1set
0000000000438ec0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1file_1priorities
000000000043a530 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1have_1pieces
0000000000439890 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1merkle_1tree_1mask
00000000004395b0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1merkle_1trees
00000000004391d0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1piece_1priorities
000000000043a280 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1renamed_1files
0000000000438b00 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1ti
0000000000439ef0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1unfinished_1pieces
0000000000439b60 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1verified_1leaf_1hashes
000000000043a870 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1set_1verified_1pieces
0000000000438050 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1storage_1mode_1get
0000000000438040 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1storage_1mode_1set
0000000000438af0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1ti_1ptr
00000000004383f0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1total_1downloaded_1get
00000000004383e0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1total_1downloaded_1set
00000000004383d0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1total_1uploaded_1get
00000000004383c0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1total_1uploaded_1set
0000000000437950 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1tracker_1tiers_1get
0000000000437920 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1tracker_1tiers_1set
0000000000438290 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1trackerid_1get
0000000000438090 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1trackerid_1set
0000000000437910 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1trackers_1get
00000000004378d0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1trackers_1set
0000000000438390 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1upload_1limit_1get
0000000000438380 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1upload_1limit_1set
0000000000438560 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1url_1seeds_1get
0000000000438520 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1url_1seeds_1set
0000000000438080 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1userdata_1get
0000000000438060 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1userdata_1set
00000000004378c0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1version_1get
00000000004378b0 T Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1version_1set
0000000000423620 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1compare
0000000000423760 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1from_1string
00000000004239f0 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1hash_1code
00000000004234a0 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1is_1loopback
0000000000423520 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1is_1multicast
00000000004234e0 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1is_1unspecified
0000000000423310 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1is_1v4
0000000000423320 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1is_1v6
0000000000423540 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1op_1lt
00000000003f0680 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1first_1get
00000000003f0650 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1first_1set
00000000003f06b0 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1second_1get
00000000003f0690 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1second_1set
000000000041be70 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1clear
000000000041c640 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doAdd_1_1SWIG_10
000000000041c770 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doAdd_1_1SWIG_11
000000000041c140 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doCapacity
000000000041cba0 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doGet
000000000041c930 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doRemove
000000000041cf80 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doRemoveRange
000000000041c290 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doReserve
000000000041ccf0 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doSet
000000000041c4f0 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1doSize
000000000041be60 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1vector_1isEmpty
0000000000423330 T Java_org_libtorrent4j_swig_libtorrent_1jni_address_1to_1string
000000000044cef0 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1all_1categories_1get
000000000044cee0 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1block_1progress_1notification_1get
000000000044dcd0 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1add_1torrent_1alert
000000000044e180 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1alerts_1dropped_1alert
000000000044d6a0 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1block_1downloading_1alert
000000000044d670 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1block_1finished_1alert
000000000044d640 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1block_1timeout_1alert
000000000044e150 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1block_1uploaded_1alert
000000000044db80 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1cache_1flushed_1alert
000000000044db20 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1dht_1announce_1alert
000000000044dc10 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1dht_1bootstrap_1alert
000000000044e030 T Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1dht_1direct_1response_1alert
\nSelected embedded strings:\n!"08N10libtorrent3dht11dht_trackerE
(Lorg/libtorrent4j/swig/alert_notify_callback;)V
(Lorg/libtorrent4j/swig/list_files_listener;Ljava/lang/String;)Z
(Lorg/libtorrent4j/swig/set_piece_hashes_listener;I)V
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/basic_socket_acceptor.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/impl/epoll_reactor.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/impl/eventfd_select_interrupter.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/impl/posix_event.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/impl/posix_mutex.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/impl/posix_thread.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/reactive_socket_accept_op.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/reactive_socket_connect_op.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/reactive_socket_recv_op.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/reactive_socket_recvfrom_op.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/reactive_socket_send_op.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/detail/reactive_socket_service.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/impl/io_context.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/ip/detail/impl/endpoint.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/ip/impl/address_v4.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/ip/impl/address_v6.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/ssl/detail/impl/engine.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/ssl/impl/context.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/asio/ssl/impl/host_name_verification.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/core/detail/buffer.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/core/impl/flat_buffer.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/core/impl/flat_static_buffer.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/core/impl/static_buffer.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/detail/basic_parser.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/impl/basic_parser.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/impl/fields.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/impl/message.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/impl/read.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/impl/verb.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/impl/write.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/parser.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/http/string_body.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/websocket/detail/frame.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/websocket/impl/close.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/websocket/impl/handshake.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/websocket/impl/ping.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/websocket/impl/read.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/websocket/impl/stream_impl.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/websocket/impl/write.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/zlib/detail/deflate_stream.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/beast/zlib/detail/inflate_stream.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/basic_parser_impl.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/detail/impl/string_impl.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/detail/sbo_buffer.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/array.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/null_resource.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/object.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/parse.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/parser.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/pointer.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/static_resource.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/stream_parser.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/string.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/impl/value.ipp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/json/value.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/multiprecision/cpp_int.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/multiprecision/cpp_int/divide.hpp
/home/runner/work/libtorrent4j/libtorrent4j/boost/boost/static_string/static_string.hpp
/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/lib64/engines-3
/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/lib64/ossl-modules
/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/ssl
/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/ssl/cert.pem
/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/ssl/certs
/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/ssl/ct_log_list.cnf
/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/ssl/private
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/addr.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/agent.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/conn.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/conn_mux.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/conn_poll.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/conn_thread.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/ice.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/random.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/server.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/stun.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/tcp.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/turn.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/libjuice/src/udp.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/usrsctp/usrsctplib/netinet/sctp_input.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/usrsctp/usrsctplib/netinet/sctp_output.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/usrsctp/usrsctplib/netinet/sctputil.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/deps/libdatachannel/deps/usrsctp/usrsctplib/user_socket.c
/home/runner/work/libtorrent4j/libtorrent4j/swig/deps/libtorrent/src/websocket_tracker_connection.cpp
AES for Intel AES-NI, CRYPTOGAMS by <appro@openssl.org>
AES for x86_64, CRYPTOGAMS by <appro@openssl.org>
AES-NI GCM module for x86_64, CRYPTOGAMS by <appro@openssl.org>
AESNI-CBC+SHA1 stitch for x86_64, CRYPTOGAMS by <appro@openssl.org>
AESNI-CBC+SHA256 stitch for x86_64, CRYPTOGAMS by <appro@openssl.org>
Attempt to dereference null libtorrent::add_piece_flags_t
Attempt to dereference null libtorrent::address
Attempt to dereference null libtorrent::bdecode_node
Attempt to dereference null libtorrent::client_data_t
Attempt to dereference null libtorrent::create_flags_t
Attempt to dereference null libtorrent::deadline_flags_t
Attempt to dereference null libtorrent::digest32< 160 >
Attempt to dereference null libtorrent::entry
Attempt to dereference null libtorrent::entry::dictionary_type
Attempt to dereference null libtorrent::entry::list_type
Attempt to dereference null libtorrent::error_code
Attempt to dereference null libtorrent::file_flags_t
Attempt to dereference null libtorrent::file_flags_t const
Attempt to dereference null libtorrent::file_progress_flags_t
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint32_t,libtorrent::alert_category_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint32_t,libtorrent::create_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint32_t,libtorrent::peer_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint32_t,libtorrent::picker_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint32_t,libtorrent::save_state_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint32_t,libtorrent::status_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint32_t,libtorrent::write_torrent_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint64_t,libtorrent::torrent_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::add_piece_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::bandwidth_state_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::connection_type_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::deadline_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::file_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::file_progress_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::pause_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::peer_source_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::pex_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::reannounce_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::remove_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::reopen_network_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::resume_data_flags_tag > const
Attempt to dereference null libtorrent::flags::bitfield_flag< std::uint8_t,libtorrent::session_flags_tag > const
Attempt to dereference null libtorrent::ip_filter
Attempt to dereference null libtorrent::pause_flags_t
Attempt to dereference null libtorrent::peer_source_flags_t
Attempt to dereference null libtorrent::pex_flags_t
Attempt to dereference null libtorrent::reannounce_flags_t
Attempt to dereference null libtorrent::remove_flags_t
Attempt to dereference null libtorrent::reopen_network_flags_t
Attempt to dereference null libtorrent::resume_data_flags_t
Attempt to dereference null libtorrent::save_state_flags_t
Attempt to dereference null libtorrent::sha1_hash
Attempt to dereference null libtorrent::sha256_hash
Attempt to dereference null libtorrent::status_flags_t
Attempt to dereference null libtorrent::torrent_flags_t
Attempt to dereference null libtorrent::udp::endpoint
Attempt to dereference null libtorrent::web_seed_entry::headers_t
Attempt to dereference null libtorrent::write_torrent_flags_t
Attempt to dereference null std::map< int,libtorrent::bitfield >::iterator
Attempt to dereference null std::map< int,libtorrent::bitfield,std::less< int > >::iterator const
Attempt to dereference null std::map< std::string,libtorrent::entry >::iterator
Attempt to dereference null std::map< std::string,libtorrent::entry,std::less< std::string > >::iterator const
Attempt to dereference null std::vector< libtorrent::create_file_entry >
Attempt to dereference null std::vector< libtorrent::sha1_hash >
CPUINFO: OPENSSL_ia32cap=0x%.16llx:0x%.16llx:0x%.16llx:0x%.16llx:0x%.16llx
Calling OPENSSL_DIR_read("%s")
Camellia for x86_64 by <appro@openssl.org>
ChaCha20 for x86_64, CRYPTOGAMS by <appro@openssl.org>
Could not bind usrsctp socket, errno=
ENGINESDIR: "/home/runner/work/libtorrent4j/libtorrent4j/openssl-3.5.5/../openssl/lib64/engines-3"
FNSt6__ndk110shared_ptrIN10libtorrent14torrent_pluginEEERKNS1_14torrent_handleENS1_13client_data_tEE
FNSt6__ndk110unique_ptrIN10libtorrent14disk_interfaceENS_14default_deleteIS2_EEEERN5boost4asio10io_contextERKNS1_18settings_interfaceERNS1_8countersEE
FNSt6__ndk110unique_ptrIN10libtorrent3dht21dht_storage_interfaceENS_14default_deleteIS3_EEEERKNS1_18settings_interfaceEE
FvRKNSt6__ndk112basic_stringIcNS_11char_traitsIcEENS_9allocatorIcEEEES7_RN10libtorrent13storage_errorEE
```
