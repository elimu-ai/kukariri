package ai.elimu.kukariri.ui

import ai.elimu.kukariri.PhonemicAwarenessUiState
import ai.elimu.kukariri.PhonemicAwarenessViewModel
import ai.elimu.kukariri.R
import ai.elimu.kukariri.SoundItem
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * The `PHONEMIC_AWARENESS` skill: lists each sound and the student's mastery of identifying it.
 * The surrounding `Scaffold` is provided by [KukaririApp].
 */
@Composable
fun PhonemicAwarenessScreen(viewModel: PhonemicAwarenessViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PhonemicAwarenessContent(uiState = uiState, onRetry = viewModel::load)
}

@Composable
fun PhonemicAwarenessContent(uiState: PhonemicAwarenessUiState, onRetry: () -> Unit) {
    when (uiState) {
        PhonemicAwarenessUiState.Loading -> CenteredMessage(stringResource(R.string.loading)) {
            CircularProgressIndicator()
        }

        PhonemicAwarenessUiState.ProviderNotInstalled ->
            CenteredMessage(stringResource(R.string.provider_missing), onRetry = onRetry)

        PhonemicAwarenessUiState.Empty ->
            CenteredMessage(stringResource(R.string.empty), onRetry = onRetry)

        is PhonemicAwarenessUiState.Error ->
            CenteredMessage(uiState.message, onRetry = onRetry)

        is PhonemicAwarenessUiState.Success -> SoundTable(uiState.items)
    }
}

@Composable
private fun SoundTable(items: List<SoundItem>) {
    Column(Modifier.fillMaxSize()) {
        MasteryTableHeader(itemColumnTitle = stringResource(R.string.column_sound))
        HorizontalDivider(thickness = 2.dp)
        LazyColumn(Modifier.fillMaxSize()) {
            items(items, key = { it.id }) { item ->
                SoundRow(item)
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun SoundRow(item: SoundItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // "/e/"
        Text(
            text = "/${item.sound}/",
            fontSize = 28.sp,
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
private fun SoundTablePreview() {
    KukaririTheme {
        PhonemicAwarenessContent(
            uiState = PhonemicAwarenessUiState.Success(
                listOf(
                    SoundItem(1, "e", 120, 0.72f, 4),
                    SoundItem(2, "t", 100, 0.10f, 0),
                    SoundItem(3, "a", 90, 0.25f, 1)
                )
            ),
            onRetry = {}
        )
    }
}
