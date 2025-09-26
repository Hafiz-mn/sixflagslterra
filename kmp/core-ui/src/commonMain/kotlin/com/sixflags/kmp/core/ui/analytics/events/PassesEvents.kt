package com.sixflags.kmp.core.ui.analytics.events

import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.ui.analytics.AnalyticsProvider
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.ID
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.ORIGIN
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.VALUE_FALSE
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.VALUE_TRUE
import com.sixflags.kmp.core.ui.analytics.events.PassesKeys.BUY_PASSES_INTENT
import com.sixflags.kmp.core.ui.analytics.events.PassesKeys.BUY_PASS_CHECKOUT
import com.sixflags.kmp.core.ui.analytics.events.PassesKeys.INPUT_METHOD
import com.sixflags.kmp.core.ui.analytics.events.PassesKeys.MY_PASSED_VIEWED
import com.sixflags.kmp.core.ui.analytics.events.PassesKeys.OUTCOME
import com.sixflags.kmp.core.ui.analytics.events.PassesKeys.PASSES
import com.sixflags.kmp.core.ui.analytics.events.PassesKeys.PASS_BENEFITS_VIEWED
import com.sixflags.kmp.core.ui.analytics.events.PassesKeys.PASS_COUNT
import com.sixflags.kmp.core.ui.analytics.events.PassesKeys.UPLOAD_PASS_COMPLETED
import com.sixflags.kmp.core.ui.analytics.events.PassesKeys.UPLOAD_PASS_STARTED
import com.sixflags.kmp.core.ui.analytics.events.model.ParkSchema.PARK_ID
import com.sixflags.kmp.core.ui.analytics.events.model.ParkSchema.PARK_NAME
import com.sixflags.kmp.core.ui.analytics.events.model.PassSchema.PASS_TYPE

sealed class PassesEvents {

    data class BuyPassesIntent(
        val origin: String,
        val parkId: String? = null,
        val parkName: String? = null,
    ) : AnalyticsEvent {
        override val key = BUY_PASSES_INTENT

        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            ORIGIN to origin,
        ).also {
            if (parkId != null && parkName != null) {
                PARK_ID to parkId
                PARK_NAME to parkName
            }
        }
    }

    data class BuyPassCheckout(
        val parkId: String,
        val parkName: String,
        val passType: String,
    ) : AnalyticsEvent {
        override val key: String = BUY_PASS_CHECKOUT
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            PARK_ID to parkId,
            PARK_NAME to parkName,
            PASS_TYPE to passType,
        )
    }

    data class UploadPassStarted(val park: Park?) : AnalyticsEvent {
        override val key = UPLOAD_PASS_STARTED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
        ).also {
            if (park != null) {
                PARK_ID to park.id.toString()
                PARK_NAME to park.name
            }
        }
    }

    data class UploadPassCompleted(
        val inputMethod: String,
        val isSuccessful: Boolean,
    ) : AnalyticsEvent {
        override val key = UPLOAD_PASS_COMPLETED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            INPUT_METHOD to inputMethod,
            OUTCOME to if (isSuccessful) VALUE_TRUE else VALUE_FALSE,
        )
    }

    data class MyPassedViewed(
        val origin: String,
        val parkId: String? = null,
        val parkName: String? = null,
        val passCount: Int? = null,
        val passNames: List<String>? = null,
    ) : AnalyticsEvent {
        override val key = MY_PASSED_VIEWED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            ORIGIN to origin,
        ).also {
            if (parkId != null && parkName != null) {
                PARK_ID to parkId
                PARK_NAME to parkName
            }
            if (passCount != null) {
                PASS_COUNT to passCount.toString()
            }
            if (passNames != null) {
                PASSES to passNames.joinToString { ", " }
            }
        }
    }

    data class PassBenefitsViewed(
        val parkId: String,
        val parkName: String,
        val passType: String,
    ) : AnalyticsEvent {
        override val key = PASS_BENEFITS_VIEWED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            PARK_ID to parkId,
            PARK_NAME to parkName,
            PASS_TYPE to passType,
        )
    }
}

object PassesKeys {
    const val BUY_PASSES_INTENT = "buy_passes_intent"
    const val BUY_PASS_CHECKOUT = "buy_pass_checkout"
    const val UPLOAD_PASS_STARTED = "upload_pass_started"
    const val UPLOAD_PASS_COMPLETED = "upload_pass_completed"
    const val MY_PASSED_VIEWED = "my_passes_viewed"
    const val PASS_BENEFITS_VIEWED = "pass_benefits_viewed"

    const val INPUT_METHOD = "input_method"
    const val OUTCOME = "outcome"
    const val PASSES = "passes"
    const val PASS_COUNT = "pass_count"

    const val INPUT_METHOD_SCAN = "scan"
    const val INPUT_METHOD_TYPE = "type"
    const val INPUT_METHOD_LOOKUP = "lookup"

    const val ORIGIN_PARK = "park"
    const val ORIGIN_MY_PASSES = "my_passes"
    const val ORIGIN_PASSES_TAB = "passes_tab"
}
