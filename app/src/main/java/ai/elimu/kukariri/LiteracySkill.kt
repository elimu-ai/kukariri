package ai.elimu.kukariri

import androidx.annotation.StringRes

/**
 * The skills that can be inspected in the app. Each skill is a destination in the navigation
 * drawer. All of them are literacy skills, except [ORAL_COUNTING] which is a numeracy skill.
 */
enum class LiteracySkill(@StringRes val labelResId: Int) {
    PHONEMIC_AWARENESS(R.string.skill_phonemic_awareness),
    LETTER_IDENTIFICATION(R.string.skill_letter_identification),
    FAMILIAR_WORD_READING(R.string.skill_familiar_word_reading),
    ORAL_COUNTING(R.string.skill_oral_counting)
}
