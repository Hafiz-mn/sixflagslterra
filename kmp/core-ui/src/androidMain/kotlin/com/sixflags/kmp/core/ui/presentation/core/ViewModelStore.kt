package com.sixflags.kmp.core.ui.presentation.core

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.get
import androidx.lifecycle.ViewModel as AACViewModel

private const val DEFAULT_KEY = "com.sixflags"

class ViewModelStore internal constructor() : AACViewModel() {

    private val viewModelMap: HashMap<String, SalientViewModel<*, *>> = hashMapOf()

    fun <VM : SalientViewModel<*, *>> getOrCreate(
        clazz: Class<VM>,
        factory: () -> VM,
    ): VM {
        val key = "$DEFAULT_KEY:${clazz.simpleName}"
        val cachedVm = viewModelMap[key]
        return if (cachedVm != null) {
            @Suppress("UNCHECKED_CAST")
            cachedVm as VM
        } else {
            factory().also { viewModel ->
                viewModelMap[key] = viewModel
            }
        }
    }

    fun destroyViewModel(
        clazz: Class<*>,
    ) {
        val key = "$DEFAULT_KEY:${clazz.simpleName}"
        val cachedVm = viewModelMap[key]
        if (cachedVm != null) {
            cachedVm.onCleared()
            viewModelMap.remove(key)
        }
    }

    companion object {
        fun getInstance(viewModelStoreOwner: ViewModelStoreOwner): ViewModelStore {
            return ViewModelProvider(
                owner = viewModelStoreOwner,
                factory = object : ViewModelProvider.Factory {
                    override fun <T : AACViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return ViewModelStore() as T
                    }
                },
            ).get()
        }
    }
}

inline fun <reified VM : SalientViewModel<*, *>> ViewModelStore.getOrCreate(noinline factory: () -> VM): VM {
    return getOrCreate(VM::class.java, factory)
}
