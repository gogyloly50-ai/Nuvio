# Nuvio — Seek Preview Thumbnails / Full Release Build Report

## Verified build
- Targeted `SeekPreviewPolicyTest`: PASS — 2 tests, 0 failures, 0 errors.
- Android main compilation: PASS.
- `:androidApp:assembleFullRelease`: BUILD SUCCESSFUL.
- Variant: `fullRelease` (Full distribution flavor + Release build type).
- Package: `com.nuvio.app`.
- Version: `1.1.0-beta.11`, versionCode `169`.
- minSdk 24, targetSdk 36, compileSdk 37.1.
- Four ABI APK splits were generated: arm64-v8a, armeabi-v7a, x86, x86_64.

## Original release signature
- Signer DN: `CN=Nuvio Release, OU=Android, O=Nuvio, C=SA`.
- Certificate SHA-256: `39395ec7ab727c2f3448a08022198ade7effb2645b39d7695aeb4d7398097e43`.
- Android `apksigner verify` passed and the APK certificate fingerprint matches the original Nuvio release certificate.

## ARM64 APK
- File: `Nuvio-1.1.0-beta.11-Full-arm64-v8a-release.apk`.
- SHA-256: `c9f2fa0822075f7b99078aefed1cf0c7917c5c87d83d339446999bf0bce3e777`.
- Size: 95,526,743 bytes.
- This is the architecture-compatible APK for Samsung Galaxy A55 5G.

## Other ABI checksums
- arm64-v8a: `c9f2fa0822075f7b99078aefed1cf0c7917c5c87d83d339446999bf0bce3e777`
- armeabi-v7a: `8c83a2517d4ba94bcc1249d20aa1eb57a212bae2d241b5e4591ad6913222350c`
- x86: `98b74b2dd7fd1bd4ac0c690fce30b9a43205ac1969912fb90dc75c8b7f7ca477`
- x86_64: `328d93d915e52ac71849ef696c31217e9bc97e98dfed2b93e11e7ae8ef544b75`

## Implemented
- Android frame extraction through `MediaMetadataRetriever`.
- Passes the player's request headers for remote extraction when available.
- HTTP/HTTPS and local filesystem / `file://` sources.
- Shared 50-second preview bucket policy.
- Progressive 280 px preview with optional 720 px upgrade.
- Bounded 24 MiB LRU cache, keyed by source, headers, time bucket and resolution.
- Cancels stale preview requests when the selected bucket changes.
- Thumbnail and selected timestamp appear above the seek track and are clamped horizontally.
- Actual playback position remains unchanged until the existing scrub-finished callback.
- Existing playback, audio and subtitle paths were not replaced.

## Platform limits / testing
- iOS and desktop use safe no-preview fallbacks; native extraction is not implemented there.
- Android content://, P2P and custom non-HTTP schemes are not supported by this extractor.
- Some HLS/DASH/DRM sources may not yield frames despite playback working.
- The legacy separate PlayerSeekBar is not connected to this overlay.
- No physical-device playback, authenticated-stream, rapid-scrub, memory-pressure or TV remote tests were performed.

## Build configuration note
The build used `-PreleaseMinifyEnabled=false`. R8 minification remained CPU-bound for more than 15 minutes in the cloud environment, so code/resource shrinking were disabled to finish the signed Release build. This is a signed `fullRelease` APK, not a Debug APK; it is larger and not minified.

## Source archive hygiene
The attached source archive includes the full modified project and report, but excludes local.properties, keystores, password files, Gradle caches and generated build directories.

CI follow-up: APK signing verification now matches the actual apksigner output format.
