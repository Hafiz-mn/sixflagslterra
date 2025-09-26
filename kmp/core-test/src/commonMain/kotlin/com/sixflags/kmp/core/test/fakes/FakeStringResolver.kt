package com.sixflags.kmp.core.test.fakes

import com.sixflags.kmp.core.utils.StringResolver

internal class FakeStringResolver : StringResolver {

    override fun resolve(id: String): String {
        return id
    }

    override fun resolve(id: String, args: Array<Any>): String {
        return id
    }
}
