## Stage 8 manifest/runtime probe

### Android SDK command-line tools
1.1.17205650

### Merged manifest providers
    <provider android:authorities="com.revivelabs.caspianbrowser.mlkitinitprovider" android:exported="false" android:initOrder="99" android:name="com.google.mlkit.common.internal.MlKitInitProvider"/>
    <provider android:authorities="com.revivelabs.caspianbrowser.firebaseinitprovider" android:directBootAware="true" android:exported="false" android:initOrder="100" android:name="com.google.firebase.provider.FirebaseInitProvider"/>

### Google SDK packages present in DEX
P d 67	67	9707	com.google.firebase
P d 30	30	5008	com.google.firebase.messaging
C d 13	13	1737	com.google.firebase.messaging.FirebaseMessagingService
M d 1	1	53	com.google.firebase.messaging.FirebaseMessagingService <clinit>()
M d 1	1	40	com.google.firebase.messaging.FirebaseMessagingService <init>()
M d 1	1	42	com.google.firebase.messaging.FirebaseMessagingService void resetForTesting()
M d 1	1	61	com.google.firebase.messaging.FirebaseMessagingService android.content.Intent getStartCommandIntent(android.content.Intent)
M d 1	1	1101	com.google.firebase.messaging.FirebaseMessagingService void handleIntent(android.content.Intent)
M d 1	1	32	com.google.firebase.messaging.FirebaseMessagingService void onDeletedMessages()
M d 1	1	32	com.google.firebase.messaging.FirebaseMessagingService void onMessageReceived(f73)
M d 1	1	32	com.google.firebase.messaging.FirebaseMessagingService void onMessageSent(java.lang.String)
M d 1	1	32	com.google.firebase.messaging.FirebaseMessagingService void onNewToken(java.lang.String)
M d 1	1	32	com.google.firebase.messaging.FirebaseMessagingService void onRegistered(java.lang.String)
M d 1	1	32	com.google.firebase.messaging.FirebaseMessagingService void onSendError(java.lang.String,java.lang.Exception)
M d 1	1	32	com.google.firebase.messaging.FirebaseMessagingService void onUnregistered(java.lang.String)
M d 1	1	36	com.google.firebase.messaging.FirebaseMessagingService void setRpcForTesting(u93)
F d 0	0	15	com.google.firebase.messaging.FirebaseMessagingService java.lang.String ACTION_DIRECT_BOOT_REMOTE_INTENT
F d 0	0	13	com.google.firebase.messaging.FirebaseMessagingService java.lang.String ACTION_FCM_REGISTERED
F d 0	0	13	com.google.firebase.messaging.FirebaseMessagingService java.lang.String ACTION_FCM_UNREGISTERED
F d 0	0	13	com.google.firebase.messaging.FirebaseMessagingService java.lang.String ACTION_NEW_TOKEN
F d 0	0	13	com.google.firebase.messaging.FirebaseMessagingService java.lang.String ACTION_REMOTE_INTENT
F d 0	0	14	com.google.firebase.messaging.FirebaseMessagingService java.lang.String EXTRA_TOKEN
F d 0	0	12	com.google.firebase.messaging.FirebaseMessagingService int RECENTLY_RECEIVED_MESSAGE_IDS_MAX_SIZE
F d 0	0	18	com.google.firebase.messaging.FirebaseMessagingService java.util.Queue recentlyReceivedMessageIds
F d 0	0	12	com.google.firebase.messaging.FirebaseMessagingService u93 rpc
C d 11	11	2555	com.google.firebase.messaging.FirebaseMessaging
M d 1	1	51	com.google.firebase.messaging.FirebaseMessaging <clinit>()
M d 1	1	588	com.google.firebase.messaging.FirebaseMessaging <init>(t91,i13,i13,x91,i13,qq3)
M d 1	1	109	com.google.firebase.messaging.FirebaseMessaging void b(java.lang.Runnable,long)
M d 1	1	95	com.google.firebase.messaging.FirebaseMessaging jj2 c(android.content.Context)
M d 1	1	99	com.google.firebase.messaging.FirebaseMessaging com.google.firebase.messaging.FirebaseMessaging getInstance(t91)
M d 1	1	446	com.google.firebase.messaging.FirebaseMessaging java.lang.String a()
M d 1	1	205	com.google.firebase.messaging.FirebaseMessaging vf0 d()
M d 1	1	205	com.google.firebase.messaging.FirebaseMessaging void e()
M d 1	1	236	com.google.firebase.messaging.FirebaseMessaging boolean f()
M d 1	1	115	com.google.firebase.messaging.FirebaseMessaging void g(long)
M d 1	1	206	com.google.firebase.messaging.FirebaseMessaging boolean h(vf0)
F d 0	0	12	com.google.firebase.messaging.FirebaseMessaging jj2 l
F d 0	0	10	com.google.firebase.messaging.FirebaseMessaging i13 m
F d 0	0	10	com.google.firebase.messaging.FirebaseMessaging java.util.concurrent.ScheduledThreadPoolExecutor n
F d 0	0	12	com.google.firebase.messaging.FirebaseMessaging t91 a
F d 0	0	10	com.google.firebase.messaging.FirebaseMessaging android.content.Context b
F d 0	0	10	com.google.firebase.messaging.FirebaseMessaging q0 c
F d 0	0	10	com.google.firebase.messaging.FirebaseMessaging qc0 d
F d 0	0	10	com.google.firebase.messaging.FirebaseMessaging yj2 e
F d 0	0	10	com.google.firebase.messaging.FirebaseMessaging wq f
F d 0	0	10	com.google.firebase.messaging.FirebaseMessaging java.util.concurrent.ScheduledThreadPoolExecutor g
F d 0	0	10	com.google.firebase.messaging.FirebaseMessaging java.util.concurrent.ThreadPoolExecutor h
F d 0	0	10	com.google.firebase.messaging.FirebaseMessaging di0 i
F d 0	0	10	com.google.firebase.messaging.FirebaseMessaging x91 j
F d 0	0	10	com.google.firebase.messaging.FirebaseMessaging boolean k
C d 4	4	592	com.google.firebase.messaging.FirebaseMessagingRegistrar
M d 1	1	41	com.google.firebase.messaging.FirebaseMessagingRegistrar <init>()
M d 1	1	41	com.google.firebase.messaging.FirebaseMessagingRegistrar com.google.firebase.messaging.FirebaseMessaging a(f23,qc0)
M d 1	1	151	com.google.firebase.messaging.FirebaseMessagingRegistrar com.google.firebase.messaging.FirebaseMessaging lambda$getComponents$0(f23,wd0)
M d 1	1	281	com.google.firebase.messaging.FirebaseMessagingRegistrar java.util.List getComponents()
F d 0	0	15	com.google.firebase.messaging.FirebaseMessagingRegistrar java.lang.String LIBRARY_NAME
C d 2	2	124	com.google.firebase.messaging.FirebaseMessagingKtxRegistrar
M d 1	1	41	com.google.firebase.messaging.FirebaseMessagingKtxRegistrar <init>()
M d 1	1	37	com.google.firebase.messaging.FirebaseMessagingKtxRegistrar java.util.List getComponents()
P d 9	9	571	com.google.firebase.provider
C d 9	9	571	com.google.firebase.provider.FirebaseInitProvider
M d 1	1	89	com.google.firebase.provider.FirebaseInitProvider <clinit>()
M d 1	1	40	com.google.firebase.provider.FirebaseInitProvider <init>()
M d 1	1	81	com.google.firebase.provider.FirebaseInitProvider void attachInfo(android.content.Context,android.content.pm.ProviderInfo)
M d 1	1	34	com.google.firebase.provider.FirebaseInitProvider int delete(android.net.Uri,java.lang.String,java.lang.String[])
M d 1	1	34	com.google.firebase.provider.FirebaseInitProvider java.lang.String getType(android.net.Uri)
M d 1	1	34	com.google.firebase.provider.FirebaseInitProvider android.net.Uri insert(android.net.Uri,android.content.ContentValues)
M d 1	1	129	com.google.firebase.provider.FirebaseInitProvider boolean onCreate()
M d 1	1	34	com.google.firebase.provider.FirebaseInitProvider android.database.Cursor query(android.net.Uri,java.lang.String[],java.lang.String,java.lang.String[],java.lang.String)
M d 1	1	34	com.google.firebase.provider.FirebaseInitProvider int update(android.net.Uri,android.content.ContentValues,java.lang.String,java.lang.String[])
F d 0	0	12	com.google.firebase.provider.FirebaseInitProvider cn e
F d 0	0	10	com.google.firebase.provider.FirebaseInitProvider java.util.concurrent.atomic.AtomicBoolean f
P d 8	8	712	com.google.firebase.datatransport
C d 8	8	712	com.google.firebase.datatransport.TransportRegistrar
M d 1	1	41	com.google.firebase.datatransport.TransportRegistrar <init>()
M d 1	1	41	com.google.firebase.datatransport.TransportRegistrar j64 a(qc0)
M d 1	1	41	com.google.firebase.datatransport.TransportRegistrar j64 b(qc0)
M d 1	1	41	com.google.firebase.datatransport.TransportRegistrar j64 c(qc0)
M d 1	1	75	com.google.firebase.datatransport.TransportRegistrar j64 lambda$getComponents$0(wd0)
M d 1	1	75	com.google.firebase.datatransport.TransportRegistrar j64 lambda$getComponents$1(wd0)
M d 1	1	75	com.google.firebase.datatransport.TransportRegistrar j64 lambda$getComponents$2(wd0)
M d 1	1	245	com.google.firebase.datatransport.TransportRegistrar java.util.List getComponents()
F d 0	0	15	com.google.firebase.datatransport.TransportRegistrar java.lang.String LIBRARY_NAME
P d 6	6	689	com.google.firebase.installations
C d 4	4	565	com.google.firebase.installations.FirebaseInstallationsRegistrar
M d 1	1	41	com.google.firebase.installations.FirebaseInstallationsRegistrar <init>()
M d 1	1	41	com.google.firebase.installations.FirebaseInstallationsRegistrar x91 a(qc0)
M d 1	1	140	com.google.firebase.installations.FirebaseInstallationsRegistrar x91 lambda$getComponents$0(wd0)
M d 1	1	265	com.google.firebase.installations.FirebaseInstallationsRegistrar java.util.List getComponents()
F d 0	0	15	com.google.firebase.installations.FirebaseInstallationsRegistrar java.lang.String LIBRARY_NAME
C d 2	2	124	com.google.firebase.installations.FirebaseInstallationsKtxRegistrar
M d 1	1	41	com.google.firebase.installations.FirebaseInstallationsKtxRegistrar <init>()
M d 1	1	37	com.google.firebase.installations.FirebaseInstallationsKtxRegistrar java.util.List getComponents()
P d 3	3	169	com.google.firebase.components
C d 2	2	116	com.google.firebase.components.ComponentDiscoveryService
M d 1	1	41	com.google.firebase.components.ComponentDiscoveryService <init>()
M d 1	1	35	com.google.firebase.components.ComponentDiscoveryService android.os.IBinder onBind(android.content.Intent)
C d 1	1	53	com.google.firebase.components.ComponentRegistrar
M d 1	1	13	com.google.firebase.components.ComponentRegistrar java.util.List getComponents()
C d 3	3	748	com.google.firebase.FirebaseCommonRegistrar
M d 1	1	41	com.google.firebase.FirebaseCommonRegistrar <init>()
M d 1	1	60	com.google.firebase.FirebaseCommonRegistrar java.lang.String a(java.lang.String)
M d 1	1	601	com.google.firebase.FirebaseCommonRegistrar java.util.List getComponents()
P d 3	3	890	com.google.firebase.concurrent
C d 3	3	890	com.google.firebase.concurrent.ExecutorsRegistrar
M d 1	1	139	com.google.firebase.concurrent.ExecutorsRegistrar <clinit>()
M d 1	1	40	com.google.firebase.concurrent.ExecutorsRegistrar <init>()
M d 1	1	623	com.google.firebase.concurrent.ExecutorsRegistrar java.util.List getComponents()
F d 0	0	12	com.google.firebase.concurrent.ExecutorsRegistrar nw1 a
F d 0	0	10	com.google.firebase.concurrent.ExecutorsRegistrar nw1 b
F d 0	0	10	com.google.firebase.concurrent.ExecutorsRegistrar nw1 c
F d 0	0	10	com.google.firebase.concurrent.ExecutorsRegistrar nw1 d
P d 3	3	500	com.google.firebase.iid
C d 3	3	500	com.google.firebase.iid.FirebaseInstanceIdReceiver
M d 1	1	41	com.google.firebase.iid.FirebaseInstanceIdReceiver <init>()
M d 1	1	207	com.google.firebase.iid.FirebaseInstanceIdReceiver int a(android.content.Intent)
M d 1	1	190	com.google.firebase.iid.FirebaseInstanceIdReceiver void onReceive(android.content.Context,android.content.Intent)
F d 0	0	12	com.google.firebase.iid.FirebaseInstanceIdReceiver java.lang.ref.SoftReference a
F d 0	0	10	com.google.firebase.iid.FirebaseInstanceIdReceiver java.lang.ref.SoftReference b
C d 2	2	420	com.google.firebase.FirebaseCommonKtxRegistrar
M d 1	1	41	com.google.firebase.FirebaseCommonKtxRegistrar <init>()
M d 1	1	317	com.google.firebase.FirebaseCommonKtxRegistrar java.util.List getComponents()
P d 12	12	1133	com.google.mlkit
P d 12	12	1133	com.google.mlkit.common
P d 12	12	1133	com.google.mlkit.common.internal
C d 8	8	417	com.google.mlkit.common.internal.MlKitInitProvider
M d 1	1	41	com.google.mlkit.common.internal.MlKitInitProvider <init>()
M d 1	1	69	com.google.mlkit.common.internal.MlKitInitProvider void attachInfo(android.content.Context,android.content.pm.ProviderInfo)
M d 1	1	34	com.google.mlkit.common.internal.MlKitInitProvider int delete(android.net.Uri,java.lang.String,java.lang.String[])
M d 1	1	34	com.google.mlkit.common.internal.MlKitInitProvider java.lang.String getType(android.net.Uri)
M d 1	1	34	com.google.mlkit.common.internal.MlKitInitProvider android.net.Uri insert(android.net.Uri,android.content.ContentValues)
M d 1	1	97	com.google.mlkit.common.internal.MlKitInitProvider boolean onCreate()
M d 1	1	34	com.google.mlkit.common.internal.MlKitInitProvider android.database.Cursor query(android.net.Uri,java.lang.String[],java.lang.String,java.lang.String[],java.lang.String)
M d 1	1	34	com.google.mlkit.common.internal.MlKitInitProvider int update(android.net.Uri,android.content.ContentValues,java.lang.String,java.lang.String[])
C d 2	2	600	com.google.mlkit.common.internal.CommonComponentRegistrar
M d 1	1	41	com.google.mlkit.common.internal.CommonComponentRegistrar <init>()
M d 1	1	513	com.google.mlkit.common.internal.CommonComponentRegistrar java.util.List getComponents()
C d 2	2	116	com.google.mlkit.common.internal.MlKitComponentDiscoveryService
M d 1	1	41	com.google.mlkit.common.internal.MlKitComponentDiscoveryService <init>()
M d 1	1	35	com.google.mlkit.common.internal.MlKitComponentDiscoveryService android.os.IBinder onBind(android.content.Intent)
M d 1	1	59	hg <init>(com.google.firebase.messaging.FirebaseMessagingService,fj2,java.util.concurrent.ExecutorService)
M d 1	1	60	sl1 <init>(t91,com.google.firebase.messaging.FirebaseMessaging,x91)
M d 1	1	47	wq <init>(com.google.firebase.messaging.FirebaseMessaging,qq3)
M d 1	1	39	u0 java.util.List b(com.google.firebase.components.ComponentRegistrar)
M d 1	1	142	z75 java.util.List b(com.google.firebase.components.ComponentRegistrar)
M d 1	1	146	ls3 <init>(com.google.firebase.messaging.FirebaseMessaging,long)
F d 0	0	10	ls3 com.google.firebase.messaging.FirebaseMessaging g
M d 1	1	13	ae0 java.util.List b(com.google.firebase.components.ComponentRegistrar)
M d 1	1	49	ba1 <init>(com.google.firebase.messaging.FirebaseMessaging,byte)
F d 0	0	11	ba1 com.google.firebase.messaging.FirebaseMessaging f
M d 1	1	57	bz4 <init>(com.google.firebase.iid.FirebaseInstanceIdReceiver,android.content.Intent,android.content.Context,boolean,android.content.BroadcastReceiver$PendingResult)
M d 1	1	49	ca1 <init>(com.google.firebase.messaging.FirebaseMessaging,byte)
F d 0	0	11	ca1 com.google.firebase.messaging.FirebaseMessaging f
M d 1	1	66	h34 <init>(android.content.Context,java.util.concurrent.ScheduledThreadPoolExecutor,di0,t91,com.google.firebase.messaging.FirebaseMessaging,x91)
F d 0	0	11	h34 com.google.firebase.messaging.FirebaseMessaging e
M d 1	1	45	aa1 <init>(com.google.firebase.messaging.FirebaseMessaging)
F d 0	0	12	aa1 com.google.firebase.messaging.FirebaseMessaging a

