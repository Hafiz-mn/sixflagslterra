package com.sixflags.kmp.utils

object DevSettings {

    val parks = listOf(
        DevPark(
            id = 0,
            name = "Away From Park",
            latitude = 0.0,
            longitude = 0.0,
        ),
        DevPark(
            id = 1,
            name = "Over Texas",
            latitude = 32.7565,
            longitude = -97.0658,
        ),
        DevPark(
            id = 2,
            name = "Over Georgia",
            latitude = 33.7684,
            longitude = -84.5479,
        ),
        DevPark(
            id = 3,
            name = "St. Louis",
            latitude = 38.5127,
            longitude = -90.6748,
        ),
        DevPark(
            id = 5,
            name = "Great Adventure",
            latitude = 40.1384,
            longitude = -74.4405,
        ),
        DevPark(
            id = 6,
            name = "Magic Mountain",
            latitude = 34.4259,
            longitude = -118.5974,
        ),
        DevPark(
            id = 7,
            name = "Great America",
            latitude = 42.371,
            longitude = -87.9358,
        ),
        DevPark(
            id = 8,
            name = "Fiesta Texas",
            latitude = 29.6009,
            longitude = -98.609,
        ),
        DevPark(
            id = 10,
            name = "Hurricane Harbor, Arlington",
            latitude = 32.762,
            longitude = -97.0829,
        ),
        DevPark(
            id = 11,
            name = "Hurricane Harbor, Los Angeles",
            latitude = 34.4259,
            longitude = -118.5974,
        ),
        DevPark(
            id = 13,
            name = "Hurricane Harbor, Chicago",
            latitude = 42.3683,
            longitude = -87.9388,
        ),
        DevPark(
            id = 14,
            name = "America",
            latitude = 38.9012,
            longitude = -76.7714,
        ),
        DevPark(
            id = 17,
            name = "Discovery Kingdom",
            latitude = 38.138,
            longitude = -122.2337,
        ),
        DevPark(
            id = 20,
            name = "New England",
            latitude = 42.0364,
            longitude = -72.6145,
        ),
        DevPark(
            id = 23,
            name = "Hurricane Harbor, Jackson",
            latitude = 40.1384,
            longitude = -74.4405,
        ),
        DevPark(
            id = 24,
            name = "The Great Escape",
            latitude = 43.3511,
            longitude = -73.6911,
        ),
        DevPark(
            id = 25,
            name = "White Water, Atlanta",
            latitude = 33.9578,
            longitude = -84.5203,
        ),
        DevPark(
            id = 28,
            name = "México",
            latitude = 19.2947,
            longitude = -99.2088,
        ),
        DevPark(
            id = 29,
            name = "La Ronde, Montreal",
            latitude = 45.5225,
            longitude = -73.535,
        ),
        DevPark(
            id = 32,
            name = "Hurricane Harbor, Oaxtepec",
            latitude = 18.8967,
            longitude = -98.9754,
        ),
        DevPark(
            id = 42,
            name = "Hurricane Harbor, Concord",
            latitude = 37.974,
            longitude = -122.0512,
        ),
        DevPark(
            id = 43,
            name = "Frontier City",
            latitude = 35.5833,
            longitude = -97.4416,
        ),
        DevPark(
            id = 44,
            name = "Hurricane Harbor, Oklahoma City",
            latitude = 35.464,
            longitude = -97.5874,
        ),
        DevPark(
            id = 45,
            name = "Darien Lake",
            latitude = 42.9233,
            longitude = -78.3897,
        ),
        DevPark(
            id = 46,
            name = "Hurricane Harbor, Phoenix",
            latitude = 33.6962,
            longitude = -112.1503,
        ),
        DevPark(
            id = 47,
            name = "Hurricane Harbor, SplashTown",
            latitude = 30.0712,
            longitude = -95.433,
        ),
        DevPark(
            id = 48,
            name = "Hurricane Harbor, Rockford",
            latitude = 42.2445,
            longitude = -88.9641,
        ),
    )
}

data class DevPark(
    val id: Int,
    val name: String,
    val latitude: Double,
    val longitude: Double,
)
