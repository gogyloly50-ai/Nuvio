# Nuvio Seek Preview — Full Release artifacts

Corrected Full Release built in Higgsfield on 2027-01-01.

- [Download corrected Full Release package (ZIP)](https://d2ol7oe51mr4n9.cloudfront.net/user_3NxXj0AOUkBzmMGkhmyELQFLDfG/1e5997a9-2732-44ab-9ff1-72a214047441.zip)

The package contains the corrected signed ARM64 APK, modified source archive, build report, SHA-256 checksums, and targeted seek-preview test report. Extract the ZIP and install `Nuvio-SeekPreview-FullRelease-ARM64-Supabase-Fixed.apk`.

## Supabase configuration correction

The prior APK had been generated with an empty primary Supabase URL because the runtime build properties were missing from the build workspace. The corrected build restores the previously verified primary URL, fallback URL, and public anon key into the build configuration. No secrets or keys are included in the source archive or this report.

- Primary backend host embedded in APK: `api.nuvio.tv`
- Fallback backend host embedded in APK: `api-two.nuvioapp.space`
- Supabase Auth settings endpoint: HTTP 200
- APK DEX checked to contain both configured backend hostnames.
- This confirms backend configuration and reachability; it does not prove successful sign-in for an individual user account. A real-device sign-in test remains outstanding.

## Build details

- Package: `com.nuvio.app`
- Version: `1.1.0-beta.11` (versionCode `169`)
- Build variant: `fullRelease` (not Debug)
- Architecture: ARM64-v8a
- Targeted seek-preview tests from the prior build: 2 passed, 0 failed
- Release minification/resource shrinking remains disabled to avoid the observed R8 resource/CPU bottleneck.
- Physical-device playback and account sign-in tests were not performed.

## Integrity

- Corrected ARM64 APK SHA-256: `9209134e1817f82d0d5cf2ba0b87c1c580eda8cc1371908ebf301b61994b2abe`
- Modified source ZIP SHA-256: `0f36fe5aeb333441e5c2a90e2475d4ff7de187f6c23f5c6d4fbcba3d9084c325`
- Signing certificate SHA-256: `39395ec7ab727c2f3448a08022198ade7effb2645b39d7695aeb4d7398097e43` (matches the original Nuvio release certificate).
- APK Signature Scheme v2 verification: passed.