### Native libraries
base/lib/arm64-v8a/libcaspian_jni.so
base/lib/arm64-v8a/libcef.so
base/lib/arm64-v8a/libdatastore_shared_counter.so
base/lib/arm64-v8a/libtorrent4j.so
base/lib/armeabi-v7a/libcaspian_jni.so
base/lib/armeabi-v7a/libcef.so
base/lib/armeabi-v7a/libdatastore_shared_counter.so
base/lib/armeabi-v7a/libtorrent4j.so
base/lib/x86_64/libcaspian_jni.so
base/lib/x86_64/libcef.so
base/lib/x86_64/libdatastore_shared_counter.so
base/lib/x86_64/libtorrent4j.so

### Native ELF LOAD alignment
### x86_64/libcef.so
LOAD alignment: 0x4000
LOAD alignment: 0x4000
LOAD alignment: 0x10000
### x86_64/libtorrent4j.so
LOAD alignment: 0x4000
LOAD alignment: 0x4000
LOAD alignment: 0x4000
### x86_64/libdatastore_shared_counter.so
LOAD alignment: 0x4000
LOAD alignment: 0x4000
### x86_64/libcaspian_jni.so
LOAD alignment: 0x4000
LOAD alignment: 0x4000
LOAD alignment: 0x4000
LOAD alignment: 0x4000
### armeabi-v7a/libcef.so
LOAD alignment: 0x1000
LOAD alignment: 0x1000
LOAD alignment: 0x1000
### armeabi-v7a/libtorrent4j.so
LOAD alignment: 0x1000
LOAD alignment: 0x1000
LOAD alignment: 0x1000
### armeabi-v7a/libdatastore_shared_counter.so
LOAD alignment: 0x4000
LOAD alignment: 0x4000
### armeabi-v7a/libcaspian_jni.so
LOAD alignment: 0x1000
LOAD alignment: 0x1000
LOAD alignment: 0x1000
LOAD alignment: 0x1000
### arm64-v8a/libcef.so
LOAD alignment: 0x4000
LOAD alignment: 0x4000
LOAD alignment: 0x10000
### arm64-v8a/libtorrent4j.so
LOAD alignment: 0x4000
LOAD alignment: 0x4000
LOAD alignment: 0x4000
### arm64-v8a/libdatastore_shared_counter.so
LOAD alignment: 0x4000
LOAD alignment: 0x4000
LOAD alignment: 0x4000
### arm64-v8a/libcaspian_jni.so
LOAD alignment: 0x4000
LOAD alignment: 0x4000
LOAD alignment: 0x4000
LOAD alignment: 0x4000

