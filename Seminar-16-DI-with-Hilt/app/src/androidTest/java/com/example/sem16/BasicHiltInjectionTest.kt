package com.example.sem16

import com.example.sem16.domain.Logger
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class BasicHiltInjectionTest {
    @get:Rule val hiltRule = HiltAndroidRule(this)
    @Inject lateinit var logger: Logger

    @Test fun hiltCanInjectLogger() {
        hiltRule.inject()
        assertNotNull(logger)
    }
}
