# libtorrent4j 2.1.0-39 published Android ABI inspection

Generated: 2026-12-26T18:37:47Z
Source: Maven Central exact-version ABI JARs.
Workflow run: https://github.com/Muttakin96/Arcane-Browser/actions/runs/51990985389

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

Debug/symbol sections:
  [29] .symtab           SYMTAB          00000000 d10f6c 004760 10     31 1142  4

Selected dynamic symbols:
Symbol table entries: 8662
Symbol matches for libtorrent|torrent: 3678
Symbol matches for juice_: 38
Symbol matches for usrsctp_: 182
Symbol matches for sctp_: 520
Symbol matches for OPENSSL_|CRYPTO_|SSL_|ossl_: 42
Symbol matches for boost: 462
Symbol matches for try_signal: 0
Symbol matches for srtp: 1
Representative selected symbols:
   266: 002a65e4   124 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_bdecode_1node_1clear
   267: 002baf04   568 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1prioritize_1pieces_1ex_1_1SWIG_10
   268: 00930ac0   616 FUNC    GLOBAL DEFAULT   15 sctp_print_mapping_array
   269: 0091a294    28 FUNC    GLOBAL DEFAULT   15 usrsctp_sysctl_get_sctp_hb_maxburst
   273: 0028df10   340 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_sha1_1hash_1udp_1endpoint_1pair_1vector_1doSize
   274: 0029d27c   180 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_info_1hash_1t_1has
   275: 002a1eec   256 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_file_1storage_1file_1index_1for_1root
   276: 002a4f48   140 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_filenames_1file_1absolute_1path
   277: 002bb13c   584 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1prioritize_1pieces_1ex_1_1SWIG_11
   278: 002c2ef0    28 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_block_1progress_1get
   279: 002cb198    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1delete_1failed_1alert_1priority_1get
   282: 002c6348    64 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_file_1completed_1alert_1what
   283: 002d0b78    40 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1mutable_1item_1alert_1salt_1get
   284: 00919360    32 FUNC    GLOBAL DEFAULT   15 usrsctp_sysctl_set_sctp_max_chunks_on_queue
   286: 00919894    60 FUNC    GLOBAL DEFAULT   15 usrsctp_sysctl_set_sctp_max_retran_chunk
   290: 002abef0    20 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1tracker_1tiers_1get
   291: 002acefc   492 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1created_1by_1set
   292: 002d6b00    32 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1info_1alert_1category
   293: 0091a0d4    28 FUNC    GLOBAL DEFAULT   15 usrsctp_sysctl_get_sctp_rto_initial_default
   295: 00262770    20 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1second_1get
   296: 002d5c50    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_alerts_1dropped_1alert_1type
   297: 00cbedc0    16 OBJECT  WEAK   DEFAULT   18 _ZZN5boost4asio6detail23reactive_socket_serviceINS0_2ip3tcpEE10set_optionINS1_13socket_option7integerILi1ELi8EEEEENS_6system10error_codeERNS5_19implementation_typeERKT_RSB_E3loc
   298: 00982ce0    36 FUNC    GLOBAL DEFAULT   15 juice_set_log_level
   300: 002ac13c    40 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1name_1get
   303: 002964ac    20 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_byte_1span_1size
   306: 002d5ea0    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_socks5_1alert_1alert_1type_1get
   307: 001c7545    32 OBJECT  WEAK   DEFAULT   13 _ZTSN5boost6system14error_categoryE
   308: 002e8f54   492 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_web_1seed_1entry_1auth_1set
   310: 002a0ea4   148 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_file_1storage_1swap
   311: 002a1824   136 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_file_1storage_1file_1size
   312: 002b16c0   288 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1info_1local_1endpoint
   313: 002c5000   164 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1category_1t_1eq
   314: 0091a2cc    28 FUNC    GLOBAL DEFAULT   15 usrsctp_sysctl_get_sctp_min_residual
   317: 002beb70    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1status_1list_1peers_1get
   319: 0029e80c    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_internal_1server_1error_1get
   320: 002e1630   856 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_min_1memory_1usage
   321: 003627b8   308 FUNC    WEAK   DEFAULT   15 _ZNK5boost6system14error_categorycvRKNSt6__ndk114error_categoryEEv
   324: 002d5978    36 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1sample_1infohashes_1alert_1get_1interval
   326: 0091880c    20 FUNC    GLOBAL DEFAULT   15 usrsctp_freepaddrs
   329: 002ee864    20 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1delete_1failed_1alert_1SWIGUpcast
   332: 002c8a50    76 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1peer_1unsnubbed_1alert
   333: 001f2ba2    40 OBJECT  WEAK   DEFAULT   13 _ZTSN5boost10wrapexceptISt13runtime_errorEE
   334: 0027028c   392 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_announce_1endpoint_1vector_1doReserve
   335: 0094ddfc   856 FUNC    GLOBAL DEFAULT   15 sctp_send_abort_tcb
   336: 0092c9ec   992 FUNC    GLOBAL DEFAULT   15 sctp_pcb_finish
   338: 002768dc   508 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_piece_1block_1vector_1doSet
   339: 002a3218   492 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_file_1storage_1file_1name_1ex
   340: 002d3cc0    20 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1get_1peers_1reply_1alert_1info_1hash_1get
   341: 002dd508   260 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_session_1handle_1refresh_1torrent_1status_1_1SWIG_10
   342: 001cc20d    48 OBJECT  WEAK   DEFAULT   13 _ZTSN5boost4asio3ssl5error6detail15stream_categoryE
   345: 00299abc   316 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_sha256_1hash_1hash_1code
   346: 002c7420    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_tracker_1warning_1alert_1priority_1get
   347: 002c8fa0    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1connect_1alert_1type
   348: 002dd60c   132 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_session_1handle_1refresh_1torrent_1status_1_1SWIG_11
   349: 003e2044   108 FUNC    WEAK   DEFAULT   15 _ZN5boost4asio6detail16service_registry6createINS1_22deadline_timer_serviceINS1_18chrono_time_traitsINSt6__ndk16chrono12steady_clockENS0_11wait_traitsIS8_EEEEEENS0_17execution_contextEJEEEPNSD_7serviceERSD_PvDpOT1_
   351: 002d63f0    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_oversized_1file_1alert_1alert_1type_1get
   352: 002db828   176 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_reopen_1network_1flags_1t_1or_1
   354: 00298e10   704 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_sha1_1hash_1from_1hex
   355: 00cbe798    28 OBJECT  WEAK   DEFAULT   18 _ZTVNSt6__ndk120__shared_ptr_pointerIPNS_6vectorIN5boost4asio2ip20basic_resolver_entryINS4_3tcpEEENS_9allocatorIS7_EEEENS_10shared_ptrISA_E27__shared_ptr_default_deleteISA_SA_EENS8_ISA_EEEE
   358: 00290d64   156 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1int_1string_1map_1_1SWIG_10
   359: 002c5d5c    64 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1removed_1alert_1what
   361: 00290e00   500 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1int_1string_1map_1_1SWIG_11
   362: 00298480    44 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_sha1_1hash_1min
   363: 0029fe7c    20 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_announce_1entry_1endpoints_1get
   364: 002ac950    36 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1total_1uploaded_1set
   366: 00919340    32 FUNC    GLOBAL DEFAULT   15 usrsctp_sysctl_set_sctp_max_burst_default
   367: 0099e6dc    28 FUNC    GLOBAL DEFAULT   15 _ZN5boost4json15static_resource7releaseEv
   371: 00284a7c   392 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_ip_1route_1vector_1doReserve
   372: 00cbed80    16 OBJECT  WEAK   DEFAULT   18 _ZZN5boost4asio6detail23reactive_socket_serviceINS0_2ip3udpEE10set_optionIN10libtorrent15type_of_serviceEEENS_6system10error_codeERNS5_19implementation_typeERKT_RSA_E3loc
   378: 0097f35c   416 FUNC    GLOBAL DEFAULT   15 juice_mux_listen
   384: 00279788    64 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1dht_1lookup_1vector
   385: 002b18ac    24 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1info_1write_1state_1get
   386: 002b3db8   136 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1set_1sequential_1range_1_1SWIG_10
   387: 001c9654    38 OBJECT  WEAK   DEFAULT   13 _ZTSN5boost4asio22service_already_existsE
   390: 002682cc   324 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_bool_1vector_1doSize
   391: 0028e79c   720 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_sha1_1hash_1udp_1endpoint_1pair_1vector_1doSet
   392: 002b3c18    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_partial_1piece_1info_1requested_1get
   393: 002b3e40   128 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1set_1sequential_1range_1_1SWIG_11
   397: 002c574c    84 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1alert_1handle_1set
   398: 00cbe650    16 OBJECT  WEAK   DEFAULT   18 _ZZN5boost4asio6detail23reactive_socket_serviceINS0_2ip3tcpEE4bindERNS5_19implementation_typeERKNS3_14basic_endpointIS4_EERNS_6system10error_codeEE3loc
   399: 0094d460    72 FUNC    GLOBAL DEFAULT   15 sctp_output
   402: 00299434    60 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_sha256_1hash_1max
   404: 00935fb4   208 FUNC    GLOBAL DEFAULT   15 sctp_abort_notification
   406: 00281e74   340 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_stats_1metric_1vector_1doSize
   409: 002ad300   472 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1file_1priorities
   410: 00cc8660    60 OBJECT  WEAK   DEFAULT   18 _ZTVN5boost10wrapexceptISt14overflow_errorEE
   411: 0092f4ac    12 FUNC    GLOBAL DEFAULT   15 sctp_log_block
   414: 00295ebc   164 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_bitset_1128_1test
   415: 002ccee4    28 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_external_1ip_1alert_1static_1category_1get
   416: 002d4674    28 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_picker_1log_1alert_1time_1critical_1get
   417: 0095ad5c  1076 FUNC    GLOBAL DEFAULT   15 sctp_slide_mapping_arrays
   418: 009475bc  5876 FUNC    GLOBAL DEFAULT   15 sctp_chunk_output
   419: 00a5aa9c    84 FUNC    GLOBAL DEFAULT   15 OPENSSL_cleanse
   420: 002c2f7c    28 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1tracker_1notification_1get
   422: 002b20c4   164 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_bandwidth_1state_1flags_1t_1eq
   423: 002bd6d0    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_reannounce_1flags_1t_1to_1int
   424: 002d5c80    64 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_alerts_1dropped_1alert_1what
   425: 002d93a8    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_settings_1pack_1num_1bool_1settings_1get
   428: 00957efc  4924 FUNC    GLOBAL DEFAULT   15 sctp_t3rxt_timer
   429: 00ccb088    32 OBJECT  WEAK   DEFAULT   18 _ZTIN5boost6detail19with_throw_locationINS_6system12system_errorEEE
   431: 002b5648   248 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1add_1tracker
   434: 002eebfc    20 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1direct_1response_1alert_1SWIGUpcast
   436: 00263c34   380 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_string_1vector_1doGet
   438: 002b6398   124 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1force_1recheck
   440: 00269a9c   456 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_int_1byte_1pair_1vector_1doRemove
   441: 0027c760   344 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_partial_1piece_1info_1vector_1doCapacity
   442: 0029200c   388 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_string_1string_1map_1Iterator_1getValue
   443: 00956c88   524 FUNC    GLOBAL DEFAULT   15 sctp_is_addr_pending
   444: 0091a1ec    28 FUNC    GLOBAL DEFAULT   15 usrsctp_sysctl_get_sctp_cmt_use_dac
   445: 002ac7e0    40 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1trackerid_1get
   446: 002bf6ec    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_counters_1num_1checking_1torrents_1get
   448: 0097496c   440 FUNC    GLOBAL DEFAULT   15 sctp_do_peeloff
   450: 002ab584    28 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_duplicate_1is_1error_1get
   456: 0095da58   744 FUNC    GLOBAL DEFAULT   15 sctp_try_advance_peer_ack_point
   457: 002ccc58   344 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_udp_1error_1alert_1message
   458: 002ea7b8   252 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_ed25519_1create_1seed
   459: 001c977d    75 OBJECT  WEAK   DEFAULT   13 _ZTSN5boost4asio6detail30execution_context_service_baseINS1_13epoll_reactorEEE
   461: 002a1cd4   132 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_file_1storage_1file_1absolute_1path
   462: 002b14d0    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1info_1num_1pieces_1get
   463: 002c3094    28 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1dht_1log_1notification_1get
   464: 002dbe98    36 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_session_1params_1flags_1set
   465: 002ebbe8    20 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_ip_1route_1name_1get
   470: 002943e8    24 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_string_1entry_1map_1isEmpty
   471: 002b8c28   128 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1upload_1limit
   472: 002c8fd0    64 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1connect_1alert_1what
   473: 002c94e4    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_invalid_1request_1alert_1type
   474: 002ebc1c    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_ip_1route_1mtu_1get
   476: 002bdfa8    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1status_1error_1file_1exception_1get
   480: 0026a794   508 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_string_1int_1pair_1vector_1doReserve
   481: 00280954   508 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1ptr_1vector_1doReserve
   482: 002b2418    36 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_bandwidth_1state_1flags_1t_1inv
   483: 002bfc78   168 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_piece_1block_1ne
   484: 002b53ac   420 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1trackers
   485: 002d2ce4    32 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1dht_1lookup
   486: 00297f0c    20 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1state_1nodes_1get
   487: 002c31b4    28 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1type
   488: 002ca860    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_storage_1moved_1alert_1type
   489: 002cb95c    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1paused_1alert_1type
   494: 0029f788   120 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1announce_1endpoint
   495: 002af338   940 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1file_1_1SWIG_10
   496: 002bdfb8    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1status_1error_1file_1partfile_1get
   497: 002d2574    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1log_1alert_1direction_1get
   499: 002af6f0   876 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1load_1torrent_1file_1_1SWIG_11
   500: 00936f5c  1168 FUNC    GLOBAL DEFAULT   15 sctp_invoke_recv_callback
   502: 002994b0   100 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_sha256_1hash_1is_1all_1zeros
   503: 002b29cc    24 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1source_1flags_1t_1non_1zero
   504: 002e7c40  1520 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1web_1seed_1entry_1_1SWIG_10
   506: 0093af6c   124 FUNC    GLOBAL DEFAULT   15 sctp_auth_delete_chunk
   508: 002cc03c    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_url_1seed_1alert_1alert_1type_1get
   509: 002d1418    36 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1put_1alert_1seq_1set
   510: 002d75e4   344 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_piece_1availability_1alert_1message
   511: 002e8230  1168 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1web_1seed_1entry_1_1SWIG_11
   514: 002aca9c    20 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1completed_1time_1get
   515: 002c5a5c    36 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1peer_1alert
   516: 002d0fe0    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1put_1alert_1type
   517: 002e86c0   872 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1web_1seed_1entry_1_1SWIG_12
   520: 002bd7d0    24 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_status_1flags_1t_1non_1zero
   521: 002c8f90    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1connect_1alert_1alert_1type_1get
   522: 002cbc38   344 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1resumed_1alert_1message
   523: 002d496c    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_session_1error_1alert_1alert_1type_1get

