package com.bernardo.whitelabel.sample.dnd.encounter.domain

import com.bernardo.whitelabel.sample.dnd.bestiary.domain.ChallengeRatings
import kotlin.test.Test
import kotlin.test.assertEquals

class EncounterRulesTest {

    private fun goblins(count: Int) =
        EncounterEntryModel(index = "goblin", name = "Goblin", challengeRating = 0.25, xp = 50, count = count)

    private fun thresholds(easy: Int, medium: Int, hard: Int, deadly: Int) =
        XpThresholdsModel(easy = easy, medium = medium, hard = hard, deadly = deadly)

    private val firstLevelParty = PartyModel(size = 4, level = 1)

    @Test
    fun thresholdsComeFromTheTableAndAddUpForTheParty() {
        assertEquals(
            expected = thresholds(easy = 25, medium = 50, hard = 75, deadly = 100),
            actual = EncounterRules.thresholds(1),
        )
        assertEquals(
            expected = thresholds(easy = 2800, medium = 5700, hard = 8500, deadly = 12700),
            actual = EncounterRules.thresholds(20),
        )
        assertEquals(
            expected = thresholds(easy = 100, medium = 200, hard = 300, deadly = 400),
            actual = EncounterRules.thresholds(firstLevelParty),
        )
    }

    @Test
    fun levelsOutsideTheTableAreBroughtIn() {
        assertEquals(expected = EncounterRules.thresholds(1), actual = EncounterRules.thresholds(0))
        assertEquals(expected = EncounterRules.thresholds(20), actual = EncounterRules.thresholds(25))
    }

    @Test
    fun multiplierGrowsWithTheNumberOfMonsters() {
        val expected = mapOf(
            0 to 0.0, 1 to 1.0, 2 to 1.5, 3 to 2.0, 6 to 2.0, 7 to 2.5, 10 to 2.5, 11 to 3.0, 14 to 3.0,
            15 to 4.0, 40 to 4.0,
        )
        expected.forEach { (monsters, multiplier) ->
            assertEquals(
                expected = multiplier,
                actual = EncounterRules.multiplier(monsterCount = monsters, partySize = 4),
                message = "$monsters monsters",
            )
        }
    }

    @Test
    fun smallPartiesMoveTheMultiplierUpAndLargeOnesDown() {
        assertEquals(expected = 1.5, actual = EncounterRules.multiplier(monsterCount = 1, partySize = 2))
        assertEquals(expected = 1.0, actual = EncounterRules.multiplier(monsterCount = 1, partySize = 3))
        assertEquals(expected = 0.5, actual = EncounterRules.multiplier(monsterCount = 1, partySize = 6))
        assertEquals(expected = 5.0, actual = EncounterRules.multiplier(monsterCount = 15, partySize = 1))
        assertEquals(expected = 3.0, actual = EncounterRules.multiplier(monsterCount = 15, partySize = 8))
    }

    @Test
    fun difficultyStartsAtEachThreshold() {
        val thresholds = thresholds(easy = 100, medium = 200, hard = 300, deadly = 400)

        assertEquals(
            expected = Difficulty.Trivial,
            actual = EncounterRules.difficulty(adjustedXp = 99, thresholds = thresholds),
        )
        assertEquals(
            expected = Difficulty.Easy,
            actual = EncounterRules.difficulty(adjustedXp = 100, thresholds = thresholds),
        )
        assertEquals(
            expected = Difficulty.Medium,
            actual = EncounterRules.difficulty(adjustedXp = 200, thresholds = thresholds),
        )
        assertEquals(
            expected = Difficulty.Hard,
            actual = EncounterRules.difficulty(adjustedXp = 300, thresholds = thresholds),
        )
        assertEquals(
            expected = Difficulty.Deadly,
            actual = EncounterRules.difficulty(adjustedXp = 400, thresholds = thresholds),
        )
    }

    @Test
    fun fourGoblinsAreDeadlyForFourFirstLevelCharacters() {
        val result = assessEncounter(party = firstLevelParty, entries = listOf(goblins(4)))

        assertEquals(expected = 200, actual = result.totalXp)
        assertEquals(expected = 4, actual = result.monsterCount)
        assertEquals(expected = 2.0, actual = result.multiplier)
        assertEquals(expected = 400, actual = result.adjustedXp)
        assertEquals(expected = Difficulty.Deadly, actual = result.difficulty)
        assertEquals(expected = 50, actual = result.xpPerCharacter)
    }

