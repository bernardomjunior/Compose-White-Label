package com.bernardo.whitelabel.sample.dnd.character.domain

import com.bernardo.whitelabel.sample.dnd.common.domain.Ability
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AbilityScoreRulesTest {

    private fun scores(vararg values: Int): Map<Ability, Int> = Ability.entries.zip(values.toList()).toMap()

    @Test
    fun everyMethodStartsValid() {
        ScoreMethod.entries.forEach { method ->
            assertTrue(
                actual = AbilityScoreRules.isValid(method = method, scores = AbilityScoreRules.initialScores(method)),
                message = method.name,
            )
        }
        assertEquals(
            expected = scores(15, 14, 13, 12, 10, 8),
            actual = AbilityScoreRules.initialScores(ScoreMethod.StandardArray),
        )
        assertEquals(
            expected = 0,
            actual = AbilityScoreRules.pointsSpent(AbilityScoreRules.initialScores(ScoreMethod.PointBuy)),
        )
    }

    @Test
    fun standardArrayMustUseEachValueOnce() {
        assertTrue(
            AbilityScoreRules.isValid(method = ScoreMethod.StandardArray, scores = scores(8, 10, 12, 13, 14, 15)),
        )
        assertFalse(
            AbilityScoreRules.isValid(method = ScoreMethod.StandardArray, scores = scores(15, 15, 13, 12, 10, 8)),
        )
        assertFalse(
            AbilityScoreRules.isValid(method = ScoreMethod.StandardArray, scores = scores(15, 14, 13, 12, 10)),
        )
    }

    @Test
    fun assigningAStandardValueSwapsWithItsHolder() {
        val start = AbilityScoreRules.initialScores(ScoreMethod.StandardArray)

        val changed = AbilityScoreRules.assignStandard(scores = start, ability = Ability.Intelligence, value = 15)

        assertEquals(expected = 15, actual = changed[Ability.Intelligence])
        assertEquals(expected = 12, actual = changed[Ability.Strength])
        assertTrue(AbilityScoreRules.isValid(method = ScoreMethod.StandardArray, scores = changed))
    }

    @Test
    fun pointBuyCostsFollowTheTableAndTheBudgetIs27() {
        assertEquals(
            expected = listOf(0, 1, 2, 3, 4, 5, 7, 9),
            actual = (8..15).map { AbilityScoreRules.pointBuyCost(it) },
        )
        assertNull(AbilityScoreRules.pointBuyCost(7))
        assertNull(AbilityScoreRules.pointBuyCost(16))
        assertEquals(expected = 27, actual = AbilityScoreRules.pointsSpent(scores(15, 15, 15, 8, 8, 8)))
        assertTrue(AbilityScoreRules.isValid(method = ScoreMethod.PointBuy, scores = scores(15, 15, 15, 8, 8, 8)))
        assertFalse(AbilityScoreRules.isValid(method = ScoreMethod.PointBuy, scores = scores(15, 15, 15, 9, 8, 8)))
    }

    @Test
    fun pointBuyStopsAtFifteenAndAtTheBudget() {
        val atMax = scores(15, 8, 8, 8, 8, 8)
        assertFalse(
            AbilityScoreRules.canRaise(method = ScoreMethod.PointBuy, scores = atMax, ability = Ability.Strength),
        )
        assertTrue(
            AbilityScoreRules.canRaise(method = ScoreMethod.PointBuy, scores = atMax, ability = Ability.Dexterity),
        )
        assertFalse(
            AbilityScoreRules.canLower(method = ScoreMethod.PointBuy, scores = atMax, ability = Ability.Dexterity),
        )

        val spent = scores(15, 15, 15, 8, 8, 8)
        assertFalse(AbilityScoreRules.canRaise(method = ScoreMethod.PointBuy, scores = spent, ability = Ability.Wisdom))
        assertEquals(
            expected = spent,
            actual = AbilityScoreRules.adjust(
                method = ScoreMethod.PointBuy,
                scores = spent,
                ability = Ability.Wisdom,
                delta = +1,
            ),
        )
        assertEquals(
            expected = 14,
            actual = AbilityScoreRules.adjust(
                method = ScoreMethod.PointBuy,
                scores = spent,
                ability = Ability.Strength,
                delta = -1,
            )[Ability.Strength],
        )
    }

    @Test
    fun manualAllowsThreeToEighteen() {
        assertTrue(AbilityScoreRules.isValid(method = ScoreMethod.Manual, scores = scores(3, 18, 10, 10, 10, 10)))
        assertFalse(AbilityScoreRules.isValid(method = ScoreMethod.Manual, scores = scores(2, 10, 10, 10, 10, 10)))
        assertFalse(
            AbilityScoreRules.canRaise(
                method = ScoreMethod.Manual,
                scores = scores(18, 10, 10, 10, 10, 10),
                ability = Ability.Strength,
            ),
        )
    }

    @Test
    fun standardArrayIgnoresRaiseAndLower() {
        val start = AbilityScoreRules.initialScores(ScoreMethod.StandardArray)
        assertFalse(
            AbilityScoreRules.canRaise(method = ScoreMethod.StandardArray, scores = start, ability = Ability.Charisma),
        )
        assertEquals(
            expected = start,
            actual = AbilityScoreRules.adjust(
                method = ScoreMethod.StandardArray,
                scores = start,
                ability = Ability.Charisma,
                delta = +1,
            ),
        )
    }
}
