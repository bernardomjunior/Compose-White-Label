package com.bernardo.whitelabel.sample.dnd.bestiary.domain

import com.bernardo.whitelabel.sample.dnd.common.domain.abilityModifier
import com.bernardo.whitelabel.sample.dnd.common.presentation.formatModifier
import kotlin.test.Test
import kotlin.test.assertEquals

class ChallengeRatingTest {

    @Test
    fun fractionsAreWrittenAsPlayersWriteThem() {
        assertEquals(expected = "0", actual = formatChallengeRating(0.0))
        assertEquals(expected = "1/8", actual = formatChallengeRating(0.125))
        assertEquals(expected = "1/4", actual = formatChallengeRating(0.25))
        assertEquals(expected = "1/2", actual = formatChallengeRating(0.5))
        assertEquals(expected = "1", actual = formatChallengeRating(1.0))
        assertEquals(expected = "30", actual = formatChallengeRating(30.0))
    }

    @Test
    fun everyChallengeRatingIsListedInOrder() {
        assertEquals(expected = 34, actual = ChallengeRatings.size)
        assertEquals(expected = ChallengeRatings.sorted(), actual = ChallengeRatings)
    }

    @Test
    fun abilityModifierRoundsDown() {
        assertEquals(expected = -5, actual = abilityModifier(1))
        assertEquals(expected = -1, actual = abilityModifier(8))
        assertEquals(expected = -1, actual = abilityModifier(9))
        assertEquals(expected = 0, actual = abilityModifier(10))
        assertEquals(expected = 3, actual = abilityModifier(17))
        assertEquals(expected = "+3", actual = formatModifier(3))
        assertEquals(expected = "+0", actual = formatModifier(0))
        assertEquals(expected = "-1", actual = formatModifier(-1))
    }
}
