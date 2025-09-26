package com.sixflags.kmp.core.ui.presentation.ext

import androidx.fragment.app.Fragment
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.ui.presentation.core.ViewModelStore
import com.sixflags.kmp.core.ui.presentation.core.getOrCreate

/**
 * A handy utility function to provide an instance of a [SalientViewModel] that will survive any
 * application configuration changes. The [SalientViewModel] is stored in a [ViewModelStore] which
 * is scoped to the Fragments host Activity. If an instance of the [SalientViewModel] does not currently
 * exist, the [factory] lambda is invoked to construct an instance and caches this in
 * the [ViewModelStore].
 *
 * The [SalientViewModel] is destroyed and removed from the [ViewModelStore] when the Fragments
 * lifecycle is destroyed, NOT as a result of a configuration change.
 */
inline fun <reified VM : SalientViewModel<*, *>> Fragment.salientViewModel(
    noinline factory: () -> VM,
): Lazy<VM> {
    var cachedVM: VM? = null

    lifecycle.addObserver(
        object : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) {
                super.onDestroy(owner)
                val hostActivity = this@salientViewModel.requireActivity()
                // If the activity is changing configurations, do not destroy the VM as we want to
                // persist this over configuration changes.
                if (!hostActivity.isChangingConfigurations) {
                    val vmStore = ViewModelStore.getInstance(hostActivity)
                    vmStore.destroyViewModel(VM::class.java)
                }
                lifecycle.removeObserver(this)
            }
        },
    )
    return object : Lazy<VM> {
        override val value: VM
            get() = cachedVM ?: run {
                val hostActivity = this@salientViewModel.requireActivity()
                val vmStore = ViewModelStore.getInstance(hostActivity)
                vmStore.getOrCreate(factory).also {
                    cachedVM = it
                }
            }

        override fun isInitialized(): Boolean = cachedVM != null
    }
}
