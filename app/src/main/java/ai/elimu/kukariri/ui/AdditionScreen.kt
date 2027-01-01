package ai.elimu.kukariri.ui

import ai.elimu.kukariri.AdditionItem
import ai.elimu.kukariri.AdditionUiState
import ai.elimu.kukariri.AdditionViewModel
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
 * The `ADDITION` skill: lists each addition fact and the student's mastery of solving it.
 * The surrounding `Scaffold` is provided by [KukaririApp].
 */
@Composable
fun AdditionScreen(viewModel: AdditionViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AdditionContent(uiState = uiState, onRetry = viewModel::load)
}

@Composable
fun AdditionContent(uiState: AdditionUiState, onRetry: () -> Unit) {
    when (uiState) {
        AdditionUiState.Loading -> CenteredMessage(stringResource(R.string.loading)) {
            CircularProgressIndicator()
        }

        AdditionUiState.ProviderNotInstalled ->
            CenteredMessage(stringResource(R.string.provider_missing), onRetry = onRetry)

        is AdditionUiState.Error ->
            CenteredMessage(uiState.message, onRetry = onRetry)

        is AdditionUiState.Success -> AdditionTable(uiState.items)
    }
}

@Composable
private fun AdditionTable(items: List<AdditionItem>) {
    Column(Modifier.fillMaxSize()) {
        MasteryTableHeader(itemColumnTitle = stringResource(R.string.column_addition))
        HorizontalDivider(thickness = 2.dp)
        LazyColumn(Modifier.fillMaxSize()) {
            items(items, key = { "${it.firstAddend}+${it.secondAddend}" }) { item ->
                AdditionRow(item)
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun AdditionRow(item: AdditionItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // "2 + 3"
        Text(
            text = "${item.firstAddend} + ${item.secondAddend}",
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
private fun AdditionTablePreview() {
    KukaririTheme {
        AdditionTable(
            listOf(
                AdditionItem(1, 1, 0.72f, 4),
                AdditionItem(1, 2, 0.25f, 1),
                AdditionItem(2, 1)
            )
        )
    }
}
