package ai.elimu.kukariri

/** One row in the table: the micro-skill of counting from 1 to [countTo], e.g. `1…5`. */
data class OralCountingItem(
    val countTo: Int,
    /** Probability (0.0..1.0) that the student can still count from 1 to [countTo]. */
    val recallProbability: Float = 0.0f,
    /** 0..[MAX_STARS] */
    val masteryStars: Int = 0
) {
    /** The numbers which are counted, e.g. `[1, 2, 3, 4, 5]`. */
    val numberValues: List<Int>
        get() = (1..countTo).toList()
}

/** The micro-skills of oral counting: `1…2`, `1…3`, and so on up to `1…20`. */
internal fun oralCountingItems(): List<OralCountingItem> = (2..20).map { OralCountingItem(it) }
