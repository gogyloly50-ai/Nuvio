# Nuvio Smart Playback — Implementation Report

## Scope
This update improves Android playback defaults while preserving the existing playback engines, player settings, subtitle routing, stream headers, DRM handling, TorBox/debrid URLs, Supabase configuration, and existing controls.

## Implemented
- **Smart Buffer (ExoPlayer):** Remote streams now use a memory-aware default profile. On larger app heaps it targets 25 seconds minimum / 75 seconds maximum, starts after 1 second, and asks for 6 seconds after a rebuffer. Smaller heaps receive proportionally smaller buffers and memory caps.
- **Fast Start:** The initial buffer threshold remains 1 second; local files and user-defined buffer settings retain their existing paths.
- **MPV read-ahead:** Enables the cache explicitly, requests a 45-second read-ahead window, and caps cache memory by detected physical RAM (64/96/128 MiB). Back-buffer allocation is limited to one quarter of the forward cache.
- **Network Monitor:** ExoPlayer bandwidth estimates are written to the existing playback diagnostic log at most once every 10 seconds. This is diagnostic telemetry; it does not collect or transmit stream URLs or credentials.
- **Smart Retry:** Existing OkHttp connection retry, Media3 load retry, and Nuvio closed-stream reopen-at-current-position behavior are retained unchanged.
- **Adaptive quality:** Existing ExoPlayer adaptive track selection remains intact for HLS/DASH sources that provide multiple variants. A single-file MP4 or fixed-quality source cannot be converted into adaptive quality by the player.
- **Memory safety:** Buffer and cache budgets are capped by app heap / device RAM tiers; local-file playback and manually configured buffer settings are not overridden.

## Supabase and feature preservation
No Supabase endpoint, key, auth, database, RLS, account, or API integration files were changed. No existing player features or source-selection behavior were removed.

## Validation
- Added host tests for high-heap, low-heap and MPV cache-tier selection.
- CI must pass the Android host tests, build the Full Release APK, verify its package identity and original release signing certificate, and publish the release assets.
- A successful CI build does not replace physical-device playback testing. Network conditions and individual TorBox/CDN sources vary, so zero buffering cannot be guaranteed for every source.


## CI validation — 2027-01-01
- GitHub Actions run: https://github.com/gogyloly50-ai/Nuvio/actions/runs/53066874908
- Android host tests: passed (SeekPreviewPolicyTest and SmartPlaybackBufferProfileTest).
- Full Release assembly: succeeded for arm64-v8a, armeabi-v7a, x86 and x86_64.
- CI uploaded staging artifacts. The APKs in that artifact use a temporary CI debug signature and are **not install-ready**.
- The final release workflow stopped before signing because the repository does not have the required `NUVIO_LOCAL_PROPERTIES_BASE64` and `NUVIO_RELEASE_KEYSTORE_BASE64` secrets.
- The workflow is intentionally strict about the original production signing certificate. The locally available Keystroke certificate (SHA-256 starts with `39:39:5E:C7`) differs from the original production certificate (starts with `BA:23:33:42`), so it must not be substituted blindly; Android may reject an update or require uninstalling the existing app.
- No physical-device playback test was performed. Do not install the staging APK as a normal update.
