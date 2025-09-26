package com.sixflags.kmp.retail.domain

import com.sixflags.kmp.core.domain.retail.RetailRepository
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeRetailRepository
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.retail.data.api.RetailApi
import com.sixflags.kmp.retail.data.api.model.ShopApiModel
import com.sixflags.kmp.retail.fakes.FakeRetailApi
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import org.junit.Test
import org.koin.test.get

internal class RemoteRetailRepositoryTest : BaseTest<RetailRepository>() {

    override lateinit var underTest: RetailRepository

    @Test
    fun `given api succeeds in fetching shops a list of sorted shops is returned`() = startTest {
        fun genFakeSortedShops(shops: List<ShopApiModel>): List<ShopApiModel> {
            val featuredShops = shops.filter { it.isFeatured }.sortedBy { it.name }
            val otherShops = shops.filter { !it.isFeatured }.sortedBy { it.name }
            return featuredShops + otherShops
        }

        // Given
        val fakeApi = FakeRetailApi(isError = false)
        createRepository(retailApi = fakeApi)
        val sortedFakeShops = genFakeSortedShops(FakeRetailApi.fakeShops.shops)
        val fakeParkId = 1

        // When
        val repositoryResult = underTest.getSortedShops(fakeParkId)

        // Then
        with(repositoryResult) {
            error shouldBe null
            result shouldNotBe null
            result!!.size shouldBe sortedFakeShops.size
            result!!.first().isFeatured shouldBe true
            result!![1].name shouldContain "Buffalo"
            result!!.map { it.name } shouldBe sortedFakeShops.map { it.name }
        }
    }

    @Test
    fun `given api fails to fetch shops an error is propagated`() = startTest {
        // Given
        val fakeApi = FakeRetailApi(isError = true)
        createRepository(retailApi = fakeApi)
        val fakeParkId = 1

        // When
        val repositoryResult = underTest.getSortedShops(fakeParkId)

        // Then
        with(repositoryResult) {
            error shouldNotBe null
            result shouldBe null
        }
    }

    @Test
    fun `given api succeeds in fetching a shop a shop is returned`() = startTest {
        // Given
        val fakeApi = FakeRetailApi(isError = false)
        createRepository(retailApi = fakeApi)
        val fakeShopId = 1

        // When
        val repositoryResult = underTest.getShop(fakeShopId)

        // Then
        with(repositoryResult) {
            error shouldBe null
            result shouldNotBe null
            result!!.name shouldBe FakeRetailRepository.fakeShops.first().name
        }
    }

    @Test
    fun `given api fails to fetch shop an error is propagated`() = startTest {
        // Given
        val fakeApi = FakeRetailApi(isError = true)
        createRepository(retailApi = fakeApi)
        val fakeShopId = 1

        // When
        val repositoryResult = underTest.getShop(fakeShopId)

        // Then
        with(repositoryResult) {
            error shouldNotBe null
            result shouldBe null
        }
    }

    @Test
    fun `given api succeeds in fetching shops a featured list of shops is returned`() = startTest {
        // Given
        val fakeApi = FakeRetailApi(isError = false)
        createRepository(retailApi = fakeApi)
        val fakeParkId = 1

        // When
        val repositoryResult = underTest.getFeaturedShops(fakeParkId, maxLimit = 5)

        // Then
        with(repositoryResult) {
            error shouldBe null
            result shouldNotBe null
            result!!.size shouldBe 1
        }
    }

    private fun createRepository(
        dispatcherProvider: DispatcherProvider = get(),
        retailApi: RetailApi,
        mapper: RetailRepositoryMapper = RetailRepositoryMapper(),
    ) {
        underTest = RemoteRetailRepository(
            dispatcherProvider = dispatcherProvider,
            retailApi = retailApi,
            mapper = mapper,
        )
    }
}
