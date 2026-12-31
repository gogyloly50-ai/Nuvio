# Nuvio Player Controls — Change Report

## Implemented
- Replaced the expanding horizontal utility-action row with a three-dot overflow menu using a dark translucent rounded surface and a subtle border.
- Kept the primary next-episode action and the episodes-list action visible beside the overflow trigger.
- Added a nested **Subtitles / Translation** menu with separate subtitle-selection and subtitle-toggle callbacks.
- Preserved existing Speed, Audio, Quality, Chapters, Sources, Episodes, Aspect Ratio, Stream Info, Video Settings, intro submission, and external-player callbacks where available.
- Added the external-player action using the existing external-player callback and cloud icon.
- Reordered the compact toolbar to Back, Cast (when available), Lock, and Group (when available); removed engine switching from the compact top toolbar.
- Kept the paused metadata overlay's local clock, refreshed every second, with Android, iOS, and desktop platform implementations.
- Disabled in-app updater prompts/checks for Android Full.

## Build and validation
- Android Full Release build completed successfully.
- The arm64-v8a APK uses application ID `com.nuvio.app` and was signed with the Keystroke certificate; the signing fingerprint was verified.
- The Keystroke certificate differs from the certificate used by the previously published production APK, so this APK cannot update that older installation in place.
- No physical-device playback, touch, foldable, Android TV, iOS, or desktop runtime test is claimed.
