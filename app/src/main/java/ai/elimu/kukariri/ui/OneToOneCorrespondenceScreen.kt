package ai.elimu.kukariri.ui

import ai.elimu.kukariri.OneToOneCorrespondenceItem
import ai.elimu.kukariri.OneToOneCorrespondenceUiState
import ai.elimu.kukariri.OneToOneCorrespondenceViewModel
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
 * The `ONE_TO_ONE_CORRESPONDENCE` skill: lists each set size and the student's mastery of counting it.
 * The surrounding `Scaffold` is provided by [KukaririApp].
 */
@Composable
fun OneToOneCorrespondenceScreen(viewModel: OneToOneCorrespondenceViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    OneToOneCorrespondenceContent(uiState = uiState, onRetry = viewModel::load)
}

@Composable
fun OneToOneCorrespondenceContent(uiState: OneToOneCorrespondenceUiState, onRetry: () -> Unit) {
    when (uiState) {
        OneToOneCorrespondenceUiState.Loading -> CenteredMessage(stringResource(R.string.loading)) {
            CircularProgressIndicator()
        }

        OneToOneCorrespondenceUiState.ProviderNotInstalled ->
            CenteredMessage(stringResource(R.string.provider_missing), onRetry = onRetry)

        is OneToOneCorrespondenceUiState.Error ->
            CenteredMessage(uiState.message, onRetry = onRetry)

        is OneToOneCorrespondenceUiState.Success -> OneToOneCorrespondenceTable(uiState.items)
    }
}

@Composable
private fun OneToOneCorrespondenceTable(items: List<OneToOneCorrespondenceItem>) {
    Column(Modifier.fillMaxSize()) {
        MasteryTableHeader(itemColumnTitle = stringResource(R.string.column_objects))
        HorizontalDivider(thickness = 2.dp)
        LazyColumn(Modifier.fillMaxSize()) {
            items(items, key = { it.objectCount }) { item ->
                OneToOneCorrespondenceRow(item)
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun OneToOneCorrespondenceRow(item: OneToOneCorrespondenceItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // "5"
        Text(
            text = item.objectCount.toString(),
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
private fun OneToOneCorrespondenceTablePreview() {
    KukaririTheme {
        OneToOneCorrespondenceTable(
            listOf(
                OneToOneCorrespondenceItem(1, 0.72f, 4),
                OneToOneCorrespondenceItem(2, 0.25f, 1),
                OneToOneCorrespondenceItem(3)
            )
        )
    }
}
