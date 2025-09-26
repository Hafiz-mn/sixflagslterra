package com.sixflags.kmp.dining.domain

import com.sixflags.kmp.core.domain.restaurant.model.Cuisine
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.dining.fakes.FakeRestaurantApi
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainInOrder
import io.kotest.matchers.shouldBe
import kotlin.test.Test

internal class RestaurantRepositoryMapperTest : BaseTest<RestaurantRepositoryMapper>() {
    override lateinit var underTest: RestaurantRepositoryMapper

    @Test
    fun `restaurant received from api is mapped correctly to preview`() {
        createMapper()
        val fakeApiModel = FakeRestaurantApi.fakeRestaurants.restaurants[0]
        val result = underTest.mapRestaurant(fakeApiModel)
        result.name.shouldBe("All American Cafe")
        result.cuisines.shouldContainInOrder(Cuisine.AMERICAN)
    }

    @Test
    fun `list of restaurants received from api is mapped correctly`() {
        createMapper()

        val fakeApiModels = FakeRestaurantApi.fakeRestaurants
        val result = underTest.mapRestaurants(fakeApiModels)

        with(result[0]) {
            cuisines.shouldContainInOrder(Cuisine.AMERICAN)
            hasMobileFoodOrdering.shouldBeTrue()
        }
        with(result[1]) {
            id.shouldBe(2)
            name.shouldBe("Bubba’s Texas Giant Hot Dogs")
            cuisines.shouldContainInOrder(Cuisine.ASIAN)
            hasMobileFoodOrdering.shouldBeFalse()
        }
        with(result[2]) {
            cuisines.shouldContainInOrder(Cuisine.CLASSIC)
            hasMobileFoodOrdering.shouldBeTrue()
        }
        with(result[3]) {
            cuisines.shouldContainInOrder(Cuisine.SEAFOOD)
        }
        with(result[4]) {
            cuisines.shouldContainInOrder(Cuisine.CAFE)
        }
        with(result[5]) {
            cuisines.shouldContainInOrder(Cuisine.SWEETS)
        }
        with(result[6]) {
            cuisines.shouldContainInOrder(Cuisine.SNACKS)
        }
        with(result[7]) {
            cuisines.shouldContainInOrder(Cuisine.HEALTHY)
            hasMobileFoodOrdering.shouldBe(false)
        }
        with(result[8]) {
            cuisines.shouldContainInOrder(Cuisine.MEXICAN)
        }
        with(result[9]) {
            cuisines.shouldContainInOrder(Cuisine.ITALIAN)
        }
        with(result[10]) {
            cuisines.shouldContainInOrder(Cuisine.BAR)
        }
        with(result[11]) {
            cuisines.shouldContainInOrder(Cuisine.UNKNOWN)
        }
    }

    private fun createMapper() {
        underTest = RestaurantRepositoryMapper()
    }
}
