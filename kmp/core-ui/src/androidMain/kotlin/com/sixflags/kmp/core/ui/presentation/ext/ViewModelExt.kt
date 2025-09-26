package com.sixflags.kmp.core.ui.presentation.ext

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModelStoreOwner
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import org.koin.androidx.compose.getKoin
import org.koin.core.parameter.parametersOf

@Composable
inline fun <reified VM : SalientViewModel<*, *>> ViewModelStoreOwner.salientViewModel(vararg args: Any): Lazy<VM> {
    val koinInstance = getKoin()
    return salientViewModel(viewModelStoreOwner = this) {
        koinInstance.get(
            parameters = { parametersOf(*args) },
        )
    }
}
