package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.MangoDatabase
import com.example.data.local.PreferencesManager
import com.example.data.model.AppLanguage
import com.example.data.remote.WeatherApiService
import com.example.data.remote.configureAppCheck
import com.example.data.repository.MangoAiRepository
import com.example.data.repository.MangoDataRepository
import com.example.data.repository.WeatherRepository
import com.example.localization.stringsFor
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DiseaseDetectionScreen
import com.example.ui.screens.FarmerRegistrationScreen
import com.example.ui.screens.FertilizerScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LanguageSelectionScreen
import com.example.ui.screens.MangoGuideScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PesticideCalculatorScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WeatherAdvisoryScreen
import com.example.ui.theme.MangoMitraTheme
import com.example.ui.viewmodel.MangoMitraViewModel
import com.example.util.ConnectivityObserver
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

const val ROUTE_HOME = "home"
const val ROUTE_DISEASE = "disease"
const val ROUTE_ASSISTANT = "assistant"
const val ROUTE_GUIDE = "guide"
const val ROUTE_PROFILE = "profile"
const val ROUTE_FERTILIZER = "fertilizer"
const val ROUTE_PESTICIDE = "pesticide"
const val ROUTE_WEATHER = "weather"
const val ROUTE_HISTORY = "history"
const val ROUTE_EDIT_PROFILE = "edit_profile"

private sealed interface SessionState {
    data object Loading : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val userId: String) : SessionState
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Mandatory Firebase App Check wiring for Firebase AI Logic before any Compose UI or ViewModels
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            MangoMitraTheme {
                MangoMitraRoot()
            }
        }
    }
}

