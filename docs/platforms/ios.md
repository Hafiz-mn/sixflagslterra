# iOS #

This doc covers some platform specific feature implementations on iOS.

## Notifications ##

We handle all the Notifications related configurations in `NotificationApplicationService`.

### VenueNext Notifications ###

All the food ordering related notifications are sent from VenueNext directly to the device through [Apple Push Notification service (APNs)](https://developer.apple.com/documentation/usernotifications/setting_up_a_remote_notification_server/sending_notification_requests_to_apns), and are managed by their own web team (not by the SixFlags Firebase console).

* Once the app receives APNs token in `didRegisterForRemoteNotificationsWithDeviceToken`, we send the token to KMM with `NotificationTokenService.onNewToken` to make a request to FoodOrdering API in order to associate the token with VN’s anonymous session.
* Currently, VenueNext uses the **Production** APNs certificate that expires on **2025/07/14**. Every time we renew our APNs **production** certificate, we need to keep VenueNext up to date with the latest certificate and its P12 password so that food ordering notifications will continue to work.
* Limitation
  * According to VenueNext, they **only have one Production project** set up for SixFlags, and no debug project.
  * **food ordering notifications only works when placing orders on Production environment with bundle id `com.sixflags.ios`**.
  * Currently it can only be tested on TestFlight/App Store builds that use production Certificates (Might also work on SixFlag's App Center Release builds, worth verifying).
  * We won’t receive any VN notifications while testing on Snapshot or locally on Debug even if we update the build scheme in XCode.
* Debugging
  * Use third party tools to mock in park location in order to place order(there are some restaurants with $0 items we can place to test), observe if the device receives notifications with order status updates
  * If VN notifications don’t work, verify if device can receive test notifications through its APNs token using [Apple Push Notification Console](https://developer.apple.com/notifications/push-notifications-console/).
  * If it does receive, then it has been set up correctly and VenueNext notifications should come through on App Store/Testflight builds as long as they have the right certificate and configurations on their end.
  * Otherwise, we might need to set up live debugging session with VenueNext

### Firebase Cloud Messaging ###

All other notifications are fired through [Firebase Cloud Messaging](https://console.firebase.google.com/project/six-flags-mobile-app/settings/cloudmessaging/ios:com.sixflags.ios), which is enabled in the GoogleService plist file.
Note that we have two GoogleService plists for dev/prod, and that they're set using the Configure Firebase PList build phase.

* Make sure APNs certificates are up to date in Firebase console in `Project Settings` -> `Cloud Messaging` -> `Apple app configuration`
* We don't need to explicitly map APNs token to FCM token, Firebase handles it for us automatically on app launch through [Method swizzling](https://firebase.google.com/docs/cloud-messaging/ios/client#method_swizzling_in), which is enabled by default.
* Testing
  * Firebase console - `Engage` -> `Messaging` -> `New Campaign`
  * To send a simple test message to your test device, step 1: enter notification details, tap `Send Test message` and add the FCM token which is printed in the XCode debugger through `Messaging.messaging().token`
  * To send a message that is park specific:
    1. step 1 Notification: enter notification details
    2. step 2 Target: User segment -> select the build you want to target -> tap `and` -> select `User property: Park` -> add the park code, e.g. `SFOT`
    3. step 3 Scheduling: select `Now` under date drop down
    4. step 5 Additional options: if we want to include a deep link or web URL in the notification, under `Custom data` -> enter `webpageURL` as Key, and the URL as Value
    5. Review and publish, might need to wait 5-10 minutes until notification is received

## Food order payment processing ##

We use [BrainTree SDK](https://developer.paypal.com/braintree/docs/) and [PassKit](https://developer.apple.com/documentation/passkit) for payment processing

* When `Continue to Payment` on `ReviewOrderView` is tapped, we present [Drop-in UI](https://developer.paypal.com/braintree/docs/guides/drop-in/overview/ios/v5/), `BTDropInController` which prompts user to select payment method and add payment details.
* Currently we only support credit card or Apple Pay.
* If [credit card](https://developer.paypal.com/braintree/docs/guides/credit-cards/client-side/ios/v5/) selected, after the credit info is verified, we send the payment nonce and payment type from `BTDropInResult` to KMM to complete order API.
* If [Apple pay](https://developer.paypal.com/braintree/docs/guides/apple-pay/configuration/ios/v5) selected, we then use `ApplePayHandler` to set up payment request and present Apple Pay sheet `PKPaymentAuthorizationController`. Once payment is authorized, we then send the payment nonce and type to KMM.

## Deep link ##

### Receive a deep link ###

There are multiple cases where the app can be opened through a deep link:

* from links in other apps or from app launch, through `SceneDelegate`
* from installation flow, through `DeepLinkingApplicationService`
* from links in push notifications, through `NotificationApplicationService`

### Navigate to the destination view of a deep link ###

* Once we receive a deep link URL in those places, we map the URL into an enum `DeepLinkDestination` with associated values and store it with `@EnvironmentObject` `AppRouter`, which is accessible by all the views via `onReceive`, where each view performs logic to redirect user to the next screen.
  * e.g. App receives a deep link for restaurant detail with ParkID and RestaurantID, `RootView` sets park home based on `ParkID` → `ParkHomeRootView` sets the tab to Dining → `DiningView` presents the `RestaurantView` with `RestaurantID`.
* For any deep link that has a `ParkID`, we need to make sure Views receive `DeepLinkDestination` in the same order as the parent-child routing order.
  * Because for Views that are higher up on the view stack, `onReceive` gets called earlier. If Park A’s restaurant detail is already presented and we receive a deep link for Park B’s restaurant detail, `DiningView` of Park A would receive Park B’s restaurant detail and try to present it, which is problematic. Therefore, we need to **enforce the routing order by**:
    * Refreshing the entire view stack with an `updater` on `ParkHomeRootView`, which dismisses all the currently presented child views.
    * Making sure the destination’s `ParkID` is the same as current View’s `ParkID` before routing to the next view.

### Reset a deep link ###

Once we have routed to the final destination View, we need to reset `deepLinkDestination` to `none` to prevent views from continue observing the value when they initialized.

### Generate deep links for testing ###

You can either directly obtain a deep link URL by tapping the Share button on some of the detail screens (e.g. `RestaurantView`, `RideDetailView`, `ShowDetailView`), or follow these steps:

1. Identify the raw path you need from the `DeepLinkDestination` enum. They must begin with `https://deeplink.sixflags.com`
2. Gather the path elements (entity identifiers) you need
3. Craft the link
    * For example, a restaurant bag deep link follows this pattern: `https://deeplink.sixflags.com/park/{{parkId}}/restaurant/{{restaurantId}}/bag`
    * If you want to navigate to Over Texas, parkID is 1 in QA. One of its restaurants is "All American Cafe," with ID 1277
    * Putting that together gives us: `https://deeplink.sixflags.com/park/1/restaurant/1277/bag`
4. Use `IOSDynamicLinkGenerator` to generate a short dynamic link
   * Go to the `IOSDynamicLinkGenerator`'s `generateShortLink` method
   * Change the `deepLinkURL` declaration to use the link you crafted instead of the parameter it received. Like this: `guard let deepLinkURL = URL(string: "https://deeplink.sixflags.com/park/1/restaurant/1277/bag")`
5. Use screens with share buttons to obtain the generated links
   * Run the app and go to any screen with a share button to make the app run this method.
   * You can add a breakpoint below `link.shorten` to capture the final (shortened) deep link or follow the regular user flow by tapping the share button.
   * Note that it will have the social metadata of whatever ride/restaurant/show you visited. The preview will reference that, but it does not impact the navigation logic.

### Deep link mobile web landing page ###

The Deep link mobile web landing page at [https://deeplink.sixflags.com](https://deeplink.sixflags.com) acts as a transitional gateway into the Six Flags mobile app. This web page serves multiple purposes:

* **Seamless Transition**: Facilitates a smooth transition for users from web-based platforms into the app, whether they are interacting through promotional links, social media, QR codes, or email campaigns.

* **App Installation Facilitation**: For users who do not have the app installed, the page provides clear guidance and redirection to the appropriate app store for download, ensuring users can easily onboard into the Six Flags app environment.

### Implementation ###

* **Hosting**: The web page is deployed and hosted on Firebase. Source code is available here - <https://github.com/sixflags/sixflags-mobile-web>

* **Configuration**: This page accepts URL parameters to route users correctly within the app, using the linking syntax described in the above sections.

* **Maintenance**: Regular updates might be necessary to ensure consistency and functionality, especially if there are changes to app routing logic or domain configurations.

This page is maintained by the mobile dev team.
