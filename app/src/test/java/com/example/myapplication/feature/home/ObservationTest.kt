package com.example.myapplication.feature.home

import org.junit.Assert.*
import org.junit.Test

class ObservationTest {
    private val visit = Visit("Library", photos=List(5) { "$it.jpg" }, location="Campus",
        geo="22.57, 88.36", problem="Steps", findings="Ramp to the left", areaTags="Mobility",
        answers=List(4) { "Checked" }, slope="Skipped")

    @Test fun missingReportInformationReturnsDraftToObservations() {
        assertTrue(visit.complete)
        for (draft in listOf(visit.copy(areaTags=""), visit.copy(problem=" "), visit.copy(findings="\t\n"))) {
            assertFalse(draft.complete)
            assertEquals("observations",draft.next)
        }
    }

    @Test fun ratingsRequireBothChoiceAndObservation() {
        val review = Visit("Library",parent=visit.id,rating="Matches",answers=visit.answers,genuineness=4)
        assertFalse(review.ratingReady)
        assertFalse(review.copy(findings="  ").ratingReady)
        assertFalse(review.copy(rating="",findings="I saw a ramp").ratingReady)
        val ready=review.copy(findings="I saw a ramp")
        assertFalse(ready.copy(genuineness=-1).ratingReady)
        assertFalse(ready.copy(answers=List(4){""}).ratingReady)
        assertTrue(ready.copy(genuineness=0).ratingReady)
        assertTrue(ready.ratingReady)
    }
    @Test fun comparisonExcludesUnknownsAndNeverDividesByZero() {
        val original=listOf("Yes, the path is level","Automatic","Quiet","I couldn’t check")
        val other=listOf("Yes, the path is level","Automatic","Conversation is easy","No public restroom")
        val score=agreement(original,other)
        assertEquals(Agreement(2,3,4),score)
        assertEquals(67,score.percentage)
        assertNull(agreement(original,List(4){"I couldn’t check"}).percentage)
        assertEquals(100,agreement(original,original).percentage)
        assertEquals(0,agreement(original,listOf("No, steps are required","Sliding","Hard to hear someone nearby","")).percentage)
    }
}