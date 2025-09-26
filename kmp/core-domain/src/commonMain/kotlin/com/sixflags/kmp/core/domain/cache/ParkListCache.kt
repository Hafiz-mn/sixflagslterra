package com.sixflags.kmp.core.domain.cache

import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.utils.DateTimeProvider

class ParkListCache(
    private val dateTimeProvider: DateTimeProvider,
) : InMemoryCache<List<Park>> {

    private var invalidateTimestamp: Long = 0L

    private var parks: List<Park>? = null

    override fun get(): List<Park>? = if (isValid()) parks else null

    override fun set(item: List<Park>) {
        invalidateTimestamp = dateTimeProvider.now().dateDayEnd.unixMillisLong
        this.parks = item
    }

    private fun isValid(): Boolean {
        return dateTimeProvider.now().unixMillisLong <= invalidateTimestamp
    }
}
