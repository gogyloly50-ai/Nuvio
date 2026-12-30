# Seek Preview Thumbnails — Implementation Report

## Source and build path
- Baseline: verified `Source-v1/Build-Modified.zip`.
- Baseline SHA-256: `7da45a5106226d9151211e1893bb7e9bcdbe6f060ff759ee3bb1aeec176cc070`.
- Changes are maintained on branch `automation/android-sdk-build` under `source-overrides/`.
- The GitHub Actions workflow overlays the reviewed changes onto the checksum-verified baseline before building.
- The workflow is configured to publish a progress/verification pre-release with source overrides and report even when the build fails. Successful builds add the full modified source archive, APK, report and checksums.

## Implemented in this iteration
- Connected the active stream URL and request headers to the standard and fold-device player timelines.
- Added real Android frame extraction with `MediaMetadataRetriever`.
- Passes the playback headers to remote extraction, including Authorization, Referer, User-Agent and Cookies when supplied by the player.
- Supports HTTP/HTTPS URLs and local filesystem paths / `file://` URLs.
- Uses a shared 50-second extraction bucket policy.
- Loads a 280 px preview first, then upgrades to a 720 px frame when higher-resolution extraction succeeds.
- Uses a bounded 24 MiB LRU bitmap cache keyed by source, headers, time bucket and requested resolution.
- Cancels stale coroutine work when the selected bucket changes; no global mutex blocks a newer seek behind an old extraction.
- Shows the thumbnail and selected timestamp above the timeline, clamped horizontally to the track.
- Keeps actual playback position unchanged until the existing scrub-finished callback is invoked.
- The existing playback engine, audio and subtitle paths were not replaced.

## Platform behavior
- Android: implementation compiles and produces a debug APK.
- iOS: safe no-preview fallback only. AVFoundation extraction is not implemented in this iteration. The repository has a separate iOS target; it requires a macOS/Xcode Kotlin-Native build for implementation and validation.
- Desktop: safe no-preview fallback.
- TV: the fold timeline receives preview source and headers; physical remote behavior remains unverified.

## Known limitations
- Android `content://` URIs, P2P streams and non-HTTP custom schemes are not handled by the extractor.
- `MediaMetadataRetriever` support depends on container/codec and Android version; some HLS/DASH or DRM-protected sources may not yield frames despite playback being available.
- The legacy player layout's separate `PlayerSeekBar` is not yet wired to the overlay.
- Low-resolution/high-resolution progressive extraction is implemented, but the higher-resolution request is optional and the low-resolution preview remains if it fails.
- No physical-device tests were run for local/remote/authenticated video, rapid scrubbing, memory behavior or TV remote input.

## Build and test verification
- Baseline archive SHA-256: PASS.
- Android Kotlin compilation: PASS.
- Android debug APK assembly: PASS.
- APK signature verification: PASS (Android Debug certificate, not the existing production release key).
- APK package: `com.nuviodebug.com`, version `1.1.0-beta.11`, versionCode `169`.
- APK size: 258,868,951 bytes.
- APK SHA-256: `2d04acc5085db55e05cff007e937259f61a8f9b8739b9c6fe56e7d31e6e8160b`.
- Targeted `SeekPreviewPolicyTest`: PASS, 2 tests, 0 failures, 0 errors.
- The full Android host suite was not completed; an unrelated CPU-heavy audio-alignment test was stopped so the two seek-preview policy tests could be run independently.
- GitHub Actions: latest hosted workflow run is pending/queued; its release automation is configured but no hosted Release asset is claimed yet.
- Production-signed APK: NOT BUILT because the existing release signing secrets are not configured in this workflow.
- Device playback tests: NOT RUN.

## Files changed
- `composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerTimeline.kt`
- `composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerControls.kt`
- `composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/FoldControls.kt`
- `composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerScreenRuntimeUi.kt`
- `composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/SeekPreviewPolicy.kt`
- `composeApp/src/commonTest/kotlin/com/nuvio/app/features/player/SeekPreviewPolicyTest.kt`
- `composeApp/src/androidMain/kotlin/com/nuvio/app/features/player/PlayerSeekThumbnail.android.kt`
- `composeApp/src/iosMain/kotlin/com/nuvio/app/features/player/PlayerSeekThumbnail.ios.kt` (safe fallback signature)
- `composeApp/src/desktopMain/kotlin/com/nuvio/app/features/player/PlayerSeekThumbnail.desktop.kt` (safe fallback signature)
- `.github/workflows/android-build.yml`
