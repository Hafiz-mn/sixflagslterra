package com.sixflags.android.core.ui.payments

import androidx.compose.runtime.staticCompositionLocalOf
import com.braintreepayments.api.DropInClient

val LocalDropInClient = staticCompositionLocalOf<DropInClient> {
    error(
        "DropInClient has not been provided. Ensure this is provided as a " +
            "CompositionLocal object at the root composable",
    )
}
