package ai.elimu.kukariri.ui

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
 * The `ORAL_COUNTING` skill: shows the student's mastery of counting orally. The surrounding
 * `Scaffold` is provided by [KukaririApp].
 */
@Composable
fun OralCountingScreen(viewModel: OralCountingViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    OralCountingContent(uiState = uiState, onRetry = viewModel::load)
}

@Composable
fun OralCountingContent(uiState: OralCountingUiState, onRetry: () -> Unit) {
    when (uiState) {
        OralCountingUiState.Loading -> CenteredMessage("Loading...") {
            CircularProgressIndicator()
        }

        is OralCountingUiState.Error ->
            CenteredMessage(uiState.message, onRetry = onRetry)

        is OralCountingUiState.Success -> OralCountingTable(uiState)
    }
}

@Composable
private fun OralCountingTable(uiState: OralCountingUiState.Success) {
    Column(Modifier.fillMaxSize()) {
        MasteryTableHeader(itemColumnTitle = stringResource(R.string.column_counting))
        HorizontalDivider(thickness = 2.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "1, 2, 3…",
                fontSize = 28.sp,
                modifier = Modifier
                    .weight(0.4f)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            )
            VerticalDivider()
            MasteryStars(
                stars = uiState.masteryStars,
                recallProbability = uiState.recallProbability,
                modifier = Modifier.weight(0.6f)
            )
        }
        HorizontalDivider()
    }
}

@Preview(showBackground = true)
@Composable
private fun OralCountingContentPreview() {
    KukaririTheme {
        OralCountingContent(
            uiState = OralCountingUiState.Success(recallProbability = 0.72f, masteryStars = 4),
            onRetry = {}
        )
    }
}
