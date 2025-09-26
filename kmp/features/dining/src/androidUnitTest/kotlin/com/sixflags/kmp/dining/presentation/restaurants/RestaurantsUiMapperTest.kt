package com.sixflags.kmp.dining.presentation.restaurants

import com.sixflags.kmp.core.domain.restaurant.model.Cuisine
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeRestaurantRepository
import com.sixflags.kmp.core.ui.extensions.labelText
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.extension.toRestaurantType
import com.sixflags.kmp.dining.presentation.restaurants.model.CuisineUiModel
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantOptionFilter.DINING_PASS
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantOptionFilter.MOBILE_FOOD_ORDERING
import io.kotest.inspectors.shouldForOne
import io.kotest.matchers.collections.shouldContainInOrder
import io.kotest.matchers.shouldBe
import org.junit.Test
import org.koin.core.component.get

internal class RestaurantsUiMapperTest : BaseTest<RestaurantsUiMapper>() {

    override lateinit var underTest: RestaurantsUiMapper

    @Test
    fun `a list of restaurants is mapped to their UI models`() {
        val restaurants = FakeRestaurantRepository.fakeRestaurants

        createMapper()

        val uiModels = underTest.mapRestaurants(restaurants, true)

        uiModels[0].restaurantId shouldBe restaurants[0].id
        uiModels[1].cuisines.shouldContainInOrder(CuisineUiModel.ASIAN)
        uiModels[7].description shouldBe ""
        uiModels[1].cuisineLabelText shouldBe Cuisine.ASIAN.labelText(get())
    }

    @Test
    fun `a list of cuisine ui models is mapped to their domain models`() {
        val restaurants = FakeRestaurantRepository.fakeRestaurants

        createMapper()

        val uiModels = underTest.mapRestaurants(restaurants, true)

        underTest.mapCuisineUiModel(uiModels[0].cuisines.first()) shouldBe Cuisine.AMERICAN
        underTest.mapCuisineUiModel(uiModels[1].cuisines.first()) shouldBe Cuisine.ASIAN
        underTest.mapCuisineUiModel(uiModels[2].cuisines.first()) shouldBe Cuisine.CLASSIC
        underTest.mapCuisineUiModel(uiModels[3].cuisines.first()) shouldBe Cuisine.SEAFOOD
        underTest.mapCuisineUiModel(uiModels[4].cuisines.first()) shouldBe Cuisine.CAFE
        underTest.mapCuisineUiModel(uiModels[5].cuisines.first()) shouldBe Cuisine.SWEETS
        underTest.mapCuisineUiModel(uiModels[6].cuisines.first()) shouldBe Cuisine.SNACKS
        underTest.mapCuisineUiModel(uiModels[7].cuisines.first()) shouldBe Cuisine.HEALTHY
        underTest.mapCuisineUiModel(uiModels[8].cuisines.first()) shouldBe Cuisine.MEXICAN
        underTest.mapCuisineUiModel(uiModels[9].cuisines.first()) shouldBe Cuisine.ITALIAN
        underTest.mapCuisineUiModel(uiModels[10].cuisines.first()) shouldBe Cuisine.BAR
        underTest.mapCuisineUiModel(uiModels[11].cuisines.first()) shouldBe Cuisine.UNKNOWN
    }

    @Test
    fun `given a restaurant list, when mapping option filters, correct set are returned`() {
        createMapper()

        // Given restaurant list has mobile food ordering and dining pass
        val firstList = listOf(
            FakeRestaurantRepository.fakeRestaurants.first().copy(
                id = 1,
                hasMobileFoodOrdering = true,
                acceptsDiningPass = false,
            ),
            FakeRestaurantRepository.fakeRestaurants.first().copy(
                id = 2,
                hasMobileFoodOrdering = false,
                acceptsDiningPass = true,
            ),
        )
        underTest.mapRestaurantOptionFilters(firstList, MOBILE_FOOD_ORDERING.toRestaurantType())
            .shouldForOne { it.type shouldBe DINING_PASS }
            .shouldForOne { it.type shouldBe MOBILE_FOOD_ORDERING }
            .also { it.count().shouldBe(2) }

        // Given restaurant list has just mobile food ordering
        val secondList = listOf(
            FakeRestaurantRepository.fakeRestaurants.first().copy(
                id = 1,
                hasMobileFoodOrdering = true,
                acceptsDiningPass = false,
            ),
            FakeRestaurantRepository.fakeRestaurants.first().copy(
                id = 2,
                hasMobileFoodOrdering = false,
                acceptsDiningPass = false,
            ),
        )
        underTest.mapRestaurantOptionFilters(secondList, MOBILE_FOOD_ORDERING.toRestaurantType())
            .shouldForOne { it.type shouldBe MOBILE_FOOD_ORDERING }
            .also { it.count().shouldBe(1) }

        // Given restaurant list has just dining pass
        val thirdList = listOf(
            FakeRestaurantRepository.fakeRestaurants.first().copy(
                id = 1,
                hasMobileFoodOrdering = false,
                acceptsDiningPass = false,
            ),
            FakeRestaurantRepository.fakeRestaurants.first().copy(
                id = 2,
                hasMobileFoodOrdering = false,
                acceptsDiningPass = true,
            ),
        )
        underTest.mapRestaurantOptionFilters(thirdList, MOBILE_FOOD_ORDERING.toRestaurantType())
            .shouldForOne { it.type shouldBe DINING_PASS }
            .also { it.count().shouldBe(1) }
    }

    private fun createMapper(
        stringResolver: StringResolver = get(),
    ) {
        underTest = RestaurantsUiMapper(stringResolver)
    }
}
