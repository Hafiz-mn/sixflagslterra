package com.sixflags.kmp.core.domain.show

import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.domain.show.model.Show
import com.sixflags.kmp.core.domain.show.model.ShowPreview

interface ShowRepository {

    suspend fun getShowsByStartTime(parkId: Int): RepositoryResult<List<ShowPreview>>

    suspend fun getFeaturedShows(parkId: Int, maxLimit: Int): RepositoryResult<List<ShowPreview>>

    suspend fun getShowById(showId: Int): RepositoryResult<Show>
}
