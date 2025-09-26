package com.sixflags.kmp.dining.domain

import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.SimpleMenuItem
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.data.RestaurantApi
import com.sixflags.kmp.dining.fakes.FakeRestaurantApi
import io.kotest.inspectors.shouldForAll
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.koin.core.component.get
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class RemoteRestaurantRepositoryTest : BaseTest<RemoteRestaurantRepository>() {

    private val mapper: RestaurantRepositoryMapper = RestaurantRepositoryMapper()
    override lateinit var underTest: RemoteRestaurantRepository

    @Test
    fun `given api call succeeds when restaurants are fetched then all restaurants are returned`() {
        startTest {
            // Given
            val fakeApi = FakeRestaurantApi(isError = false)

            createRepository(restaurantApi = fakeApi)

            val repositoryResult = underTest.getSortedRestaurants(1)

            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
            }
        }
    }

    @Test
    fun `given api call succeeds when restaurants are fetched then all restaurants are sorted and returned`() {
        startTest {
            // Given
            val fakeApi = FakeRestaurantApi(isError = false)
            val fakeRestaurants = FakeRestaurantApi.fakeRestaurants.restaurants

            createRepository(restaurantApi = fakeApi)

            val repositoryResult = underTest.getSortedRestaurants(1)

            with(repositoryResult) {
                error.shouldBeNull()
                result.shouldNotBeNull()
                result!!.map { it.name } shouldBe fakeRestaurants.sortedBy { it.name }
                    .map { it.name }
            }
        }
    }

    @Test
    fun `given api call succeeds when no restaurants are featured then all restaurants are returned`() {
        startTest {
            // Given
            val fakeApi = FakeRestaurantApi(isError = false, includeFeatured = false)

            createRepository(restaurantApi = fakeApi)

            val repositoryResult = underTest.getFeaturedRestaurantPreviews(
                parkId = 1,
                maxLimit = Int.MAX_VALUE,
            )

            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
                result!!.shouldForAll { it.isFeatured.shouldBeFalse() }
            }
        }
    }

    @Test
    fun `given api call succeeds when featured restaurants are fetched then only featured restaurants are returned`() {
        startTest {
            // Given
            val fakeApi = FakeRestaurantApi(isError = false)

            createRepository(restaurantApi = fakeApi)

            val repositoryResult = underTest.getFeaturedRestaurantPreviews(1, 3)

            with(repositoryResult) {
                result.shouldNotBeEmpty()
                result!!.size.shouldBe(3)
            }
        }
    }

    @Test
    fun `given user's location is not known when restaurants are fetched then restaurant list is returned`() {
        startTest {
            // Given
            val fakeApi = FakeRestaurantApi(isError = false)

            createRepository(restaurantApi = fakeApi)

            val repositoryResult = underTest.getSortedRestaurants(1)

            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
            }
        }
    }

    @Test
    fun `given user's location is known when restaurants are fetched then restaurant list is returned`() {
        startTest {
            // Given
            val fakeApi = FakeRestaurantApi(isError = false)

            createRepository(restaurantApi = fakeApi)

            val repositoryResult = underTest.getSortedRestaurants(1)

            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
            }
        }
    }

    @Test
    fun `given api succeeds when get restaurant by id then result is success`() {
        startTest {
            // Given
            val fakeApi = FakeRestaurantApi(isError = false)

            createRepository(restaurantApi = fakeApi)

            val repositoryResult = underTest.getRestaurantById(1)
            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
            }

            // Validates when the underling data is retrieved from cache that the result is
            // still a success
            underTest.getSortedRestaurants(1)
            val updatedResult = underTest.getRestaurantById(1)
            with(updatedResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
            }
        }
    }

    @Test
    fun `given restaurant has food ordering when menu is fetched then rich content is returned`() =
        startTest {
            // Given
            val fakeApi = FakeRestaurantApi(isError = false)

            createRepository(fakeApi)

            val repositoryResult = underTest.getRestaurantMenu(parkId = 1, restaurantId = 1)

            with(repositoryResult) {
                result!!.categories.forEach { category ->
                    category.menuItems.shouldForAll { menuItem ->
                        menuItem.shouldBeInstanceOf<RichMenuItem>()
                    }
                }
            }
        }

    @Test
    fun `given restaurant does not have food ordering when menu is fetched then simple content is returned`() =
        startTest {
            // Given
            val fakeApi = FakeRestaurantApi(isError = false)

            createRepository(fakeApi)

            val repositoryResult = underTest.getRestaurantMenu(parkId = 1, restaurantId = 2)

            with(repositoryResult) {
                result!!.categories.forEach { category ->
                    category.menuItems.shouldForAll { menuItem ->
                        menuItem.shouldBeInstanceOf<SimpleMenuItem>()
                    }
                }
            }
        }

    private fun createRepository(
        restaurantApi: RestaurantApi,
        dispatcherProvider: DispatcherProvider = this.dispatcherProvider,
    ) {
        underTest = RemoteRestaurantRepository(
            restaurantApi = restaurantApi,
            dispatcherProvider = dispatcherProvider,
            mapper = mapper,
            restaurantListCache = RestaurantListCache(),
            stringResolver = get<StringResolver>(),
        )
    }
}
