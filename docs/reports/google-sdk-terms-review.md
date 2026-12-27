# Google SDK and ML Kit terms review — 2026-12-27

## Scope and evidence

The refreshed Gradle release/debug runtime graph contains 145 selected external coordinates. Its POM inventory has 20 components whose POMs declare the Android Software Development Kit License and three components whose POMs declare ML Kit Terms of Service. These labels are vendor-supplied POM metadata, not a legal determination that every transitive artifact has the same legal status or that Arcane invokes every API.

The exact coordinates and POM URLs are recorded in:
- `docs/reports/gradle-runtime-license-inventory.md`
- `docs/reports/gradle-license-manual-verification.md`

The 20 Android SDK License POM declarations are:

| Coordinate | Cefrium/browser role or dependency family |
|---|---|
| `com.google.android.gms:play-services-auth-api-phone:18.3.1` | WebOTP |
| `com.google.android.gms:play-services-auth-base:18.3.0` | WebOTP support |
| `com.google.android.gms:play-services-base:18.11.1` | Shared Play Services runtime |
| `com.google.android.gms:play-services-basement:18.12.0` | Shared Play Services runtime |
| `com.google.android.gms:play-services-cast:22.2.0` | Cast |
| `com.google.android.gms:play-services-cast-framework:22.2.0` | Cast |
| `com.google.android.gms:play-services-clearcut:17.0.0` | Transitive Play Services support |
| `com.google.android.gms:play-services-cloud-messaging:17.4.0` | FCM/Web Push support |
| `com.google.android.gms:play-services-flags:18.1.0` | Transitive Play Services support |
| `com.google.android.gms:play-services-gcm:17.0.0` | FCM/Web Push subscription support |
| `com.google.android.gms:play-services-iid:17.0.0` | FCM/Web Push token support |
| `com.google.android.gms:play-services-location:21.4.0` | Fused Geolocation |
| `com.google.android.gms:play-services-phenotype:17.0.0` | Transitive Play Services support |
| `com.google.android.gms:play-services-stats:17.0.2` | Transitive push support |
| `com.google.android.gms:play-services-tasks:18.4.1` | Shared asynchronous task API |
| `com.google.android.gms:play-services-vision:20.1.3` | Barcode Detection |
| `com.google.android.gms:play-services-vision-common:19.1.3` | Barcode/vision shared support |
| `com.google.firebase:firebase-iid-interop:17.1.0` | Firebase/FCM interop |
| `com.google.firebase:firebase-measurement-connector:19.0.0` | Firebase support dependency |
| `com.google.mlkit:genai-schema:1.0.0-alpha1` | Transitive ML Kit GenAI schema |

The three ML Kit Terms POM declarations are:
- `com.google.mlkit:common:18.11.0`
- `com.google.mlkit:genai-common:1.0.0-beta4`
- `com.google.mlkit:genai-prompt:1.0.0-beta4`

The four Play Core artifacts and Digital Credentials are not in the current graph; their exclusions were verified in both release and debug configurations. The selected five Cefrium capabilities remain resolved.

## Android Software Development Kit License

The current Android SDK License Agreement (dated April 28, 2026 on Google's page) defines the SDK to include Android system files, packaged APIs and Google APIs add-ons. Section 3.4 restricts copying, redistribution, modification and derivative works except where third-party licenses require otherwise. Section 3.5 states that use, reproduction and distribution of components licensed under an open-source software license are governed solely by their open-source terms. Section 6.1 separately describes Google SDK usage statistics and says the SDK will notify and seek consent before collecting them.

Official agreement: https://developer.android.com/studio/terms

The POM license labels do not settle whether or how each individual Play Services/Firebase artifact is covered by the agreement, whether it qualifies as a redistributable component, or whether separate terms apply. Do not treat the POM label as an open-source license or a blanket redistribution grant. Preserve the vendor metadata and exact artifact hashes; keep a vendor/terms clarification as a conditional public-distribution item. No new dependency exclusion is justified solely by these POM labels because several libraries are dependencies of the five selected browser capabilities.

## ML Kit terms and GenAI status

The ML Kit Terms of Service say ML Kit APIs run on-device, but APIs may contact Google servers for bug fixes, model updates and hardware compatibility information, and send API performance/utilization metrics. The developer is responsible for informing users about metrics processing as required by applicable law.

Official terms: https://developers.google.com/ml-kit/terms

The ML Kit GenAI Additional Terms add requirements for use of GenAI APIs, including an 18+ developer requirement and restrictions on API clients directed to or likely to be accessed by under-18 users. They also restrict production use of Preview/Experimental services.

Official additional terms: https://developers.google.com/ml-kit/genai-terms

Cefrium's current component inventory explicitly states that its GenAI Prompt API is off in Cefrium builds. It also identifies the three GenAI libraries as present in the GMS dependency set, while describing their feature as disabled. Arcane's bounded app-source scan found no direct ML Kit imports. Therefore, do not represent Prompt API functionality as an Arcane feature or assume the GenAI Additional Terms are triggered merely by the POM dependencies. However, the AARs remain in the resolved graph and Cefrium documents an ML Kit initialization provider in the full-GMS manifest. Whether any ML Kit API or metrics path is actually invoked requires runtime/manifest evidence; this metadata-only stage does not settle it.

Cefrium component inventory: https://cefrium.com/components/

## Disposition

- Retain the selected five GMS-backed browser capabilities and their transitive dependencies.
- Keep Play Core and Digital Credentials excluded as already verified.
- Do not remove ML Kit libraries speculatively; Cefrium says GenAI Prompt is disabled, but the current metadata does not establish that every transitive class/provider is unused.
- Preserve all extracted embedded notices and exact artifact hashes.
- Keep Android SDK/Google service redistribution terms and ML Kit initialization/metrics behavior as open evidence items for a future distribution/runtime review. Arcane is currently personal-use only, so this is not a public-release gate for current engineering.
- No legal conclusion is made. This report is an engineering inventory and terms-risk record, not legal advice.

No Android/Rust compilation, APK packaging or application tests were run for this review.


## ML Kit runtime applicability — static evidence update (2026-12-27)

Arcane's source manifest does not declare `MlKitInitProvider` or `FirebaseInitProvider`, and `ArcaneApplication.onCreate()` contains no direct ML Kit/Firebase initialization or API call. It initializes the native core and starts Cefrium's EasyList/AdBlock loading. However, Arcane selects the full-GMS `cefrium-sdk` composition. Cefrium's component inventory says the no-GMS variant removes eleven manifest components, including `FirebaseInitProvider` and `MlKitInitProvider`, which otherwise run at every app start; it also says the GenAI Prompt API is off in its builds. The merged manifest has not been generated, so provider inclusion in Arcane remains expected from the vendor manifest, not yet directly verified.

Google's ML Kit terms state that API input/output processing is on-device and not sent to Google, while ML Kit APIs may contact Google for fixes/models/hardware compatibility and send performance/utilization metrics; developers must inform users as required by applicable law. Provider startup alone does not prove that a feature API or metrics path is invoked. Runtime applicability remains open pending the merged manifest and controlled first-launch network observation. See `docs/reports/mlkit-runtime-applicability.md`. No dependencies were removed.
