# Nuvio TV Tizen 2.0.4 — Android TV parity and performance audit

## Build
- Target: Samsung Tizen TV WGT, version 2.0.4.
- Package: full application WGT; not a debug APK.
- Profile: unsigned development/installer-input package. Nuvio TV Installer must sign it for the target TV DUID. This is not an official Samsung Store-signed WGT.
- EngineFS and Plugin Network services are included.
- WGT ZIP integrity: passed.
- Original runtime environment preserved byte-for-byte from the supplied 2.0.3 WGT (SHA-256: a57b32bf6ac0eb41f47bef611461eee5194fb42f28b3b71185852ff7d9e22039).

## Implemented in this update
1. Memory-aware HLS buffer policy for Tizen:
   - constrained / measured-slow / <=1 GB: 16 s max buffer, 4 s back buffer;
   - legacy / <=2 GB: 22 s max buffer, 6 s back buffer;
   - other Tizen profiles: 28 s max buffer, 8 s back buffer.
   - Non-Tizen HLS defaults remain unchanged.
   - Samsung AVPlay native model-specific buffering defaults remain unchanged; MPV settings are not copied into AVPlay.
2. Tizen artwork rescaling worker ceiling: maximum two workers on non-constrained Tizen; one worker on low-memory or performance-constrained TVs. Other platforms retain their prior worker policy.
3. Search UI: glass-style header, search field and action surfaces; backdrop blur is enabled only outside performance-constrained mode. Constrained TVs use a non-blurred translucent fallback.
4. Existing Tizen player control order was reviewed against Android TV. Shared controls already follow the same order (play/pause, next episode, subtitles, audio, chapters, sources, episodes, party, more); no unnecessary reorder was made.
5. Existing Tizen playback, subtitle sync, progress restore, profiles, add-ons, services and navigation were preserved. Seek Preview and font changes were not transferred.

## Source findings / not claimed as implemented
- Android TV source contains a SearchScreen implementation; Tizen already has its own Search UI. This update adds the requested glass treatment but is not a pixel-for-pixel Compose-to-DOM port.
- No Google Cast SDK, CastContext/MediaRoute integration, or phone-to-TV receiver/session implementation was found in the supplied Android TV source. Nuvio Mobile-to-Tizen casting therefore cannot be described as transferred or working; it requires a separate cross-app protocol and mobile-side work.
- No manual HLS/DASH quality selector or Auto/Manual quality mode was found in the supplied Android TV source. Tizen currently parses manifest variants and selects a compatible variant automatically; a new manual quality UI is not included in this update.
- Android MPV is not a Tizen playback engine. The HLS buffer policy above is the Tizen-side adaptation; AVPlay keeps Samsung defaults.

## Verification
- Full : 3,415 passed, 1 skipped, 0 failed (3,416 total).
- : passed.
- Targeted artwork + playback buffer policy tests: 41 passed, 0 failed.
- WGT ZIP integrity: passed.
- Runtime environment hash matches the original WGT: a57b32bf6ac0eb41f47bef611461eee5194fb42f28b3b71185852ff7d9e22039.
- No physical Samsung TV installation, navigation benchmark, or playback benchmark was run. Real-device smoothness and playback speed remain unverified.


## Delivery files
- Full delivery bundle (WGT + clean source + audit): https://d2ol7oe51mr4n9.cloudfront.net/user_3NxXj0AOUkBzmMGkhmyELQFLDfG/75d0f22b-a076-4c53-93a3-e4516bafd8cc.zip
- Clean Tizen source archive: https://d2ol7oe51mr4n9.cloudfront.net/user_3NxXj0AOUkBzmMGkhmyELQFLDfG/e53e928c-d066-4f15-8c03-2c784d012d05.zip
