package com.mohamedmbg.fieldid

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EnrollmentJourneyTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun createAndReviewAnEnrollmentThenFindItWaitingInRecords() {
        val suffix = System.currentTimeMillis().toString().takeLast(7)
        val name = "Demo Juniper $suffix"
        val reference = "DEMO-$suffix"

        compose.onNodeWithText("Enrollment").performClick()
        compose.onNodeWithText("Review enrollment").performClick()
        compose.onNodeWithText("Enter a full name.").performScrollTo().assertIsDisplayed()

        compose.onNode(hasContentDescription("Full name") and hasSetTextAction())
            .performScrollTo().performTextInput(name)
        compose.onNodeWithContentDescription("Document type")
            .performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText("Passport").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Passport").performClick()
        compose.onNode(hasContentDescription("Document reference") and hasSetTextAction())
            .performScrollTo().performTextInput(reference)
        compose.onNodeWithText("Review enrollment").performClick()
        compose.onNodeWithText(reference).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Save to device").performClick()

        compose.waitUntil(5_000) {
            compose.onAllNodes(hasScrollToIndexAction()).fetchSemanticsNodes().isNotEmpty()
        }
        val records = compose.onNode(hasScrollToIndexAction())
        val search = hasContentDescription("Search enrollments") and hasSetTextAction()
        records.performScrollToNode(search)
        compose.onNode(search).performTextInput(name)
        val recordRow = hasText(name) and hasClickAction() and !hasSetTextAction()
        records.performScrollToNode(recordRow)
        compose.onNode(recordRow).performClick()

        compose.onNodeWithText("Record details").assertIsDisplayed()
        compose.onNodeWithText("Waiting").assertIsDisplayed()
        compose.onNodeWithText(reference).performScrollTo().assertIsDisplayed()
    }
}
