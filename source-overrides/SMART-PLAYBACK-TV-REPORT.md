# Nuvio TV — Smart Playback Port (Source-v2)

## Implemented in the TV source

- Added a memory-aware Smart Playback profile for remote HTTP(S) VOD streams, including TorBox-resolved stream URLs.
- Fast start uses a 1-second initial buffer. Buffer duration and target memory are selected from the app heap tier (48–128 MiB target, 30–75 seconds maximum window).
- Manual buffer-engine settings and the existing native performance mode keep priority. Local/non-HTTP ExoPlayer sources retain the previous stock load-control path.
- MPV now enables a 45-second forward cache/read-ahead window, with a RAM-tiered 64/96/128 MiB byte cap and a backward cache limited to one quarter.
- Reordered the TV player's primary controls to Play/Pause, Next Episode, Episodes, Sources, Audio, Subtitles, Chapters, Party and More. Disc Titles remains available under More; no action was removed.
- Applied the requested TV resource limits globally: 16 image HTTP requests, 8 per host, and 2 bitmap decode workers.
- Added unit tests for Smart Playback memory tiers and MPV cache tiers.
- Bumped app version from 1.2.0-beta.8 (1087) to 1.2.0-beta.9 (1088) for in-place upgrade compatibility.

## Preserved

- Existing TorBox, debrid, P2P, stream retry, adaptive quality, bandwidth diagnostics, subtitles, audio, Dolby Vision, and player-engine paths were not removed.
- Existing manual buffer settings and native performance-mode precedence are preserved.
- Supabase URLs, authentication, database and RLS source files are not changed by this patch.

## Scope and validation

Smart Playback improves buffering and read-ahead after a provider supplies a playable stream URL. It does not change TorBox's server-side cache/P2P behavior or guarantee faster provider-side torrent acquisition. P2P remains under the user's existing consent and profile settings.

The patch is generated against the exact NuvioTV-modified-source-recovery.zip from Source-v2 and was successfully applied to a fresh extraction. Unit tests and the signed Full Release build still need to pass in GitHub Actions. Physical TV playback and live Supabase authentication are not claimed as tested by a CI build.
