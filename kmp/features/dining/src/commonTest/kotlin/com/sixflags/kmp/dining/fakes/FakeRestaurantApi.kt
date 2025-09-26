package com.sixflags.kmp.dining.fakes

import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.core.api.data.api.core.model.LocationApiModel
import com.sixflags.kmp.core.test.FakeApi
import com.sixflags.kmp.dining.data.RestaurantApi
import com.sixflags.kmp.dining.data.model.CuisineApiModel
import com.sixflags.kmp.dining.data.model.RestaurantApiModel
import com.sixflags.kmp.dining.data.model.RestaurantsApiModel
import com.sixflags.kmp.dining.data.model.SimpleMenuItemApiModel
import com.sixflags.kmp.dining.data.model.menu.MenuApiModel
import com.sixflags.kmp.dining.data.model.menu.MenuCategoryApiModel
import com.sixflags.kmp.dining.data.model.menu.MenuItemApiModel
import com.sixflags.kmp.dining.data.model.menu.MenuItemOptionApiModel

@Suppress("ktlint:standard:max-line-length")
internal class FakeRestaurantApi(
    override val isError: Boolean,
    private val includeFeatured: Boolean = true,
) : RestaurantApi, FakeApi {

    override suspend fun fetchRestaurants(parkId: Int): ApiResult<RestaurantsApiModel> = apiResult {
        if (includeFeatured) {
            fakeRestaurants
        } else {
            RestaurantsApiModel(
                restaurants = fakeRestaurants.restaurants.filter { !it.isFeatured },
            )
        }
    }

    override suspend fun fetchRestaurantById(restaurantId: Int): ApiResult<RestaurantApiModel> {
        return apiResult { fakeRestaurants.restaurants.first { it.id == restaurantId } }
    }

    override suspend fun fetchFoodLocationMenu(
        parkId: Int,
        restaurantId: Int,
    ): ApiResult<MenuApiModel> {
        return apiResult { fakeFoodLocationMenu }
    }

    companion object {
        val fakeRestaurants = RestaurantsApiModel(
            restaurants = listOf(
                RestaurantApiModel(
                    id = 1,
                    name = "All American Cafe",
                    cuisines = listOf(CuisineApiModel.AMERICAN, CuisineApiModel.MEXICAN),
                    thumbnailUrl = "",
                    isFeatured = true,
                    description = "",
                    location = LocationApiModel(32.754985, -97.070369),
                    parkId = 1,
                    restaurantOptions = listOf("RestaurantOptionDiningPlan"),
                    menuItems = emptyList(),
                    hasMobileFoodOrdering = true,
                    hasTimeslots = true,
                    portraitImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                    squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                ),
                RestaurantApiModel(
                    id = 2,
                    name = "Bubba’s Texas Giant Hot Dogs",
                    cuisines = listOf(CuisineApiModel.ASIAN),
                    thumbnailUrl = "",
                    isFeatured = true,
                    description = "",
                    location = LocationApiModel(32.756548, -97.072549),
                    parkId = 1,
                    restaurantOptions = listOf("RestaurantOptionDiningPlan"),
                    menuItems = listOf(
                        SimpleMenuItemApiModel("Burger & Fries", "Entrees"),
                        SimpleMenuItemApiModel("Hot Dog & Fries", "Entrees"),
                        SimpleMenuItemApiModel("Chicken Fries", "Sides"),
                    ),
                    portraitImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                    squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                ),
                RestaurantApiModel(
                    id = 3,
                    name = "Dry Hole Charlie’s",
                    cuisines = listOf(CuisineApiModel.CLASSIC),
                    thumbnailUrl = "",
                    isFeatured = true,
                    description = "",
                    location = LocationApiModel(32.757568, -97.067851),
                    parkId = 1,
                    restaurantOptions = listOf(),
                    menuItems = emptyList(),
                    hasMobileFoodOrdering = true,
                    hasTimeslots = true,
                    portraitImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                    squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                ),
                RestaurantApiModel(
                    id = 4,
                    name = "Dry Hole Charlie’s",
                    cuisines = listOf(CuisineApiModel.SEAFOOD),
                    thumbnailUrl = "",
                    isFeatured = false,
                    description = "",
                    location = LocationApiModel(32.757568, -97.067851),
                    parkId = 1,
                    restaurantOptions = listOf("RestaurantOptionDiningPlan"),
                    menuItems = emptyList(),
                    portraitImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                    squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                ),
                RestaurantApiModel(
                    id = 5,
                    name = "Dry Hole Charlie’s",
                    cuisines = listOf(CuisineApiModel.CAFE),
                    thumbnailUrl = "",
                    isFeatured = false,
                    description = "",
                    location = LocationApiModel(32.757568, -97.067851),
                    parkId = 1,
                    restaurantOptions = listOf("RestaurantOptionDiningPlan"),
                    menuItems = emptyList(),
                    portraitImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                    squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                ),
                RestaurantApiModel(
                    id = 6,
                    name = "Dry Hole Charlie’s",
                    cuisines = listOf(CuisineApiModel.SWEETS),
                    thumbnailUrl = "",
                    isFeatured = false,
                    description = "",
                    location = LocationApiModel(32.757568, -97.067851),
                    parkId = 1,
                    restaurantOptions = listOf("RestaurantOptionDiningPlan"),
                    menuItems = emptyList(),
                    portraitImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                    squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                ),
                RestaurantApiModel(
                    id = 7,
                    name = "Dry Hole Charlie’s",
                    cuisines = listOf(CuisineApiModel.SNACKS),
                    thumbnailUrl = "",
                    isFeatured = false,
                    description = "",
                    location = LocationApiModel(32.757568, -97.067851),
                    parkId = 1,
                    restaurantOptions = listOf("RestaurantOptionDiningPlan"),
                    menuItems = emptyList(),
                    portraitImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                    squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                ),
                RestaurantApiModel(
                    id = 8,
                    name = "Dry Hole Charlie’s",
                    cuisines = listOf(CuisineApiModel.HEALTHY),
                    thumbnailUrl = "",
                    isFeatured = false,
                    description = "",
                    location = LocationApiModel(32.757568, -97.067851),
                    parkId = 1,
                    restaurantOptions = listOf("RestaurantOptionDiningPlan"),
                    menuItems = emptyList(),
                    portraitImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                    squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                ),
                RestaurantApiModel(
                    id = 9,
                    name = "Texas Tacos",
                    cuisines = listOf(CuisineApiModel.MEXICAN),
                    thumbnailUrl = "",
                    isFeatured = false,
                    description = "",
                    location = LocationApiModel(32.756041, -97.071626),
                    parkId = 1,
                    restaurantOptions = listOf("RestaurantOptionDiningPlan"),
                    menuItems = emptyList(),
                    portraitImageUrl = null,
                    squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                ),
                RestaurantApiModel(
                    id = 10,
                    name = "Primo’s Pizzeria",
                    cuisines = listOf(CuisineApiModel.ITALIAN),
                    thumbnailUrl = "",
                    isFeatured = false,
                    description = "",
                    location = LocationApiModel(32.756675, -97.070987),
                    parkId = 1,
                    restaurantOptions = listOf("RestaurantOptionDiningPlan"),
                    menuItems = emptyList(),
                    portraitImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                    squareImageUrl = null,
                ),
                RestaurantApiModel(
                    id = 11,
                    name = "Casa Bar",
                    cuisines = listOf(CuisineApiModel.BAR),
                    thumbnailUrl = "",
                    isFeatured = false,
                    description = "",
                    location = LocationApiModel(32.755283, -97.071132),
                    parkId = 1,
                    restaurantOptions = listOf("RestaurantOptionDiningPlan"),
                    menuItems = emptyList(),
                    portraitImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                    squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                ),
                RestaurantApiModel(
                    id = 12,
                    name = "Cheetos Popcorn mix",
                    cuisines = listOf(CuisineApiModel.UNKNOWN),
                    thumbnailUrl = "",
                    isFeatured = false,
                    description = "",
                    location = LocationApiModel(32.757186, -97.067334),
                    parkId = 1,
                    restaurantOptions = listOf("RestaurantOptionDiningPlan"),
                    menuItems = emptyList(),
                ),
            ),
        )

        val fakeFoodLocationMenu = MenuApiModel(
            categories = listOf(
                MenuCategoryApiModel(
                    name = "Entrees",
                    items = listOf(
                        MenuItemApiModel(
                            id = "123",
                            name = "Burger & Fries",
                            description = "1/4oz patty with skin on fries",
                            allergens = null,
                            thumbnailUrl = "",
                            price = 1199,
                            calories = "460",
                            asdpType = "Meals",
                            flavors = listOf(
                                MenuItemOptionApiModel(
                                    id = "321",
                                    name = "Regular",
                                    thumbnailUrl = "",
                                    calories = "460",
                                    modifierType = "Flavors",
                                    price = 0,
                                ),
                                MenuItemOptionApiModel(
                                    id = "234",
                                    name = "Large",
                                    thumbnailUrl = "",
                                    calories = "660",
                                    modifierType = "Flavors",
                                    price = 100,
                                ),
                            ),
                            extras = listOf(
                                MenuItemOptionApiModel(
                                    id = "345",
                                    name = "Coleslaw",
                                    thumbnailUrl = "",
                                    calories = "100",
                                    modifierType = "Extra",
                                    price = 100,
                                ),
                            ),
                            ingredients = emptyList(),
                            combos = emptyMap(),
                        ),
                        MenuItemApiModel(
                            id = "123",
                            name = "Chicken Poppers",
                            description = "Small bites of southern fried chicken",
                            allergens = null,
                            thumbnailUrl = "",
                            price = 499,
                            calories = "460",
                            asdpType = "Snacks",
                            flavors = emptyList(),
                            extras = emptyList(),
                            ingredients = emptyList(),
                            combos = emptyMap(),
                        ),
                        MenuItemApiModel(
                            id = "123",
                            name = "Fruit Blast",
                            description = "Frozen fruit drink",
                            allergens = null,
                            thumbnailUrl = "",
                            price = 299,
                            calories = "200",
                            asdpType = "None",
                            flavors = emptyList(),
                            extras = emptyList(),
                            ingredients = emptyList(),
                            combos = emptyMap(),
                        ),
                    ),
                ),
            ),
        )
    }
}
