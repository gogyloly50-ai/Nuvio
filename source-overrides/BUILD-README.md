# Build notes

## Tizen

1. `npm ci`
2. `./scripts/fetch-samsung-smartview-runtime.sh`
3. `npm test`
4. `npm run package:tizen`
5. Copy the runtime configuration file from the current Nuvio Tizen WGT into the newly generated WGT as `nuvio.env.js` before installing.
6. Use Nuvio TV Installer to sign the WGT for the target TV DUID.

## Android mobile Smart View sender

1. `./scripts/fetch-samsung-smartview-sdk.sh`
2. Configure the Android SDK and the project's normal `local.properties` runtime values.
3. Run `./gradlew :composeApp:generateRuntimeConfigs` and `./gradlew :composeApp:testAndroidHostTest`.
4. Build/sign an installable APK only with a private Android release key that is not present in a public repository or release asset.
