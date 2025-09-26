package com.sixflags.android.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale.Companion.Fit
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.core.UiConstants.ADD_TO_WALLET_ASPECT_RATIO

@Composable
fun GoogleWalletButton(
    modifier: Modifier = Modifier,
) {
    Image(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(ADD_TO_WALLET_ASPECT_RATIO),
        painter = painterResource(id = R.drawable.btn_save_to_pay),
        contentDescription = null,
        contentScale = Fit,
    )
}

@Preview
@Composable
private fun GoogleWalletButton_Preview() {
    GoogleWalletButton(modifier = Modifier)
}
