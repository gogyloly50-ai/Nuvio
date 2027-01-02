# Nuvio Tizen Smart TV — 2.1.0 Port Report

## Base and scope

- Rebuilt from the clean `NuvioTVSmart-main` source archive, not from the previous 2.0.4 working copy.
- Version: 2.1.0.
- Tizen player remains native Samsung AVPlay. Android Media3/MPV code is not copied into the browser runtime; platform-equivalent behavior is implemented with AVPlay and Tizen APIs.
- Explicit exclusions: Seek Preview and custom fonts.

## Implemented

1. **Smart Playback / buffering:** memory- and runtime-aware AVPlay buffering policy, with smaller buffer and back-buffer targets on constrained TVs. This is the Tizen-native equivalent of the Android buffering policy; MPV Read Ahead settings are not applicable to AVPlay.
2. **Manual quality selection:** the player quality panel now lists available source qualities and, for adaptive HLS/DASH streams, the AVPlay `AVAILABLE_BITRATE` values. A selected bitrate is applied through `ADAPTIVE_INFO` before prepare. Samsung only accepts this property in the AVPlay IDLE window, so changing a fixed quality reopens the same stream at the saved playhead; Auto clears the fixed constraint and restores TV adaptive selection.
3. **Player controls:** play/pause and subtitles remain directly visible. Additional actions are grouped behind a three-dot overflow in mobile order: aspect ratio, speed, audio, quality, chapters, sources, episodes, next episode, party, stream info.
4. **Search UI:** TV-native square on-screen keyboard, D-pad/remote navigation, live result updates, clear/backspace/space actions, and fuzzy title ranking. Partial queries such as `Fight` promote the closest matching title (for example, Fight Club) while retaining film and series results.
5. **Glass UI:** the Appearance toggle controls the app-wide Glass UI surfaces, including search keyboard, result surfaces, player quality panel, dialogs and settings. On constrained devices, blur is removed and focus transitions are simplified to protect frame rate.
6. **Mobile-to-TV Cast receiver:** Samsung Smart View receiver channel `com.nuvio.smartview`, app launch target `NuvioTV001.NuvioTV`, profile selection, direct stream URL handoff, title/content metadata and playhead restoration. The receiver acknowledges success/failure to the sender.
7. **Image and decode pressure:** Tizen poster re-encoding is capped at two workers on normal TVs and one on constrained/low-memory TVs; existing lazy loading and pixel-ratio limits remain in place.
8. **Startup performance:** frame-budget diagnostics, frame-pace monitoring, media-server background sync and ambient-mode startup are deferred until the first Home paint. Critical app/player lifecycle initialization remains on the startup path.
9. **Existing behavior preserved:** subtitle timing controls, playback recovery, stream/source selection, profiles, watch progress, media integrations and existing Tizen features remain in the clean base unless explicitly changed above. The paused metadata overlay clock already existed in the Tizen player and is retained.

## Platform-specific items not copied literally

- **MPV Read Ahead:** Tizen does not run MPV in this app; AVPlay buffer policy is the supported equivalent.
- **Network Monitor:** Tizen AVPlay does not expose ExoPlayer's bandwidth-estimate API. The Tizen quality panel uses AVPlay's available bitrate list instead; existing playback/network diagnostics remain intact.
- **Sentry:** the Tizen source has no Sentry SDK initialization path to move off-thread. The Tizen frame diagnostics/background work that can affect startup is deferred until after Home paint.
- **Cloudstream:** Android's native Cloudstream/Dex lifecycle cannot be transplanted into the Tizen browser runtime. The existing Tizen web plugin lifecycle remains lazy and is preserved.

## Verification and limitations

- Automated build and full unit-test results are recorded in `BUILD-REPORT.md` by the release workflow.
- WGT archive integrity and runtime configuration are checked during packaging.
- No physical Samsung TV/phone end-to-end Cast test or real-device frame-time benchmark is claimed. Smart View discovery and launch must still be verified on the target TV firmware and Wi-Fi network.
- The WGT is an installer-input package, not a Samsung Store-signed package. Use Nuvio TV Installer to sign it for the target TV DUID. The Android JKS is not a Tizen signing certificate.
- The existing mobile APK does not contain the new Smart View sender. The companion mobile source is updated separately; a new mobile APK must be built and signed with a private, uncompromised Android signing key before the new Cast sender can be used.
