package ai.elimu.kukariri

import ai.elimu.analytics.utils.EventProviderUtil
import ai.elimu.content_provider.utils.ContentProviderUtil
import ai.elimu.kukariri.logic.UnlockHelper
import ai.elimu.model.v2.enums.analytics.ContentType
import ai.elimu.model.v2.enums.content.LiteracySkill
import ai.elimu.model.v2.gson.content.LetterSoundGson
import ai.elimu.model.v2.srs.SpacedRepetitionHelper
import android.app.Application
import android.util.Log
import androidx.core.net.toUri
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

    /** Kept, since extracting the syllables is slow. Only the masteries are reloaded. */
    @Volatile
    private var cachedSyllables: List<SyllableItem>? = null

    /**
     * (Re)loads the syllables and their masteries. Called every time the screen is shown, so the
     * masteries are refreshed when the student returns to it.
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
            val syllables = cachedSyllables
                ?: loadSyllables(providerApplicationId).also { cachedSyllables = it.ifEmpty { null } }
            val items = syllables.map { item ->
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
            val unlockedIndices = UnlockHelper.getUnlockedIndices(items.map { it.recallProbability })
            val itemsWithUnlockStatus = items.mapIndexed { index, item ->
                item.copy(isUnlocked = index in unlockedIndices)
            }
            if (itemsWithUnlockStatus.isEmpty()) {
                SyllableNamingUiState.Empty
            } else {
                SyllableNamingUiState.Success(itemsWithUnlockStatus)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load syllables", e)
            SyllableNamingUiState.Error(e.message ?: e::class.java.simpleName)
        }
    }

    /** Extracts the syllables from the words. The masteries are not yet calculated. */
    private fun CoroutineScope.loadSyllables(providerApplicationId: String): List<SyllableItem> {
        val context = getApplication<Application>()

        // The words are provided without their letter-sounds, since including them is too slow.
        // So the letter-sounds are loaded once, and only their IDs are looked up per word.
        val letterSoundsById = ContentProviderUtil
            .getAllLetterSoundGsons(context, providerApplicationId)
            .associateBy { it.id }
        val wordGsons = ContentProviderUtil.getAllWordGsons(context, providerApplicationId)
        wordGsons.forEach { wordGson ->
            ensureActive()

            wordGson.letterSounds =
                letterSoundIdsOf(wordGson.id, providerApplicationId).map { letterSoundId ->
                    // An unknown letter-sound has no sound, so its pairs are skipped
                    letterSoundsById[letterSoundId] ?: LetterSoundGson()
                }
        }
        return syllableItemsFrom(wordGsons)
    }

    /** The IDs of the letter-sounds of a word, in the order in which they appear in the word. */
    private fun letterSoundIdsOf(wordId: Long, providerApplicationId: String): List<Long> {
        val uri = ("content://$providerApplicationId.provider.letter_sound_provider" +
                "/letter_sounds/by-word-id/$wordId").toUri()
        val cursor = getApplication<Application>().contentResolver.query(uri, null, null, null, null)
        return checkNotNull(cursor) { "cursor == null" }.use {
            val columnIndex = it.getColumnIndexOrThrow("letterSounds_id")
            buildList {
                while (it.moveToNext()) add(it.getLong(columnIndex))
            }
        }
    }

    private companion object {
        const val TAG = "SyllableNamingViewModel"
    }
}
