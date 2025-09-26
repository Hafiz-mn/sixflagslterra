package com.sixflags.kmp.core.ui.analytics.events

import com.sixflags.kmp.core.ui.analytics.AnalyticsProvider
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.ID
import com.sixflags.kmp.core.ui.analytics.events.ShopKeys.SHOP_VIEWED
import com.sixflags.kmp.core.ui.analytics.events.model.ShopSchema

class ShopEvents {

    class ShopDetailsViewed(
        val shopId: String,
        val shopName: String,
    ) : AnalyticsEvent {
        override val key: String = SHOP_VIEWED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            ShopSchema.ID to shopId,
            ShopSchema.NAME to shopName,
        )
    }
}

private object ShopKeys {
    const val SHOP_VIEWED = "shop_viewed"
}
