package com.sixflags.kmp.core.data.delegates

import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import kotlin.reflect.KProperty

/**
 * Delegate class to get/set boolean preferences on the devices preferences.
 * Can be used like the following:
 *
 * ```
 *     var mySetting: Boolean by BooleanPreferenceDelegate(settings, "MY_SETTING")
 * ```
 */
class BooleanPreferenceDelegate(
    private val settings: Settings,
    private val key: String,
    private val defaultValue: Boolean = false,
) {
    operator fun setValue(parent: Any, property: KProperty<*>, value: Boolean) {
        settings[key] = value
    }

    operator fun getValue(parent: Any, property: KProperty<*>): Boolean = settings.getBoolean(key, defaultValue)
}
