package ai.elimu.kukariri.ui

import ai.elimu.kukariri.NumberIdentificationItem
import ai.elimu.kukariri.NumberIdentificationUiState
import ai.elimu.kukariri.NumberIdentificationViewModel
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
 * The `NUMBER_IDENTIFICATION` skill: lists each number and the student's mastery of identifying it.
 * The surrounding `Scaffold` is provided by [KukaririApp].
 */
@Composable
fun NumberIdentificationScreen(viewModel: NumberIdentificationViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    NumberIdentificationContent(uiState = uiState, onRetry = viewModel::load)
}

@Composable
fun NumberIdentificationContent(uiState: NumberIdentificationUiState, onRetry: () -> Unit) {
    when (uiState) {
        NumberIdentificationUiState.Loading -> CenteredMessage(stringResource(R.string.loading)) {
            CircularProgressIndicator()
        }

        NumberIdentificationUiState.ProviderNotInstalled ->
            CenteredMessage(stringResource(R.string.provider_missing), onRetry = onRetry)

        is NumberIdentificationUiState.Error ->
            CenteredMessage(uiState.message, onRetry = onRetry)

        is NumberIdentificationUiState.Success -> NumberIdentificationTable(uiState.items)
    }
}

@Composable
private fun NumberIdentificationTable(items: List<NumberIdentificationItem>) {
    Column(Modifier.fillMaxSize()) {
        MasteryTableHeader(itemColumnTitle = stringResource(R.string.column_numbers))
        HorizontalDivider(thickness = 2.dp)
        LazyColumn(Modifier.fillMaxSize()) {
            items(items, key = { it.number }) { item ->
                NumberIdentificationRow(item)
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun NumberIdentificationRow(item: NumberIdentificationItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // "12"
        Text(
            text = item.number.toString(),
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
private fun NumberIdentificationTablePreview() {
    KukaririTheme {
        NumberIdentificationTable(
            listOf(
                NumberIdentificationItem(0, 0.72f, 4),
                NumberIdentificationItem(1, 0.25f, 1),
                NumberIdentificationItem(2)
            )
        )
    }
}
