# Seek Preview Thumbnails — Implementation Report

## Source and build path
- Base source: verified `Source-v1/Build-Modified.zip`.
- Archive SHA-256: `7da45a5106226d9151211e1893bb7e9bcdbe6f060ff759ee3bb1aeec176cc070`.
- Changes are stored under `source-overrides/` on branch `automation/android-sdk-build`.
- The Android workflow overlays these reviewed files onto the verified archive before building.

## Implemented in this iteration
- Connected the active stream URL and request headers to the standard and fold-device player timelines.
- Added a real Android frame extractor using `MediaMetadataRetriever`.
- Passes the playback request headers through to remote extraction (including Authorization, Referer, User-Agent and Cookies when present).
- Supports HTTP/HTTPS and local filesystem paths / file:// URLs.
- Uses a shared, tested 50-second extraction-bucket policy and a bounded 24 MiB LRU bitmap cache.\n- Loads a 280 px preview first, then upgrades it to a 720 px frame when the higher-resolution extraction succeeds.
- Shows a thumbnail and selected-time label above the seek track while scrubbing; horizontal placement is clamped to the track width.
- Cancels obsolete coroutine requests when the selected 50-second bucket changes; extraction no longer uses a global mutex that could queue a new seek behind an old one.
- Does not call seekTo until the user's existing scrub-finished callback runs; the existing playback engine remains unchanged.

## Platform behavior
- Android: real extraction path added.
- iOS: current platform actual remains a safe no-preview fallback; AVFoundation extraction is not implemented or claimed as supported yet. The iOS target is separate from the Android APK and requires an Apple/Kotlin-Native build to validate.
- Desktop: current platform actual remains a safe no-preview fallback.
- TV: the fold timeline receives the same preview source and headers; keyboard/remote behavior depends on the existing Compose Slider focus behavior.

## Known limitations
- Progressive 280 px then 720 px replacement is implemented on Android; the higher-resolution frame is optional and the low-resolution preview remains if it fails.
- Android content:// URIs, P2P streams and non-HTTP custom schemes are not handled by this extractor.
- MediaMetadataRetriever support depends on the source container/codec and Android version; some HLS/DASH or protected streams may not yield frames even when playback works.
- Legacy player layout's separate PlayerSeekBar is not yet wired to the overlay.
- Added common unit tests for exact 50-second bucket boundaries and negative timestamp handling; execution is pending the Android/common test task.\n- No physical-device tests were run. The Higgsfield sandbox does not have Java/JDK installed, so local Gradle compilation could not run there.
- GitHub Actions is queued/pending; no successful build or APK is claimed until the workflow completes.

## Files changed
- `composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerTimeline.kt`
- `composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerControls.kt`
- `composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/FoldControls.kt`
- `composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerScreenRuntimeUi.kt`
- `composeApp/src/androidMain/kotlin/com/nuvio/app/features/player/PlayerSeekThumbnail.android.kt`
- `.github/workflows/android-build.yml`

## Test status
- Source archive integrity: PASS (SHA-256 matches Source-v1 release asset).
- Source wiring review: PASS (standard and fold timeline paths checked).
- Local Android compile: BLOCKED (no Java/JDK in the Higgsfield sandbox).
- GitHub Actions Android build: PENDING.
- Device tests (local video, remote video, authenticated headers, rapid scrubbing, TV remote, memory): NOT RUN.
