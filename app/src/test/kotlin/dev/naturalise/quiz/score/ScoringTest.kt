package dev.naturalise.quiz.score

import org.junit.Assert.assertEquals
import org.junit.Test

class ScoringTest {

    @Test fun `wrong guess zeros score and streak`() {
        val r = scoreGuess(correct = false, currentStreak = 4)
        assertEquals(0, r.scoreDelta)
        assertEquals(0, r.newStreak)
    }

    @Test fun `first correct guess pays base only`() {
        val r = scoreGuess(correct = true, currentStreak = 0)
        assertEquals(10, r.scoreDelta)
        assertEquals(1, r.newStreak)
    }

    @Test fun `streak bonus scales until cap`() {
        val r = scoreGuess(correct = true, currentStreak = 3)
        assertEquals(10 + 3 * 2, r.scoreDelta)
        assertEquals(4, r.newStreak)
    }

    @Test fun `streak bonus caps at five`() {
        val r = scoreGuess(correct = true, currentStreak = 9)
        assertEquals(10 + 5 * 2, r.scoreDelta)
        assertEquals(10, r.newStreak)
    }
}
