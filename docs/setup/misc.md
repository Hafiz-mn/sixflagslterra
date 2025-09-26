## Miscellaneous ##

### Dependency Injection (DI) ###
Dependency Injection is provided by [Koin](https://insert-koin.io/). Koin is the most mature 
Multiplatform framework currently available and provides a very easy to use API. (Refer to the 
Koin docs for further in-depth documentation on the internals of Koin as a framework in general).

[`Modules`](https://insert-koin.io/docs/reference/koin-core/modules) are setup in a by-feature 
fashion where instances of classes are provided to the application either as a `Singleton` or a 
`Factory` that are required by that feature module. Some examples below:

* [`diningModule`](../../kmp/features/dining/src/commonMain/kotlin/com/sixflags/kmp/dining/di/DiningModule.kt)<br>
* [`homeModule`](../../kmp/features/home/src/commonMain/kotlin/com/sixflags/kmp/home/di/HomeModule.kt)<br>

In addition to feature modules, there are also a number of core modules that are required by the
projects core kotlin-modules. Some examples are:

* [`coreApiModule`](../../kmp/core-api/src/commonMain/kotlin/com/sixflags/kmp/core/api/di/CoreApiModule.kt)<br>
* [`coreUiModule`](../../kmp/core-ui/src/commonMain/kotlin/com/sixflags/kmp/core/ui/di/CoreUiModule.kt)<br>

There are also platform specific modules allowing each platform to provide platform specific implementations
of dependencies. A good example of this is the 
[`LocationHandler`](../../kmp/core/src/commonMain/kotlin/com/sixflags/kmp/core/utils/LocationHandler.kt) which
has both an Android and iOS implementation (
[`AndroidLocationHandler`](../../kmp/core/src/androidMain/kotlin/com/sixflags/kmp/core/utils/AndroidLocationHandler.kt),
[`IosLocationHandler`](../../kmp/core/src/iosMain/kotlin/com/sixflags/kmp/core/utils/IosLocationHandler.kt)
) that each uses the native APIs for each platform.

* [`platformModule`](../../kmp/shared/src/commonMain/kotlin/com/sixflags/kmp/di/PlatformModule.kt) - The `expect` declaration of the module<br>
* [`platformModule`](../../kmp/shared/src/androidMain/kotlin/com/sixflags/kmp/di/PlatformMoudle.kt) - The `actual` implementation on Android<br>
* [`platformModule`](../../kmp/shared/src/iosMain/kotlin/com/sixflags/kmp/di/PlatformModule.kt) - The `actual` implementation on iOS<br>

#### Injecting Application ####
In order for dependencies to be provided and classes constructed at the time they are needed, the 
DI graph needs to be created. This is done via the 
[`injectApplication`](../../kmp/shared/src/commonMain/kotlin/com/sixflags/kmp/di/InjectApplication.kt)
function, which takes some additional parameters, allowing platforms to further provide native 
implementations of interfaces/protocols. Its important that this function is called at the earliest
possible point in the startup of the application, to ensure that dependencies have been provided
to the framework before classes attempt to be constructed.

### Localized Strings & String Resource Sharing ###

Twine ensures that we maintain a single source of truth for all copy text across the apps
i.e. [twine-strings.txt](../kmp/core-ui/assets/twine-strings.txt) file. There are hooks within the root
repo's build.gradle for generating the strings in the `android/core-ui/res` folder for
android. A similar hook is present on xcode as well.

In order to bubble up some of the strings defined locally up to the KMP layer we make use
of `StringResolver` and `StringAssetIdentifiers`.

- `StringAssetIdentifiers`:  This is a class generated from `twine-strings.txt` when you
  run `./gradlew :kmp:build-tools:run`. It contains the keys of the strings as constants. This ensures compile
  time safety of asset identifiers used at the KMP level.
- `StringResolver`: This has implementations in the native platforms that looks up strings based on
  their asset names/identifiers. The asset names are the ones present in `StringAssetIdentifiers`.

### Forced Updates ###
Both the Android and iOS Six Flags apps support the ability to be force updated for users using a
remote config variable defined on [Firebase Remote Config](https://firebase.google.com/docs/remote-config).
This feature was built to fix situations where a buggy build causing a lot of crashes gets shipped to
users. In these situations, a fix can be pushed to both the Play Store and App Store followed by forcing
users to update their apps to the fixed version.

#### Triggering a Forced Update #### 
Let us assume `v.4.8.0 (40500)` of the Android and iOS apps is shipped to users. A few days into the release,
it is figured out that the shipped version is causing a lot of crashes for users. Something like this
would often be figured out using [Firebase Crashlytics](https://firebase.google.com/docs/crashlytics).

Here is how a forced app update can be used to solve this problem:

1. Fix the crash and push an app update to both the Google Play Store and Apple App Store
    - Make note of the **build version** of the app updates being pushed (this is different from the app version)
    - For our example, the updated build version would be `40501`
2. Head on over to the Firebase console and choose the "Six Flags Mobile App" project
3. In the side menu, choose `Release & Monitor` > `Remote Config`
4. You should now see two variables defined on the screen: `minVersionAndroid` and `minVersionIos`
5. Update the two variables with the minimum build version you want the users to be on; for our example, this would be `40501`
6. Once updated, publish the changes using the Publish button

That's it! Users should now start seeing a dialog to update their apps whenever they next launch the app.

#### Relevant Implementation Files ####
The forced update feature is implemented in the following way:

1. A user opens the app and [`SplashViewModel`](../../kmp/features/landing/src/commonMain/kotlin/com/sixflags/kmp/auth/presentation/splash/SplashLoadingViewModel.kt) checks if a forced update is required
   - This check is performed using a [`RemoteConfigHelper`](../../kmp/core-ui/src/commonMain/kotlin/com/sixflags/kmp/core/ui/utils/RemoteConfigHelper.kt)
   - Android and iOS both provide their own implementations of the `RemoteConfigHelper` ie. [`AndroidRemoteConfigHelper`](../../android/app/src/main/java/com/sixflags/android/utils/AndroidRemoteConfigHelper.kt) and [`IOSRemoteConfigHelper`](../../ios/SixFlags/Code/Helpers/Classes/IOSRemoteConfigHelper.swift)
2. If the `RemoteConfigHelper` finds that an app update is required, it updates `SplashLoadingState#attemptForcedAppUpdate` to `true`, which presents the force upgrade alert
3. When the update CTA is tapped, it is left to the platforms to check if there is an update available in their stores using their respective platform APIs, if so direct user to perform update:
   - Android uses Google Play's [in app updates](https://developer.android.com/guide/playcore/in-app-updates) feature
   - iOS navigates the user to the App Store and lets them update their app
   If there isn't an update available in the store, we skip update and move on from the splash screen by calling `SplashLoadingState.SkipAppUpdate` to prevent app getting stuck at this step
4. Once the app is updated, the app is restarted and this time instead of telling the user to update their app, `SplashViewModel` just loads the app's data and navigates the user into the app
