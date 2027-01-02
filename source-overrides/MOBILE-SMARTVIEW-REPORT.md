# Nuvio Mobile — Samsung Smart View sender port

## Changes

- Kept the existing Google Cast path and added a Samsung Smart View target alongside it.
- Discovers Samsung TVs with the Samsung Smart View SDK 2.3.0 service-discovery API.
- Connects to Tizen app ID `NuvioTV001.NuvioTV` and channel `com.nuvio.smartview`.
- Sends the active stream URL, title, content ID/type, active profile index and current playback position.
- The Tizen receiver opens Nuvio and starts the selected stream directly, switching to the requested profile when available.
- Uses a receiver-ready handshake, a `play_TV` acknowledgement and a timeout message instead of assuming the TV started successfully.
- Carries season and episode numbers for series playback as well as movie metadata.
- Includes Samsung’s Wi-Fi multicast/state permissions and optional Bluetooth LE feature declaration; requests `NEARBY_WIFI_DEVICES` on Android 13+, `ACCESS_FINE_LOCATION` on Android 12 and below, and `BLUETOOTH_SCAN`/`BLUETOOTH_CONNECT` on Android 12+ before discovery.
- No Seek Preview code or custom fonts were added.

## Build and signing

- The source patch is included in the release and the Smart View SDK is fetched from the pinned Samsung sample revision by `scripts/fetch-samsung-smartview-sdk.sh`.
- The release workflow runs Android host tests and `:androidApp:assembleFullDebug` as compile validation without using or exposing a private signing key; the debug APK is not distributed.
- No new signed mobile APK is included. The current public signing bundle should be treated as compromised; rotate the Android release key and keep the replacement only in private GitHub Actions secrets before producing an installable update.
- The original mobile APK does not contain this Smart View sender; installing the updated mobile build is required for phone-to-Tizen casting.
- No physical Samsung TV/phone pairing test is claimed in this report.
