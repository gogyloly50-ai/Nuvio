# Nuvio Player Controls — Change Report

## Implemented
- Replaced the horizontally expanding player action strip with a three-dot overflow menu using a dark translucent glass surface and a subtle border.
- Kept the primary player action visible and placed the episode-list action immediately beside it.
- Added a nested Subtitles / Translation submenu with separate choose and toggle actions, retaining the existing subtitle callbacks.
- Preserved existing Speed, Audio, Quality, Chapters, Sources, Episodes, aspect-ratio and Info callbacks.
- Added a cloud-style Add-ons / players entry using the existing external-player action.
- Added a local-time clock badge to the pause metadata overlay, refreshed once per second, with platform-local formatting for Android, iOS and Desktop.
- Disabled in-app update prompts/checks for the Android Full distribution.

## Source compatibility
- Added the missing common expect declaration for loadPlayerSeekThumbnail to match existing Android, iOS and Desktop actual implementations. The original archive failed Android compilation on this missing declaration.

## Verification
- Android Kotlin compilation passed after adding the missing expect declaration.
- The refined nested-menu version is being compiled separately.
- GitHub Actions builds the Full Release APK using the repository's private release-signing secrets and verifies its signature against the currently published APK certificate fingerprint.
- Physical-device playback/UI tests are not claimed.

## Release safety
- No keystore, password, or local.properties is included in source assets.
- The workflow uses GitHub Actions secrets for the existing signing key and does not use the public backup archive whose certificate differs from the published APK.
