package com.sixflags.android.core.ui.share

import android.content.Intent

class ShareHelper {

    fun createShareIntent(shareUrl: String): Intent {
        val sendIntent: Intent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareUrl)
        }
        return Intent.createChooser(sendIntent, null)
    }
}
