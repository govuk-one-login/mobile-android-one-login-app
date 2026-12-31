package uk.gov.onelogin

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.Intents.intending
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.espresso.intent.matcher.IntentMatchers.hasFlags
import androidx.test.filters.FlakyTest
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.hamcrest.CoreMatchers.allOf
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import uk.gov.onelogin.utils.FlakyTestRule

@HiltAndroidTest
class DeeplinkActivityTest {
    @get:Rule(order = 1)
    val flakyTestRule = FlakyTestRule()

    @get:Rule(order = 2)
    val hiltRule = HiltAndroidRule(this)

    private var scenario: ActivityScenario<DeeplinkActivity>? = null

    @Before
    fun setup() {
        Intents.init()
        hiltRule.inject()
        // Mock the intending intent so the expected assertion checks agaiants a mock instead of the actual instance of the MainActivity
        intending(hasComponent(MainActivity::class.java.name))
            .respondWith(Instrumentation.ActivityResult(Activity.RESULT_CANCELED, null))
    }

    @After
    fun tearDown() {
        scenario?.close()
        Intents.release()
    }

    @Test
    @FlakyTest
    fun verifyNavToMainActivity() {
        scenario = ActivityScenario.launch(DeeplinkActivity::class.java)

        intended(
            allOf(
                hasComponent(MainActivity::class.java.name),
                hasFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            ),
        )
    }
}
