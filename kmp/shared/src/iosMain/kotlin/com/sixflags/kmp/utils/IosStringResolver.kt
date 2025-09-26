package com.sixflags.kmp.utils

import com.sixflags.kmp.core.utils.StringResolver
import platform.Foundation.NSBundle
import platform.Foundation.NSString
import platform.Foundation.stringWithFormat

object IosStringResolver : StringResolver {

    override fun resolve(id: String): String {
        return localizedStringForKey(id)
    }

    override fun resolve(id: String, args: Array<Any>): String {
        val string = localizedStringForKey(id)
        return format(string, *args)
    }

    /**
     * Takes the input [rawString] and [args] and replaces any argument placeholders in the [rawString]
     * with the associated argument from [args].
     */
    private fun format(rawString: String, vararg args: Any?): String {
        var formattedString = rawString
        val allArgPlaceholders = ARG_REGEX.findAll(rawString).map {
            it.groupValues.first()
        }.toList()
        for (i in 0 until args.count()) {
            val argPlaceholder = allArgPlaceholders.getOrNull(i)
            if (argPlaceholder != null) {
                when (val arg = args[i]) {
                    is Double -> {
                        val argumentValue = NSString.stringWithFormat(ARG_FLOAT, arg)
                        formattedString = formattedString.replaceFirst(argPlaceholder, argumentValue)
                    }

                    is Float -> {
                        val argumentValue = NSString.stringWithFormat(ARG_FLOAT, arg.toFloat())
                        formattedString = formattedString.replaceFirst(argPlaceholder, argumentValue)
                    }

                    is Int -> {
                        val argumentValue = arg.toString()
                        formattedString = formattedString.replaceFirst(argPlaceholder, argumentValue)
                    }

                    else -> {
                        val argumentValue = NSString.stringWithFormat(ARG_OBJECT, arg)
                        formattedString = formattedString.replaceFirst(argPlaceholder, argumentValue)
                    }
                }
            }
        }
        return formattedString
    }

    private fun localizedStringForKey(key: String) = NSBundle.mainBundle().localizedStringForKey(key, null, null)
}

private val ARG_REGEX = """%([a-z]|\d\$[a-z])""".toRegex()
private const val ARG_FLOAT = "%f"
private const val ARG_INT = "%d"
private const val ARG_OBJECT = "%@"
