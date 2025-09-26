## Food Ordering Documentation ##

### Preface ###

- All `/FoodOrdering` endpoints are referred to as ***Venue Next APIs*** whereas all other endpoints
  are referred to as ***SixFlags APIs***. This is because the `/FoodOrdering` endpoints are routed
  through Venue Next. This is so the mobile app doesn’t ever need to interact directly with Venue
  Next as a 3rd party.
- Venue Next is tightly coupled to time slots. An order must be placed on a particular time slot
  before that time slot has ended. The API will only accept `x` amount of orders per time slot; in
  order to manage velocity. This implementation however does not show or present these time slots to
  the user, rather they are auto selected under the hood. At the time of placing an order, the
  available time slots are selected and the next available one is selected and sent to the API.

### Authentication / Notifications ###

The Venue Next APIs are integrated with an `anonymous` user flow, of sorts. A token can be retrieved
from the API in multiple ways, however the mobile app uses the following endpoint

<details>
  <summary>Fetch a user token</summary>

    [POST] {{ServerUri}}/v3/FoodOrdering/notifications/token
    
    {
        "apnsToken": "string", // nullable, should only be sent from iOS devices
        "firebaseToken": "string", // nullable, should only be sent from android devices
        "accessToken": { // nullable, if not sent a new token will be returned in the response
            "user_uuid": "string",
            "device_guid": "string",
            "oauth_token": "string",
            "oauth_token_secret": "string",
            "external_secret_id": "string"
        }
    }

</details>

Mobile food ordering is integrated with **APNS** (*Apple Push Notification service*) on iOS, and **
FCM** (*Firebase Cloud Messaging*) on Android.

When the device retrieves a new **APNS** (iOS) or **FCM** (Android) token, then the above endpoint
is used to associate this notification token, with a specific user and device. The `accessToken`
returned in the response is then stored on the device and used for any subsequent requests to the
Venue Next APIs. If an `accessToken` does not yet exist on the device, this property is *not* sent
in the requests body and a new token is returned and stored on the device.

### Getting a list of restaurants ###

`Restaurant` objects are stored in the SixFlags API while the Venue Next APIs store `Location`s.
Each `Location` on the Venue Next API contains a `drupalRestaurantId` which is the ID of
the `Restaurant` object from the SixFlags API.

The VenueNext APIs only return `Location`s that *offer* mobile food ordering. It does not have any
knowledge of `Restaurant`s which do not offer mobile food ordering.

<details>
<summary>Get a list of restaurants</summary>

    [GET] {{ServerUri}}/v3/park/{{parkId}}/restaurant

</details>

All restaurants are fetched on the Six Flags API. Under the hood it will hit the Venue Next APIs to
find any `Location`s and return with a list of all `Restaurant`s with two additional properties
added to each model:

```json
"supportsMobileFoodOrdering": true, // true if the restaurant offers mobile food ordering and is currently enabled
"timeslotsAvailable": true, // true if the restaurant currently has time slots available.
```

Both of these properties must be true for the restaurant to display the `Mobile Food Ordering`
pill/badge on the UI.

### Getting a restaurant menu (Restaurant Detail screen) ###

Menu content comes from two different places. Firstly if the restaurant offers mobile food ordering,
the menu is retrieved from the Venue Next APIs - this is referred to
as **********************************Rich Menu Content**********************************. If not,
the menu is retrieved from the SixFlags APIs and referred to
as **************************************Simple Menu Content**************************************.

<details>
  <summary>Get a restaurant menu</summary>

    If the restaurant has mobile food ordering (i.e `supportsMobileFoodOrdering` is true):

    [POST] {{ServerUri}}/v2/FoodOrdering/location
    {
            "drupalParkId" : 1,
            "drupalRestaurantId" : 1277
    }

    If the restaurant does *not* offer mobile food ordering:


    [GET] {{ServerUri}}/v3/restaurant/{{restaurantId}}

</details>

If, for any reason, the restaurant *does* offer mobile food ordering, but the VenueNext API request
fails, the app will fallback to the SixFlags API to attempt to retrieve the *simple menu content* so
that something can be displayed instead of an error.

