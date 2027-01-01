package ai.elimu.kukariri.ui

import ai.elimu.kukariri.OralCountingItem
import ai.elimu.kukariri.OralCountingUiState
import ai.elimu.kukariri.OralCountingViewModel
import ai.elimu.kukariri.R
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
 * The `ORAL_COUNTING` skill: lists each range of numbers and the student's mastery of counting it.
 * The surrounding `Scaffold` is provided by [KukaririApp].
 */
@Composable
fun OralCountingScreen(viewModel: OralCountingViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    OralCountingContent(uiState = uiState, onRetry = viewModel::load)
}

@Composable
fun OralCountingContent(uiState: OralCountingUiState, onRetry: () -> Unit) {
    when (uiState) {
        OralCountingUiState.Loading -> CenteredMessage(stringResource(R.string.loading)) {
            CircularProgressIndicator()
        }

        OralCountingUiState.ProviderNotInstalled ->
            CenteredMessage(stringResource(R.string.provider_missing), onRetry = onRetry)

        is OralCountingUiState.Error ->
            CenteredMessage(uiState.message, onRetry = onRetry)

        is OralCountingUiState.Success -> OralCountingTable(uiState.items)
    }
}

@Composable
private fun OralCountingTable(items: List<OralCountingItem>) {
    Column(Modifier.fillMaxSize()) {
        MasteryTableHeader(itemColumnTitle = stringResource(R.string.column_numbers))
        HorizontalDivider(thickness = 2.dp)
        LazyColumn(Modifier.fillMaxSize()) {
            items(items, key = { it.countTo }) { item ->
                OralCountingRow(item)
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun OralCountingRow(item: OralCountingItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // "1…5"
        Text(
            text = "1…${item.countTo}",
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
private fun OralCountingTablePreview() {
    KukaririTheme {
        OralCountingTable(
            listOf(
                OralCountingItem(2, 0.72f, 4),
                OralCountingItem(3, 0.25f, 1),
                OralCountingItem(4)
            )
        )
    }
}
