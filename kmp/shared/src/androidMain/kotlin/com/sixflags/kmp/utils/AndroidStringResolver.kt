package com.sixflags.kmp.utils

import android.content.Context
import com.sixflags.kmp.core.utils.StringResolver

internal class AndroidStringResolver(
    private val context: Context,
) : StringResolver {

    override fun resolve(id: String): String {
        return context.resources.run {
            getString(getIdentifier(id, "string", context.packageName))
        }
    }

    override fun resolve(id: String, args: Array<Any>): String {
        return context.resources.run {
            getString(getIdentifier(id, "string", context.packageName), *args)
        }
    }
}
