package com.sixflags.kmp.core.test.fakes

import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.domain.model.ModifierType.COMBO
import com.sixflags.kmp.core.domain.model.ModifierType.EXTRA
import com.sixflags.kmp.core.domain.model.ModifierType.FLAVORS
import com.sixflags.kmp.core.domain.model.Sponsor
import com.sixflags.kmp.core.domain.restaurant.RestaurantRepository
import com.sixflags.kmp.core.domain.restaurant.model.Cuisine
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType.MEAL
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType.NONE
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType.SNACK
import com.sixflags.kmp.core.domain.restaurant.model.MenuItemComboGroup
import com.sixflags.kmp.core.domain.restaurant.model.Restaurant
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenu
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuCategory
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.SimpleMenuItem
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItemOption
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantPreview
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.test.FakeRepository

@Suppress("ktlint:standard:max-line-length")
class FakeRestaurantRepository(
    override val isError: Boolean,
) : RestaurantRepository, FakeRepository {
    override suspend fun getFeaturedRestaurantPreviews(
        parkId: Int,
        maxLimit: Int,
    ): RepositoryResult<List<RestaurantPreview>> {
        return repositoryResult { fakeRestaurantPreviews.filter { it.isFeatured }.take(maxLimit) }
    }

    override suspend fun getSortedRestaurants(parkId: Int): RepositoryResult<List<Restaurant>> {
        return repositoryResult { fakeRestaurants }
    }

    override suspend fun getRestaurantById(restaurantId: Int): RepositoryResult<Restaurant> {
        return repositoryResult { fakeRestaurants.first() }
    }

    override suspend fun getRestaurantMenu(
        parkId: Int,
        restaurantId: Int,
    ): RepositoryResult<RestaurantMenu> {
        return repositoryResult {
            val restaurant = fakeRestaurants.first { it.id == restaurantId }
            RestaurantMenu(
                restaurant = restaurant,
                categories = if (restaurant.hasMobileFoodOrdering) fakeRichMenu else fakeSimpleMenu,
            )
        }
    }

    override fun clearInMemoryRestaurantCache() {
        // No-op
    }

    companion object {
        val fakeRestaurantPreviews = listOf(
            RestaurantPreview(
                id = 1,
                name = "All American Cafe",
                cuisines = listOf(Cuisine.AMERICAN),
                thumbnailUrl = "",
                hasMobileFoodOrdering = false,
                isFeatured = true,
                sponsor = Sponsor(
                    logoUrl = "https://staging-static.6flags.com/wp-content/uploads/2020/08/partner_Coke.png",
                ),
            ),
            RestaurantPreview(
                id = 2,
                name = "Bubba’s Texas Giant Hot Dogs",
                cuisines = listOf(Cuisine.ASIAN),
                thumbnailUrl = "",
                hasMobileFoodOrdering = true,
                isFeatured = true,
                sponsor = Sponsor(
                    logoUrl = "https://staging-static.6flags.com/wp-content/uploads/2020/08/partner_Coke.png",
                ),
            ),
            RestaurantPreview(
                id = 3,
                name = "Dry Hole Charlie’s",
                cuisines = listOf(Cuisine.CLASSIC),
                thumbnailUrl = "",
                hasMobileFoodOrdering = true,
                isFeatured = true,
                sponsor = Sponsor(
                    logoUrl = "https://staging-static.6flags.com/wp-content/uploads/2020/08/partner_Coke.png",
                ),
            ),
            RestaurantPreview(
                id = 4,
                name = "Dry Hole Charlie’s",
                cuisines = listOf(Cuisine.SEAFOOD),
                thumbnailUrl = "",
                hasMobileFoodOrdering = true,
                isFeatured = false,
                sponsor = Sponsor(
                    logoUrl = "https://staging-static.6flags.com/wp-content/uploads/2020/08/partner_Coke.png",
                ),
            ),
            RestaurantPreview(
                id = 5,
                name = "Dry Hole Charlie’s",
                cuisines = listOf(Cuisine.CAFE),
                thumbnailUrl = "",
                hasMobileFoodOrdering = true,
                isFeatured = false,
                sponsor = Sponsor(
                    logoUrl = "https://staging-static.6flags.com/wp-content/uploads/2020/08/partner_Coke.png",
                ),
            ),
            RestaurantPreview(
                id = 6,
                name = "Dry Hole Charlie’s",
                cuisines = listOf(Cuisine.SWEETS),
                thumbnailUrl = "",
                hasMobileFoodOrdering = true,
                isFeatured = false,
                sponsor = Sponsor(
                    logoUrl = "https://staging-static.6flags.com/wp-content/uploads/2020/08/partner_Coke.png",
                ),
            ),
            RestaurantPreview(
                id = 7,
                name = "Dry Hole Charlie’s",
                cuisines = listOf(Cuisine.SNACKS),
                thumbnailUrl = "",
                hasMobileFoodOrdering = true,
                isFeatured = false,
                sponsor = null,
            ),
            RestaurantPreview(
                id = 8,
                name = "Dry Hole Charlie’s",
                cuisines = listOf(Cuisine.HEALTHY),
                thumbnailUrl = "",
                hasMobileFoodOrdering = true,
                isFeatured = false,
                sponsor = null,
            ),
        )
        val fakeRestaurants = listOf(
            Restaurant(
                id = 1,
                name = "All American Cafe",
                cuisines = listOf(Cuisine.AMERICAN),
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                hasMobileFoodOrdering = true,
                isFeatured = true,
                description = "All American Cafe",
                location = Location(32.754985, -97.070369),
                acceptsDiningPass = false,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
            ),
            Restaurant(
                id = 2,
                name = "Bubba’s Texas Giant Hot Dogs",
                cuisines = listOf(Cuisine.ASIAN),
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                hasMobileFoodOrdering = false,
                isFeatured = true,
                description = null,
                location = Location(32.756548, -97.072549),
                acceptsDiningPass = false,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
            ),
            Restaurant(
                id = 3,
                name = "Dry Hole Charlie’s",
                cuisines = listOf(Cuisine.CLASSIC),
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                hasMobileFoodOrdering = true,
                isFeatured = true,
                description = "",
                location = Location(32.757568, -97.067851),
                acceptsDiningPass = false,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
            ),
            Restaurant(
                id = 4,
                name = "Dry Hole Charlie’s",
                cuisines = listOf(Cuisine.SEAFOOD),
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                hasMobileFoodOrdering = true,
                isFeatured = false,
                description = "",
                location = Location(32.757568, -97.067851),
                acceptsDiningPass = false,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
            ),
            Restaurant(
                id = 5,
                name = "Dry Hole Charlie’s",
                cuisines = listOf(Cuisine.CAFE),
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                hasMobileFoodOrdering = true,
                isFeatured = false,
                description = "",
                location = Location(32.757568, -97.067851),
                acceptsDiningPass = false,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
            ),
            Restaurant(
                id = 6,
                name = "Dry Hole Charlie’s",
                cuisines = listOf(Cuisine.SWEETS),
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                hasMobileFoodOrdering = true,
                isFeatured = false,
                description = "",
                location = Location(32.757568, -97.067851),
                acceptsDiningPass = false,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
            ),
            Restaurant(
                id = 7,
                name = "Dry Hole Charlie’s",
                cuisines = listOf(Cuisine.SNACKS),
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                hasMobileFoodOrdering = true,
                isFeatured = false,
                description = "",
                location = Location(32.757568, -97.067851),
                acceptsDiningPass = false,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
            ),
            Restaurant(
                id = 8,
                name = "Dry Hole Charlie’s",
                cuisines = listOf(Cuisine.HEALTHY),
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                hasMobileFoodOrdering = true,
                isFeatured = false,
                description = null,
                location = Location(32.757568, -97.067851),
                acceptsDiningPass = false,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
            ),
            Restaurant(
                id = 9,
                name = "Texas Tacos",
                cuisines = listOf(Cuisine.MEXICAN),
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                hasMobileFoodOrdering = true,
                isFeatured = false,
                description = "",
                location = Location(32.756041, -97.071626),
                acceptsDiningPass = true,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
            ),
            Restaurant(
                id = 10,
                name = "Primo’s Pizzeria",
                cuisines = listOf(Cuisine.ITALIAN),
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                hasMobileFoodOrdering = true,
                isFeatured = false,
                description = "",
                location = Location(32.756675, -97.070987),
                acceptsDiningPass = true,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
            ),
            Restaurant(
                id = 11,
                name = "Casa Bar",
                cuisines = listOf(Cuisine.BAR),
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                hasMobileFoodOrdering = true,
                isFeatured = false,
                description = "",
                location = Location(32.755283, -97.071132),
                acceptsDiningPass = true,
                sponsor = null,
            ),
            Restaurant(
                id = 12,
                name = "Cheetos Popcorn mix",
                cuisines = listOf(Cuisine.UNKNOWN),
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                hasMobileFoodOrdering = true,
                isFeatured = false,
                description = "",
                location = Location(32.757186, -97.067334),
                acceptsDiningPass = true,
                sponsor = null,
            ),
        )

        val fakeRichMenu = listOf(
            RestaurantMenuCategory(
                id = "123",
                name = "Meals",
                menuItems = listOf(
                    RichMenuItem(
                        id = "item1",
                        name = "Burger & Fries",
                        description = "Burger & Fries",
                        calories = "490",
                        imageUrl = "",
                        baseCost = 11.99,
                        flavors = listOf(
                            RestaurantMenuItemOption(
                                id = "flavor1",
                                name = "Coke",
                                imageUrl = "",
                                calories = "100",
                                additionalCost = 0.0,
                                modifierType = FLAVORS,
                            ),
                            RestaurantMenuItemOption(
                                id = "flavor2",
                                name = "Fanta",
                                imageUrl = "",
                                calories = "100",
                                additionalCost = 0.0,
                                modifierType = FLAVORS,
                            ),
                            RestaurantMenuItemOption(
                                id = "flavor3",
                                name = "Sprite",
                                imageUrl = "",
                                calories = "100",
                                additionalCost = 0.0,
                                modifierType = FLAVORS,
                            ),
                        ),
                        extras = listOf(
                            RestaurantMenuItemOption(
                                id = "extra1",
                                name = "Extra fries",
                                imageUrl = "",
                                calories = "100",
                                additionalCost = 2.0,
                                modifierType = EXTRA,
                            ),
                            RestaurantMenuItemOption(
                                id = "extra2",
                                name = "Extra cheese",
                                imageUrl = "",
                                calories = "100",
                                additionalCost = 1.5,
                                modifierType = EXTRA,
                            ),
                            RestaurantMenuItemOption(
                                id = "extra3",
                                name = "Hot Sauce",
                                imageUrl = "",
                                calories = "100",
                                additionalCost = 0.5,
                                modifierType = EXTRA,
                            ),
                        ),
                        ingredients = emptyList(),
                        diningPlanType = MEAL,
                        allergens = "fake allergen",
                        combos = emptyList(),
                    ),
                    RichMenuItem(
                        id = "item2",
                        name = "Hot Dog & Fries",
                        description = "Hot Dog & Fries",
                        calories = "490",
                        imageUrl = "",
                        baseCost = 11.99,
                        flavors = emptyList(),
                        extras = listOf(
                            RestaurantMenuItemOption(
                                id = "extra1",
                                name = "Fried Onions",
                                imageUrl = "",
                                calories = "100",
                                additionalCost = 1.0,
                                modifierType = EXTRA,
                            ),
                            RestaurantMenuItemOption(
                                id = "extra2",
                                name = "Onion Rings",
                                imageUrl = "",
                                calories = "100",
                                additionalCost = 1.0,
                                modifierType = EXTRA,
                            ),
                        ),
                        ingredients = listOf(
                            RestaurantMenuItemOption(
                                id = "ingredient1",
                                name = "Extra fries",
                                imageUrl = "",
                                calories = "100",
                                additionalCost = 2.0,
                                modifierType = EXTRA,
                            ),
                        ),
                        diningPlanType = NONE,
                        allergens = null,
                        combos = emptyList(),
                    ),
                    RichMenuItem(
                        id = "item3",
                        name = "Chilli Cheese Fries",
                        description = "Chilli Cheese Fries",
                        calories = "200",
                        imageUrl = "",
                        baseCost = 4.99,
                        flavors = emptyList(),
                        extras = emptyList(),
                        ingredients = emptyList(),
                        diningPlanType = SNACK,
                        allergens = null,
                        combos = listOf(
                            MenuItemComboGroup(
                                title = "Pick a meal",
                                options = listOf(
                                    RestaurantMenuItemOption(
                                        id = "meal-option1",
                                        name = "Chicken",
                                        imageUrl = "",
                                        calories = "100",
                                        additionalCost = 0.0,
                                        modifierType = COMBO,
                                    ),
                                    RestaurantMenuItemOption(
                                        id = "meal-option2",
                                        name = "Beef",
                                        imageUrl = "",
                                        calories = "100",
                                        additionalCost = 0.0,
                                        modifierType = COMBO,
                                    ),
                                ),
                            ),
                        ),
                    ),
                    RichMenuItem(
                        id = "item4",
                        name = "Fish n Chips",
                        description = "Burger & Fries",
                        calories = "490",
                        imageUrl = "",
                        baseCost = 11.99,
                        flavors = listOf(
                            RestaurantMenuItemOption(
                                id = "FLAVORS||flavor1",
                                name = "Coke",
                                imageUrl = "",
                                calories = "100",
                                additionalCost = 0.0,
                                modifierType = FLAVORS,
                            ),
                            RestaurantMenuItemOption(
                                id = "FLAVORS||flavor2",
                                name = "Fanta",
                                imageUrl = "",
                                calories = "100",
                                additionalCost = 0.0,
                                modifierType = FLAVORS,
                            ),
                            RestaurantMenuItemOption(
                                id = "FLAVORS||flavor3",
                                name = "Sprite",
                                imageUrl = "",
                                calories = "100",
                                additionalCost = 0.0,
                                modifierType = FLAVORS,
                            ),
                        ),
                        extras = emptyList(),
                        ingredients = emptyList(),
                        diningPlanType = MEAL,
                        allergens = null,
                        combos = emptyList(),
                    ),
                    RichMenuItem(
                        id = "item5",
                        name = "Chilli Cheese Fries",
                        description = "Chilli Cheese Fries",
                        calories = "200",
                        imageUrl = "",
                        baseCost = 4.99,
                        flavors = emptyList(),
                        extras = emptyList(),
                        ingredients = emptyList(),
                        diningPlanType = SNACK,
                        allergens = null,
                        combos = emptyList(),
                    ),
                ),
            ),
            RestaurantMenuCategory(
                id = "234",
                name = "Snacks",
                menuItems = emptyList(),
            ),
        )

        val fakeSimpleMenu = listOf(
            RestaurantMenuCategory(
                id = "123",
                name = "Sweets",
                menuItems = listOf(
                    SimpleMenuItem(name = "Ice cream trio"),
                    SimpleMenuItem(name = "Pick n Mix"),
                    SimpleMenuItem(name = "Candy Floss"),
                ),
            ),
        )
    }
}
