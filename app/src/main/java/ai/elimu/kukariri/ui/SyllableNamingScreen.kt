package ai.elimu.kukariri.ui

import ai.elimu.kukariri.SyllableNamingUiState
import ai.elimu.kukariri.SyllableNamingViewModel
import ai.elimu.kukariri.R
import ai.elimu.kukariri.SyllableItem
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.NumberFormat

/**
 * The `SYLLABLE_NAMING` skill: lists each syllable and the student's mastery of naming it.
 * The surrounding `Scaffold` is provided by [KukaririApp].
 */
@Composable
fun SyllableNamingScreen(viewModel: SyllableNamingViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Loading is slow, so it only happens while this screen is shown
    LifecycleStartEffect(viewModel) {
        viewModel.load()
        onStopOrDispose {}
    }
    SyllableNamingContent(uiState = uiState, onRetry = viewModel::load)
}

@Composable
fun SyllableNamingContent(uiState: SyllableNamingUiState, onRetry: () -> Unit) {
    when (uiState) {
        SyllableNamingUiState.Loading -> CenteredMessage(stringResource(R.string.loading)) {
            CircularProgressIndicator()
        }

        SyllableNamingUiState.ProviderNotInstalled ->
            CenteredMessage(stringResource(R.string.provider_missing), onRetry = onRetry)

        SyllableNamingUiState.Empty ->
            CenteredMessage(stringResource(R.string.empty), onRetry = onRetry)

        is SyllableNamingUiState.Error ->
            CenteredMessage(uiState.message, onRetry = onRetry)

        is SyllableNamingUiState.Success -> SyllableTable(uiState.items)
    }
}

@Composable
private fun SyllableTable(items: List<SyllableItem>) {
    Column(Modifier.fillMaxSize()) {
        MasteryTableHeader(itemColumnTitle = stringResource(R.string.column_syllable))
        HorizontalDivider(thickness = 2.dp)
        LazyColumn(Modifier.fillMaxSize()) {
            items(items, key = { it.letterSoundIds.joinToString(",") }) { item ->
                SyllableRow(item)
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun SyllableRow(item: SyllableItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            // Gray out syllables that are not yet unlocked for memorization
            .alpha(if (item.isUnlocked) 1f else LOCKED_ALPHA),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // "c + a (3,548)"
        Text(
            text = "${item.letters} (${NumberFormat.getIntegerInstance().format(item.usageCount)})",
            // Smaller than in the other tables, to fit the letters and the count
            fontSize = 20.sp,
            modifier = Modifier
                .weight(0.4f)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )
        VerticalDivider()
        MasteryStars(
            stars = item.masteryStars,
            recallProbability = item.recallProbability,
            modifier = Modifier.weight(0.6f)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SyllableTablePreview() {
    KukaririTheme {
        SyllableNamingContent(
            uiState = SyllableNamingUiState.Success(
                listOf(
                    SyllableItem(listOf(1, 2), "c + a", 120, 0.72f, 4),
                    SyllableItem(listOf(2, 3), "a + t", 100, 0.10f, 0),
                    SyllableItem(listOf(4, 2), "s + a", 90, 0.25f, 1),
                    SyllableItem(listOf(3, 4), "t + s", 80, 0.00f, 0, isUnlocked = false)
                )
            ),
            onRetry = {}
        )
    }
}