Selected embedded strings:
Embedded string matches for boost/: 58\nEmbedded string matches for openssl-3\\.5\\.5: 0\nEmbedded string matches for libjuice/src: 13\nEmbedded string matches for usrsctp/: 4\nEmbedded string matches for libdatachannel: 23\nEmbedded string matches for try_signal: 0\nEmbedded string matches for srtp: 29\n KMACOpenSSL NIST SP 800-90A DRBG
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
 KMACOpenSSL NIST SP 800-90A DRBG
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

Debug/symbol sections:
  [28] .symtab           SYMTAB           0000000000000000  00f1ae88

Selected dynamic symbols:
Symbol table entries: 8741
Symbol matches for libtorrent|torrent: 3678
Symbol matches for juice_: 38
Symbol matches for usrsctp_: 182
Symbol matches for sctp_: 520
Symbol matches for OPENSSL_|CRYPTO_|SSL_|ossl_: 42
Symbol matches for boost: 466
Symbol matches for try_signal: 1
Symbol matches for srtp: 1
Representative selected symbols:
   276: 00000000004f8244   740 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_entry_1vector_1doSet
   277: 000000000051c7e0    12 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_announce_1entry_1tier_1set
   278: 000000000051cef8   460 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_file_1storage_1map_1block
   279: 0000000000522774   404 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_bdecode_1node_1list_1at
   280: 000000000053d48c   780 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_entry_1string_1bytes
   281: 000000000054f20c    52 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1session_1error_1alert
   282: 0000000000554bb0     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_port_1filter_1blocked_1get
   283: 0000000000e803d0    24 OBJECT  WEAK   DEFAULT   18 _ZTIN5boost4asio6detail30execution_context_service_baseINS1_9schedulerEEE
   286: 0000000000e88780    56 OBJECT  WEAK   DEFAULT   18 _ZTVNSt6__ndk120__shared_ptr_emplaceIN5boost4asio20basic_waitable_timerINS_6chrono12steady_clockENS2_11wait_traitsIS5_EENS2_15any_io_executorEEENS_9allocatorIS9_EEEE
   288: 00000000005270e4   480 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1info_1info
   289: 0000000000547aa4     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_external_1ip_1alert_1alert_1type_1get
   293: 000000000050f054    40 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_string_1string_1map_1begin
   294: 000000000053a4d8     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1status_1num_1seeds_1get
   295: 0000000000543e58    32 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1connect_1alert_1category
   296: 0000000000e86368    24 OBJECT  WEAK   DEFAULT   18 _ZZN5boost4asio6detail23reactive_socket_serviceINS0_2ip3udpEE7send_toINS0_14mutable_bufferEEEmRNS5_19implementation_typeERKT_RKNS3_14basic_endpointIS4_EEiRNS_6system10error_codeEE3loc
   299: 0000000000545ee4     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1delete_1failed_1alert_1type
   300: 00000000005563c0   556 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_session_1params_1read_1session_1params_1_1SWIG_10
   305: 0000000000540af8    24 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1peer_1alert
   306: 00000000005565ec   492 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_session_1params_1read_1session_1params_1_1SWIG_11
   307: 000000000055f864   156 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_create_1flags_1t_1ne
   309: 0000000000555e8c   344 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1session_1params_1_1SWIG_10
   312: 0000000000528b68    32 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1part_1file_1dir_1get
   313: 000000000054a25c    76 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_incoming_1connection_1alert_1what
   314: 0000000000555fe4   216 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1session_1params_1_1SWIG_11
   315: 0000000000f23350     1 OBJECT  WEAK   DEFAULT   26 _ZN5boost4asio6detail30execution_context_service_baseINS1_23reactive_socket_serviceINS0_2ip3tcpEEEE2idE
   319: 000000000052802c   164 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1flags_1t_1and_1
   320: 000000000052d18c     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1info_1receive_1quota_1get
   321: 00000000005560f0   344 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1session_1params_1_1SWIG_12
   322: 000000000055fd88   160 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1stats_1metric
   323: 00000000004f976c   376 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_partial_1piece_1info_1vector_1doGet
   324: 00000000005658e4   392 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_enum_1net_1interfaces
   328: 0000000000513610   112 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_address_1is_1loopback
   329: 00000000005562bc    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_session_1params_1flags_1set
   332: 00000000004dd7b8    20 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_bdecode_1node_1bdecode_1node_1pair_1first_1set
   335: 00000000004df744   612 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_string_1vector_1doRemoveRange
   336: 0000000000530510   152 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1reset_1piece_1deadline
   337: 000000000056821c     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_cache_1flushed_1alert_1SWIGUpcast
   341: 000000000052d450    12 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1info_1bw_1limit_1get
   343: 000000000052cd80    12 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1info_1total_1download_1set
   344: 000000000052ce74    12 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1info_1utp_1socket_1get
   345: 00000000005478a4   356 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_udp_1error_1alert_1message
   346: 0000000000553754     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_settings_1pack_1int_1type_1base_1get
   347: 0000000000b05844   412 FUNC    GLOBAL DEFAULT   15 sctp_stop_association_timers
   349: 0000000000545854   176 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_storage_1moved_1alert_1old_1path
   350: 000000000054b630     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1mutable_1item_1alert_1get_1seq
   351: 000000000054c668    52 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1dht_1outgoing_1get_1peers_1alert
   352: 00000000004edfd4   340 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_announce_1entry_1vector_1doAdd_1_1SWIG_10
   353: 00000000005284f4     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1tracker_1tiers_1get
   354: 0000000000549274    32 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1get_1peers_1alert_1category
   355: 00000000005682cc     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1log_1alert_1SWIGUpcast
   356: 0000000000afe708   356 FUNC    GLOBAL DEFAULT   15 sctp_swap_inpcb_for_listen
   360: 00000000004ee128   496 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_announce_1entry_1vector_1doAdd_1_1SWIG_11
   361: 00000000004ef1dc   388 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_web_1seed_1entry_1vector_1doCapacity
   362: 000000000052e698   164 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1source_1flags_1t_1or_1
   363: 0000000000532140   468 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1get_1resume_1data_1_1SWIG_10
   364: 000000000053e4d4    12 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_file_1progress_1get
   365: 000000000054596c    32 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_storage_1moved_1failed_1alert_1category
   366: 0000000000547394     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_metadata_1failed_1alert_1type
   367: 000000000054f0a0   356 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_session_1error_1alert_1message
   368: 000000000056831c     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_alerts_1dropped_1alert_1SWIGUpcast
   370: 0000000000af3538    24 FUNC    GLOBAL DEFAULT   15 usrsctp_sysctl_set_sctp_logging_level
   372: 0000000000532314   356 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1get_1resume_1data_1_1SWIG_11
   373: 000000000054c97c     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1log_1alert_1alert_1type_1get
   377: 00000000005300ac   416 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1get_1download_1queue_1_1SWIG_10
   379: 000000000052d474    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1info_1read_1state_1set
   380: 000000000053024c   264 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1get_1download_1queue_1_1SWIG_11
   381: 0000000000546a34    80 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1torrent_1resumed_1alert
   382: 0000000000549d1c    76 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1error_1alert_1what
   386: 000000000053a3c8    12 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1status_1total_1wanted_1set
   387: 00000000005515b0   504 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_file_1progress_1alert_1get_1files
   389: 0000000000520f74   388 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1filenames
   390: 000000000052aeac   620 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1have_1pieces
   391: 0000000000537a38   160 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1add_1piece_1flags_1t
   392: 000000000056818c     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1paused_1alert_1SWIGUpcast
   394: 000000000050976c   388 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_sha256_1hash_1vector_1vector_1doGet
   395: 0000000000527ccc    12 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_auto_1managed_1get
   399: 000000000053a8b8     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1status_1get_1queue_1position
   400: 000000000054af3c    76 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1immutable_1item_1alert_1what
   401: 000000000054de4c   356 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1pkt_1alert_1message
   403: 000000000053a604     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1status_1connections_1limit_1get
   404: 00000000005537fc     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_settings_1pack_1active_1downloads_1get
   405: 0000000000af3ca0    16 FUNC    GLOBAL DEFAULT   15 usrsctp_sysctl_get_sctp_cmt_use_dac
   408: 00000000004e17cc   356 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_int64_1vector_1doAdd_1_1SWIG_10
   411: 00000000004e1930   440 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_int64_1vector_1doAdd_1_1SWIG_11
   413: 0000000000516e1c    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_sha1_1hash_1vector_1isEmpty
   414: 000000000052d12c    16 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1info_1connection_1type_1set
   415: 00000000005423b8    32 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_tracker_1warning_1alert_1category
   416: 00000000001c353a    38 OBJECT  WEAK   DEFAULT   12 _ZTSN5boost10wrapexceptISt11logic_errorEE
   417: 0000000000512c60   356 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_error_1code_1message
   418: 0000000000b0f908    80 FUNC    GLOBAL DEFAULT   15 sctp_free_sharedkey
   421: 000000000054307c     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_tracker_1announce_1alert_1priority_1get
   422: 0000000000a35a50    80 FUNC    WEAK   DEFAULT   15 _ZN5boost4asio6detail16service_registry17destroy_allocatedINS1_16resolver_serviceINS0_2ip3udpEEEEEvPNS0_17execution_context7serviceE
   423: 0000000000b02b4c    52 FUNC    GLOBAL DEFAULT   15 sctp_destination_is_reachable
   426: 0000000000514e40   172 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_sha1_1hash_1ne
   428: 0000000000af33dc    24 FUNC    GLOBAL DEFAULT   15 usrsctp_sysctl_set_sctp_mbuf_threshold_count
   429: 0000000000af3768    64 FUNC    GLOBAL DEFAULT   15 usrsctp_sysctl_set_sctp_diag_info_code
   430: 000000000054a42c    68 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_incoming_1connection_1alert_1get_1endpoint
   432: 0000000000530648   380 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1file_1progress_1_1SWIG_10
   433: 0000000000538148   164 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_deadline_1flags_1t_1and_1
   434: 000000000055380c     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_settings_1pack_1optimistic_1disk_1retry_1get
   435: 000000000056814c     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_block_1downloading_1alert_1SWIGUpcast
   436: 0000000000af3a18    24 FUNC    GLOBAL DEFAULT   15 usrsctp_sysctl_set_sctp_debug_on
   438: 00000000004e1ae8   416 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_int64_1vector_1doRemove
   439: 000000000051c564    28 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_announce_1entry_1url_1get
   440: 00000000005307c4   268 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1file_1progress_1_1SWIG_11
   441: 000000000054bba0   512 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1put_1alert_1salt_1set
   443: 00000000004eccd4   388 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_announce_1endpoint_1vector_1doGet
   444: 00000000005308d0   540 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1file_1progress_1_1SWIG_12
   445: 000000000053f9a8    64 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1i2p_1alert
   446: 000000000054b364    12 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1mutable_1item_1alert_1seq_1set
   448: 0000000000530aec   420 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1file_1progress_1_1SWIG_13
   449: 0000000000554fa8   164 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_remove_1flags_1t_1and_1
   450: 0000000000b18c50    40 FUNC    GLOBAL DEFAULT   15 sctp_fix_ecn_echo
   451: 000000000052f470    12 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_block_1info_1state_1get
   452: 0000000000538750    20 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1file_1progress_1flags_1t
   453: 0000000000541b38     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_performance_1alert_1priority_1get
   455: 0000000000565c24   456 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_get_1gateway
   457: 0000000000544310     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_invalid_1request_1alert_1priority_1get
   458: 0000000000af3690    64 FUNC    GLOBAL DEFAULT   15 usrsctp_sysctl_set_sctp_udp_tunneling_port
   460: 0000000000536bc8   160 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1piece_1priority_1ex_1_1SWIG_10
   461: 000000000053f328    64 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1metadata_1received_1alert
   462: 0000000000565504    40 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_ip_1interface_1netmask_1set
   465: 00000000004f8cb0   368 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_partial_1piece_1info_1vector_1doCapacity
   466: 000000000050d998   156 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_int_1string_1map_1Iterator_1isNot
   467: 0000000000536c68   160 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1piece_1priority_1ex_1_1SWIG_11
   468: 000000000053e968    64 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1file_1completed_1alert
   469: 0000000000568224     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_lsd_1peer_1alert_1SWIGUpcast
   470: 00000000001a81bc    30 OBJECT  WEAK   DEFAULT   12 _ZTSN5boost6system12system_errorE
   473: 00000000004db83c   168 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1string_1int_1pair_1_1SWIG_10
   474: 0000000000540d84    24 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1tracker_1alert
   477: 00000000004db8e4   520 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1string_1int_1pair_1_1SWIG_11
   478: 0000000000550c80     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1conflict_1alert_1type
   479: 00000000004dbaec   384 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1string_1int_1pair_1_1SWIG_12
   480: 00000000008af258  1032 FUNC    WEAK   DEFAULT   15 _ZN5boost4asio6detail10socket_ops11sync_sendtoEihPK5iovecmiPKvmRNS_6system10error_codeE
   482: 0000000000f22e48     8 OBJECT  WEAK   DEFAULT   26 _ZGVN5boost4asio6detail10call_stackINS1_14strand_service11strand_implEhE4top_E
   483: 0000000000513298   168 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1address_1_1SWIG_10
   484: 000000000052e02c   160 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1connection_1type_1t
   485: 0000000000af320c    24 FUNC    GLOBAL DEFAULT   15 usrsctp_sysctl_set_sctp_path_rtx_max_default
   486: 0000000000b0e8e8   160 FUNC    GLOBAL DEFAULT   15 sctp_os_timer_stop
   490: 00000000004f07c8    12 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_file_1slice_1vector_1clear
   491: 0000000000513340   304 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1address_1_1SWIG_11
   492: 000000000055d5fc    12 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_create_1torrent_1canonical_1files_1no_1tail_1padding_1get
   493: 00000000006826bc    92 FUNC    WEAK   DEFAULT   15 _ZN5boost4asio6detail16service_registry6createINS1_20resolver_thread_poolENS0_17execution_contextEJEEEPNS5_7serviceERS5_PvDpOT1_
   496: 0000000000564390   188 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1notify_1callback_1change_1ownership
   498: 0000000000545c14    80 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1storage_1moved_1failed_1alert
   501: 000000000052dc98   156 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_bandwidth_1state_1flags_1t_1eq
   502: 0000000000534f78   152 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1set_1max_1uploads
   503: 0000000000af3aa0    16 FUNC    GLOBAL DEFAULT   15 usrsctp_sysctl_get_sctp_asconf_enable
   507: 000000000051bae4    12 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_announce_1infohash_1triggered_1manually_1get
   508: 000000000054a6b4    28 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1alert_1error_1set
   511: 000000000053a564     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1status_1num_1pieces_1get
   513: 0000000000e94a40    48 OBJECT  WEAK   DEFAULT   18 _ZTVN5boost4asio6detail30execution_context_service_baseINS1_16resolver_serviceINS0_2ip3udpEEEEE
   514: 00000000004ea264   440 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_tcp_1endpoint_1vector_1doRemoveRange
   515: 000000000056810c     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1connect_1alert_1SWIGUpcast
   516: 00000000004f24dc   476 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_piece_1block_1vector_1doAdd_1_1SWIG_10
   517: 0000000000539884    44 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_status_1flags_1t_1inv
   518: 00000000004f26b8   480 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_piece_1block_1vector_1doAdd_1_1SWIG_11
   519: 0000000000518398    12 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_sha256_1hash_1vector_1clear
   520: 0000000000528e5c     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1download_1limit_1get
   521: 000000000052ed14     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1flags_1t_1to_1int

