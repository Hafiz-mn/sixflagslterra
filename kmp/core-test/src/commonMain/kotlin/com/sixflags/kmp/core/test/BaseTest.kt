package com.sixflags.kmp.core.test

import com.sixflags.kmp.core.utils.DispatcherProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.koin.test.KoinTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest

@OptIn(ExperimentalCoroutinesApi::class)
abstract class BaseTest<T> : KoinTest {

    private val scope = TestScope()
    private val testDispatcher = StandardTestDispatcher(scope.testScheduler)
    protected val dispatcherProvider: DispatcherProvider = object : DispatcherProvider {
        override fun main(): CoroutineDispatcher = testDispatcher
        override fun io(): CoroutineDispatcher = testDispatcher
    }

    // Set as a `var` because we may need to recreate the object under test between test cases
    abstract var underTest: T

    @BeforeTest
    fun setup() {
        injectTest(dispatcherProvider = dispatcherProvider)
    }

    @AfterTest
    fun cleanup() {
        endTest()
    }

    fun startTest(testBlock: suspend TestScope.() -> Unit) = scope.runTest(testBody = testBlock)
}
