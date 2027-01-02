package ai.elimu.kukariri

import ai.elimu.kukariri.ui.KukaririApp
import ai.elimu.kukariri.ui.KukaririTheme
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import java.util.Locale

class MainActivity : ComponentActivity() {

    companion object {
        private const val TAG = "MainActivity"
    }

    private val phonemicAwarenessViewModel: PhonemicAwarenessViewModel by viewModels()
    private val letterSoundsViewModel: LetterSoundsViewModel by viewModels()
    private val syllableNamingViewModel: SyllableNamingViewModel by viewModels()
    private val nonwordReadingViewModel: NonwordReadingViewModel by viewModels()
    private val familiarWordsViewModel: FamiliarWordsViewModel by viewModels()
    private val oralCountingViewModel: OralCountingViewModel by viewModels()
    private val oneToOneCorrespondenceViewModel: OneToOneCorrespondenceViewModel by viewModels()
    private val numberIdentificationViewModel: NumberIdentificationViewModel by viewModels()
    private val additionViewModel: AdditionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        Log.i(TAG, "onCreate")
        super.onCreate(savedInstanceState)

        val deviceLocale = Locale.getDefault()
        Log.i(TAG, "deviceLocale: $deviceLocale")
        val deviceLanguage = deviceLocale.language
        Log.i(TAG, "deviceLanguage: $deviceLanguage")

        enableEdgeToEdge()
        hideStatusBar()
        setContent {
            KukaririTheme {
                KukaririApp(
                    phonemicAwarenessViewModel,
                    letterSoundsViewModel,
                    syllableNamingViewModel,
                    nonwordReadingViewModel,
                    familiarWordsViewModel,
                    oralCountingViewModel,
                    oneToOneCorrespondenceViewModel,
                    numberIdentificationViewModel,
                    additionViewModel
                )
            }
        }
    }

    override fun onStart() {
        Log.i(TAG, "onStart")
        super.onStart()

        // Reload the masteries every time the student returns to the app
        phonemicAwarenessViewModel.load()
        letterSoundsViewModel.load()
        familiarWordsViewModel.load()
        oralCountingViewModel.load()
        oneToOneCorrespondenceViewModel.load()
        numberIdentificationViewModel.load()
        additionViewModel.load()
    }

    /** Hides the status bar. A swipe from the top edge reveals it temporarily. */
    private fun hideStatusBar() {
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController.hide(WindowInsetsCompat.Type.statusBars())
    }
}
