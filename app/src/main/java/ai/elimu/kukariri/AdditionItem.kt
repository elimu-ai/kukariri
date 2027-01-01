package ai.elimu.kukariri

/** One row in the table: the micro-skill of one basic addition fact, e.g. `2 + 3`. */
data class AdditionItem(
    val firstAddend: Int,
    val secondAddend: Int,
    /** Probability (0.0..1.0) that the student can still solve this addition. */
    val recallProbability: Float = 0.0f,
    /** 0..[MAX_STARS] */
    val masteryStars: Int = 0
) {
    /** The numbers being added, e.g. `[2, 3]`. */
    val numberValues: List<Int>
        get() = listOf(firstAddend, secondAddend)
}

/** The largest sum among the [additionItems]. */
private const val MAX_SUM = 10

/** The micro-skills of addition: all facts with addends of at least 1 and a sum of at most 10. */
internal fun additionItems(): List<AdditionItem> =
    (2..MAX_SUM).flatMap { sum ->
        (1 until sum).map { AdditionItem(it, sum - it) }
    }
