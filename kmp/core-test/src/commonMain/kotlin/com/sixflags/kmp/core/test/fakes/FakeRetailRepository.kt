package com.sixflags.kmp.core.test.fakes

import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.domain.model.Sponsor
import com.sixflags.kmp.core.domain.retail.RetailRepository
import com.sixflags.kmp.core.domain.retail.model.Shop
import com.sixflags.kmp.core.domain.retail.model.ShopPreview
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.test.FakeRepository

@Suppress("ktlint:standard:max-line-length")
class FakeRetailRepository(
    override var isError: Boolean,
) : RetailRepository, FakeRepository {

    override suspend fun getSortedShops(parkId: Int): RepositoryResult<List<Shop>> {
        return repositoryResult { fakeShops }
    }

    override suspend fun getShop(shopId: Int): RepositoryResult<Shop> {
        return repositoryResult { fakeShops.first() }
    }

    override suspend fun getFeaturedShops(
        parkId: Int,
        maxLimit: Int,
    ): RepositoryResult<List<ShopPreview>> {
        return repositoryResult { fakeShopPreviews }
    }

    companion object {
        val fakeShops = listOf(
            Shop(
                id = 20097,
                name = "Coaster Candy",
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                description = "Coaster Candy features a variety of packaged candies, including jumbo rainbow lollipops, sour gummies, rock candy, and an assortment of chocolates.",
                isFeatured = true,
                location = Location(
                    latitude = 32.756476,
                    longitude = -97.069693,
                ),
                sponsor = Sponsor(logoUrl = null),
            ),
            Shop(
                id = 20133,
                name = "Casa De Six Flags",
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                description = "A special shop for Six Flags souvenirs! Pick up the trendiest Six Flags merchandise, DC merchandise, and the hottest new Simply Southern Styles!",
                isFeatured = false,
                location = Location(
                    latitude = 32.755500,
                    longitude = -97.070997,
                ),
                sponsor = Sponsor(logoUrl = null),
            ),
            Shop(
                id = 20157,
                name = "Buffalo Trading Post",
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                description = "Hold up Pard’ner- this here shop has it all! Get the best Six Flags and Texas souvenirs- gemstone rocks, western inspired jewelry, plush, wood signs, cowboy hats and best western toys.",
                isFeatured = false,
                location = Location(
                    latitude = 32.755747,
                    longitude = -97.071485,
                ),
                sponsor = Sponsor(logoUrl = null),
            ),
        )

        val fakeShopPreviews = listOf(
            ShopPreview(
                id = 1,
                name = "Mardi Grass Parade",
                isFeatured = true,
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                location = Location(
                    latitude = 32.755747,
                    longitude = -97.071485,
                ),
                sponsor = Sponsor(logoUrl = ""),
            ),
            ShopPreview(
                id = 2,
                name = "Bufallo Trading Post",
                isFeatured = true,
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                location = Location(
                    latitude = 32.755747,
                    longitude = -97.071485,
                ),
                sponsor = Sponsor(logoUrl = ""),
            ),
        )
    }
}