    @Test
    fun differentMonstersAreCountedTogether() {
        val ogre = EncounterEntryModel(index = "ogre", name = "Ogre", challengeRating = 2.0, xp = 450, count = 1)

        val result = assessEncounter(party = PartyModel(size = 4, level = 3), entries = listOf(goblins(2), ogre))

        assertEquals(expected = 550, actual = result.totalXp)
        assertEquals(expected = 3, actual = result.monsterCount)
        assertEquals(expected = 1100, actual = result.adjustedXp)
        // Level 3: easy 300, medium 600, hard 900, deadly 1600 for four characters.
        assertEquals(expected = Difficulty.Hard, actual = result.difficulty)
    }

    @Test
    fun everyChallengeRatingHasItsXp() {
        assertEquals(expected = 10, actual = xpForChallengeRating(0.0))
        assertEquals(expected = 25, actual = xpForChallengeRating(0.125))
        assertEquals(expected = 450, actual = xpForChallengeRating(2.0))
        assertEquals(expected = 155000, actual = xpForChallengeRating(30.0))
        assertEquals(expected = null, actual = xpForChallengeRating(31.0))
        assertEquals(expected = 34, actual = ChallengeRatings.count { xpForChallengeRating(it) != null })
    }

    @Test
    fun recommendedRatingsIncludeWeakerMonstersToo() {
        fun fitting(target: Difficulty) =
            fittingChallengeRatings(party = firstLevelParty, entries = emptyList(), target = target)

        assertEquals(expected = listOf(0.0, 0.125, 0.25, 0.5), actual = fitting(Difficulty.Easy))
        assertEquals(expected = listOf(0.0, 0.125, 0.25, 0.5, 1.0), actual = fitting(Difficulty.Medium))
        // Nothing falls between 200 XP (medium) and 450 XP (deadly) for this party.
        assertEquals(expected = fitting(Difficulty.Medium), actual = fitting(Difficulty.Hard))
        assertEquals(expected = ChallengeRatings, actual = fitting(Difficulty.Deadly))
    }

    @Test
    fun recommendedRatingsCountTheMonstersAlreadyChosen() {
        fun fitting(target: Difficulty) =
            fittingChallengeRatings(party = firstLevelParty, entries = listOf(goblins(1)), target = target)

        // One more monster makes two (x1.5): 0 gives 90, 0.125 gives 112, 0.25 gives 150, 0.5 gives 225,
        // 1 gives 375.
        assertEquals(expected = listOf(0.0, 0.125, 0.25), actual = fitting(Difficulty.Easy))
        assertEquals(expected = listOf(0.0, 0.125, 0.25, 0.5), actual = fitting(Difficulty.Medium))
        assertEquals(expected = listOf(0.0, 0.125, 0.25, 0.5, 1.0), actual = fitting(Difficulty.Hard))
    }

    @Test
    fun noRatingFitsWhenTheEncounterIsAlreadyTooHard() {
        assertEquals(
            expected = emptyList(),
            actual = fittingChallengeRatings(
                party = firstLevelParty,
                entries = listOf(goblins(8)),
                target = Difficulty.Easy,
            ),
        )
    }

    @Test
    fun anEncounterWithoutMonstersIsTrivial() {
        val result = assessEncounter(party = firstLevelParty, entries = emptyList())

        assertEquals(expected = 0, actual = result.totalXp)
        assertEquals(expected = 0.0, actual = result.multiplier)
        assertEquals(expected = Difficulty.Trivial, actual = result.difficulty)
    }

    @Test
    fun theSameMonstersAreEasierForABiggerPartyOfTheSameLevel() {
        val small = assessEncounter(party = PartyModel(size = 2, level = 2), entries = listOf(goblins(3)))
        val large = assessEncounter(party = PartyModel(size = 6, level = 2), entries = listOf(goblins(3)))

        assertEquals(expected = 150, actual = small.totalXp)
        // 150 XP x 2.5 (three monsters, one step up for a party of two) = 375, against 100/200/300/400.
        assertEquals(expected = 375, actual = small.adjustedXp)
        assertEquals(expected = Difficulty.Hard, actual = small.difficulty)
        // 150 XP x 1.5 (one step down for a party of six) = 225, against 300/600/900/1200.
        assertEquals(expected = 225, actual = large.adjustedXp)
        assertEquals(expected = Difficulty.Trivial, actual = large.difficulty)
    }
}
