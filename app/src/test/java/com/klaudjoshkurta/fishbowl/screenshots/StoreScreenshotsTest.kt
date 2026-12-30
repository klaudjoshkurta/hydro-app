package com.klaudjoshkurta.fishbowl.screenshots

import android.app.Application
import android.content.res.Configuration
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.klaudjoshkurta.fishbowl.domain.model.BowlFish
import com.klaudjoshkurta.fishbowl.domain.model.ThemeMode
import com.klaudjoshkurta.fishbowl.ui.achievements.AchievementsScreen
import com.klaudjoshkurta.fishbowl.ui.dailygoal.DailyGoalScreen
import com.klaudjoshkurta.fishbowl.ui.drinkingtips.DrinkingTipsScreen
import com.klaudjoshkurta.fishbowl.ui.history.HistoryScreen
import com.klaudjoshkurta.fishbowl.ui.home.HomeScreen
import com.klaudjoshkurta.fishbowl.ui.home.components.rememberPickerArtwork
import com.klaudjoshkurta.fishbowl.ui.home.rememberFishbowlSticker
import com.klaudjoshkurta.fishbowl.ui.menu.MenuScreen
import com.klaudjoshkurta.fishbowl.ui.onboarding.OnboardingScreen
import com.klaudjoshkurta.fishbowl.ui.settings.SettingsScreen
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlTheme
import java.io.File
import java.util.Locale
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Headless Play Store renders of the real Compose screens.
 *
 * Inspection mode is on so sticker artwork decodes on the first frame, fish motion
 * freezes, avatars skip DiceBear, and modal sheets draw inline. No Hilt, Room, or
 * network is involved.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [37],
    application = Application::class,
    qualifiers = "w360dp-h800dp-xxhdpi",
)
class StoreScreenshotsTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun recordStoreScreens() {
        val outputRoot = rawOutputDir()
        var language by mutableStateOf(LANGUAGES.first())
        var theme by mutableStateOf(THEMES.first())
        var screen by mutableStateOf(SCREENS.first())
        composeRule.setContent {
            ScreenshotSurface(language.locale, dark = theme.dark) {
                screen.content()
            }
        }
        for (nextLanguage in LANGUAGES) {
            for (nextTheme in THEMES) {
                for (nextScreen in SCREENS) {
                    composeRule.runOnIdle {
                        language = nextLanguage
                        theme = nextTheme
                        screen = nextScreen
                    }
                    composeRule.waitForIdle()
                    val file = File(outputRoot, "${nextLanguage.tag}/${nextTheme.tag}/${nextScreen.id}.png")
                    file.parentFile?.mkdirs()
                    composeRule.onRoot().captureRoboImage(file)
                }
            }
        }
    }

    private fun rawOutputDir(): File {
        System.getProperty("roborazzi.output.dir")?.let { return File(it) }
        val cwd = File(System.getProperty("user.dir") ?: ".")
        val repoRoot = if (File(cwd, "settings.gradle.kts").isFile) cwd else cwd.parentFile
        return File(repoRoot, "store-assets/raw")
    }

    companion object {
        private val LANGUAGES = listOf(
            Language("en", Locale.US),
            Language("el", Locale.forLanguageTag("el-GR")),
        )
        private val THEMES = listOf(
            Theme("light", dark = false),
            Theme("dark", dark = true),
        )
        private val SCREENS = listOf(
            Screen("home") { HomeListing(showAddSheet = false) },
            Screen("add-water") { HomeListing(showAddSheet = true) },
            Screen("history") { HistoryListing() },
            Screen("daily-goal") {
                DailyGoalScreen(goalMl = ScreenshotSampleData.goalMl, onNavigateBack = {}, onSave = {})
            },
            Screen("achievements") {
                AchievementsScreen(streakDays = ScreenshotSampleData.streakDays, onNavigateBack = {})
            },
            Screen("onboarding") { OnboardingListing() },
            Screen("menu") {
                MenuScreen(
                    profileName = ScreenshotSampleData.name,
                    avatarColor = ScreenshotSampleData.avatarColor,
                    avatarSeed = ScreenshotSampleData.avatarSeed,
                    onNavigateToAchievements = {},
                    onNavigateToDrinkingTips = {},
                    onNavigateToAbout = {},
                    onNavigateBack = {},
                    onNavigateToProfile = {},
                    onNavigateToSettings = {},
                )
            },
            Screen("tips") { DrinkingTipsScreen(onNavigateBack = {}) },
            Screen("settings") {
                SettingsScreen(
                    goalMl = ScreenshotSampleData.goalMl,
                    onEditGoal = {},
                    theme = ThemeMode.System,
                    onThemeChange = {},
                    haptics = true,
                    onHapticsChange = {},
                    fishMessages = true,
                    onFishMessagesChange = {},
                    onNavigateBack = {},
                )
            },
        )
    }
}

private data class Language(val tag: String, val locale: Locale)
private data class Theme(val tag: String, val dark: Boolean)
private data class Screen(val id: String, val content: @Composable () -> Unit)

@Composable
private fun ScreenshotSurface(
    locale: Locale,
    dark: Boolean,
    content: @Composable () -> Unit,
) {
    val base = LocalContext.current
    val localized = remember(locale, base) {
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        base.createConfigurationContext(config)
    }
    CompositionLocalProvider(
        LocalContext provides localized,
        LocalConfiguration provides localized.resources.configuration,
        LocalInspectionMode provides true,
    ) {
        FishbowlTheme(darkTheme = dark) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
                content = content,
            )
        }
    }
}

@Composable
private fun HomeListing(showAddSheet: Boolean) {
    val pickers = rememberPickerArtwork(fishFirst = false)
    HomeScreen(
        fishbowl = rememberFishbowlSticker(),
        waterMl = ScreenshotSampleData.intakeMl,
        celebrateGoal = { false },
        onCelebrationStarted = {},
        goalMl = ScreenshotSampleData.goalMl,
        onEditGoal = {},
        onAddWater = {},
        pickers = pickers,
        showAddSheet = showAddSheet,
        sheetVisible = true,
        onShowAddSheet = {},
        onCustomAmount = {},
        onNavigateToMenu = {},
        onNavigateToHistory = {},
        fishMessagesEnabled = !showAddSheet,
        selectedFish = BowlFish.GOLDFISH,
        onFishSelected = {},
    )
}

@Composable
private fun HistoryListing() {
    val history = remember { ScreenshotSampleData.history() }
    val pickers = rememberPickerArtwork(fishFirst = false)
    HistoryScreen(
        today = ScreenshotSampleData.historyToday,
        history = history,
        totals = ScreenshotSampleData.totals(history),
        firstDay = ScreenshotSampleData.historyToday - 60,
        onUpdateEntry = {},
        onDeleteEntry = {},
        stickers = { pickers.value.containers },
        goalMl = ScreenshotSampleData.goalMl,
        onNavigateBack = {},
    )
}

@Composable
private fun OnboardingListing() {
    val fishbowl = rememberFishbowlSticker()
    val pickers = rememberPickerArtwork(fishFirst = true)
    OnboardingScreen(
        fishbowl = fishbowl,
        fishStickers = { pickers.value.fish },
        fish = BowlFish.GOLDFISH,
        onFishSelected = {},
        goalMl = ScreenshotSampleData.goalMl,
        initialStep = 0,
        onOnboardingComplete = { _, _, _, _ -> },
    )
}
