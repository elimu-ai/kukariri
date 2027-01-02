package ai.elimu.kukariri

/** One row in the table: the micro-skill of identifying the written symbol of [number]. */
data class NumberIdentificationItem(
    val number: Int,
    /** Probability (0.0..1.0) that the student can still identify [number]. */
    val recallProbability: Float = 0.0f,
    /** 0..[MAX_STARS] */
    val masteryStars: Int = 0
) {
    /** The number being identified, e.g. `[12]`. */
    val numberValues: List<Int>
        get() = listOf(number)
}

/** The micro-skills of number identification: the numbers 0 to 20. */
internal fun numberIdentificationItems(): List<NumberIdentificationItem> =
    (0..20).map { NumberIdentificationItem(it) }
