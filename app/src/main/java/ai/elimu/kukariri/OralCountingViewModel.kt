package ai.elimu.kukariri

import ai.elimu.analytics.utils.EventProviderUtil
import ai.elimu.kukariri.logic.SpacedRepetitionHelper
import ai.elimu.model.v2.enums.analytics.ContentType
import ai.elimu.model.v2.enums.content.NumeracySkill
import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface OralCountingUiState {
    data object Loading : OralCountingUiState
    data class Error(val message: String) : OralCountingUiState
    data class Success(
        /** Probability (0.0..1.0) that the student can still count orally. */
        val recallProbability: Float,
        /** 0..[MAX_STARS] */
        val masteryStars: Int
    ) : OralCountingUiState
}

/**
 * Unlike the literacy skills, `ORAL_COUNTING` is not assessed per content item (e.g. per word), so
 * there is only a single mastery to show: the one of the skill itself.
 */
class OralCountingViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow<OralCountingUiState>(OralCountingUiState.Loading)
    val uiState: StateFlow<OralCountingUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    /**
     * (Re)loads the mastery. Called from `MainActivity.onStart`, so the mastery is refreshed every
     * time the student returns to the app.
     */
    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = OralCountingUiState.Loading
            _uiState.value = withContext(Dispatchers.IO) { fetchMastery() }
        }
    }

    private fun fetchMastery(): OralCountingUiState {
        val context = getApplication<Application>()

        // `EventProviderUtil` shows a `Toast` (which is not allowed on this thread) if the provider
        // is missing, so make sure it is installed first
        val providerAuthority =
            "${BuildConfig.ANALYTICS_APPLICATION_ID}.provider.numeracy_assessment_event_provider"
        if (context.packageManager.resolveContentProvider(providerAuthority, 0) == null) {
            return OralCountingUiState.Error("Provider missing")
        }

        return try {
            // `contentIds` and `contentType` are not used when querying the events of a skill
            val assessmentEventGsons = EventProviderUtil
                .getNumeracyAssessmentEventGsons(
                    numeracySkill = NumeracySkill.ORAL_COUNTING,
                    contentIds = emptyList(),
                    contentType = ContentType.NUMBER,
                    context = context,
                    analyticsApplicationId = BuildConfig.ANALYTICS_APPLICATION_ID
                )
                // `SpacedRepetitionHelper` expects the most recent events first
                .sortedByDescending { it.timestamp.timeInMillis }
            Log.i(TAG, "assessmentEventGsons.size: ${assessmentEventGsons.size}")

            val recallProbability = SpacedRepetitionHelper.getRecallProbability(assessmentEventGsons)
            OralCountingUiState.Success(
                recallProbability = recallProbability,
                masteryStars = starsFor(recallProbability)
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load mastery", e)
            OralCountingUiState.Error(e.message ?: e::class.java.simpleName)
        }
    }

    private companion object {
        const val TAG = "OralCountingViewModel"
    }
}
