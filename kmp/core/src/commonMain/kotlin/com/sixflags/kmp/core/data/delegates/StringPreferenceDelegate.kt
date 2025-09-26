package com.sixflags.kmp.core.data.delegates

import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import kotlin.reflect.KProperty

/**
 * Delegate class to get/set string preferences on the devices preferences.
 * Can be used like the following:
 *
 * ```
 *     var mySetting: String? by StringPreferenceDelegate(settings, "MY_SETTING")
 * ```
 */
class StringPreferenceDelegate(
    private val settings: Settings,
    private val key: String,
) {
    operator fun setValue(parent: Any, property: KProperty<*>, value: String?) {
        settings[key] = value
    }

    operator fun getValue(parent: Any, property: KProperty<*>): String? = settings.getStringOrNull(key)
}
