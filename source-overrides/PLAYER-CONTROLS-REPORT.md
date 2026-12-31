# Nuvio Player Controls — Change Report

## Implemented
- Reordered the modern top toolbar visually to Back → Cast → Lock → Group, removing the extra engine-switch icon from that top row.
- Replaced the horizontally expanding player action strip with a three-dot overflow menu using a dark translucent glass surface and subtle border.
- Kept the primary player action visible and placed the episode-list action immediately beside it.
- Added a nested Subtitles / Translation submenu with separate choose and toggle actions, retaining existing callbacks.
- Preserved existing Speed, Audio, Quality, Chapters, Sources, Episodes, aspect-ratio and Info callbacks.
- Added a cloud-style Add-ons / players entry using the existing external-player action.
- Added a local-time clock badge to the pause metadata overlay, refreshed once per second, with platform-local formatting for Android, iOS and Desktop.
- Disabled in-app update prompts/checks for the Android Full distribution.

## Source compatibility
- Added the missing common expect declaration for loadPlayerSeekThumbnail to match existing Android, iOS and Desktop actual implementations. The original archive failed Android compilation on this missing declaration.

## Verification
- Android Kotlin compilation passed for the refined player code.
- A Full Release build cannot be signed from the connected GitHub repository at present: the two required Actions secrets are empty.
- The currently published APK certificate was verified as SHA-256 ba233342f056fd87d41c96566bec2556158d5344f3d0a596389f705a3efbf5bf. The public Keystroke.zip certificate does not match it and is not used.
- A separate Full Debug preview is being built for UI testing. It has a different application ID and cannot update an installed production release.
- Physical-device playback/UI tests are not claimed.

## Release safety
- No keystore, password, or local.properties is included in source assets.
- The signed release workflow is kept manual until the matching original signing secrets are configured.
