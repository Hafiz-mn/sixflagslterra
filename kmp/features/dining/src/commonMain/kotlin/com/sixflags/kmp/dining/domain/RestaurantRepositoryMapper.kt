package com.sixflags.kmp.dining.domain

import com.sixflags.kmp.core.domain.model.MODIFIER_ID_DIVIDER
import com.sixflags.kmp.core.domain.model.ModifierType
import com.sixflags.kmp.core.domain.model.ModifierType.COMBO
import com.sixflags.kmp.core.domain.model.ModifierType.EXTRA
import com.sixflags.kmp.core.domain.model.ModifierType.FLAVORS
import com.sixflags.kmp.core.domain.model.ModifierType.INGREDIENTS
import com.sixflags.kmp.core.domain.model.Sponsor
import com.sixflags.kmp.core.domain.restaurant.model.Cuisine
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType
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
import com.sixflags.kmp.core.utils.UUID
import com.sixflags.kmp.core.utils.centsToDollars
import com.sixflags.kmp.dining.data.model.CuisineApiModel
import com.sixflags.kmp.dining.data.model.CuisineApiModel.AMERICAN
import com.sixflags.kmp.dining.data.model.CuisineApiModel.ASIAN
import com.sixflags.kmp.dining.data.model.CuisineApiModel.BAR
import com.sixflags.kmp.dining.data.model.CuisineApiModel.CAFE
import com.sixflags.kmp.dining.data.model.CuisineApiModel.CLASSIC
import com.sixflags.kmp.dining.data.model.CuisineApiModel.HEALTHY
import com.sixflags.kmp.dining.data.model.CuisineApiModel.ITALIAN
import com.sixflags.kmp.dining.data.model.CuisineApiModel.MEXICAN
import com.sixflags.kmp.dining.data.model.CuisineApiModel.SEAFOOD
import com.sixflags.kmp.dining.data.model.CuisineApiModel.SNACKS
import com.sixflags.kmp.dining.data.model.CuisineApiModel.SWEETS
import com.sixflags.kmp.dining.data.model.CuisineApiModel.UNKNOWN
import com.sixflags.kmp.dining.data.model.RestaurantApiModel
import com.sixflags.kmp.dining.data.model.RestaurantConstants.DINING_PLAN_MEAL
import com.sixflags.kmp.dining.data.model.RestaurantConstants.DINING_PLAN_SNACK
import com.sixflags.kmp.dining.data.model.RestaurantConstants.RESTAURANT_OPTION_DINING_PLAN
import com.sixflags.kmp.dining.data.model.RestaurantsApiModel
import com.sixflags.kmp.dining.data.model.SimpleMenuItemApiModel
import com.sixflags.kmp.dining.data.model.menu.MenuCategoryApiModel
import com.sixflags.kmp.dining.data.model.menu.MenuItemApiModel
import com.sixflags.kmp.dining.data.model.menu.MenuItemOptionApiModel

internal class RestaurantRepositoryMapper {

    fun mapPreviews(apiModel: RestaurantsApiModel): List<RestaurantPreview> {
        return apiModel.restaurants.map { restaurant ->
            RestaurantPreview(
                id = restaurant.id,
                // Business decision: A restaurant can only be considered to have a max of 2 cuisines
                cuisines = restaurant.cuisines.take(MAX_CUISINES).map(::mapCuisine),
                isFeatured = restaurant.isFeatured,
                name = restaurant.name,
                thumbnailUrl = restaurant.squareImageUrl ?: restaurant.thumbnailUrl,
                hasMobileFoodOrdering = restaurant.hasMobileFoodOrdering && restaurant.hasTimeslots,
                sponsor = Sponsor(
                    logoUrl = restaurant.sponsor?.logo,
                ),
            )
        }
    }

    fun mapRestaurants(apiModel: RestaurantsApiModel): List<Restaurant> {
        return apiModel.restaurants.map(::mapRestaurant)
    }

    fun mapRestaurant(
        restaurant: RestaurantApiModel,
    ): Restaurant {
        return Restaurant(
            id = restaurant.id,
            // Business decision: A restaurant can only be considered to have a max of 2 cuisines
            cuisines = restaurant.cuisines.take(MAX_CUISINES).map(::mapCuisine),
            isFeatured = restaurant.isFeatured,
            name = restaurant.name,
            imageUrl = restaurant.landscapeImageUrl ?: restaurant.thumbnailUrl,
            thumbnailUrl = restaurant.squareImageUrl ?: restaurant.thumbnailUrl,
            hasMobileFoodOrdering = restaurant.hasMobileFoodOrdering && restaurant.hasTimeslots,
            description = restaurant.description,
            // TODO: A temporary workaround until we identify if in production a restaurant really
            //      can have no location. This seems to be very rare cases in QA endpoint
            location = Location(
                restaurant.location?.latitude ?: 0.0,
                restaurant.location?.longitude ?: 0.0,
            ),
            acceptsDiningPass = RESTAURANT_OPTION_DINING_PLAN in restaurant.restaurantOptions,
            sponsor = Sponsor(
                logoUrl = restaurant.sponsor?.logo,
            ),
        )
    }

