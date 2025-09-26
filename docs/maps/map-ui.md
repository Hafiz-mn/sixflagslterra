# Map UI Implementation

## Document Purpose

This document’s purpose is to highlight how the Android and iOS teams can utilise the Maps’ KMP 
layer to build UI for interactive maps on their respective platforms.

## Implementation

There are four kinds of implementations that platforms (Android and iOS) need to perform to get 
interactive maps working as expected as part of the MVP for the Six Flags app.

### 1/ Map Display

Displaying a map is the most straightforward out of the implementations. All it requires is acquiring 
an instance of `MapViewModel` and then loading `MapState#mapUrl` into a web view.

### 2/ Marker Taps

A “marker” on a Concept 3D map is any location that shows up with an icon on the map. These are 
configured on the Concept 3D CMS by Six Flags.

From an implementation standpoint, our job is to show native UI whenever a marker is selected by a 
ser. This needs to be done by listening for URL updates on the web view that is showing the map. 
Whenever a URL with a Marker ID in it is found, platforms need to dispatch `MapAction#MarkerTapped` 
passing in the URL as a parameter.

Dispatching this view action does a few things:

1. `MapState#selectionInProgress` is set to `true` while API calls are being made to fetch information about the marker that was tapped
2. Once API calls are complete, `MapState#selectedMapLocation` is set to an object that can be used my platforms to update the UI

The final piece of marker taps is unselecting or dismissed a selected marker. When the dismiss 
button is tapped by the user, dispatching `MapAction#DeselectMarker` updates `MapState#mapUrl` back 
to its default value which triggers a re-render on the UI to take the map back to its default state.

#### UI Quirks

One quirk we run into with markers on the Concept 3D map is that they have their own UI that pops 
into view when a marker is tapped. We don’t want this to happen and instead want to show our own 
native UI.

To achieve this, some CSS trickery needs to be used. It turns out that injected a bit of CSS when 
the Map’s web view is loading is able to hide the web-based marker tap UI.

The CSS snippet that needs to be injected:

```css
#balloon-wrapper {
    display: none !important;
}
```

### 3/ Way Finding

Way Finding is a feature that allows us to use Concept 3D interactive maps to provide step-by-step 
navigation for a User in a Six Flags Park. For MVP, we will be providing way finding through the web
view instead of building a native experience.

Way Finding on each platform can be initiated using a view action on screen where it is needed. For 
example, consider the Park Home Screen where the “Get Directions” CTA on a featured Ride card can be tapped to initiate way finding. This is done in the following way:

1. Dispatch `ParkHomeAction#InitiateWayFinding` with the name, lat, long values of the Ride that needs to be navigated to
2. Dispatching this action updates `ParkHomeState#shouldNavigateToWayFinding` to `true`
3. Platforms need to listen for this change and navigate to the Map screen when the flag gets marked as `true`

A quirk to note with **(3)** is that before navigating to the Map screen, `ParkHomeViewModel` ’s 
navigation state needs to be updated by dispatching `ParkHomeAction#ResetNavigationState`

```kotlin
LaunchedEffect(state.shouldNavigateToWayFinding) {
    if (state.shouldNavigateToWayFinding) {
        viewModel.onViewAction(ResetNavigationState)
        navigateToMap()
    }
}
```

1. Once the Map screen is navigated to, it should automatically show the User the desired Way Finding UI using a state emission from `MapViewModel` that got triggered in (3). This step assumes that each platform has the Map screen set up correctly as reactive to `MapState#mapUrl` changes.
2. At this point, Way Finding UI should be almost fully wired up barring some UI tweaks that need to be performed per platform. There are detailed out below.

#### UI Quirks

<img src="https://github.com/Fueled/sixflags-kmm/blob/2d8ff5b30d305fb90e3b9616cd54fc57720b85c6/docs/maps/assets/top-bar-pointer.png" width="50%"/>

First up, is hiding the top bar within the Way Finding web UI. This needs to be done as the top bar 
has a back and close button and a user tapping those leads the app into a strange view state as these 
taps can’t be intercepted using URL updates.

To hide the top bar, we use some CSS trickery like before. This can be done by injecting the 
following bit of CSS into the web view at the time of its initialisation.

