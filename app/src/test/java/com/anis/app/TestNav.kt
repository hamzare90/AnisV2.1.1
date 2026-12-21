package com.anis.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.rules.ActivityScenarioRule

/**
 * Getting to a screen the way a user does, for tests that care about the screen and not the route.
 * The four destinations are Home, Quran, Adhkar and More, so anything else is either a card on Home
 * or a row inside More.
 */
fun <A : ComponentActivity> AndroidComposeTestRule<out ActivityScenarioRule<A>, A>.waitForTag(tag: String) {
    waitUntil(10_000) { onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
}

/** Prayer times from Home: the hero when a location is saved, the prompt when it is not. */
fun <A : ComponentActivity> AndroidComposeTestRule<out ActivityScenarioRule<A>, A>.openPrayerFromHome() {
    onNodeWithTag("nav_home").performClick()
    waitForTag("home_root")
    val hero = onAllNodesWithTag("home_hero").fetchSemanticsNodes().isNotEmpty()
    onNodeWithTag(if (hero) "home_hero" else "home_set_location").performScrollTo().performClick()
    waitForTag("prayer_root")
}

/** Listening from the continue card on Home. */
fun <A : ComponentActivity> AndroidComposeTestRule<out ActivityScenarioRule<A>, A>.openListeningFromHome() {
    onNodeWithTag("nav_home").performClick()
    waitForTag("home_root")
    onNodeWithTag("home_continue_play").performScrollTo().performClick()
    waitForTag("listen_root")
}

/** A destination that lives inside More, opened the way a user opens it. */
fun <A : ComponentActivity> AndroidComposeTestRule<out ActivityScenarioRule<A>, A>.openFromMore(rowTag: String, rootTag: String) {
    onNodeWithTag("nav_more").performClick()
    waitForTag("more_root")
    onNodeWithTag(rowTag).performScrollTo().performClick()
    waitForTag(rootTag)
}