    fun mapRestaurantSimpleMenu(restaurant: RestaurantApiModel): RestaurantMenu {
        return RestaurantMenu(
            restaurant = mapRestaurant(restaurant),
            categories = mapSimpleMenu(restaurant.menuItems),
        )
    }

    fun mapRestaurantRichMenu(
        restaurant: Restaurant,
        categories: List<MenuCategoryApiModel>,
    ): RestaurantMenu {
        return RestaurantMenu(
            restaurant = restaurant,
            categories = mapRichMenu(categories),
        )
    }

    private fun mapCuisine(cuisine: CuisineApiModel): Cuisine {
        return when (cuisine) {
            AMERICAN -> Cuisine.AMERICAN
            MEXICAN -> Cuisine.MEXICAN
            ITALIAN -> Cuisine.ITALIAN
            HEALTHY -> Cuisine.HEALTHY
            SWEETS -> Cuisine.SWEETS
            SNACKS -> Cuisine.SNACKS
            BAR -> Cuisine.BAR
            ASIAN -> Cuisine.ASIAN
            CLASSIC -> Cuisine.CLASSIC
            CAFE -> Cuisine.CAFE
            SEAFOOD -> Cuisine.SEAFOOD
            UNKNOWN -> Cuisine.UNKNOWN
        }
    }

    private fun mapSimpleMenu(menuItems: List<SimpleMenuItemApiModel>): List<RestaurantMenuCategory> =
        menuItems.groupBy { it.menuItemType }.map { (category, items) ->
            RestaurantMenuCategory(
                id = UUID.randomUUIDAsString(),
                name = category,
                menuItems = items.map { itemApiModel -> SimpleMenuItem(itemApiModel.name) },
            )
        }

    private fun mapRichMenu(categories: List<MenuCategoryApiModel>): List<RestaurantMenuCategory> {
        return categories.map { category ->
            RestaurantMenuCategory(
                id = UUID.randomUUIDAsString(),
                name = category.name,
                menuItems = category.items.map(::mapRichMenuItem),
            )
        }
    }

    private fun mapRichMenuItem(menuItem: MenuItemApiModel): RichMenuItem {
        return RichMenuItem(
            id = menuItem.id,
            name = menuItem.name,
            description = menuItem.description.orEmpty(),
            calories = menuItem.calories,
            imageUrl = menuItem.thumbnailUrl,
            baseCost = menuItem.price.centsToDollars(),
            flavors = menuItem.flavors.map { mapMenuOption(it, FLAVORS, FLAVORS.name) },
            extras = menuItem.extras.map { mapMenuOption(it, EXTRA, EXTRA.name) },
            ingredients = menuItem.ingredients.map { mapMenuOption(it, INGREDIENTS, INGREDIENTS.name) },
            diningPlanType = mapDiningPlanType(menuItem.asdpType),
            allergens = menuItem.allergens,
            combos = mapCombos(menuItem.combos),
        )
    }

    private fun mapCombos(combos: Map<String, List<MenuItemOptionApiModel>>): List<MenuItemComboGroup> {
        return combos.map { (key, items) ->
            MenuItemComboGroup(
                title = key,
                options = items.map { mapMenuOption(it, COMBO, key) },
            )
        }
    }

    private fun mapMenuOption(
        option: MenuItemOptionApiModel,
        modifierType: ModifierType,
        categoryId: String,
    ): RestaurantMenuItemOption {
        return RestaurantMenuItemOption(
            id = "$categoryId${MODIFIER_ID_DIVIDER}${option.id}",
            name = option.name,
            imageUrl = option.thumbnailUrl,
            calories = option.calories,
            additionalCost = option.price.centsToDollars(),
            modifierType = modifierType,
        )
    }

    private fun mapDiningPlanType(type: String): DiningPlanType {
        return when (type) {
            DINING_PLAN_MEAL -> MEAL
            DINING_PLAN_SNACK -> SNACK
            else -> NONE
        }
    }
}

private const val MAX_CUISINES = 2
