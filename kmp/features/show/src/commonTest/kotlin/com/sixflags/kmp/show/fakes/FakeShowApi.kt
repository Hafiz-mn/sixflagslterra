package com.sixflags.kmp.show.fakes

import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.core.api.data.api.core.model.ImageApiModel
import com.sixflags.kmp.core.api.data.api.core.model.OptionalLocationApiModel
import com.sixflags.kmp.core.api.data.api.core.model.SponsorApiModel
import com.sixflags.kmp.core.test.FakeApi
import com.sixflags.kmp.show.data.api.ShowApi
import com.sixflags.kmp.show.data.api.model.ShowApiModel
import com.sixflags.kmp.show.data.api.model.ShowPreviewApiModel
import com.sixflags.kmp.show.data.api.model.ShowTypeApiModel
import com.sixflags.kmp.show.data.api.model.ShowsApiModel
@Suppress("ktlint:standard:max-line-length")
internal class FakeShowApi(
    override val isError: Boolean,
) : FakeApi, ShowApi {
    override suspend fun fetchShows(parkId: Int): ApiResult<ShowsApiModel> {
        return apiResult { ShowsApiModel(fakeShows) }
    }

    override suspend fun fetchShowById(showId: Int): ApiResult<ShowApiModel> {
        return apiResult { fakeShow1 }
    }

    companion object {
        val fakeShows = listOf(
            ShowPreviewApiModel(
                id = 1,
                name = "Spring Break",
                description = "School's out for fun! Spend Spring Break at Six Flags Over Texas",
                isFeatured = true,
                locationInPark = "",
                images = listOf(
                    ImageApiModel(
                        imageUrl = "",
                    ),
                ),
                startTimes = listOf("2023-09-01T10:00:00"),
                showType = listOf(ShowTypeApiModel.SHOWS),
                portraitImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                landscapeImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                sponsor = SponsorApiModel(
                    id = 1,
                    name = "Coca Cola",
                    logo = "https://staging-static.6flags.com/wp-content/uploads/coca-cola.png",
                ),
            ),
            ShowPreviewApiModel(
                id = 2,
                name = "Best of Texas",
                description = "Join us for the return of the Best of Texas festival!",
                isFeatured = true,
                locationInPark = "",
                images = listOf(
                    ImageApiModel(
                        imageUrl = "",
                    ),
                ),
                startTimes = listOf("2023-09-01T10:00:00"),
                showType = listOf(ShowTypeApiModel.ENTERTAINMENT),
                portraitImageUrl = null,
                landscapeImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                sponsor = SponsorApiModel(
                    id = 1,
                    name = "Coca Cola",
                    logo = "https://staging-static.6flags.com/wp-content/uploads/coca-cola.png",
                ),
            ),
            ShowPreviewApiModel(
                id = 3,
                name = "Lone Star Coasterthon",
                description = "",
                isFeatured = false,
                locationInPark = "",
                images = listOf(
                    ImageApiModel(
                        imageUrl = "",
                    ),
                ),
                startTimes = listOf("2023-09-01T10:00:00"),
                showType = listOf(ShowTypeApiModel.MEET_AND_GREET),
                portraitImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                landscapeImageUrl = null,
                squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                sponsor = SponsorApiModel(
                    id = 1,
                    name = "Coca Cola",
                    logo = "https://staging-static.6flags.com/wp-content/uploads/coca-cola.png",
                ),
            ),
            ShowPreviewApiModel(
                id = 4,
                name = "Lone Star Coasterthon",
                description = null,
                isFeatured = false,
                locationInPark = "",
                images = listOf(),
                startTimes = listOf(),
                showType = listOf(),
                portraitImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                landscapeImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                squareImageUrl = null,
                sponsor = null,
            ),
            ShowPreviewApiModel(
                id = 5,
                name = "Lone Star Coasterthon",
                description = null,
                isFeatured = false,
                locationInPark = "",
                images = listOf(),
                startTimes = listOf(),
                showType = listOf(),
                sponsor = null,
            ),
        )

        val fakeShow1 = ShowApiModel(
            id = 1,
            name = "Spring Break",
            description = "School's out for fun! Spend Spring Break at Six Flags Over Texas",
            longDescription = "School's out for fun! Spend Spring Break at Six Flags Over Texas",
            isFeatured = true,
            thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
            locationInPark = "",
            location = OptionalLocationApiModel(
                latitude = 0.0,
                longitude = 0.0,
            ),
            images = listOf(
                ImageApiModel(
                    imageUrl = "",
                ),
            ),
            startTimes = listOf("2023-09-01T10:00:00"),
            showType = listOf(ShowTypeApiModel.SHOWS),
            sponsor = SponsorApiModel(
                id = 1,
                name = "Coca Cola",
                logo = "https://staging-static.6flags.com/wp-content/uploads/coca-cola.png",
            ),
        )

        val fakeShow2 = ShowApiModel(
            id = 2,
            name = "Summer Break",
            description = "School's out for fun! Spend Spring Break at Six Flags Over Texas",
            longDescription = "School's out for fun! Spend Spring Break at Six Flags Over Texas",
            isFeatured = true,
            thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
            locationInPark = "",
            location = OptionalLocationApiModel(
                latitude = 0.0,
                longitude = 0.0,
            ),
            images = listOf(
                ImageApiModel(
                    imageUrl = "",
                ),
            ),
            startTimes = listOf("2023-09-01T10:00:00"),
            showType = listOf(ShowTypeApiModel.SHOWS),
            portraitImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
            landscapeImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
            squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
            sponsor = SponsorApiModel(
                id = 1,
                name = "Coca Cola",
                logo = "https://staging-static.6flags.com/wp-content/uploads/coca-cola.png",
            ),
        )

        val fakeShow3 = ShowApiModel(
            id = 3,
            name = "Winter Break",
            description = "School's out for fun! Spend Spring Break at Six Flags Over Texas",
            longDescription = "School's out for fun! Spend Spring Break at Six Flags Over Texas",
            isFeatured = true,
            thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
            locationInPark = "",
            location = OptionalLocationApiModel(
                latitude = 0.0,
                longitude = 0.0,
            ),
            images = listOf(
                ImageApiModel(
                    imageUrl = "",
                ),
            ),
            startTimes = listOf("2023-09-01T10:00:00"),
            showType = listOf(ShowTypeApiModel.SHOWS),
            portraitImageUrl = null,
            landscapeImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
            squareImageUrl = null,
            sponsor = null,
        )
    }
}
