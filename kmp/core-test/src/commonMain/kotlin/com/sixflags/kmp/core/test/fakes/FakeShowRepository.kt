package com.sixflags.kmp.core.test.fakes

import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.domain.model.Sponsor
import com.sixflags.kmp.core.domain.show.ShowRepository
import com.sixflags.kmp.core.domain.show.model.Show
import com.sixflags.kmp.core.domain.show.model.ShowPreview
import com.sixflags.kmp.core.domain.show.model.ShowType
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
class FakeShowRepository(
    override var isError: Boolean,
    private val hasEvents: Boolean = true,
    private val delayRequests: Boolean = false,
) : ShowRepository, FakeRepository {
    override suspend fun getShowsByStartTime(parkId: Int): RepositoryResult<List<ShowPreview>> {
        return repositoryResult { fakeShows }
    }

    override suspend fun getFeaturedShows(
        parkId: Int,
        maxLimit: Int,
    ): RepositoryResult<List<ShowPreview>> {
        if (delayRequests) delay(SAMPLE_REQUEST_DELAY)
        return if (hasEvents) {
            repositoryResult { fakeShows.filter { it.isFeatured }.take(maxLimit) }
        } else {
            repositoryResult { emptyList() }
        }
    }

    override suspend fun getShowById(showId: Int): RepositoryResult<Show> {
        if (delayRequests) delay(SAMPLE_REQUEST_DELAY)
        return repositoryResult { fakeShow }
    }

    companion object {
        val fakeShows = listOf(
            ShowPreview(
                id = 1,
                name = "Spring Break",
                description = "School's out for fun! Spend Spring Break at Six Flags Over Texas",
                isFeatured = true,
                locationInPark = "",
                portraitImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                landscapeImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                startTimes = listOf(DateTime(2023, 2, 22)),
                type = ShowType.SHOWS,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
            ),
            ShowPreview(
                id = 2,
                name = "Best of Texas",
                description = "Join us for the return of the Best of Texas festival!",
                isFeatured = true,
                locationInPark = "",
                portraitImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                landscapeImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                startTimes = listOf(DateTime(2023, 2, 22)),
                type = ShowType.ENTERTAINMENT,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
            ),
            ShowPreview(
                id = 3,
                name = "Lone Star Coasterthon",
                description = "",
                isFeatured = false,
                locationInPark = "",
                portraitImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                landscapeImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                startTimes = listOf(DateTime(2023, 2, 22)),
                type = ShowType.MEET_AND_GREET,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
            ),
            ShowPreview(
                id = 4,
                name = "Lone Star Coasterthon",
                description = null,
                isFeatured = false,
                locationInPark = "",
                portraitImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                landscapeImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                startTimes = listOf(),
                type = ShowType.UNKNOWN,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
            ),
        )

        val fakeShow = Show(
            id = 1,
            name = "Spring Break",
            description = "School's out for fun! Spend Spring Break at Six Flags Over Texas",
            longDescription = "School's out for fun! Spend Spring Break at Six Flags Over Texas",
            isFeatured = true,
            locationInPark = "",
            location = Location(0.0, 0.0),
            thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
            imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
            startTimes = listOf(DateTime(2023, 2, 22)),
            type = ShowType.SHOWS,
            sponsor = Sponsor(
                logoUrl = "",
            ),
        )
    }
}

private const val SAMPLE_REQUEST_DELAY = 100L
