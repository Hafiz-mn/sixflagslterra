package com.sixflags.kmp.core.ui.presentation.ext

import androidx.compose.runtime.Composable
import androidx.compose.runtime.RememberObserver
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelStoreOwner
import androidx.navigation.NavBackStackEntry
import co.touchlab.kermit.Logger
import com.sixflags.kmp.core.ui.presentation.core.LocalActivity
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.ui.presentation.core.ViewModelStore
import com.sixflags.kmp.core.ui.presentation.core.getOrCreate

/**
 * A handy utility function to provide an instance of a [SalientViewModel] to a composable, that
 * will survive any app configuration changes. The [SalientViewModel] is stored in a [ViewModelStore]
 * which is scoped to the [LocalActivity] provided at the root level composable. If an instance
 * of the [SalientViewModel] does not currently exist, the [factory] lambda is invoked to construct
 * an instance and caches this in the [ViewModelStore].
 *
 * The [SalientViewModel] is destroyed and removed from the [ViewModelStore] when the composable is
 * either Abandoned (IE. did not commit to the composition), or when it leaves the composition
 * NOT as a result of a configuration change.
 *
 * val viewModel: LoginViewModel by salientViewModel()
 */
@Suppress("ktlint:standard:max-line-length")
@Composable
inline fun <reified VM : SalientViewModel<*, *>> salientViewModel(
    viewModelStoreOwner: ViewModelStoreOwner,
    clazz: Class<VM> = VM::class.java,
    noinline factory: () -> VM,
): Lazy<VM> {
    val activity = LocalActivity.current
    val vmStore = remember(clazz) { ViewModelStore.getInstance(viewModelStoreOwner) }
    var viewModel: VM? by remember(clazz) { mutableStateOf(null) }

    // Using a RememberObserver rather than a DisposableEffect so that we can handle the rare case
    // of when a composable enters the composition, but does not commit. In this case, the onAbandoned()
    // callback is invoked, allowing us to dispose of and remove the ViewModel.
    // https://developer.android.com/reference/kotlin/androidx/compose/runtime/RememberObserver
    remember(clazz) {
        object : RememberObserver {
            override fun onRemembered() {}

            override fun onAbandoned() {
                vmStore.destroyViewModel(clazz)
            }

            override fun onForgotten() {
                // Handles keeping the ViewModel instance around if the activity is just being
                // recreated, or if the components lifecycle has been destroyed
                val lifecycle = when (viewModelStoreOwner) {
                    is FragmentActivity -> viewModelStoreOwner.lifecycle
                    is Fragment -> viewModelStoreOwner.viewLifecycleOwner.lifecycle
                    is NavBackStackEntry -> viewModelStoreOwner.lifecycle
                    else -> throw IllegalStateException(
                        "The ViewModelStoreOwner provided is not currently supported by SalientViewModel. Current support types are " +
                            "[${FragmentActivity::class.qualifiedName}, ${Fragment::class.qualifiedName}, ${NavBackStackEntry::class.qualifiedName}]",
                    )
                }
                val name = viewModel!!::class.simpleName
                Logger.d("$name - onForgotten() - LifecycleState - ${lifecycle.currentState}")
                lifecycle.addObserver(
                    object : DefaultLifecycleObserver {
                        override fun onDestroy(owner: LifecycleOwner) {
                            super.onDestroy(owner)
                            Logger.d("$name - Owner.Lifecycle.onDestroy()")
                            if (!activity.isChangingConfigurations) {
                                vmStore.destroyViewModel(clazz)
                            }
                            lifecycle.removeObserver(this)
                        }
                    },
                )
            }
        }
    }
    return object : Lazy<VM> {
        override val value: VM
            get() = viewModel ?: vmStore.getOrCreate(factory).also { viewModel = it }

        override fun isInitialized(): Boolean = viewModel != null
    }
}
