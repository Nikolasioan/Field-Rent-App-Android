package com.sportspot.app.e2e

import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.rules.ActivityScenarioRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.sportspot.app.MainActivity
import com.sportspot.app.R
import com.sportspot.app.core.session.TokenStore
import dagger.hilt.android.testing.HiltAndroidRule
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.rules.TestName
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.robolectric.shadows.ShadowLooper
import java.io.File
import javax.inject.Inject

/**
 * Base for the end-to-end walkthroughs: launches the real [MainActivity] with the real view models,
 * repositories and network stack against a running backend, and saves a screenshot of every step
 * to `build/outputs/e2e/<device>/`.
 */
abstract class E2eTest(private val device: E2eDevice) {

    @get:Rule(order = 0)
    val hilt = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val compose: AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity> =
        createAndroidComposeRule<MainActivity>()

    private var step = 0

    @get:Rule(order = 3)
    val testName = TestName()

    /** Saves what was on screen when a step failed, next to the step screenshots. */
    @get:Rule(order = 2)
    val failureShot = object : TestWatcher() {
        override fun failed(e: Throwable?, description: Description?) {
            runCatching { shot("FAILED") }
        }
    }

    @Inject
    lateinit var tokenStore: TokenStore

    @Before
    fun setUp() {
        assumeTrue("Set E2E_API_URL to run the end-to-end tests", E2eConfig.enabled)
        hilt.inject()
    }

    /** The stored session outlives the test's process-wide DataStore, so every journey starts signed out. */
    @After
    fun tearDown() {
        if (E2eConfig.enabled) runBlocking { tokenStore.clear() }
    }

    protected fun str(@StringRes id: Int, vararg args: Any): String = compose.activity.getString(id, *args)

    protected fun plural(@PluralsRes id: Int, count: Int): String = compose.activity.resources.getQuantityString(id, count, count)

    /** Waits (real network) until [text] is on screen. */
    protected fun waitForText(text: String, substring: Boolean = false, timeoutMs: Long = 15_000) {
        compose.waitUntil(timeoutMs) {
            ShadowLooper.idleMainLooper()
            compose.onAllNodes(hasText(text, substring = substring), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
    }

    protected fun node(text: String, substring: Boolean = false): SemanticsNodeInteraction {
        scrollListTo(text, substring)
        waitForText(text, substring)
        return compose.onAllNodesWithText(text, substring = substring, useUnmergedTree = true).onFirst()
    }

    /** Lazy lists only compose what's visible: scroll the list on screen until [text] is in it, if there is one. */
    protected fun scrollListTo(text: String, substring: Boolean = false) {
        compose.waitForIdle()
        if (compose.onAllNodes(hasText(text, substring = substring), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()) return
        val lists = compose.onAllNodes(hasScrollToNodeAction())
        // Innermost lists first (they come later in the tree): a chip in a row that scrolls sideways is
        // found there, instead of the page scrolling away and taking the row with it.
        for (index in lists.fetchSemanticsNodes().indices.reversed()) {
            runCatching { lists[index].performScrollToNode(hasText(text, substring = substring)) }
            if (compose.onAllNodes(hasText(text, substring = substring), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()) break
        }
        compose.waitForIdle()
    }

    protected fun click(text: String, substring: Boolean = false) {
        node(text, substring).apply { runCatching { performScrollTo() } }.performClick()
        compose.waitForIdle()
    }

    /** Bottom bar tabs: on narrow screens only the selected tab shows its label; the others are named by their icon. */
    protected fun tab(@StringRes label: Int) {
        val name = str(label)
        val byText = hasText(name)
        val byIcon = hasContentDescription(name)
        compose.waitUntil(15_000) { compose.onAllNodes(byText or byIcon, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        if (compose.onAllNodes(byText, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()) click(name) else clickDescription(name)
    }

    protected val supportsTextDialogs: Boolean get() = device.textDialogs

    protected fun clickButton(text: String) {
        waitForText(text)
        compose.onAllNodes(hasText(text) and hasClickAction()).onLast().apply { runCatching { performScrollTo() } }.performClick()
        compose.waitForIdle()
    }

    /** Types into the text field labelled [label]. */
    protected fun type(label: String, text: String) {
        val matcher = hasSetTextAction() and hasText(label, substring = true)
        compose.waitUntil(15_000) { compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(matcher).onFirst().apply { runCatching { performScrollTo() } }.performTextReplacement(text)
        compose.waitForIdle()
    }

    protected fun clickDescription(description: String) {
        waitForDescription(description)
        compose.onAllNodesWithContentDescription(description).onFirst().performClick()
        compose.waitForIdle()
    }

    protected fun waitForDescription(description: String) {
        compose.waitUntil(15_000) { compose.onAllNodesWithContentDescription(description).fetchSemanticsNodes().isNotEmpty() }
    }

    protected fun back() {
        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }

    /** Signs in through the Profile tab with the e-mail form. */
    protected fun signIn(email: String) {
        tab(R.string.tab_profile)
        click(str(R.string.action_sign_in))
        type(str(R.string.field_email), email)
        type(str(R.string.field_password), E2eConfig.PASSWORD)
        shot("sign_in")
        clickButton(str(R.string.action_sign_in))
    }

    @OptIn(ExperimentalRoborazziApi::class)
    protected fun shot(name: String) {
        compose.waitForIdle()
        step++
        val file = File("build/outputs/e2e/${device.folder}/${testName.methodName}/%02d_%s.png".format(step, name))
        captureScreenRoboImage(file.path, RoborazziOptions())
    }
}
