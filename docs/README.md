# Six Flags Mobile Application #

## Onboarding ##

Welcome to the team! This document should provide all the steps necessary to get any new developers set up with the Six Flags workstation.

SixFlags-KMM is a **K**otlin **M**ultiplatform **M**obile (_KMM_) mono-repo containing all the code for both iOS and Android mobile platforms. The advantage here is that API calls and business logic are written once in a shared `kmm` framework, and referenced within both the iOS and Android projects, which are primarily responsible for presenting and managing UI.

* [Project Setup](setup/setup.md)
* [KMM/KMP Reference](#kmmkmp-reference)
* [Git Best practices](tooling/git.md)
* [CI/CD Pipeline & Release Strategy](tooling/ci.md)
* [High Level Design](setup/high-level-design.md)
* [Application Architecture](setup/architecture.md)
* [Dependency Injection](setup/misc.md#dependency-injection-di)
* [Localized Strings &amp; String Resource Sharing](setup/misc.md#localized-strings--string-resource-sharing)
* [Forced Updates](setup/misc.md#forced-updates)
* [Android](platforms/android.md)
* [iOS](platforms/ios.md)
* [Miscellaneous](setup/misc.md)
* [Mobile Food Ordering](mfo/mfo.md)
* Interactive Maps
  * [Maps Deep dive](maps/deepdive.md)
  * [Maps UI Implementation](maps/map-ui.md)

### KMM/KMP Reference ###

KMM and KMP are largely the same framework with KMM targeting specifically mobile environments. The
two terms are interchangeable and should be considered one the same. Given this project currently
only targets mobile, the term KMM is largely used but you _may_ see cases of KMP being used instead.

[Kotlin Language](https://kotlinlang.org/docs/home.html)<br>
[Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html)
