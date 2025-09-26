# Maps Deep Dive

## Context

The new and improved Six Flags mobile application has a feature to display an interactive map for
Six Flags’ parks. This feature is built on top of Concept3D’s interactive map offering.

Due to the absence of a dedicated Mobile SDK from C3D, the map implementation (as of May 11, ‘23)
has been done using C3D’s web implementation of interactive maps. Both the Android and iOS Six Flags
apps display interactive maps using an embedded `WebView` within the app.

The implementation is driven primarily through URL manipulation using query parameters offered by
C3D. There are some native mobile UI components that get overlaid on top of the `WebView` as well
to make the experience for the user feel as close to native as possible.

This document aims to highlight all the map features in the Six Flags mobile app and how each of
them use C3D’s offerings.

# Map Features

All the map features currently implemented are driven using URL updates on an embedded `WebView`.
Each of these URLs have a common base structure:

```kotlin
val BASE_URL = "https://map.concept3d.com/?id={{mapId}}&sbh&tbh&hh&mch#!?fh/?ph/?wd/?lh/?lvlh/?z/18"
```

The `BASE_URL` defined above is common across all URL updates performed within the app. The
parameters present in this URL were selected from Concept3D’s query parameters
[documentation](https://help.concept3d.com/hc/en-us/articles/115004127673-Query-Strings).

On top of this `BASE_URL`, certain parameters are added or updated in order to make the map truly
“interactive” in nature. These features are listed below sequentially, in no particular order.

## 1/ Map Display

The first thing a user can do using an interactive map is view it. This is done when a user lands
on the map screen inside the app. A few things happen when they land on this screen.

1. An API call is made to C3D’s `/categories` endpoint with the query param `defaults` to fetch the map’s default categories (as configured on C3D’s CMS)
2. Central coordinates are determined for the user loading the map (there is no C3D involvement in this step) [Optional Step]
3. Finally, a new URL is generated using data from (1), (2); these use the `?mc` and `?ct` query parameters and typically look like this:

```kotlin
val DISPLAY_URL_WITH_CENTER = "https://map.concept3d.com/?id={{mapId}}&sbh&tbh&hh&mch#!?fh/?ph/?wd/?lh/?lvlh/?z/18/?mc/32.754985,-97.070369/?ct/66468,66467,66460"

// OR

val DISPLAY_URL_WITHOUT_CENTER = "https://map.concept3d.com/?id={{mapId}}&sbh&tbh&hh&mch#!?fh/?ph/?wd/?lh/?lvlh/?z/18/?ct/66468,66467,66460"
```

4. The URLs presented above are then loaded onto the embedded `WebView` on the mobile applications in order to display the map to the user

## 2/ Map Recenter

After displaying the map to the user, they are free to roam around on the map. They can scroll
around, zoom in or out, scale the map, etc. None of these features require us touching the URL.

A side-effect of the user roaming around though is that they can lose their position on the map. To
prevent that from happening, we allow them to recenter themselves using a native button.

We opted to **not** go with with C3D’s native map controls to allow us to do this for design-related
reasons. C3D’s map controls would look out of place within the app.

In order to achieve recenter-ing, we again leverage a URL update:

When a user taps the recenter button on the UI, we take the `BASE_URL` shown above and append the 
?mc` param to it

```kotlin
val BASE_URL = "https://map.concept3d.com/?id={{mapId}}&sbh&tbh&hh&mch#!?fh/?ph/?wd/?lh/?lvlh/?z/18"
val RECENTER_URL = BASE_URL + "/?mc/lat,long"
```

While this works and does recenter the map to the latitude and longitude being added to the URL, it 
wasn't always working for us as updating the URL wasn’t always leading the embedded `WebView` to
refresh.

To work around that, we got a bit innovative: Along with the `?mc` parameter getting appended to the 
`BASE_URL`, we also append a randomly generated parameter. This random parameter is a five-letter 
piece of text that is generated on the fly.

```kotlin
val BASE_URL = "https://map.concept3d.com/?id={{mapId}}&sbh&tbh&hh&mch#!?fh/?ph/?wd/?lh/?lvlh/?z/18"
val RANDOM_PARAM = "/?fdsfs" // different each time a user recenters
val RECENTER_URL = BASE_URL + "/?mc/lat,long" + RANDOM_PARAM
```

## 3/ Marker Taps

While using the map, the user has the ability to click any of the markers / balloons on the screen
to view more information about what has been tapped. For this particular, functionality, we 
leveraged a few different things at our disposal. Here’s a step-by-step breakdown of the implementation:

1. User taps a marker on the map
2. The embedded `WebView`'s URL is updated to contain a Marker ID

```kotlin
val URL_WITH_MARKER_ID = BASE_URL + "/?m/12345"
```

3. The embedded `WebView` in both the Android and iOS apps has been built to listen to URL updateson it in order to capture Marker ID updates and so when a Marker ID shows up in its URL, it notifies the app about the Marker ID, which in this case is `"12345"`
4. Once the app is aware that a Marker ID exists, we use the Marker ID and the response from C3D’s `/locations` endpoint to figure out which location on the map was tapped
5. After finding out the exact location that was tapped, we take the `reference` parameter from it and use it to make an API call to Six Flag’s API to fetch “rich” information about the location

<img src="https://github.com/Fueled/sixflags-kmm/blob/e83b7ad61d7877b907f0e244ba800429e84ce57e/docs/maps/assets/markers.png" width="35%" />

<details>
    <summary>⚠️ Necessary UI Tweak</summary>

In order for the map experience to feel as native as possible, we use some CSS injection
into our embedded `WebView` to hide C3D’s native location tap bottom sheet. The risk with this was
well-considered as we are aware that HTML IDs and Class names can be volatile. But, this is a risk
we agreed on taking internally.
    
The CSS we inject to hide the highlight web element below is:

```css
#balloon-wrapper { display: none !important; }`
```
    
<img src="https://github.com/Fueled/sixflags-kmm/blob/e83b7ad61d7877b907f0e244ba800429e84ce57e/docs/maps/assets/balloon-wrapper.jpg" />
</details>

## 4/ Marker Dismissal

With a Marker tapped, selected and its information displayed, we obviously need a way for the user
to able to dismiss their selection. [(demo)](https://github.com/Fueled/sixflags-kmm/raw/e83b7ad61d7877b907f0e244ba800429e84ce57e/docs/maps/assets/marker-dismissal.mov)

Here is how the dismissal is implemented:

1. User taps the X button on the location card
2. We reset the URL of the embedded `WebView` to the `DISPLAY_URL_WITHOUT_CENTER` URL; there is no `?mc/` parameter in this URL

```kotlin
val DISPLAY_URL_WITHOUT_CENTER = "https://map.concept3d.com/?id={{mapId}}&sbh&tbh&hh&mch#!?fh/?ph/?wd/?lh/?lvlh/?z/18/?ct/66468,66467,66460"
```

## 5/ Way Finding

For Way Finding, we rely solely on C3D’s implementation and UI with some added tweaks from our end
to make the user experience feel cohesive. Here’s how Way Finding works:

1. User taps an initiate Way Finding button (from anywhere in the app)
2. We bring the user to the map and update the embedded `WebView`'s URL with the `?d` parameter to initiate Way Finding

```kotlin
// fromLocStr -> Lat, Long for From Location
// toLocStr -> Lat, long for To Location
// startName -> From / Start Location's name
// endName -> To / End Location's name
val WF_URL = BASE_URL + "?d/type:walking;ada:false;from:$fromLocStr;startName:$startName;to:$toLocStr;endName:$endName;"
```

<img src="https://github.com/Fueled/sixflags-kmm/blob/e83b7ad61d7877b907f0e244ba800429e84ce57e/docs/maps/assets/wayfinding.png" width="35%" />

<details>
<summary>⚠️ Necessary UI Tweak</summary>
    
We tweak the Way Finding UI slightly using CSS injection by hiding the “cross” button
natively provided by C3D and instead provide a native “cross” button which we can listen to for
taps. Whenever a user taps the native “cross” icon, we run JavaScript on the the embedded `WebView`
that finds C3D’s “cross” button and clicks it. Once again, we acknowledge the risky nature for this
implementation but went with the approach anyway in order to improve the experience for the users.
    
CSS we use to hide the top bar in WF UI:
```css
.top-bar { display: none !important; }
```
    
JS we execute to dismiss WF:
```javascript
document.getElementById("turn-by-turn").getElementsByClassName("close-button")[0].click();
```

<img src="https://github.com/Fueled/sixflags-kmm/blob/e83b7ad61d7877b907f0e244ba800429e84ce57e/docs/maps/assets/top-bar.jpg" />
</details>

## 6/ Map Categories (or Filters)

<img src="https://github.com/Fueled/sixflags-kmm/blob/e83b7ad61d7877b907f0e244ba800429e84ce57e/docs/maps/assets/filters-pill.jpg"/>

On the map, the user has the ability to update the categories of locations they can see. For
instance, they can choose to only see the rides at a park or the restaurants at the park. This is
implemented in the following way:

1. User taps the button to choose their filters
2. We present them with a list of categories that have been fetched from C3D’s `/categories` endpoint
3. From here, they pick the categories they want enabled or disabled and press a done button
4. When this done button is pressed, in the background we check the IDs of the categories that we toggled on
5. Using the IDs, we generate a concatenated, comma-separated string like: `12345,45678,90129,45690`
6. This IDs string is then added to the `BASE_URL` for the map using the `?ct` query parameter

```kotlin
val categories = "12345,45678,90129,45690"
val NEW_URL = BASE_URL + "/?ct/$categories"
```

7. `NEW_URL` is then used to reload the embedded `WebView` for the user so they can see the categories that they select