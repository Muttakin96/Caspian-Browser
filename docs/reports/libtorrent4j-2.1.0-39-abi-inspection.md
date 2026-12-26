# libtorrent4j 2.1.0-39 published Android ABI inspection

Generated: 2026-12-26T18:25:04Z
Source: Maven Central exact-version ABI JARs.
Workflow run: https://github.com/Muttakin96/Arcane-Browser/actions/runs/51989372515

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

Selected embedded strings:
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
3.5.5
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

Selected embedded strings:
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
3.5.5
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

Selected embedded strings:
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
3.5.5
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
```
