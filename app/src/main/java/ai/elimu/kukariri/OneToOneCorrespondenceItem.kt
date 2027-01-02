package ai.elimu.kukariri

/** One row in the table: the micro-skill of counting a set of [objectCount] objects. */
data class OneToOneCorrespondenceItem(
    val objectCount: Int,
    /** Probability (0.0..1.0) that the student can still count [objectCount] objects. */
    val recallProbability: Float = 0.0f,
    /** 0..[MAX_STARS] */
    val masteryStars: Int = 0
) {
    /** The number of objects being counted, e.g. `[5]`. */
    val numberValues: List<Int>
        get() = listOf(objectCount)
}

/** The micro-skills of one-to-one correspondence: sets of 1 object, 2 objects, and so on up to 20. */
internal fun oneToOneCorrespondenceItems(): List<OneToOneCorrespondenceItem> =
    (1..20).map { OneToOneCorrespondenceItem(it) }
