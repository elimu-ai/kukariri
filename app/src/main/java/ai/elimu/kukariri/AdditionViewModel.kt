package ai.elimu.kukariri

import ai.elimu.analytics.utils.EventProviderUtil
import ai.elimu.model.v2.enums.content.NumeracySkill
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

sealed interface AdditionUiState {
    data object Loading : AdditionUiState
    data object ProviderNotInstalled : AdditionUiState
    data class Error(val message: String) : AdditionUiState
    data class Success(val items: List<AdditionItem>) : AdditionUiState
}

class AdditionViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow<AdditionUiState>(AdditionUiState.Loading)
    val uiState: StateFlow<AdditionUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    /**
     * (Re)loads the masteries. Called from `MainActivity.onStart`, so they are refreshed every
     * time the student returns to the app.
     */
    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = AdditionUiState.Loading
            _uiState.value = withContext(Dispatchers.IO) { fetchMasteries() }
        }
    }

    private fun CoroutineScope.fetchMasteries(): AdditionUiState {
        val context = getApplication<Application>()

        context.packageManager.resolveContentProvider(
            "${BuildConfig.ANALYTICS_APPLICATION_ID}.provider.numeracy_assessment_event_provider", 0
        ) ?: return AdditionUiState.ProviderNotInstalled

        return try {
            val items = additionItems().map { item ->
                // Stop querying if this load has been replaced by a newer one
                ensureActive()

                // The events are returned with the most recent ones first, which is what
                // `SpacedRepetitionHelper` expects
                val assessmentEventGsons = EventProviderUtil.getNumeracyAssessmentEventGsons(
                    numeracySkill = NumeracySkill.ADDITION,
                    numberValues = item.numberValues,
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
            AdditionUiState.Success(items)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load addition masteries", e)
            AdditionUiState.Error(e.message ?: e::class.java.simpleName)
        }
    }

    private companion object {
        const val TAG = "AdditionViewModel"
    }
}
