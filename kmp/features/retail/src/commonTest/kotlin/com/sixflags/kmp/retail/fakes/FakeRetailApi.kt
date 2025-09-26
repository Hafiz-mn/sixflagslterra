package com.sixflags.kmp.retail.fakes

import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.core.api.data.api.core.model.ImageApiModel
import com.sixflags.kmp.core.api.data.api.core.model.LocationApiModel
import com.sixflags.kmp.core.api.data.api.core.model.SponsorApiModel
import com.sixflags.kmp.core.test.FakeApi
import com.sixflags.kmp.retail.data.api.RetailApi
import com.sixflags.kmp.retail.data.api.model.ShopApiModel
import com.sixflags.kmp.retail.data.api.model.ShopsApiModel

@Suppress("ktlint:standard:max-line-length")
internal class FakeRetailApi(
    override val isError: Boolean,
) : FakeApi, RetailApi {
    override suspend fun fetchShops(parkId: Int): ApiResult<ShopsApiModel> {
        return apiResult { fakeShops }
    }

    override suspend fun fetchShop(shopId: Int): ApiResult<ShopApiModel> {
        return apiResult { fakeShops.shops.first() }
    }

    companion object {
        val fakeShops = ShopsApiModel(
            shops = listOf(
                ShopApiModel(
                    id = 20097,
                    name = "Coaster Candy",
                    description = "Coaster Candy features a variety of packaged candies, including jumbo rainbow lollipops, sour gummies, rock candy, and an assortment of chocolates.",
                    isFeatured = true,
                    location = LocationApiModel(
                        latitude = 32.756476,
                        longitude = -97.069693,
                    ),
                    images = listOf(
                        ImageApiModel(
                            imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/w=1440,h=1533,fit=cover/wp-content/uploads/sfot_coaster-candy-nightfull_0495-scaled.jpg",
                            thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/w=1080,h=1152,fit=cover/wp-content/uploads/sfot_coaster-candy-nightfull_0495-scaled.jpg",
                        ),
                    ),
                    thumbnailUrl = "fakeThumbnailUrl",
                    sponsor = SponsorApiModel(
                        id = 1,
                        name = "Coca Cola",
                        logo = "https://staging-static.6flags.com/wp-content/uploads/coca-cola.png",
                    ),
                ),
                ShopApiModel(
                    id = 20133,
                    name = "Casa De Six Flags",
                    description = "A special shop for Six Flags souvenirs! Pick up the trendiest Six Flags merchandise, DC merchandise, and the hottest new Simply Southern Styles!",
                    isFeatured = false,
                    location = LocationApiModel(
                        latitude = 32.755500,
                        longitude = -97.070997,
                    ),
                    images = listOf(
                        ImageApiModel(
                            imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/w=1440,h=1533,fit=cover/wp-content/uploads/2020/06/people-with-hats_0.jpg",
                            thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/w=1080,h=1152,fit=cover/wp-content/uploads/2020/06/people-with-hats_0.jpg",
                        ),
                    ),
                    landscapeImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                    squareImageUrl = null,
                    sponsor = null,
                ),
                ShopApiModel(
                    id = 20157,
                    name = "Buffalo Trading Post",
                    description = "Hold up Pard’ner- this here shop has it all! Get the best Six Flags and Texas souvenirs- gemstone rocks, western inspired jewelry, plush, wood signs, cowboy hats and best western toys.",
                    isFeatured = false,
                    location = LocationApiModel(
                        latitude = 32.755747,
                        longitude = -97.071485,
                    ),
                    images = listOf(
                        ImageApiModel(
                            imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/w=1440,h=1533,fit=cover/wp-content/uploads/2020/06/people-with-hats_0.jpg",
                            thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/w=1080,h=1152,fit=cover/wp-content/uploads/2020/06/people-with-hats_0.jpg",
                        ),
                    ),
                    landscapeImageUrl = null,
                    squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                    sponsor = null,
                ),
                ShopApiModel(
                    id = 20153,
                    name = "Buffalo Trading Post 2",
                    description = "Hold up Pard’ner- this here shop has it all! Get the best Six Flags and Texas souvenirs- gemstone rocks, western inspired jewelry, plush, wood signs, cowboy hats and best western toys.",
                    isFeatured = false,
                    location = LocationApiModel(
                        latitude = 32.755747,
                        longitude = -97.071485,
                    ),
                    images = listOf(
                        ImageApiModel(
                            imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/w=1440,h=1533,fit=cover/wp-content/uploads/sfot_coaster-candy-nightfull_0495-scaled.jpg",
                            thumbnailUrl = null,
                        ),
                    ),
                    sponsor = SponsorApiModel(
                        id = 1,
                        name = "Coca Cola",
                        logo = "https://staging-static.6flags.com/wp-content/uploads/coca-cola.png",
                    ),
                ),
                ShopApiModel(
                    id = 20152,
                    name = "Trading Post",
                    description = "Hold up Pard’ner- this here shop has it all! Get the best Six Flags and Texas souvenirs- gemstone rocks, western inspired jewelry, plush, wood signs, cowboy hats and best western toys.",
                    isFeatured = false,
                    location = LocationApiModel(
                        latitude = 32.755747,
                        longitude = -97.071485,
                    ),
                    images = listOf(
                        ImageApiModel(
                            imageUrl = null,
                            thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/w=1080,h=1152,fit=cover/wp-content/uploads/2020/06/people-with-hats_0.jpg",
                        ),
                    ),
                    sponsor = SponsorApiModel(
                        id = 1,
                        name = "Coca Cola",
                        logo = "https://staging-static.6flags.com/wp-content/uploads/coca-cola.png",
                    ),
                ),
            ),
        )
    }
}
