package com.sixflags.kmp.core.test.fakes

import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.domain.event.EventRepository
import com.sixflags.kmp.core.domain.event.model.EventDate
import com.sixflags.kmp.core.domain.event.model.EventPreview
import com.sixflags.kmp.core.domain.model.Sponsor
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.test.FakeRepository
import com.soywiz.klock.DateTime
import kotlinx.coroutines.delay

/**
 * @param delayRequests if true, will add a 100 millisecond delay before returning the result in order
 *                      to replicate production code environment with an API request time. This helps
 *                      to test accurate production state changes, as state changes that happen immediately
 *                      after each other are conflated.
 */
@Suppress("ktlint:standard:max-line-length")
class FakeEventRepository(
    override var isError: Boolean,
    private val hasEvents: Boolean = true,
    private val delayRequests: Boolean = false,
) : EventRepository, FakeRepository {

    override suspend fun getEvents(parkId: Int): RepositoryResult<List<EventPreview>> {
        return repositoryResult { fakeEvents }
    }

    override suspend fun getFeaturedEvents(
        parkId: Int,
        maxLimit: Int,
    ): RepositoryResult<List<EventPreview>> {
        if (delayRequests) delay(SAMPLE_REQUEST_DELAY)
        return if (hasEvents) {
            repositoryResult { fakeEvents.filter { it.isFeatured }.take(maxLimit) }
        } else {
            repositoryResult { emptyList() }
        }
    }

    override suspend fun getEventById(eventId: Int): RepositoryResult<EventPreview> {
        if (delayRequests) delay(SAMPLE_REQUEST_DELAY)
        return repositoryResult { fakeEvents.first { it.id == eventId } }
    }

    companion object {
        val fakeEvents = listOf(
            EventPreview(
                id = 1,
                name = "Spring Break",
                description = "School's out for fun! Spend Spring Break at Six Flags Over Texas",
                isFeatured = true,
                location = Location(32.754985, -97.070369),
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                date = EventDate(
                    start = DateTime(2023, 2, 27),
                    end = DateTime(2023, 3, 7),
                ),
                eventUrl = "https://www.sixflags.com/discoverykingdom/events/grad-nite",
                isGamingHouse = true,
                sponsor = Sponsor(
                    logoUrl = "https://staging-static.6flags.com/wp-content/uploads/2020/08/partner_Coke.png",
                ),
            ),
            EventPreview(
                id = 2,
                name = "Best of Texas",
                description = "Join us for the return of the Best of Texas festival!",
                isFeatured = true,
                location = Location(39.754985, -47.070369),
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                date = EventDate(
                    start = DateTime(2023, 3, 10),
                    end = DateTime(2023, 4, 10),
                ),
                eventUrl = null,
                isGamingHouse = false,
                sponsor = Sponsor(
                    logoUrl = "https://staging-static.6flags.com/wp-content/uploads/2020/08/partner_Coke.png",
                ),
            ),
            EventPreview(
                id = 3,
                name = "Lone Star Coasterthon",
                description = "",
                isFeatured = false,
                location = Location(38.515001, -90.675783),
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                date = EventDate(
                    start = DateTime(2023, 2, 22),
                    end = DateTime(2023, 3, 23),
                ),
                eventUrl = null,
                isGamingHouse = false,
                sponsor = Sponsor(
                    logoUrl = "https://staging-static.6flags.com/wp-content/uploads/2020/08/partner_Coke.png",
                ),
            ),
            EventPreview(
                id = 4,
                name = "Lone Star Coasterthon",
                description = null,
                isFeatured = false,
                location = Location(38.515001, -90.675783),
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                date = null,
                eventUrl = null,
                isGamingHouse = false,
                sponsor = Sponsor(
                    logoUrl = "https://staging-static.6flags.com/wp-content/uploads/2020/08/partner_Coke.png",
                ),
            ),
        )
    }
}

private const val SAMPLE_REQUEST_DELAY = 100L
