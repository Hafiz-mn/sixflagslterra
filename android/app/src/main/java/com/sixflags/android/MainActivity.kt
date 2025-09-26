package com.sixflags.android

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import com.braintreepayments.api.DropInClient
import com.google.android.gms.pay.Pay
import com.google.firebase.dynamiclinks.ktx.dynamicLinks
import com.google.firebase.ktx.Firebase
import com.sixflags.android.core.ui.core.LocalNavigationScrollHandler
import com.sixflags.android.core.ui.core.NavigationScrollHandler
import com.sixflags.android.core.ui.payments.LocalDropInClient
import com.sixflags.android.core.ui.payments.PaymentTokenHandler
import com.sixflags.android.deeplinks.DeepLinkRouter.DeepLinkPath.LINK
import com.sixflags.android.deeplinks.model.DeepLink
import com.sixflags.android.deeplinks.model.DeepLinkType.APP_LINK
import com.sixflags.android.deeplinks.model.DeepLinkType.WEB_LINK
import com.sixflags.android.extensions.isPlayServicesEnabled
import com.sixflags.android.extensions.sanitiseUrl
import com.sixflags.android.passes.utils.GoogleWalletClient
import com.sixflags.android.passes.utils.LocalGoogleWalletClient
import com.sixflags.android.presentation.MainApp
import com.sixflags.android.service.SixflagsMessagingService.Companion.FOOD_ORDER_DEEPLINK
import com.sixflags.android.service.SixflagsMessagingService.Companion.NOTIFICATION_URL
import com.sixflags.kmp.core.ui.presentation.AndroidSavedStateWrapper
import com.sixflags.kmp.core.ui.presentation.app.AppViewModel
import com.sixflags.kmp.core.ui.presentation.core.LocalActivity
import com.sixflags.kmp.core.ui.presentation.ext.salientViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.koin.android.ext.android.get
import java.util.UUID

@Immutable
class AndroidAppViewModel(val savedStateHandle: SavedStateHandle) : ViewModel()

@OptIn(ExperimentalComposeUiApi::class)
class MainActivity : FragmentActivity() {

    private val deepLinkFlow = MutableStateFlow<DeepLink?>(null)
    private val androidAppViewModel: AndroidAppViewModel by viewModels()

    @OptIn(ExperimentalFoundationApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val dropInClient = buildDropInClient()
        val navScrollHandler = NavigationScrollHandler(lifecycleScope)
        val googleWalletClient = GoogleWalletClient(Pay.getClient(this))
        setContent {
            CompositionLocalProvider(
                LocalActivity provides this,
                LocalDropInClient provides dropInClient,
                LocalOverscrollConfiguration provides null,
                LocalNavigationScrollHandler provides navScrollHandler,
                LocalGoogleWalletClient provides googleWalletClient,
            ) {
                val deeplink by deepLinkFlow.collectAsState()
                val viewModel: AppViewModel by salientViewModel(
                    AndroidSavedStateWrapper(androidAppViewModel.savedStateHandle),
                )
                LaunchedEffect(intent) {
                    intent?.parseIncomingDeepLink()
                }
                MainApp(
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                    viewModel = viewModel,
                    deeplink = deeplink,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.parseIncomingDeepLink()
    }

    private fun Intent.parseIncomingDeepLink() {
        lifecycleScope.launch {
            val notificationUrl = extras?.getString(NOTIFICATION_URL)
            val foodOrderDeepLink = extras?.getString(FOOD_ORDER_DEEPLINK)

            val deepLink = when {
                notificationUrl != null -> DeepLink(
                    id = UUID.randomUUID().toString(),
                    type = WEB_LINK,
                    url = notificationUrl.sanitiseUrl(),
                )

                foodOrderDeepLink != null -> DeepLink(
                    id = UUID.randomUUID().toString(),
                    type = APP_LINK,
                    url = foodOrderDeepLink,
                )

                isPlayServicesEnabled() -> {
                    val incomingDeepLink = Firebase.dynamicLinks
                        .getDynamicLink(this@parseIncomingDeepLink)
                        .await()
                        ?.link
                    // An incoming deep link can be a shortened URL created on Firebase or a full length
                    // URL. In the case of a full length URL, we only care out the `link` query param in
                    // the URL. If this `link` parameter isn't present, we consume the URL as is.
                    if (incomingDeepLink?.queryParameterNames?.contains(LINK) == true) {
                        DeepLink(
                            id = UUID.randomUUID().toString(),
                            type = APP_LINK,
                            url = incomingDeepLink.getQueryParameter(LINK),
                        )
                    } else {
                        DeepLink(
                            id = UUID.randomUUID().toString(),
                            type = APP_LINK,
                            url = incomingDeepLink?.toString() ?: dataString,
                        )
                    }
                }

                else -> null
            }
            deepLinkFlow.emit(deepLink)
        }
    }

    /**
     * The [DropInClient] needs to be created in or before the Activity [onCreate] method as per
     * https://github.com/braintree/braintree-android-drop-in/issues/343#issuecomment-1143814815.
     * Therefore we generate it in the [onCreate] and provide it to the required composable as
     * a CompositionLocal object.
     */
    private fun buildDropInClient(): DropInClient {
        val tokenProvider = get<PaymentTokenHandler>()
        return DropInClient(this, tokenProvider)
    }
}
