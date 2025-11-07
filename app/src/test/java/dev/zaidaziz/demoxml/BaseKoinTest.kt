package dev.zaidaziz.demoxml

import org.junit.After
import org.junit.Before
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.test.KoinTest

/**
 * Base test class that sets up Koin for unit tests.
 * All unit test classes should extend this to get Koin DI support in tests.
 */
abstract class BaseKoinTest : KoinTest {

    @Before
    open fun setup() {
        startKoin {
            modules(testModule)
        }
    }

    @After
    open fun tearDown() {
        stopKoin()
    }
}