Selected embedded strings:
Embedded string matches for boost/: 58\nEmbedded string matches for openssl-3\\.5\\.5: 0\nEmbedded string matches for libjuice/src: 13\nEmbedded string matches for usrsctp/: 4\nEmbedded string matches for libdatachannel: 23\nEmbedded string matches for try_signal: 1\nEmbedded string matches for srtp: 29\n KMACOpenSSL NIST SP 800-90A DRBG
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
 KMACOpenSSL NIST SP 800-90A DRBG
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

Debug/symbol sections:
  [29] .symtab           SYMTAB           0000000000000000  00f8f160

Selected dynamic symbols:
Symbol table entries: 8755
Symbol matches for libtorrent|torrent: 3678
Symbol matches for juice_: 38
Symbol matches for usrsctp_: 182
Symbol matches for sctp_: 520
Symbol matches for OPENSSL_|CRYPTO_|SSL_|ossl_: 74
Symbol matches for boost: 466
Symbol matches for try_signal: 1
Symbol matches for srtp: 1
Representative selected symbols:
   273: 0000000000417b90   332 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_bool_1vector_1vector_1doCapacity
   274: 0000000000452840     5 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_invalid_1request_1alert_1peer_1interested_1get
   275: 0000000000463fa0     4 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_session_1flags_1t_1to_1int
   276: 0000000000aa1130   802 FUNC    GLOBAL DEFAULT   15 sctp_send_deferred_reset_response
   280: 000000000043e9b0   136 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1have_1piece
   283: 0000000000438cb0   515 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1file_1priorities
   284: 0000000000457dc0    65 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_trackerid_1alert_1what
   289: 0000000000463e00   120 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_session_1flags_1t_1or_1
   290: 0000000000a6e240    43 FUNC    GLOBAL DEFAULT   15 usrsctp_sysctl_set_sctp_abort_if_one_2_one_hits_limit
   292: 0000000000448d40     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1status_1total_1wanted_1done_1get
   293: 00000000004601c0   326 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_piece_1info_1alert_1message
   295: 0000000000405d00   111 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1torrent_1status_1vector
   296: 0000000000411890    83 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1ip_1interface_1vector
   297: 000000000042a7c0     6 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_no_1content_1get
   298: 0000000000451380   326 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_tracker_1announce_1alert_1message
   303: 0000000000402a40   227 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_file_1slice_1vector_1doAdd_1_1SWIG_10
   306: 0000000000402b30   435 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_file_1slice_1vector_1doAdd_1_1SWIG_11
   307: 000000000045e3b0     4 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1sample_1infohashes_1alert_1num_1infohashes_1get
   308: 00000000004736b0     4 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_ip_1route_1destination_1get
   310: 00000000003f0690    21 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_address_1sha1_1hash_1pair_1second_1set
   311: 0000000000438480    13 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1completed_1time_1set
   314: 00000000004384d0     7 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1num_1complete_1get
   315: 0000000000458010    70 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1trackerid_1alert
   316: 0000000000461f00     6 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_settings_1pack_1index_1mask_1get
   318: 00000000003f3310   321 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_int_1vector_1doSet
   319: 00000000004526d0   326 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_invalid_1request_1alert_1message
   322: 000000000042a620    54 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1bitfield
   323: 000000000046b650   834 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1create_1torrent_1_1SWIG_10
   324: 00000000004760c0     4 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1reply_1alert_1SWIGUpcast
   325: 000000000046b9a0   751 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1create_1torrent_1_1SWIG_11
   326: 0000000000b589e0  3207 FUNC    GLOBAL DEFAULT   15 ossl_rsaz_amm52x40_x2_ifma256
   329: 000000000046bc90   751 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1create_1torrent_1_1SWIG_12
   330: 0000000000472030   250 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1alert_1notify_1callback
   331: 000000000041a2e0   564 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_sha256_1hash_1vector_1vector_1doRemoveRange
   332: 000000000043e6c0     4 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_partial_1piece_1info_1finished_1get
   333: 000000000044d850    44 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1torrent_1resumed_1alert
   334: 000000000044d970    44 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1udp_1error_1alert
   335: 000000000044ece0   327 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_tracker_1alert_1message
   336: 0000000000452820     5 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_invalid_1request_1alert_1request_1get
   340: 000000000041bb70   149 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1address_1sha1_1hash_1pair_1vector_1_1SWIG_10
   341: 000000000044eee0     5 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_tracker_1alert_1version_1get
   342: 00000000004764f0     4 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_picker_1log_1alert_1SWIGUpcast
   343: 0000000000a8e090   226 FUNC    GLOBAL DEFAULT   15 sctp_show_key
   344: 000000000041bc10   579 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1address_1sha1_1hash_1pair_1vector_1_1SWIG_11
   349: 000000000041be80   700 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1address_1sha1_1hash_1pair_1vector_1_1SWIG_12
   350: 000000000041fac0   227 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_string_1string_1map_1removeUnchecked
   351: 0000000000476270     4 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_file_1error_1alert_1SWIGUpcast
   353: 0000000000a6e270    51 FUNC    GLOBAL DEFAULT   15 usrsctp_sysctl_set_sctp_min_residual
   355: 0000000000421860   181 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_boost_1string_1entry_1map_1clear
   356: 000000000042a720     6 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_http_1parse_1error_1get
   357: 00000000004648b0   538 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_session_1params_1read_1session_1params_1_1SWIG_10
   358: 0000000000134f78    37 OBJECT  WEAK   DEFAULT   11 _ZTSN5boost4asio6detail14scheduler_taskE
   359: 0000000000a6d5c0    50 FUNC    GLOBAL DEFAULT   15 usrsctp_deregister_address
   362: 000000000041dd90   361 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_int_1string_1map_1Iterator_1getValue
   363: 0000000000464ad0   458 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_session_1params_1read_1session_1params_1_1SWIG_11
   364: 00000000004760f0     4 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1ban_1alert_1SWIGUpcast
   365: 00000000004531e0     4 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_block_1timeout_1alert_1piece_1index_1get
   366: 0000000000f008a8    40 OBJECT  WEAK   DEFAULT   19 _ZTVN5boost9container9bad_allocE
   368: 0000000000423140    19 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1byte_1span
   369: 0000000000eee390    24 OBJECT  WEAK   DEFAULT   19 _ZTIN5boost6system12system_errorE
   371: 00000000003ffc00   332 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_announce_1entry_1vector_1doSize
   372: 0000000000476160     4 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1finished_1alert_1SWIGUpcast
   373: 0000000000a6c270    62 FUNC    GLOBAL DEFAULT   15 usrsctp_listen
   376: 000000000043e3e0   262 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_block_1info_1peer
   377: 000000000046b600     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_create_1torrent_1v1_1only_1get
   378: 0000000000ef1e50    48 OBJECT  WEAK   DEFAULT   19 _ZTVN5boost4asio6detail9schedulerE
   379: 000000000040d4b0   550 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1vector_1doSet
   380: 000000000045d560     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_picker_1log_1alert_1suggested_1pieces_1get
   381: 000000000013e046    73 OBJECT  WEAK   DEFAULT   11 _ZTSN5boost4asio3ssl6detail15verify_callbackINS1_22host_name_verificationEEE
   384: 000000000045f2a0    70 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1file_1prio_1alert
   385: 000000000046e0c0   767 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_generate_1fingerprint_1_1SWIG_10
   386: 0000000000ef5898    48 OBJECT  WEAK   DEFAULT   19 _ZTVN5boost4asio6detail30execution_context_service_baseINS1_16resolver_serviceINS0_2ip3tcpEEEEE
   388: 000000000046e3c0   767 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_generate_1fingerprint_1_1SWIG_11
   390: 00000000004047f0    58 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1piece_1block_1vector
   391: 0000000000458a30    42 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1incoming_1connection_1alert
   392: 00000000004631a0   179 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1port_1filter_1_1SWIG_10
   393: 000000000046e6c0   748 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_generate_1fingerprint_1_1SWIG_12
   395: 0000000000137b76   168 OBJECT  WEAK   DEFAULT   11 _ZTSN5boost4asio6detail30execution_context_service_baseINS1_22deadline_timer_serviceINS1_18chrono_time_traitsINSt6__ndk16chrono12steady_clockENS0_11wait_traitsIS7_EEEEEEEE
   398: 000000000045cf20    22 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1direct_1response_1alert_1category
   399: 0000000000463260   273 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1port_1filter_1_1SWIG_11
   400: 000000000046e9b0   711 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_generate_1fingerprint_1_1SWIG_13
   401: 0000000000a9ff90    13 FUNC    GLOBAL DEFAULT   15 sctp_send_shutdown_complete2
   403: 0000000000476590     4 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1conflict_1alert_1SWIGUpcast
   404: 0000000000a86b30   192 FUNC    GLOBAL DEFAULT   15 sctp_add_pad_tombuf
   405: 00000000004517c0    22 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1ban_1alert_1category
   406: 000000000045da80     6 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1live_1nodes_1alert_1alert_1type_1get
   410: 0000000000417400   497 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_bitfield_1vector_1doRemoveRange
   411: 0000000000423c00   156 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1tcp_1endpoint_1_1SWIG_10
   412: 000000000042be10     6 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_announce_1entry_1source_1magnet_1link_1get
   413: 0000000000452ff0     6 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_block_1timeout_1alert_1type
   414: 0000000000f02430   120 OBJECT  WEAK   DEFAULT   19 _ZTVN5boost10wrapexceptISt11logic_errorEE
   415: 0000000000f99fb8     1 OBJECT  WEAK   DEFAULT   27 _ZN5boost4asio6detail30execution_context_service_baseINS1_16resolver_serviceINS0_2ip3udpEEEE2idE
   416: 0000000000a6e700    14 FUNC    GLOBAL DEFAULT   15 usrsctp_sysctl_get_sctp_asconf_enable
   417: 0000000000423ca0   366 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1tcp_1endpoint_1_1SWIG_11
   418: 0000000000464770     5 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_session_1params_1flags_1get
   419: 000000000046f410    19 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1write_1torrent_1flags_1t
   420: 0000000000a6e770    14 FUNC    GLOBAL DEFAULT   15 usrsctp_sysctl_get_sctp_max_chunks_on_queue
   421: 0000000000423e10   241 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1tcp_1endpoint_1_1SWIG_12
   422: 00000000004282d0   318 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_sha256_1hash_1vector_1doSize
   423: 0000000000458d30     6 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_state_1update_1alert_1type
   424: 000000000045db20   326 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1live_1nodes_1alert_1message
   426: 000000000040f100   318 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_stats_1metric_1vector_1doCapacity
   427: 000000000046d070   627 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_create_1torrent_1add_1collection
   429: 0000000000408770    11 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_entry_1vector_1isEmpty
   430: 000000000044d340    44 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1cast_1to_1scrape_1reply_1alert
   433: 000000000045a4b0    41 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1put_1alert_1get_1public_1key
   434: 000000000045b9c0     5 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1lookup_1target_1get
   435: 00000000004685a0   227 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_session_1handle_1reopen_1network_1sockets_1_1SWIG_10
   438: 000000000044e830    10 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1routing_1bucket_1last_1active_1set
   439: 000000000044fb40   326 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_file_1rename_1failed_1alert_1message
   440: 0000000000450230    65 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_tracker_1error_1alert_1what
   441: 0000000000468690   135 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_session_1handle_1reopen_1network_1sockets_1_1SWIG_11
   444: 00000000004158c0   499 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_block_1info_1vector_1doRemove
   445: 0000000000436550    47 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1info_1name
   446: 000000000043e280    30 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_pex_1flags_1t_1inv
   447: 0000000000171431    34 OBJECT  GLOBAL DEFAULT   11 _ZTSN5boost4json18monotonic_resourceE
   451: 000000000043c2f0    10 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1info_1down_1speed_1set
   452: 0000000000453a40   326 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_storage_1moved_1alert_1message
   453: 0000000000458ff0     6 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_session_1stats_1alert_1alert_1type_1get
   454: 00000000004594d0    10 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1error_1alert_1op_1set
   455: 000000000045a850     3 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_i2p_1alert_1priority_1get
   456: 0000000000472c50   621 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_ed25519_1add_1scalar_1public
   457: 0000000000efe588    24 OBJECT  WEAK   DEFAULT   19 _ZZN5boost4asio6detail23reactive_socket_serviceINS0_2ip3udpEE7send_toINS0_12const_bufferEEEmRNS5_19implementation_typeERKT_RKNS3_14basic_endpointIS4_EEiRNS_6system10error_codeEE3loc
   458: 0000000000a6eb10    22 FUNC    GLOBAL DEFAULT   15 usrsctp_get_stat
   460: 0000000000449af0     3 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_piece_1block_1piece_1index_1get
   461: 0000000000453260     6 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_block_1finished_1alert_1type
   463: 0000000000a6d560     9 FUNC    GLOBAL DEFAULT   15 usrsctp_freeladdrs
   464: 000000000044ce10     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_alert_1performance_1warning_1get
   468: 0000000000439c60   641 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1get_1unfinished_1pieces
   469: 000000000043ec20     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1query_1name_1get
   470: 0000000000444fe0   580 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1handle_1get_1url_1seeds
   471: 00000000004470c0   120 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_file_1progress_1flags_1t_1ne
   472: 0000000000451370     8 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_tracker_1announce_1alert_1static_1category_1get
   474: 0000000000437910     5 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_add_1torrent_1params_1trackers_1get
   482: 0000000000f971b0     8 OBJECT  WEAK   DEFAULT   27 _ZGVN5boost4asio6detail30execution_context_service_baseINS1_22deadline_timer_serviceINS1_18chrono_time_traitsINSt6__ndk16chrono12steady_clockENS0_11wait_traitsIS7_EEEEEEE2idE
   484: 0000000000451580    65 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_hash_1failed_1alert_1what
   485: 000000000045aa70     5 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_i2p_1alert_1error_1get
   486: 000000000045f2f0     3 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_oversized_1file_1alert_1priority_1get
   488: 0000000000134366    47 OBJECT  WEAK   DEFAULT   11 _ZTSN5boost6system6detail22interop_error_categoryE
   489: 0000000000ef49b0    24 OBJECT  WEAK   DEFAULT   19 _ZZN5boost4asio6detail23reactive_socket_serviceINS0_2ip3tcpEE4bindERNS5_19implementation_typeERKNS3_14basic_endpointIS4_EERNS_6system10error_codeEE3loc
   493: 000000000043c4b0     7 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_peer_1info_1timed_1out_1requests_1get
   494: 0000000000639310    60 FUNC    WEAK   DEFAULT   15 _ZN5boost4asio2ipeqERKNS1_7addressES4_
   497: 0000000000448ed0    13 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_torrent_1status_1upload_1payload_1rate_1set
   498: 00000000004551f0   326 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_url_1seed_1alert_1message
   501: 000000000040ebd0   149 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1stats_1metric_1vector_1_1SWIG_10
   502: 000000000045edf0     6 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_socks5_1alert_1type
   503: 000000000040ec70   481 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1stats_1metric_1vector_1_1SWIG_11
   504: 0000000000462760   175 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1settings_1pack
   507: 000000000040ee80   636 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1stats_1metric_1vector_1_1SWIG_12
   508: 000000000044f990   155 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_file_1renamed_1alert_1old_1name
   509: 00000000004575b0   326 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1announce_1alert_1message
   511: 0000000000450b10     6 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_scrape_1failed_1alert_1priority_1get
   513: 00000000004751a0   605 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_read_1resume_1data_1ex_1_1SWIG_10
   515: 0000000000aa6c60   422 FUNC    GLOBAL DEFAULT   15 sctp_assoc_immediate_retrans
   516: 0000000000b57e60  2918 FUNC    GLOBAL DEFAULT   15 ossl_rsaz_amm52x40_x1_ifma256
   518: 0000000000455490    70 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_delete_1url_1seed_1alert
   519: 000000000045bf20     5 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_dht_1stats_1alert_1routing_1table_1get
   520: 0000000000466b20   227 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_session_1handle_1add_1dht_1node
   521: 00000000004743d0   250 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_new_1list_1files_1listener
   522: 0000000000475400   557 FUNC    GLOBAL DEFAULT   15 Java_org_libtorrent4j_swig_libtorrent_1jni_read_1resume_1data_1ex_1_1SWIG_11

Selected embedded strings:
Embedded string matches for boost/: 58\nEmbedded string matches for openssl-3\\.5\\.5: 0\nEmbedded string matches for libjuice/src: 13\nEmbedded string matches for usrsctp/: 4\nEmbedded string matches for libdatachannel: 23\nEmbedded string matches for try_signal: 1\nEmbedded string matches for srtp: 30\n!"08N10libtorrent3dht11dht_trackerE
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
