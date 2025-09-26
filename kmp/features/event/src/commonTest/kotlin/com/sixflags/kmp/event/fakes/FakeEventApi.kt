package com.sixflags.kmp.event.fakes

import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.core.api.data.api.core.model.LocationApiModel
import com.sixflags.kmp.core.api.data.api.core.model.SponsorApiModel
import com.sixflags.kmp.core.test.FakeApi
import com.sixflags.kmp.event.data.api.EventApi
import com.sixflags.kmp.event.data.api.model.EventDateApiModel
import com.sixflags.kmp.event.data.api.model.EventPreviewApiModel
import com.sixflags.kmp.event.data.api.model.EventsApiModel

@Suppress("ktlint:standard:max-line-length")
internal class FakeEventApi(
    override val isError: Boolean,
) : FakeApi, EventApi {
    override suspend fun fetchEvents(parkId: Int): ApiResult<EventsApiModel> {
        return apiResult { EventsApiModel(fakeEvents) }
    }

    override suspend fun fetchEventById(eventId: Int): ApiResult<EventPreviewApiModel> {
        return apiResult { fakeEvents.first() }
    }

    companion object {
        val fakeEvents = listOf(
            EventPreviewApiModel(
                id = 1,
                name = "Spring Break",
                description = "School's out for fun! Spend Spring Break at Six Flags Over Texas",
                isFeatured = true,
                location = LocationApiModel(32.754985, -97.070369),
                thumbnailUrl = "",
                dates = listOf(
                    EventDateApiModel(
                        startTime = "2023-09-01T10:00:00",
                        endTime = "2023-10-30T21:00:00",
                    ),
                ),
                eventUrl = "https://www.sixflags.com/discoverykingdom/events/grad-nite",
                portraitImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                sponsor = SponsorApiModel(
                    id = 1,
                    name = "Coca Cola",
                    logo = "https://staging-static.6flags.com/wp-content/uploads/coca-cola.png",
                ),
            ),
            EventPreviewApiModel(
                id = 2,
                name = "Best of Texas",
                description = "Join us for the return of the Best of Texas festival!",
                isFeatured = true,
                location = LocationApiModel(39.754985, -47.070369),
                thumbnailUrl = "",
                dates = listOf(
                    EventDateApiModel(
                        startTime = "2023-09-01T10:00:00",
                        endTime = "2023-10-30T21:00:00",
                    ),
                ),
                eventUrl = null,
                portraitImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                sponsor = SponsorApiModel(
                    id = 1,
                    name = "Coca Cola",
                    logo = "https://staging-static.6flags.com/wp-content/uploads/coca-cola.png",
                ),
            ),
            EventPreviewApiModel(
                id = 3,
                name = "Lone Star Coasterthon",
                description = "",
                isFeatured = false,
                location = null,
                thumbnailUrl = "",
                dates = listOf(
                    EventDateApiModel(
                        startTime = "2023-09-01T10:00:00",
                        endTime = "2023-10-30T21:00:00",
                    ),
                ),
                eventUrl = null,
                portraitImageUrl = null,
                squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                sponsor = SponsorApiModel(
                    id = 1,
                    name = "Coca Cola",
                    logo = "https://staging-static.6flags.com/wp-content/uploads/coca-cola.png",
                ),
            ),
            EventPreviewApiModel(
                id = 4,
                name = "Lone Star Coasterthon",
                description = null,
                isFeatured = false,
                location = LocationApiModel(38.515001, -90.675783),
                thumbnailUrl = "",
                dates = emptyList(),
                eventUrl = null,
                portraitImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                squareImageUrl = null,
                sponsor = null,
            ),
        )
    }
}