When the **Rich Menu Content** is retrieved via the Venue Next APIs, the response contains the menu
and a `bag` property. This `bag` property is locally cached in a runtime cache, the `accessToken`
property is replaced with the locally stored one, and this `bag` object is then used during
the [Calculating the order totals section](#calculate-order-totals)

### Managing the Cart ###

The bag/cart is stored on the device in a SQLite database. As the user adds items to their bag, the
ID, quantity, modifiers and single unit price are all stored. The modifier ID and modifier type is
stored. There are four different type of modifiers:

1. **Flavors** - These are a single group of single select options that are a required selection.
   The one selected option is stored to the database.
2. **Extras** - These are a group of multi select options that are an optional selection. Any
   selection options are stored to the database.
3. **Ingredients** - These are a group of multi select options that are an optional selection. They
   are all *selected* on the UI by default, and any de-selected options are stored to the database.
4. **Combos** - These are multiple groups of single select options and each group is a required
   selection. The one selected option from each group is stored to the database.

<h2 id="calculate-order-totals">Calculating the order totals</h2>

When ready to calculate the order totals, the items added to the local database are retrieved and
mapped into API models and the locally cached `bag` object is updated with these values. The
following request is made (*with sample values*) to retrieve the order totals:

<details>
<summary>Retrieve a bag total</summary>

    [POST] {{ServerUri}}/v2/FoodOrdering/total
    {
        "bag": {
            "parkId": 1,
            "drupalParkId": 1,
            "drupalRestaurantId": 1277,
            "venueUuid": "3c6044d1-b860-4626-b8e1-d48c66009c22",
            "standUuid": "1cbd6639-eadc-4e42-a5e4-34a0131f4b43",
            "standMenuUuid": "4030ab68-7b4c-4ba1-8802-18ffcda877b2",
            "orderId": "596967a7-202e-4957-b43c-29b991a2cc39",
            "folioIds": [
                "a71e0ef9-e8c8-ed11-8175-005056ae7235",
                "786d6cfd-eac8-ed11-8175-005056ae7235"
            ],
            "accessToken": {
                "user_uuid": "acffa8d5-b1b6-4df9-a149-89c228a73bae",
                "device_guid": "c6264488-d31d-41a3-8414-52dcd6f03df7",
                "oauth_token": "jioisgYNAXHm767cE9E6lHRrVQo1rYqXx8zGPoax",
                "oauth_token_secret": "h29sciiavu03zeQM3MU9O2HgmWrj8MRS4vIrVsDj",
                "external_secret_id": "cc7d78a9-c446-422d-abc8-64ff5c285c00"
            },
            "affiliations": [],
            "discounts": [],
            "timeSlot": null,
            "tenders": [],
            "items": [
                {
                    "uuid": "616e3ae7-c359-4188-8bfa-77e64b86153d",
                    "quantity": 1,
                    "modifiers": [
                        {
                            "uuid": "d2b73672-02dc-457e-a642-513dbd3dc358",
                            "quantity": 1,
                            "modifierType": "Flavors"
                        },
                        {
                            "uuid": "46f14041-31ab-4485-aca4-23cb2cbd939c",
                            "quantity": 1,
                            "modifierType": "Extra"
                        },
                        {
                            "uuid": "ad35ad9f-c599-4a36-9688-62e88954b3b9",
                            "quantity": 1,
                            "modifierType": "Ingredients"
                        }
                    ]
                }
            ],
            "paymentNonce": null,
            "paymentType": null,
            "discountFolioId": null
        }
    }

</details>

The following properties on the `bag` object are modified client side, before being sent to the API:
`accessToken` - Updated with the token already retrieved when registering for push notifications. If
none yet, this is kept the same and stored to the device.
`items` - Updated with the items added to bag along with each items modifiers

All other properties are kept the same as originally retrieved from the API. The response provides
the same `bag` object which is again cached locally on the device, as well as a `total` object that
is used to display the order totals

### Applying Member Discounts ###

Member discounts are auto applied by the API on the bases that the following properties are updated
on the `bag` object, before being sent to the API to calculate the totals:
`discountFolioId` - Updated with the ID of the first folio on the device.
`folioIds` - Updated with an array of the IDs of any folio stored on the device.

If no folios exist on the device, these properties are still sent but are left with the original
value as first retrieved from the `bag` object. (*i.e null and an empty array*)

### Applying Dining Pass Credits ###

In order to apply dining pass credits, we must first retrieve all available credits via the
VenueNext APIs. The following request is made, ensuring that the IDs of any folios on the device are
added to the `bag.folioIds` property as well as the first folio ID added to `bag.discountFolioId`:

<details>
  <summary>Retrieve available dining pass credits</summary>

    [POST] {{ServerUri}}/v3/FoodOrdering/dininginfo
    {
        "bag": {
            "discountFolioId": "a71e0ef9-e8c8-ed11-8175-005056ae7235",
            "folioIds": [
                "a71e0ef9-e8c8-ed11-8175-005056ae7235",
                "786d6cfd-eac8-ed11-8175-005056ae7235"
            ],
            "items": [
                  //......
            ],
    		// .......
    		"timeSlot": "2023-06-12T15:00:00"
        }
    }

</details>

> ⚠️ Important to note here, that a `timeSlot` *must* be set on the `bag` for this request. While this doesn’t seem to be required on the QA environment, it *is* required in the production environment. Regardless of what time slot is set here, this will be overridden at the time of completing the order. See [here](https://www.notion.so/Food-Ordering-Documentation-9ad3c298c2044d81a86e37e03d82b321?pvs=21) for details on how to retrieve a time slot

The response body returns a list of `diningActivites` which is filtered by those where `tenderType`
is one of the following three values: `asdp_snack` `asdp_lunch` `asdp_dinner`. Where `asdp_snack`
and `asdp_lunch` both count as a `Snack` credit and `asdp_dinner` counts as a `Meal` credit.

`Meal` credits can be redeemed against both meals and snacks, however `Snack` credits can only be
redeemed against snacks.

When a credit is added, the specific `item` within the `bag` model is updated accordingly, with the
credit that is being applied:

```json
{
    "bag": {
      // .....
        "items": [
            {
                "uuid": "616e3ae7-c359-4188-8bfa-77e64b86153d",
                "quantity": 1,
                "modifiers": [
                      // ..... 
                ],
                "dining": [
                    {
                        "diningActivityId": "8f3a7359-4278-4473-bd85-ab1c5884b5eb",
                        "folioId": "85c3046c-fce9-ed11-8177-005056ae41ac",
                        "diningCategory": "Meals",
                        "tenderType": "asdp_lunch",
                        "asdpType": "Meals"
                    }
                ]
            }
        ]
      // .....
    }
}
```

This updated `bag` model is then used to re-calculate the totals.

### Processing payments ###

Payments are processed on the mobile app via Braintree SDK. In order to process a payment, a token
is required for Braintree. In order to do that however we need to have a valid time slot. This is
the point when the app will retrieve the time slots and pick the next available:

- **Retrieve next available time slot**

    ```jsx
    [GET] {{ServerUri}}/v3/FoodOrdering/{{parkId}}/locations
    ```

  The `arrivalTimes` array is looked at, sorted ascending order by its `startTime` property, then
  the first object is retrieved where its `endTime` is greater than 1 minute from now.

This is retrieved via the VenueNext APIs:

- **Retrieve a token for Braintree**

    ```jsx
    [POST] {{ServerUri}}/v3/FoodOrdering/token
    {
        "bag": {
            // ....
        }
    }
    ```

The response body returns a `braintreeClientToken` which is then passed onto the Braintree SDK to
initialize processing the payment. When this is completed, it will return a payment nonce and
payment type, which should be updated on the cached `bag` object:

`paymentNonce` - Updated with the nonce retrieved from the payment vendor Braintree
`paymentType` - Updated with the payment type retrieved from the payment vendor Braintree

### Completing the order ###

Once the payment has completed we are ready to complete and process the order. This process is to
firstly forward the payment nonce onto Venue Next and then secondly proceed to process the order so
that user is charged and the order is placed with the food operator.

<details>
<summary>Complete the order</summary>

    [POST] {{ServerUri}}/v2/FoodOrdering/complete
    {
        "bag": {
            // ....
        }
    }

</details>

<details>
<summary>Set Order Status</summary>

    [POST] {{ServerUri}}/v2/FoodOrdering/here
    {
        "bag": {
            // ....
        }
    }

</details>

### Get Order History ###

Using the anonymous `accessToken` retrieved at the beginning of the flow, a user can retrieve a list
of past orders placed using the following request:

```jsx
[POST] {{ServerUri}}/v2/FoodOrdering/history
{
    "device_guid": "string",
    "external_secret_id": "string",
    "oauth_token": "string",
    "oauth_token_secret": "string",
    "user_uuid": "string"
}
```