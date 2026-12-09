package com.bernardo.whitelabel.sample.dnd.encounter.domain

/** How hard an encounter is for a party, from the 5e Dungeon Master's Guide (SRD-compatible rules). */
enum class Difficulty { Trivial, Easy, Medium, Hard, Deadly }

/** The adjusted XP at which an encounter reaches each difficulty, for a whole party. */
data class XpThresholdsModel(val easy: Int, val medium: Int, val hard: Int, val deadly: Int) {
    operator fun plus(other: XpThresholdsModel) = XpThresholdsModel(
        easy = easy + other.easy,
        medium = medium + other.medium,
        hard = hard + other.hard,
        deadly = deadly + other.deadly,
    )

    operator fun times(count: Int) = XpThresholdsModel(
        easy = easy * count,
        medium = medium * count,
        hard = hard * count,
        deadly = deadly * count,
    )
}

/** One kind of monster in an encounter: [count] copies of a monster worth [xp] each. */
data class EncounterEntryModel(
    val index: String,
    val name: String,
    val challengeRating: Double,
    val xp: Int,
    val count: Int,
)

/** The party: [size] characters who are all at [level]. */
data class PartyModel(val size: Int, val level: Int)

/** The result of [assessEncounter]. */
data class EncounterAssessmentModel(
    /** XP of all the monsters added up, which is what the party shares as a reward. */
    val totalXp: Int,
    /** Number of monsters (every copy counted). */
    val monsterCount: Int,
    /** The multiplier for the number of monsters, already shifted for a small or large party. */
    val multiplier: Double,
    /** [totalXp] times [multiplier]: the number compared with [thresholds]. */
    val adjustedXp: Int,
    val thresholds: XpThresholdsModel,
    val difficulty: Difficulty,
    /** [totalXp] split evenly between the party's characters (rounded down). */
    val xpPerCharacter: Int,
)

object EncounterRules {

    const val MIN_PARTY_SIZE = 1
    const val MAX_PARTY_SIZE = 10
    const val MIN_LEVEL = 1
    const val MAX_LEVEL = 20

    /** XP a single character needs for an easy, medium, hard and deadly encounter, by level (index 0 is level 1). */
    private val thresholdsByLevel = listOf(
        XpThresholdsModel(easy = 25, medium = 50, hard = 75, deadly = 100),
        XpThresholdsModel(easy = 50, medium = 100, hard = 150, deadly = 200),
        XpThresholdsModel(easy = 75, medium = 150, hard = 225, deadly = 400),
        XpThresholdsModel(easy = 125, medium = 250, hard = 375, deadly = 500),
        XpThresholdsModel(easy = 250, medium = 500, hard = 750, deadly = 1100),
        XpThresholdsModel(easy = 300, medium = 600, hard = 900, deadly = 1400),
        XpThresholdsModel(easy = 350, medium = 750, hard = 1100, deadly = 1700),
        XpThresholdsModel(easy = 450, medium = 900, hard = 1400, deadly = 2100),
        XpThresholdsModel(easy = 550, medium = 1100, hard = 1600, deadly = 2400),
        XpThresholdsModel(easy = 600, medium = 1200, hard = 1900, deadly = 2800),
        XpThresholdsModel(easy = 800, medium = 1600, hard = 2400, deadly = 3600),
        XpThresholdsModel(easy = 1000, medium = 2000, hard = 3000, deadly = 4500),
        XpThresholdsModel(easy = 1100, medium = 2200, hard = 3400, deadly = 5100),
        XpThresholdsModel(easy = 1250, medium = 2500, hard = 3800, deadly = 5700),
        XpThresholdsModel(easy = 1400, medium = 2800, hard = 4300, deadly = 6400),
        XpThresholdsModel(easy = 1600, medium = 3200, hard = 4800, deadly = 7200),
        XpThresholdsModel(easy = 2000, medium = 3900, hard = 5900, deadly = 8800),
        XpThresholdsModel(easy = 2100, medium = 4200, hard = 6300, deadly = 9500),
        XpThresholdsModel(easy = 2400, medium = 4900, hard = 7300, deadly = 10900),
        XpThresholdsModel(easy = 2800, medium = 5700, hard = 8500, deadly = 12700),
    )

    /** The multipliers for the number of monsters, from the DMG, in order. Position matters (see [multiplier]). */
    private val multiplierSteps = listOf(0.5, 1.0, 1.5, 2.0, 2.5, 3.0, 4.0, 5.0)

    /** XP thresholds for one character of [level] (out of range levels are brought into 1 to 20). */
    fun thresholds(level: Int): XpThresholdsModel = thresholdsByLevel[
        level.coerceIn(minimumValue = MIN_LEVEL, maximumValue = MAX_LEVEL) -
            1,
    ]

