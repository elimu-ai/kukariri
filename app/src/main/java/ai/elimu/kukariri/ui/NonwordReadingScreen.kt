package ai.elimu.kukariri.ui

import ai.elimu.kukariri.NonwordReadingUiState
import ai.elimu.kukariri.NonwordReadingViewModel
import ai.elimu.kukariri.R
import ai.elimu.kukariri.NonwordItem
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
 * The `NONWORD_READING` skill: lists each nonword and the student's mastery of reading it.
 * The surrounding `Scaffold` is provided by [KukaririApp].
 */
@Composable
fun NonwordReadingScreen(viewModel: NonwordReadingViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Loading is slow, so it only happens while this screen is shown
    LifecycleStartEffect(viewModel) {
        viewModel.load()
        onStopOrDispose {}
    }
    NonwordReadingContent(uiState = uiState, onRetry = viewModel::load)
}

@Composable
fun NonwordReadingContent(uiState: NonwordReadingUiState, onRetry: () -> Unit) {
    when (uiState) {
        NonwordReadingUiState.Loading -> CenteredMessage(stringResource(R.string.loading)) {
            CircularProgressIndicator()
        }

        NonwordReadingUiState.ProviderNotInstalled ->
            CenteredMessage(stringResource(R.string.provider_missing), onRetry = onRetry)

        NonwordReadingUiState.Empty ->
            CenteredMessage(stringResource(R.string.empty), onRetry = onRetry)

        is NonwordReadingUiState.Error ->
            CenteredMessage(uiState.message, onRetry = onRetry)

        is NonwordReadingUiState.Success -> NonwordTable(uiState.items)
    }
}

@Composable
private fun NonwordTable(items: List<NonwordItem>) {
    Column(Modifier.fillMaxSize()) {
        MasteryTableHeader(itemColumnTitle = stringResource(R.string.column_nonword))
        HorizontalDivider(thickness = 2.dp)
        LazyColumn(Modifier.fillMaxSize()) {
            items(items, key = { it.letterSoundIds.joinToString(",") }) { item ->
                NonwordRow(item)
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun NonwordRow(item: NonwordItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            // Gray out nonwords that are not yet unlocked for memorization
            .alpha(if (item.isUnlocked) 1f else LOCKED_ALPHA),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // "c + a (3,548)"
        Text(
            text = "${item.text} (${NumberFormat.getIntegerInstance().format(item.usageCount)})",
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
private fun NonwordTablePreview() {
    KukaririTheme {
        NonwordReadingContent(
            uiState = NonwordReadingUiState.Success(
                listOf(
                    NonwordItem(listOf(1, 2, 5), "cag", 120, 0.72f, 4),
                    NonwordItem(listOf(4, 2, 3), "bat", 100, 0.10f, 0),
                    NonwordItem(listOf(6, 7, 8), "lom", 90, 0.0f, 0, isUnlocked = false)
                )
            ),
            onRetry = {}
        )
    }
}