@Composable
fun MangoMitraRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appContext = context.applicationContext
    val prefs = remember(appContext) { PreferencesManager(appContext) }
    val roomDb = remember(appContext) { MangoDatabase.getInstance(appContext) }
    val dataRepo = remember(roomDb, prefs) { MangoDataRepository(roomDb.mangoDao(), prefs) }

    val language by prefs.languageFlow.collectAsStateWithLifecycle(initialValue = AppLanguage.ENGLISH)
    val languageSelected by prefs.languageSelectedFlow.collectAsStateWithLifecycle(initialValue = false)
    val onboardingDone by prefs.onboardingDoneFlow.collectAsStateWithLifecycle(initialValue = false)
    val sessionState by remember(prefs) {
        prefs.activeUserIdFlow.map { uid ->
            if (uid.isNullOrBlank()) SessionState.LoggedOut else SessionState.LoggedIn(uid)
        }
    }.collectAsStateWithLifecycle(initialValue = SessionState.Loading)

    var showSplash by remember { mutableStateOf(true) }
    val strings = stringsFor(language)

    when {
        showSplash -> {
            SplashScreen(
                strings = strings,
                onTimeout = { showSplash = false }
            )
        }

        !languageSelected -> {
            LanguageSelectionScreen(
                currentLanguage = language,
                onSelectLanguage = { lang ->
                    scope.launch { prefs.setLanguage(lang, markSelected = false) }
                },
                onContinue = {
                    scope.launch { prefs.setLanguage(language, markSelected = true) }
                }
            )
        }

        !onboardingDone -> {
            OnboardingScreen(
                language = language,
                onSelectLanguage = { lang ->
                    scope.launch { prefs.setLanguage(lang, markSelected = true) }
                },
                onFinish = {
                    scope.launch { prefs.setOnboardingDone(true) }
                }
            )
        }

        sessionState is SessionState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        sessionState is SessionState.LoggedOut -> {
            AuthScreen(
                language = language,
                dataRepo = dataRepo,
                onSelectLanguage = { lang ->
                    scope.launch { prefs.setLanguage(lang, markSelected = true) }
                }
            )
        }

        sessionState is SessionState.LoggedIn -> {
            val uid = (sessionState as SessionState.LoggedIn).userId
            key(uid) {
                AuthenticatedAppContent(
                    currentUserId = uid,
                    onSignOut = {
                        scope.launch { dataRepo.logout() }
                    }
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedAppContent(
    currentUserId: String,
    onSignOut: () -> Unit
) {
    val viewModel: MangoMitraViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val roomDb = MangoDatabase.getInstance(app)
                val prefs = PreferencesManager(app)
                MangoMitraViewModel(
                    currentUserId = currentUserId,
                    dataRepo = MangoDataRepository(roomDb.mangoDao(), prefs),
                    aiRepo = MangoAiRepository(),
                    weatherRepo = WeatherRepository(WeatherApiService.create(), prefs),
                    prefs = prefs,
                    connectivityObserver = ConnectivityObserver(app)
                )
            }
        }
    )

    val language by viewModel.language.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val username by viewModel.username.collectAsStateWithLifecycle()
    val profileSettled by viewModel.profileCheckSettled.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val selectedTaluka by viewModel.selectedTaluka.collectAsStateWithLifecycle()
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val diseaseState by viewModel.diseaseState.collectAsStateWithLifecycle()
    val diseaseReportSaved by viewModel.diseaseReportSaved.collectAsStateWithLifecycle()
    val diseaseReports by viewModel.diseaseReports.collectAsStateWithLifecycle()
    val fertilizerPlans by viewModel.fertilizerPlans.collectAsStateWithLifecycle()
    val pesticideCalcs by viewModel.pesticideCalcs.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val streamingReply by viewModel.streamingAssistantReply.collectAsStateWithLifecycle()
    val isChatSending by viewModel.isChatSending.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val farmingNotes by viewModel.farmingNotes.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val strings = stringsFor(language)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    if (!profileSettled) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (profile == null) {
        FarmerRegistrationScreen(
            initialProfile = null,
            language = language,
            isEditing = false,
            onBackToLogin = onSignOut,
            onSave = { name, mobile, village, district, prefLang, area, variety, age ->
                viewModel.saveFarmerProfile(
                    farmerName = name,
                    mobileNumber = mobile,
                    village = village,
                    district = district,
                    preferredLanguage = prefLang,
                    orchardAreaAcres = area,
                    mangoVariety = variety,
                    orchardAgeYears = age,
                    onComplete = { _, _ -> }
                )
            }
        )
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME

    val bottomTabs = listOf(
        BottomNavTab(ROUTE_HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "tab_home"),
        BottomNavTab(ROUTE_DISEASE, strings.navDisease, Icons.Filled.CameraAlt, Icons.Outlined.CameraAlt, "tab_disease"),
        BottomNavTab(ROUTE_ASSISTANT, strings.navAssistant, Icons.Filled.SmartToy, Icons.Outlined.SmartToy, "tab_assistant"),
        BottomNavTab(ROUTE_GUIDE, strings.navGuide, Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "tab_guide"),
        BottomNavTab(ROUTE_PROFILE, strings.navProfile, Icons.Filled.Person, Icons.Outlined.Person, "tab_profile")
    )
    val showBottomBar = currentRoute in bottomTabs.map { it.route }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != tab.route) {
                                    navController.navigate(tab.route) {
                                        popUpTo(ROUTE_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label, maxLines = 1) },
                            modifier = Modifier.testTag(tab.tag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ROUTE_HOME,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(ROUTE_HOME) {
                HomeDashboardScreen(
                    profile = profile,
                    language = language,
                    strings = strings,
                    isOnline = isOnline,
                    pendingSyncCount = 0,
                    weatherState = weatherState,
                    onSelectLanguage = viewModel::setLanguage,
                    onSyncNow = {},
                    onRefreshWeather = { viewModel.refreshWeather() },
                    onOpenDisease = { navController.navigate(ROUTE_DISEASE) },
                    onOpenFertilizer = { navController.navigate(ROUTE_FERTILIZER) },
                    onOpenPesticide = { navController.navigate(ROUTE_PESTICIDE) },
                    onOpenWeather = { navController.navigate(ROUTE_WEATHER) },
                    onOpenAssistant = { navController.navigate(ROUTE_ASSISTANT) },
                    onOpenGuide = { navController.navigate(ROUTE_GUIDE) },
                    onOpenHistory = { navController.navigate(ROUTE_HISTORY) }
                )
            }

            composable(ROUTE_DISEASE) {
                DiseaseDetectionScreen(
                    strings = strings,
                    isOnline = isOnline,
                    pendingSyncCount = 0,
                    diseaseState = diseaseState,
                    reportSaved = diseaseReportSaved,
                    onSyncNow = {},
                    onAnalyze = viewModel::analyzeMangoSample,
                    onSaveReport = viewModel::saveCurrentDiseaseReport,
                    onReset = viewModel::resetDiseaseAnalysis
                )
            }

            composable(ROUTE_ASSISTANT) {
                AiAssistantScreen(
                    language = language,
                    strings = strings,
                    isOnline = isOnline,
                    pendingSyncCount = 0,
                    messages = chatMessages,
                    streamingReply = streamingReply,
                    isSending = isChatSending,
                    chatError = chatError,
                    onSyncNow = {},
                    onSendMessage = viewModel::sendChatMessage,
                    onClearChat = viewModel::clearChatHistory,
                    onDismissError = viewModel::clearChatError
                )
            }

            composable(ROUTE_GUIDE) {
                MangoGuideScreen(
                    language = language,
                    strings = strings
                )
            }

            composable(ROUTE_PROFILE) {
                ProfileScreen(
                    profile = profile,
                    username = username,
                    language = language,
                    strings = strings,
                    isOnline = isOnline,
                    reportsCount = diseaseReports.size,
                    plansCount = fertilizerPlans.size,
                    calcsCount = pesticideCalcs.size,
                    notesCount = farmingNotes.size,
                    onSelectLanguage = viewModel::setLanguage,
                    onEditProfile = { navController.navigate(ROUTE_EDIT_PROFILE) },
                    onOpenHistory = { navController.navigate(ROUTE_HISTORY) },
                    onSignOut = onSignOut
                )
            }

            composable(ROUTE_FERTILIZER) {
                FertilizerScreen(
                    profile = profile,
                    language = language,
                    strings = strings,
                    isOnline = isOnline,
                    onBack = { navController.popBackStack() },
                    onSavePlan = viewModel::saveFertilizerPlan
                )
            }

            composable(ROUTE_PESTICIDE) {
                PesticideCalculatorScreen(
                    language = language,
                    strings = strings,
                    isOnline = isOnline,
                    onBack = { navController.popBackStack() },
                    onSaveCalculation = viewModel::savePesticideCalc
                )
            }

            composable(ROUTE_WEATHER) {
                WeatherAdvisoryScreen(
                    language = language,
                    strings = strings,
                    selectedTaluka = selectedTaluka,
                    isOnline = isOnline,
                    weatherState = weatherState,
                    onSelectTaluka = viewModel::selectTalukaAndRefreshWeather,
                    onRefresh = { viewModel.refreshWeather() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(ROUTE_HISTORY) {
                HistoryScreen(
                    strings = strings,
                    isOnline = isOnline,
                    reports = diseaseReports,
                    plans = fertilizerPlans,
                    calcs = pesticideCalcs,
                    notes = farmingNotes,
                    onDeleteReport = viewModel::deleteDiseaseReport,
                    onDeletePlan = viewModel::deleteFertilizerPlan,
                    onDeleteCalc = viewModel::deletePesticideCalc,
                    onSaveNote = viewModel::saveFarmingNote,
                    onDeleteNote = viewModel::deleteFarmingNote,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(ROUTE_EDIT_PROFILE) {
                FarmerRegistrationScreen(
                    initialProfile = profile,
                    language = language,
                    isEditing = true,
                    onSave = { name, mobile, village, district, prefLang, area, variety, age ->
                        viewModel.saveFarmerProfile(
                            farmerName = name,
                            mobileNumber = mobile,
                            village = village,
                            district = district,
                            preferredLanguage = prefLang,
                            orchardAreaAcres = area,
                            mangoVariety = variety,
                            orchardAgeYears = age,
                            onComplete = { ok, _ ->
                                if (ok) navController.popBackStack()
                            }
                        )
                    }
                )
            }
        }
    }
}
