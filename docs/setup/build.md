## Build Scripts ##

Given the application is architected as a multi module project this introduced the need to abstract
build script logic into reusable components that can be applied to modules; with the goal of
avoiding boilerplate in build scripts.

### PreCompiled Scripts ###

In order to achieve this, we have implemented Gradle's 
[PreCompiled Script Plugins](https://docs.gradle.org/current/userguide/custom_plugins.html#sec:precompiled_plugins)
feature to create separate builds scripts for various modules across the app.

All build logic is declared in the [`buildSrc`](/buildSrc) project, which contains the following
four PreCompiled Scripts:

* [android-app-config.gradle.kts](/buildSrc/src/main/kotlin/android-app-config.gradle.kts) - 
configures the android `app` module for the Android application
* [android-module-config.gradle.kts](/buildSrc/src/main/kotlin/android-module-config.gradle.kts) -
configures an android module with all of the commonly used dependencies of a feature module on Android.
* [kmm-core-module-config.gradle.kts](/buildSrc/src/main/kotlin/kmm-core-module-config.gradle.kts) -
configures a core kmm module with required dependencies of a typical core kmm module.
* [kmm-feature-module-config.gradle.kts](/buildSrc/src/main/kotlin/kmm-feature-module-config.gradle.kts) -
configures a typical feature kmm module with the typical required dependencies of kmm feature module.

Each of these pre-compiled scripts can be applied to any gradle project by applying them in the 
plugins block of that gradle project. For example:

```kotlin
plugins {
    `kmm-core-module-config` // Will apply the kmm-core-module-config.gradle.kts gradle script
    `kmm-feature-module-config` // Will apply the kmm-feature-module-config.gradle.kts gradle script
}
```
