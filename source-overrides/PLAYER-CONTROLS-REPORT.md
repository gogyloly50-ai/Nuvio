# Nuvio Player Controls — Change Report

## Included in the source overrides
- The player action row uses a three-dot overflow menu with a dark translucent rounded surface and a subtle border.
- The primary playback action and subtitle action remain directly visible; additional actions remain in the overflow menu.
- The overflow retains the nested **Subtitles / Translation** entry with separate choose-subtitles and toggle-subtitles callbacks.
- Existing Speed, Audio, Quality, Chapters, Sources, Episodes, Aspect Ratio, Stream Info, Video Settings, Submit Intro, and external-player callbacks are retained where available. The external-player action is represented with the existing open/cloud-style affordance in the action model.
- The compact toolbar order is Back, Cast (when available), Lock, then Group (when available).
- The engine-switch action is not shown in the compact top toolbar.
- Android Full in-app update prompts/checks are disabled by `AppFeaturePolicy`.
- The paused metadata overlay displays a local clock refreshed every second, with Android, iOS, and desktop implementations in the source overrides.

## Validation limits
- These are source-level changes and existing overrides. A successful CI build, APK signature, package identity, and release publication must be verified separately from workflow results.
- No physical-device playback, touch, foldable, Android TV, iOS, or desktop runtime test is claimed.

## Smart Playback update
See `SMART-PLAYBACK-REPORT.md` for the memory-aware ExoPlayer buffer profile, MPV read-ahead/cache tuning, bandwidth diagnostics, retry behavior, Supabase preservation and validation limits.
