package ai.elimu.kukariri

import androidx.annotation.StringRes

/** The groups of skills in the navigation drawer. */
enum class SkillCategory(@StringRes val labelResId: Int) {
    LITERACY(R.string.skill_category_literacy),
    NUMERACY(R.string.skill_category_numeracy)
}

/**
 * The skills that can be inspected in the app. Each skill is a destination in the navigation
 * drawer, listed under its [category].
 */
enum class Skill(@StringRes val labelResId: Int, val category: SkillCategory) {
    PHONEMIC_AWARENESS(R.string.skill_phonemic_awareness, SkillCategory.LITERACY),
    LETTER_IDENTIFICATION(R.string.skill_letter_identification, SkillCategory.LITERACY),
    SYLLABLE_NAMING(R.string.skill_syllable_naming, SkillCategory.LITERACY),
    NONWORD_READING(R.string.skill_nonword_reading, SkillCategory.LITERACY),
    FAMILIAR_WORD_READING(R.string.skill_familiar_word_reading, SkillCategory.LITERACY),
    ORAL_COUNTING(R.string.skill_oral_counting, SkillCategory.NUMERACY),
    ONE_TO_ONE_CORRESPONDENCE(R.string.skill_one_to_one_correspondence, SkillCategory.NUMERACY),
    NUMBER_IDENTIFICATION(R.string.skill_number_identification, SkillCategory.NUMERACY),
    ADDITION(R.string.skill_addition, SkillCategory.NUMERACY)
}
