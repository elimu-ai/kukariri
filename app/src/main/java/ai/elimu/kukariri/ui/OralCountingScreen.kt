package ai.elimu.kukariri.ui

import ai.elimu.kukariri.R
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview

/**
 * The `ORAL_COUNTING` skill. The student's mastery of it is not shown yet, because it depends on
 * numeracy events from the Analytics app (see elimu-ai/analytics#498). The surrounding `Scaffold`
 * is provided by [KukaririApp].
 */
@Composable
fun OralCountingScreen() {
    CenteredMessage(stringResource(R.string.oral_counting_not_available))
}

@Preview(showBackground = true)
@Composable
private fun OralCountingScreenPreview() {
    KukaririTheme {
        OralCountingScreen()
    }
}
