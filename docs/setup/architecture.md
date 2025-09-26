## Application Architecture ##

The application architecture is influenced heavily by the official Android
[Guide To Architecture](https://developer.android.com/topic/architecture) guidelines. The
application
is heavily modularized to allow for functional based team development and to improve the developer
experienced and increase productivity.

The architecture can be considered in 4 main areas:

* Platform UI - written in SwiftUI on iOS and Jetpack Compose in Android
* [Presentation Layer](#presentation-layer) (_Written in KMM_)
* [Domain Layer](#domain-layer) (_Written in KMM_)
* [Data Layer](#data-layer) (_Written in KMM_)

The blow diagram gives a visual implementation of the application architecture and layers within:

![arch-diagram](assets/arch-diagram.png)

Each layer is responsible for declaring and creating its own models, in the interests of maintaining
a clean separation of layers. This provides a scalable solution for further development of any
of the layers ensuring there are no dependencies between the apps layers.

### Data Layer ###

The data layer is the layer in which all data sources are declared and implemented. There are three
primary data sources currently:

1. API Client
2. SQLite Database
3. Local Settings/Preferences

In this layer, data models are declared representative of their data source. For example
[`ParkApiModel`](../../kmp/core-api/src/commonMain/kotlin/com/sixflags/kmp/core/api/data/api/park/model/ParkApiModel.kt)
and `ParkDbModel` (a generated file). Each data source is abstracted behind an interface to allow
for ease of testing and declaring fakes in unit tests.

API Data is fetched and served using a [`KTOR`](https://ktor.io/docs/create-client.html) client
and this client is provided via Dependency Injection. See
[`coreApiModule`](../../kmp/core-api/src/commonMain/kotlin/com/sixflags/kmp/core/api/di/CoreApiModule.kt)
.

The data layer classes are typically declared as internal and are intended to be abstracted away
from
the `presentation` layer. No presentation class should know or have any knowledge of any particular
data source.

### Domain Layer ###

The `domain` layer is in place to abstract away the complexities of managing data sources from the
`presentation` layer. This layer is heavily based on the
[`Repository Pattern`](https://medium.com/swlh/repository-pattern-in-android-c31d0268118c).
Repositories
are responsible for managing data sources, fetching data from the required source, handling errors
returned from those data sources and exposing easy to use APIs to the `presentation` to simply the
retrieval of application data. `data` layer classes and models are _never_ exposed past the
repositories
and only `domain` classes should be provided to the `presentation` layer. (See
[`Park`](../../kmp/core-domain/src/commonMain/kotlin/com/sixflags/kmp/core/domain/park/model/Park.kt))
.

Repositories are implemented in a by-feature fashion; some examples are:

* [`ParkRepository`](../../kmp/core-domain/src/commonMain/kotlin/com/sixflags/kmp/core/domain/park/ParkRepository.kt)
* [`RidesRepository`](../../kmp/core-domain/src/commonMain/kotlin/com/sixflags/kmp/core/domain/ride/RideRepository.kt)
* [`RestaurantRepository`](../../kmp/core-domain/src/commonMain/kotlin/com/sixflags/kmp/core/domain/restaurant/RestaurantRepository.kt)

Repositories implementations are hidden behind an interface which also allows for ease of testing
and writing fake implementations for unit tests. Each repository typically has a mapper class
that is responsible for mapping data source models to domain models. See
[`ParkRepositoryMapper`](../../kmp/core-domain/src/commonMain/kotlin/com/sixflags/kmp/core/domain/park/ParkRepositoryMapper.kt)
.
All mapping in the domain layer should be done in a mapper class and _not_ in the repository.

### Presentation Layer ###

The `presentation` layers responsibility is to manage the UI state of a given screen / view. The
presentation is made up of a `SalientViewModel` implementation along with a `ViewState` and a set
of `ViewAction`'s.

* `SalientViewModel` - The presenter class that is responsible for fetching app data from a
  repository and managing the state of a screen.
* `ViewState` - A class which represents the entire state of a given screen/ui at any moment in
  time.
* `ViewAction` - Represents a set of actions that can be performed on the screen/ui that triggers
  some form of business decision.

`SalientViewModel` is introduced into the project as an all platform encompassing view model class
that is not dependant on third party or platform specific APIs. There are some platform specific
hooks written in order to handle the lifecycle of each view model bound to a screen. (See
[`ComposeExt.kt`](../../kmp/core-ui/src/androidMain/kotlin/com/sixflags/kmp/core/ui/presentation/ext/ComposeExt.kt)
and [`StateObserver.swift`](../../ios/SixFlags/Code/Helpers/Utils/StateObserver.swift)
)

The `SalientViewModel` implementation is a 1-1 mapping to a screen and is intended to act as an isolated
and independent class responsible for fetching its own data and managing the UI state. `ViewModel`'s
are not designed or intended to be dependant on one another nor should one `ViewModel` have any knowledge
of another `ViewModel`.

Example:<Br>
[`SplashLoadingViewModel`](../../kmp/features/landing/src/commonMain/kotlin/com/sixflags/kmp/auth/presentation/splash/SplashLoadingViewModel.kt)<br>
[`SplashLoadingState`](../../kmp/features/landing/src/commonMain/kotlin/com/sixflags/kmp/auth/presentation/splash/model/SplashLoadingState.kt)<br>
[`SplashLoadingAction`](../../kmp/features/landing/src/commonMain/kotlin/com/sixflags/kmp/auth/presentation/splash/model/SplashLoadingAction.kt)<br>

`ViewModel` implementations are provided to both the iOS and Android platforms via [`dependency injection`](misc.md#dependency-injection-di),
on Android using the helper function [`salientViewModel()`](../../kmp/core-ui/src/androidMain/kotlin/com/sixflags/kmp/core/ui/presentation/ext/ViewModelExt.kt)
and on iOS via [`ViewModelProvider`](../../kmp/shared/src/iosMain/kotlin/com/sixflags/kmp/di/ViewModelProvider.kt).
Constructors of `ViewModel`s are intentionally declared as `internal` so that neither platform
can directly construct an instance of a `ViewModel` and must rely on the DI framework to provide
the instance.