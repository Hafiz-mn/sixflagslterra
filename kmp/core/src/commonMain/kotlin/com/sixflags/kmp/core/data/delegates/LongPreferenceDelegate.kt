package com.sixflags.kmp.core.data.delegates

import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import kotlin.reflect.KProperty

/**
 * Delegate class to get/set Long preferences on the devices preferences.
 * Can be used like the following:
 *
 * ```
 *     var timestamp: Long by LongPreferenceDelegate(settings, "TIMESTAMP")
 * ```
 */
class LongPreferenceDelegate(
    private val settings: Settings,
    private val key: String,
) {
    operator fun setValue(parent: Any, property: KProperty<*>, value: Long) {
        settings[key] = value
    }

    operator fun getValue(parent: Any, property: KProperty<*>): Long = settings.getLong(key, 0L)
}
