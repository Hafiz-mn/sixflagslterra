package com.sixflags.kmp.core.domain.cache

interface InMemoryCache<T> {

    fun get(): T?

    fun set(item: T)
}
