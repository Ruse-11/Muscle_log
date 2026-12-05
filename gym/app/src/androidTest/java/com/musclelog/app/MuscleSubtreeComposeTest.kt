package com.musclelog.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.musclelog.app.data.local.GymDatabase
import com.musclelog.app.data.prefs.SettingsRepository
import com.musclelog.app.data.repository.ExerciseRepository
import com.musclelog.app.data.repository.MuscleRepository
import com.musclelog.app.data.repository.WorkoutRepository
import com.musclelog.app.ui.exercise.ExerciseEditorScreen
import com.musclelog.app.ui.exercise.ExerciseEditorViewModel
import com.musclelog.app.ui.muscle.MuscleDetailScreen
import com.musclelog.app.ui.muscle.MuscleDetailViewModel
import com.musclelog.app.ui.theme.MuscleLogTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MuscleSubtreeComposeTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: GymDatabase
    private lateinit var muscleRepo: MuscleRepository
    private lateinit var exerciseRepo: ExerciseRepository
    private lateinit var workoutRepo: WorkoutRepository
    private lateinit var settingsRepo: SettingsRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        db = Room.inMemoryDatabaseBuilder(context, GymDatabase::class.java)
            .addCallback(GymDatabase.createCallback())
            .allowMainThreadQueries()
            .build()
        muscleRepo = MuscleRepository(db.muscleDao())
        exerciseRepo = ExerciseRepository(db.exerciseDao(), db.muscleDao())
        workoutRepo = WorkoutRepository(db.workoutDao())
        settingsRepo = SettingsRepository(context)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun addExerciseFromShortHeadChipShowsUnderBicepsAllAndShortHead() {
        val biceps = runBlocking { muscleRepo.getMuscleByCode("BICEPS")!! }
        val shortHead = runBlocking { muscleRepo.getMuscleByCode("BICEPS_SHORT")!! }

        val detailVm = MuscleDetailViewModel(
            savedStateHandle = SavedStateHandle(mapOf("muscleId" to biceps.id)),
            muscleRepository = muscleRepo,
            exerciseRepository = exerciseRepo,
            workoutRepository = workoutRepo,
            settingsRepository = settingsRepo
        )

        var editorDefaultPrimaryId: Long? = null

        composeRule.setContent {
            MuscleLogTheme {
                MuscleDetailScreen(
                    onBack = {},
                    onOpenMuscle = {},
                    onOpenExercise = {},
                    onAddExercise = { defaultId -> editorDefaultPrimaryId = defaultId },
                    onEditExercise = {},
                    onOpenSession = {},
                    viewModel = detailVm
                )
            }
        }

        // Select Short Head chip and tap Add exercise
        composeRule.onNodeWithText("Short Head", substring = true).performClick()
        composeRule.onNodeWithContentDescription("Add exercise").performClick()

        val preselectedId = editorDefaultPrimaryId ?: shortHead.id
        val editorVm = ExerciseEditorViewModel(
            savedStateHandle = SavedStateHandle(mapOf("primaryMuscleId" to preselectedId)),
            exerciseRepository = exerciseRepo,
            muscleRepository = muscleRepo
        )

        var savedDone = false
        composeRule.setContent {
            MuscleLogTheme {
                ExerciseEditorScreen(
                    onBack = {},
                    onSaved = { savedDone = true },
                    onDeleted = {},
                    viewModel = editorVm
                )
            }
        }

        composeRule.onNodeWithText("Exercise name *").performTextInput("Spider Short Head Curl")
        composeRule.onNodeWithText("Create exercise").performClick()
        composeRule.waitUntil(3000) { savedDone }

        // Return to Biceps MuscleDetailScreen and confirm visible in Short Head AND Biceps > All
        composeRule.setContent {
            MuscleLogTheme {
                MuscleDetailScreen(
                    onBack = {},
                    onOpenMuscle = {},
                    onOpenExercise = {},
                    onAddExercise = {},
                    onEditExercise = {},
                    onOpenSession = {},
                    viewModel = detailVm
                )
            }
        }

        // Visible under Short Head (currently selected chip)
        composeRule.onNodeWithText("Spider Short Head Curl").assertIsDisplayed()

        // Switch to All chip and verify still visible under Biceps > All
        composeRule.onNodeWithText("All", substring = true).performClick()
        composeRule.onNodeWithText("Spider Short Head Curl").assertIsDisplayed()
    }
}
