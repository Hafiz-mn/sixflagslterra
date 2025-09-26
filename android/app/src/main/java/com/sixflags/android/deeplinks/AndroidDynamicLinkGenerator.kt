package com.sixflags.android.deeplinks

import android.net.Uri
import com.google.firebase.dynamiclinks.ktx.androidParameters
import com.google.firebase.dynamiclinks.ktx.component1
import com.google.firebase.dynamiclinks.ktx.component2
import com.google.firebase.dynamiclinks.ktx.dynamicLink
import com.google.firebase.dynamiclinks.ktx.dynamicLinks
import com.google.firebase.dynamiclinks.ktx.iosParameters
import com.google.firebase.dynamiclinks.ktx.shortLinkAsync
import com.google.firebase.dynamiclinks.ktx.socialMetaTagParameters
import com.google.firebase.ktx.Firebase
import com.sixflags.kmp.core.ui.deeplinks.DynamicLinkGenerator
import com.sixflags.kmp.core.ui.deeplinks.DynamicLinkGenerator.Companion.DYNAMIC_LINK_DOMAIN
import com.sixflags.kmp.core.ui.deeplinks.DynamicLinkGenerator.Companion.SIX_FLAGS_HOME
import com.sixflags.kmp.core.ui.deeplinks.model.SocialMetaData
import com.sixflags.kmp.utils.PackageUtils.getAndroidPackageName
import com.sixflags.kmp.utils.PackageUtils.getIosAppStoreId
import com.sixflags.kmp.utils.PackageUtils.getIosBundleId

class AndroidDynamicLinkGenerator(private val hasGooglePlayServices: Boolean) :
    DynamicLinkGenerator {

    override fun generateShortLink(
        deepLink: String,
        linkMetaData: SocialMetaData,
        onGenerateSuccess: (String) -> Unit,
        onGenerateFailure: () -> Unit,
    ) {
        if (hasGooglePlayServices) {
            val dynamicLink = generateDynamicLink(deepLink, linkMetaData)
            Firebase.dynamicLinks.shortLinkAsync {
                link = Uri.parse(dynamicLink)
                domainUriPrefix = DYNAMIC_LINK_DOMAIN
            }.addOnSuccessListener { (shortLink, _) ->
                onGenerateSuccess(shortLink.toString())
            }.addOnFailureListener {
                onGenerateFailure()
            }
        } else {
            onGenerateFailure()
        }
    }

    private fun generateDynamicLink(deepLink: String, linkMetaData: SocialMetaData): String {
        val dynamicLink = Firebase.dynamicLinks.dynamicLink {
            link = Uri.parse(deepLink)
            domainUriPrefix = DYNAMIC_LINK_DOMAIN
            androidParameters(getAndroidPackageName()) {}
            iosParameters(getIosBundleId()) {
                appStoreId = getIosAppStoreId()
            }
            socialMetaTagParameters {
                title = linkMetaData.title
                description = linkMetaData.description
                imageUrl = Uri.parse(linkMetaData.thumbnailUrl)
            }
        }

        // The `ofl` param needs to be appended manually since the Firebase
        // SDK doesn't presently support adding it via the DSL.
        return dynamicLink.uri.toString() + "&ofl=$SIX_FLAGS_HOME"
    }
}