```css
#turn-by-turn .top-bar {
    display: none !important;
}
```

This can be injected in tandem with the CSS that was injected earlier in order to hide native UI for 
marker taps within the Concept 3D map.

The next quirk is a little more of a doozy.

---

One downside to hiding the top bar is that the User now has no way to dismiss Way Finding. A URL 
update failed to dismiss this UI as its a web component being overlaid on top of the Map. The only 
way to dismiss the Way Finding UI is by … executing some JavaScript within our web view.

On top of that, we also need to build a native close button (as seen in the screenshot above) that 
triggers the JavaScript execution.

So, the rundown to implement this is as follows:

1. Build a native close button and overlay it over the web view displaying the Map
2. Tie the `onClick` of this close button with executing JavaScript snippet shown below on the web view

```kotlin
private const val EXIT_WAY_FINDING_JS =
    """document.getElementById("turn-by-turn").getElementsByClassName("close-button")[0].click();"""
```

3. When a `User` taps the native close button, dispatch `MapAction#ExitWayFinding`
4. Doing so, sets `MapState#shouldExitWayFinding` to `true` momentarily
5. When `MapState#shouldExitWayFinding` is `true`, `EXIT_WAY_FINDING_JS` should be executed on the web view displaying the way finding UI

```kotlin
if (shouldExitWayFinding) {
    webView.evaluateJavascript(EXIT_WAY_FINDING_JS, null)
}
```

Implementation Status: On Android, all of this is implemented and available on `develop` to look at 
and explore. On iOS, all this should hopefully be easy to execute as well based on the steps 
highlighted above.

#### Location Permissions

The final piece of Way Finding is around location permissions. Given product decisions within the 
app, we could in theory be in a situation where a user tries out Way Finding without the app having 
location permissions from them.

Such a situation leads the User a slightly different looking Way Finding UI where they need to pick 
their start location from the UI. They can either choose to drop a pin on the map as their starting 
position OR they can choose their current location.

If they choose to use their location, the Concept 3D maps throws a location permissions alert dialog
at them. **This** request needs interception on the platform side. We instead want to show a native 
permissions popup instead of the one the web is throwing at the User.

### 4/ Filters

Unlike displaying a map, implementing UI for map filters is a pretty straightforward affair. It can 
be done in the following manner:

#### Filter Display

1. `FiltersViewModel` on being initialised, returns a list of `FilterUiModel`s that represent a `Filter` and its child `Filter`s if it has any
2. `FiltersState#filters` can be used by the UI to generate UI for map filters. Almost all the heavy lifting for filters is being done by the `ViewModel` apart from maintaining the expanded state for parent filters on the UI. This expanded state needs to be configured on the UI itself using some form of UI state.

#### Filter Actions

`FiltersViewModel` provides two view actions:

1. `ToggleFilter`
    1. Takes in the ID for the filter that was tapped
    2. Finds the filter for the passed in ID, toggles its state and emits a new list of filters
2. `ApplyFilters`
    1. Applies the `User`'s changes to filters
    2. Sets `shouldNavigateBackToMap` to `true` so the UI can navigate back to the Map and display the updated filters to the `User`

### Addendum for iOS

WKWebView appears to behave slightly differently than its Android counterpart, so a couple workarounds are required.

#### Observing URL changes

In order to track when a `markerID` is tapped, we observe the `url` of the webview and call 
`MarkerTapped` as documented. However, because we are also reloading the `mapURL` provided by the 
KMM state, the app gets caught in an infinite loop.

To avoid this, we simply track the `previousMarkerID` against the current, and return if they are 
the same value.

#### Responding to updated query parameters

Certain actions such as tapping a `markerID` or dismissing from one can also trigger the entire map 
to reload from scratch; the entire screen refreshes blank and renders all over again. It is not a 
great UX and exposes the non-native implementation.

After noticing that `Filter` actions did not exhibit the same behavior, it turns out that the _order_ 
of the query parameters can cause WKWebView to reload entirely rather than gracefully handle marker taps.

The solution to this appears to be to always remove the marker query param `?m/1234` from the middle 
of the `url` and append it to the end. This way, the map glides to the selected marker and dismisses 
without ever reloading.