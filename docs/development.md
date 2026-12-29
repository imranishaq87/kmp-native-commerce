# Build and development guide

Every command runs from the repository root. The commands marked ✅ were run for the initial public release; the results are in [testing](testing.md).

## What you need

| Tool | Version | Needed for |
|---|---|---|
| JDK | 21 | Everything. The one inside Android Studio works |
| Android SDK Platform | 37.1 (`platforms;android-37.1`) | Everything, including the iOS build |
| Xcode | 16 or later. Built and tested with 26.5 | iOS |
| Mac with Apple silicon | | iOS. The simulator build has no Intel version |

Gradle 9.6.0 comes with the wrapper. Kotlin 2.4.21, the Android Gradle Plugin 9.3.1, and all libraries are downloaded by Gradle. Their versions are in [`libs.versions.toml`](../gradle/libs.versions.toml).

Android can be built on macOS or Linux. Windows has not been tried.

## Set up

1. Clone the repository.

   ```bash
   git clone https://github.com/imranishaq87/kmp-native-commerce.git
   cd kmp-native-commerce
   ```

2. Install the Android platform, in Android Studio's SDK Manager or with:

   ```bash
   sdkmanager "platforms;android-37.1"
   ```

3. Say where the SDK is. Opening the project in Android Studio does this for you. Otherwise create `local.properties` in the repository root with one line, using your own path:

   ```properties
   sdk.dir=/path/to/Android/sdk
   ```

   Setting the `ANDROID_HOME` environment variable works as well. `local.properties` is ignored by Git and must stay that way.

There are **no API keys, tokens, or environment files** to add. The demo store is public.

## Android

| Task | Command |
|---|---|
| Build the debug app ✅ | `./gradlew :androidApp:assembleDebug` |
| Install it on a running device or emulator | `./gradlew :androidApp:installDebug` |
| Build the release app, shrunk with R8 ✅ | `./gradlew :androidApp:assembleRelease` |

The debug file is `androidApp/build/outputs/apk/debug/androidApp-debug.apk`. The release file is **unsigned**, so it cannot be installed until you sign it with your own key. Android 8.0 (API 26) or newer is required.

## iOS

Open `iosApp/iosApp.xcodeproj`, choose the `iosApp` scheme and a simulator, and run. A build phase calls Gradle to build the shared framework `CommerceKit`, so the first build takes longer.

From the command line ✅:

```bash
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp \
  -destination 'generic/platform=iOS Simulator' -configuration Debug \
  build CODE_SIGNING_ALLOWED=NO
```

The result runs in a simulator, but it is unsigned, so the Keychain does not keep the login after a restart. Run from Xcode, or leave out `CODE_SIGNING_ALLOWED=NO`, to avoid that. An iPhone always needs a signed build.

To run on an iPhone, choose your own team under *Signing & Capabilities*. You may also need your own bundle identifier. iOS 16 or newer is required.

## Tests

| Task | Command |
|---|---|
| All shared tests, on the JVM and the iOS simulator ✅ | `./gradlew allTests testAndroidHostTest` |
| JVM only, works on Linux | `./gradlew testAndroidHostTest` |
| iOS simulator only | `./gradlew iosSimulatorArm64Test` |
| One module | `./gradlew :core:mvi:testAndroidHostTest` |

Before a pull request, run this and build the iOS app:

```bash
./gradlew allTests testAndroidHostTest :androidApp:assembleDebug
```

GitHub Actions runs the same checks from [`ci.yml`](../.github/workflows/ci.yml) when it is switched on. It is off at the moment.

## Try the app

Sign in with any valid email, such as `demo.shopper@example.com`, and any password with 8 or more characters. No account is created.

Open a deep link on Android:

```bash
adb shell am start -a android.intent.action.VIEW -d "kmpcommerce://app/product/7982904639510"
```

And on a running iOS simulator:

```bash
xcrun simctl openurl booted "kmpcommerce://app/cart"
```

## Configuration

| What | Where | Default |
|---|---|---|
| Store address | `STORE_API_URL` in `CommerceBootstrap.kt` | `https://mock.shop/api` |
| Offline data | `storeFixture` in `CommerceBootstrap.kt` | `null`, meaning online |
| Android application id, SDK levels | [`gradle.properties`](../gradle.properties) | `dev.imranishaq.commerce`, minimum 26 |
| iOS bundle identifier, minimum iOS | Xcode project settings | `dev.imranishaq.commerce`, 16.0 |

`CommerceBootstrap.kt` is in [`bootstrap/src/commonMain`](../bootstrap/src/commonMain/kotlin/dev/imranishaq/commerce/bootstrap/CommerceBootstrap.kt).

### Work without a network

Set the fixture, then rebuild:

```kotlin
private val storeFixture: MockScenario? = MockScenario.Success
```

The app then shows 13 bundled products with drawn pictures. Other values act out a problem:

| Scenario | What you see |
|---|---|
| `Success` | Bundled products after 200 ms |
| `Empty` | An empty catalog |
| `Slow` | A 1.5 second wait |
| `Server`, `Unauthorized`, `Validation` | A failed request |
| `Timeout` | A request that never answers |

Do not commit this change. See [mock API](reference/mock-api.md) for the details, and [store API](reference/store-api.md) to connect a different store.

## Find your way around

| To change | Open |
|---|---|
| A business rule | `feature/<name>/domain` or `feature/<name>/model` |
| How a screen reacts | The reducer in `feature/<name>/presenter` |
| What an API returns | `feature/<name>/data` |
| An Android screen | `android/feature/<name>` |
| An iOS screen | `iosApp/iosApp/Features/<Name>` |
| Colors and spacing | `core/designsystem`, then both platform themes |
| Dependency wiring | `bootstrap` |

Read [coding standards](reference/coding-standards.md) and [feature layers](reference/feature-layers.md) before adding code. A new library needs a [decision record](reference/decision-index.md) first.

## Common problems

| Problem | Cause and fix |
|---|---|
| `SDK location not found` | Gradle cannot find the Android SDK. Add `local.properties` or `ANDROID_HOME`, as above. This also stops the iOS build |
| `Failed to find target with hash string 'android-37.1'` | Install `platforms;android-37.1` |
| Xcode cannot find Java | Xcode does not read your shell profile. Install a JDK 21 that `/usr/libexec/java_home` lists |
| Xcode cannot open the project | The project format needs Xcode 16 or later |
| Nothing builds for the simulator on an Intel Mac | Not supported. Only Apple silicon simulators are configured |
| iOS asks for sign-in after every restart | The build is unsigned, as above. A login also ends after one hour |
| The catalog shows a connection error | The first start needs a network. Try again, or use the offline fixture |
