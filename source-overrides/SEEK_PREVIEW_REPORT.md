# Nuvio — Seek Preview Thumbnails / Full Release Build Report

## Verified Higgsfield build
- Targeted `SeekPreviewPolicyTest`: **PASS — 2 tests, 0 failures, 0 errors**.
- Android main compilation: PASS.
- `:androidApp:assembleFullRelease`: **BUILD SUCCESSFUL**.
- Build environment: Higgsfield cloud sandbox, Java 17, Gradle 9.4.1, Android SDK Platform 37.1, Build Tools 37.0.0.
- Variant: `fullRelease` (Full distribution flavor + Release build type), not Debug.
- Package: `com.nuvio.app`.
- Version: `1.1.0-beta.11`, versionCode `169`.
- minSdk 24, targetSdk 36, compileSdk 37.1.
- Four ABI APK splits generated: arm64-v8a, armeabi-v7a, x86, x86_64.

## Original release signature
- Signer DN: `CN=Nuvio Release, OU=Android, O=Nuvio, C=SA`.
- Certificate SHA-256: `39395ec7ab727c2f3448a08022198ade7effb2645b39d7695aeb4d7398097e43`.
- Android `apksigner verify` passed for all four APKs.
- The certificate fingerprint matches the original Nuvio release keystore certificate.

## APK checksums
- arm64-v8a: `2699000ea21b642445ab06edaa2bec57f7152f8833f5681a4c4229e8eaa84dee`
- armeabi-v7a: `dce763bf5a69c38d6d2656d71725d562155bcdda41b1f70189c5e99f68de3fa7`
- x86: `c2d61b8d4b28fe5e3928d9ba8e690c88c1af09456948ad11905526c6fe6145ac`
- x86_64: `5e64d10704d854c759d2dd1c0cf1caf02703f889f1a4019fab333df94edd8652`

The downloadable package link and package/source checksums are recorded in `BUILD-ARTIFACTS.md`.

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
- Android `content://`, P2P and custom non-HTTP schemes are not supported by this extractor.
- Some HLS/DASH/DRM sources may not yield frames despite playback working.
- The legacy separate PlayerSeekBar is not connected to this overlay.
- No physical-device playback, authenticated-stream, rapid-scrub, memory-pressure or TV remote tests were performed.

## Build configuration note
The build used `-PreleaseMinifyEnabled=false`. R8 minification/resource shrinking was disabled to complete the signed Release build in the cloud environment. This is a signed `fullRelease` APK, not a Debug APK; it is larger and not minified.

## Source archive hygiene
The downloadable source archive excludes `local.properties`, keystores, password files, Gradle caches and generated build directories.
