package ai.elimu.kukariri

import ai.elimu.analytics.utils.EventProviderUtil
import ai.elimu.content_provider.utils.ContentProviderUtil
import ai.elimu.model.v2.enums.analytics.ContentType
import ai.elimu.model.v2.gson.content.LetterSoundGson
import ai.elimu.model.v2.srs.SpacedRepetitionHelper
import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import ai.elimu.model.v2.enums.content.LiteracySkill as ModelLiteracySkill

/** One row in the table: e.g. `/e/` with its mastery. */
data class SoundItem(
    val id: Long,
    /** IPA value of the sound, e.g. "e" (shown as "/e/"). */
    val sound: String,
    val usageCount: Int,
    /** Probability (0.0..1.0) that the student can still identify the sound. */
    val recallProbability: Float,
    /** 0..[MAX_STARS] */
    val masteryStars: Int
)

sealed interface PhonemicAwarenessUiState {
    data object Loading : PhonemicAwarenessUiState
    data object ProviderNotInstalled : PhonemicAwarenessUiState
    data object Empty : PhonemicAwarenessUiState
    data class Error(val message: String) : PhonemicAwarenessUiState
    data class Success(val items: List<SoundItem>) : PhonemicAwarenessUiState
}

/**
 * The distinct sounds used by the [letterSoundGsons], most frequently used first. The usage count
 * of a sound is the sum of the usage counts of the letter-sounds which include it.
 *
 * The mastery of the returned items is not yet calculated.
 */
internal fun soundItemsFrom(letterSoundGsons: List<LetterSoundGson>): List<SoundItem> =
    letterSoundGsons
        .flatMap { letterSoundGson ->
            letterSoundGson.sounds.orEmpty()
                // A sound is only counted once per letter-sound
                .distinctBy { it.id }
                .map { soundGson -> soundGson to (letterSoundGson.usageCount ?: 0) }
        }
        .groupBy { (soundGson, _) -> soundGson.id }
        .map { (soundId, soundsWithUsageCounts) ->
            SoundItem(
                id = soundId,
                sound = soundsWithUsageCounts.first().first.valueIpa.orEmpty(),
                usageCount = soundsWithUsageCounts.sumOf { it.second },
                recallProbability = 0.0f,
                masteryStars = 0
            )
        }
        .sortedByDescending { it.usageCount }

class PhonemicAwarenessViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState =
        MutableStateFlow<PhonemicAwarenessUiState>(PhonemicAwarenessUiState.Loading)
    val uiState: StateFlow<PhonemicAwarenessUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    /**
     * (Re)loads the sounds and their masteries. Called from `MainActivity.onStart`, so the
     * masteries are refreshed every time the student returns to the app.
     */
    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = PhonemicAwarenessUiState.Loading
            _uiState.value = withContext(Dispatchers.IO) { fetchSounds() }
        }
    }

    private fun CoroutineScope.fetchSounds(): PhonemicAwarenessUiState {
        val context = getApplication<Application>()

        val providerApplicationId = CONTENT_PROVIDER_APPLICATION_IDS.firstOrNull { applicationId ->
            context.packageManager.resolveContentProvider(
                "$applicationId.provider.letter_sound_provider", 0
            ) != null
        } ?: return PhonemicAwarenessUiState.ProviderNotInstalled
        Log.i(TAG, "providerApplicationId: $providerApplicationId")

        return try {
            // The sounds are extracted from the letter-sound correspondences
            val items = soundItemsFrom(
                ContentProviderUtil.getAllLetterSoundGsons(context, providerApplicationId)
            ).map { item ->
                // Stop querying if this load has been replaced by a newer one
                ensureActive()

                // The events are returned with the most recent ones first, which is what
                // `SpacedRepetitionHelper` expects
                val assessmentEventGsons = EventProviderUtil.getLiteracyAssessmentEventGsons(
                    literacySkill = ModelLiteracySkill.PHONEMIC_AWARENESS,
                    contentIds = listOf(item.id),
                    contentType = ContentType.SOUND,
                    context = context,
                    analyticsApplicationId = BuildConfig.ANALYTICS_APPLICATION_ID
                )
                val recallProbability =
                    SpacedRepetitionHelper.getRecallProbability(assessmentEventGsons, Calendar.getInstance())
                item.copy(
                    recallProbability = recallProbability,
                    masteryStars = starsFor(recallProbability)
                )
            }
            if (items.isEmpty()) {
                PhonemicAwarenessUiState.Empty
            } else {
                PhonemicAwarenessUiState.Success(items)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load sounds", e)
            PhonemicAwarenessUiState.Error(e.message ?: e::class.java.simpleName)
        }
    }

    private companion object {
        const val TAG = "PhonemicAwarenessViewModel"
    }
}
