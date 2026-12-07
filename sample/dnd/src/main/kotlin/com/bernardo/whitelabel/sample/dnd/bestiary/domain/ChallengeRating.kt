package com.bernardo.whitelabel.sample.dnd.bestiary.domain

private const val ONE_EIGHTH = 0.125
private const val ONE_QUARTER = 0.25
private const val ONE_HALF = 0.5

/** Every challenge rating that exists in 5e, in ascending order. */
val ChallengeRatings: List<Double> = listOf(0.0, ONE_EIGHTH, ONE_QUARTER, ONE_HALF) + (1..30).map { it.toDouble() }

/** Challenge rating as players write it: `0`, `1/8`, `1/4`, `1/2`, `1`, `30`. */
fun formatChallengeRating(value: Double): String = when (value) {
    ONE_EIGHTH -> "1/8"
    ONE_QUARTER -> "1/4"
    ONE_HALF -> "1/2"
    else -> if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
}
