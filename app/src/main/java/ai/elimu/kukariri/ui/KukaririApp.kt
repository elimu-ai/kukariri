package ai.elimu.kukariri.ui

import ai.elimu.kukariri.AdditionViewModel
import ai.elimu.kukariri.FamiliarWordsViewModel
import ai.elimu.kukariri.LetterSoundsViewModel
import ai.elimu.kukariri.NonwordReadingViewModel
import ai.elimu.kukariri.NumberIdentificationViewModel
import ai.elimu.kukariri.OneToOneCorrespondenceViewModel
import ai.elimu.kukariri.OralCountingViewModel
import ai.elimu.kukariri.PhonemicAwarenessViewModel
import ai.elimu.kukariri.R
import ai.elimu.kukariri.Skill
import ai.elimu.kukariri.SkillCategory
import ai.elimu.kukariri.SyllableNamingViewModel
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * App shell: a navigation drawer with one entry per [Skill], and the screen of the
 * currently selected skill.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KukaririApp(
    phonemicAwarenessViewModel: PhonemicAwarenessViewModel,
    letterSoundsViewModel: LetterSoundsViewModel,
    syllableNamingViewModel: SyllableNamingViewModel,
    nonwordReadingViewModel: NonwordReadingViewModel,
    familiarWordsViewModel: FamiliarWordsViewModel,
    oralCountingViewModel: OralCountingViewModel,
    oneToOneCorrespondenceViewModel: OneToOneCorrespondenceViewModel,
    numberIdentificationViewModel: NumberIdentificationViewModel,
    additionViewModel: AdditionViewModel
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var selectedSkill by rememberSaveable { mutableStateOf(Skill.LETTER_IDENTIFICATION) }

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                // Scrollable, so that all skills can be reached on small screens
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = stringResource(R.string.app_name) + " 🧠",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 24.dp)
                    )
                    SkillCategory.entries.forEach { category ->
                        if (category != SkillCategory.entries.first()) {
                            HorizontalDivider(Modifier.padding(horizontal = 28.dp, vertical = 8.dp))
                        }
                        Text(
                            text = stringResource(category.labelResId),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 28.dp, vertical = 12.dp)
                        )
                        Skill.entries.filter { it.category == category }.forEach { skill ->
                            NavigationDrawerItem(
                                label = { Text(stringResource(skill.labelResId)) },
                                selected = skill == selectedSkill,
                                onClick = {
                                    selectedSkill = skill
                                    scope.launch { drawerState.close() }
                                },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                        }
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(selectedSkill.labelResId)) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = stringResource(R.string.open_navigation_drawer)
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedSkill) {
                    Skill.PHONEMIC_AWARENESS ->
                        PhonemicAwarenessScreen(phonemicAwarenessViewModel)
                    Skill.LETTER_IDENTIFICATION -> LetterSoundsScreen(letterSoundsViewModel)
                    Skill.SYLLABLE_NAMING -> SyllableNamingScreen(syllableNamingViewModel)
                    Skill.NONWORD_READING -> NonwordReadingScreen(nonwordReadingViewModel)
                    Skill.FAMILIAR_WORD_READING -> FamiliarWordsScreen(familiarWordsViewModel)
                    Skill.ORAL_COUNTING -> OralCountingScreen(oralCountingViewModel)
                    Skill.ONE_TO_ONE_CORRESPONDENCE ->
                        OneToOneCorrespondenceScreen(oneToOneCorrespondenceViewModel)
                    Skill.NUMBER_IDENTIFICATION ->
                        NumberIdentificationScreen(numberIdentificationViewModel)
                    Skill.ADDITION -> AdditionScreen(additionViewModel)
                }
            }
        }
    }
}
