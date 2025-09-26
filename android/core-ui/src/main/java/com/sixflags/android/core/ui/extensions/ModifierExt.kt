package com.sixflags.android.core.ui.extensions

import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.Dp

fun Modifier.clickable(onClick: (() -> Unit)?): Modifier {
    return if (onClick != null) {
        this.clickable(onClick = onClick, enabled = true)
    } else {
        this
    }
}

fun Modifier.tag(tag: String): Modifier = semantics { testTag = tag }

/**
 * A modifier that will add [padding] to the maxWidth of a composables measurement at the
 * time of measuring, in order to increase its maxWidth. This is useful if wanting to extend
 * the width of a single component in a column of items, where the parent column has a content
 * padding set.
 */
@Composable
fun Modifier.removeHorizontalPadding(padding: Dp) = this.layout { measurable, constraints ->
    val placeable = measurable.measure(
        // Resize the item's maxWidth by adding the contents start and
        // end padding to the current maxWidth.
        constraints.copy(
            maxWidth = constraints.maxWidth + padding.roundToPx(),
        ),
    )
    layout(placeable.width, placeable.height) {
        // Place this item in its original position.
        placeable.place(0, 0)
    }
}
