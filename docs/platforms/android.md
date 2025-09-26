## Android ##

This doc covers some platform specific feature implementations on Android.

### Build Variants ###
The android app has 4 build variants defined within the gradle project:

* `DEBUG` - A local build that is generally only run from a developers machine.
* `SNAPSHOT` - A debuggable build that is compiled pointing towards the **QA** backend environment. This
  is the build that is deployed in the daily snapshot builds.
* `RELEASE` - A debuggable "Release Candidate" build that is compiled pointing towards the **PROD**
  backend environment, typically used by QA team to run regression tests and validate the release.
* `PRODUCTION` - A non debuggable build that is compiled and sent to Play Store.

The configuration for each of these variants is defined in [`Android.kt`](/buildSrc/src/main/kotlin/android/Android.kt).

### Navigation ###
The applications navigation stack is written using [`Jetpack Compose Navigation`](https://developer.android.com/jetpack/compose/navigation)
and follows typical patterns as explained in the official documentation. The navigation consists
of [`Graph`s](/android/core-ui/src/main/java/com/sixflags/android/core/ui/navigation/Graph.kt) 
and [`Destination`s](/android/core-ui/src/main/java/com/sixflags/android/core/ui/navigation/Destination.kt).
A `Destination` represents a single screen whereas a `Graph` represents a navigation stack which 
will host a set of `Destination`s.

The application requires to replace the root destination based on the users state. If the user
is at a particular park, the root destination should be `ParkHome` whereas if the user is away from
park the root destination should be `AwayFromPark`. The KMM module manages the state of this root
destination and emits the current value via a `Flow` in [`AppViewModel`](/kmp/core-ui/src/commonMain/kotlin/com/sixflags/kmp/core/ui/presentation/app/AppViewModel.kt).
The navigation stack is re-composed based on this state property in the 
[`MainNavHost`](/android/app/src/main/java/com/sixflags/android/navigation/MainNavHost.kt)
composable.

Screens are declared in extension functions in order to improve re-usability of these screens across
various graphs within the app. Refer to [`fun NavGraphBuilder.addAwayFromParkScreen`](/android/features/home/src/main/java/com/sixflags/android/home/navigation/HomeDestination.kt)

Graphs are then used to collate a bunch of screens together, giving the ability to retain a set of
back-stacks, for example in the applications bottom navigation bar. See 
[`ParkHomeGraph`](/android/app/src/main/java/com/sixflags/android/navigation/graphs/ParkHomeGraph.kt)