### First-launch HTTPS CONNECT destinations
2026-12-29T18:11:48.719381+00:00 NON_CONNECT GET http://connectivitycheck.gstatic.com/generate_204
2026-12-29T18:11:48.790829+00:00 NON_CONNECT GET http://www.google.com/gen_204
2026-12-29T18:11:51.053748+00:00 CONNECT www.gstatic.com 443
2026-12-29T18:11:52.720231+00:00 CONNECT www.google.com 443
2026-12-29T18:11:53.165248+00:00 CONNECT dl.google.com 443
2026-12-29T18:12:24.104362+00:00 CONNECT www.gstatic.com 443
2026-12-29T18:12:24.595516+00:00 CONNECT www.gstatic.com 443
2026-12-29T18:13:24.534944+00:00 CONNECT www.gstatic.com 443
2026-12-29T18:13:34.341030+00:00 CONNECT www.gstatic.com 443
2026-12-29T18:13:53.424294+00:00 CONNECT www.gstatic.com 443
2026-12-29T18:13:59.919550+00:00 CONNECT gmscompliance-pa.googleapis.com 443
2026-12-29T18:18:54.874555+00:00 NON_CONNECT GET http://www.google.com/gen_204
2026-12-29T18:18:55.840347+00:00 CONNECT www.google.com 443
2026-12-29T18:18:56.111070+00:00 NON_CONNECT GET http://connectivitycheck.gstatic.com/generate_204
2026-12-29T18:19:43.493045+00:00 CONNECT firebaseinstallations.googleapis.com 443
2026-12-29T18:23:01.904572+00:00 CONNECT staging-phosphor-pa.sandbox.googleapis.com 443

No TLS payloads were decrypted or retained. This is a single clean-install first launch.