    /** XP thresholds for the whole [party]. */
    fun thresholds(party: PartyModel): XpThresholdsModel = thresholds(party.level) * party.size.coerceAtLeast(0)

    /**
     * The multiplier that makes many monsters count for more than their XP sum, because the party's
     * actions are spread thinner. A party of fewer than 3 moves up one step (it is more at risk), a
     * party of 6 or more moves down one step. [monsterCount] of 0 gives 0.
     */
    fun multiplier(monsterCount: Int, partySize: Int): Double {
        if (monsterCount <= 0) return 0.0
        val base = when {
            monsterCount == 1 -> 1
            monsterCount == 2 -> 2
            monsterCount <= 6 -> 3
            monsterCount <= 10 -> 4
            monsterCount <= 14 -> 5
            else -> 6
        }
        val shift = when {
            partySize < 3 -> 1
            partySize >= 6 -> -1
            else -> 0
        }
        return multiplierSteps[(base + shift).coerceIn(minimumValue = 0, maximumValue = multiplierSteps.lastIndex)]
    }

    /** The difficulty of an [adjustedXp] against the party's [thresholds]. */
    fun difficulty(adjustedXp: Int, thresholds: XpThresholdsModel): Difficulty = when {
        adjustedXp >= thresholds.deadly -> Difficulty.Deadly
        adjustedXp >= thresholds.hard -> Difficulty.Hard
        adjustedXp >= thresholds.medium -> Difficulty.Medium
        adjustedXp >= thresholds.easy -> Difficulty.Easy
        else -> Difficulty.Trivial
    }
}

/**
 * XP of one monster by challenge rating, from the DMG (the API gives it per monster, but a filter
 * needs it per rating).
 */
private val xpByChallengeRating: Map<Double, Int> = mapOf(
    0.0 to 10, 0.125 to 25, 0.25 to 50, 0.5 to 100,
    1.0 to 200, 2.0 to 450, 3.0 to 700, 4.0 to 1100, 5.0 to 1800,
    6.0 to 2300, 7.0 to 2900, 8.0 to 3900, 9.0 to 5000, 10.0 to 5900,
    11.0 to 7200, 12.0 to 8400, 13.0 to 10000, 14.0 to 11500, 15.0 to 13000,
    16.0 to 15000, 17.0 to 18000, 18.0 to 20000, 19.0 to 22000, 20.0 to 25000,
    21.0 to 33000, 22.0 to 41000, 23.0 to 50000, 24.0 to 62000, 25.0 to 75000,
    26.0 to 90000, 27.0 to 105000, 28.0 to 120000, 29.0 to 135000, 30.0 to 155000,
)

/** XP of a monster of [challengeRating], or null when it is not a real rating. */
fun xpForChallengeRating(challengeRating: Double): Int? = xpByChallengeRating[challengeRating]

/**
 * The challenge ratings of which one more monster keeps [entries] at [target] or easier for
 * [party] (weaker monsters are included, trivial ones too). The monsters already chosen count, so
 * the answer changes as the encounter grows (the multiplier rises with the number of monsters).
 * Ascending; empty when no rating fits, for example when the encounter is already deadly and
 * [target] is easy.
 */
fun fittingChallengeRatings(party: PartyModel, entries: List<EncounterEntryModel>, target: Difficulty): List<Double> =
    xpByChallengeRating.entries
        .sortedBy { it.key }
        .filter { (rating, xp) ->
            val extra = EncounterEntryModel(index = "", name = "", challengeRating = rating, xp = xp, count = 1)
            assessEncounter(party = party, entries = entries + extra).difficulty <= target
        }
        .map { it.key }

/** Works out the XP, multiplier and difficulty of [entries] for [party]. An encounter with no monsters is trivial. */
fun assessEncounter(party: PartyModel, entries: List<EncounterEntryModel>): EncounterAssessmentModel {
    val monsterCount = entries.sumOf { it.count }
    val totalXp = entries.sumOf { it.xp * it.count }
    val multiplier = EncounterRules.multiplier(monsterCount = monsterCount, partySize = party.size)
    val adjustedXp = (totalXp * multiplier).toInt()
    val thresholds = EncounterRules.thresholds(party)
    return EncounterAssessmentModel(
        totalXp = totalXp,
        monsterCount = monsterCount,
        multiplier = multiplier,
        adjustedXp = adjustedXp,
        thresholds = thresholds,
        difficulty = EncounterRules.difficulty(adjustedXp = adjustedXp, thresholds = thresholds),
        xpPerCharacter = if (party.size > 0) totalXp / party.size else 0,
    )
}
