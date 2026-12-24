package ai.elimu.kukariri

import ai.elimu.analytics.utils.EventProviderUtil
import ai.elimu.content_provider.utils.ContentProviderUtil
import ai.elimu.model.v2.enums.analytics.ContentType
import ai.elimu.model.v2.enums.content.LiteracySkill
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

sealed interface SyllableNamingUiState {
    data object Loading : SyllableNamingUiState
    data object ProviderNotInstalled : SyllableNamingUiState
    data object Empty : SyllableNamingUiState
    data class Error(val message: String) : SyllableNamingUiState
    data class Success(val items: List<SyllableItem>) : SyllableNamingUiState
}

class SyllableNamingViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState =
        MutableStateFlow<SyllableNamingUiState>(SyllableNamingUiState.Loading)
    val uiState: StateFlow<SyllableNamingUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    /**
     * (Re)loads the syllables and their masteries. Called from `MainActivity.onStart`, so the
     * masteries are refreshed every time the student returns to the app.
     */
    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = SyllableNamingUiState.Loading
            _uiState.value = withContext(Dispatchers.IO) { fetchSyllables() }
        }
    }

    private fun CoroutineScope.fetchSyllables(): SyllableNamingUiState {
        val context = getApplication<Application>()

        val providerApplicationId = CONTENT_PROVIDER_APPLICATION_IDS.firstOrNull { applicationId ->
            context.packageManager.resolveContentProvider(
                "$applicationId.provider.word_provider", 0
            ) != null
        } ?: return SyllableNamingUiState.ProviderNotInstalled
        Log.i(TAG, "providerApplicationId: $providerApplicationId")

        return try {
            // The syllables are extracted from the letter-sounds of the words
            val wordGsons = ContentProviderUtil.getAllWordGsons(context, providerApplicationId)
            wordGsons.forEach { wordGson ->
                ensureActive()

                // The words are provided without their letter-sounds, so they are looked up here
                wordGson.letterSounds = ContentProviderUtil.getLetterSoundGsons(
                    wordGson.id, context, providerApplicationId
                )
            }
            val items = syllableItemsFrom(wordGsons).map { item ->
                // Stop querying if this load has been replaced by a newer one
                ensureActive()

                // The events are returned with the most recent ones first, which is what
                // `SpacedRepetitionHelper` expects
                val assessmentEventGsons = EventProviderUtil.getLiteracyAssessmentEventGsons(
                    literacySkill = LiteracySkill.SYLLABLE_NAMING,
                    contentIds = item.letterSoundIds,
                    contentType = ContentType.LETTER_SOUND,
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
                SyllableNamingUiState.Empty
            } else {
                SyllableNamingUiState.Success(items)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load syllables", e)
            SyllableNamingUiState.Error(e.message ?: e::class.java.simpleName)
        }
    }

    private companion object {
        const val TAG = "SyllableNamingViewModel"
    }
}
