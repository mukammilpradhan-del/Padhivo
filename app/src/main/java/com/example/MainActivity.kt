package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.ai.AiCoachViewModel
import com.example.data.*
import com.example.ui.screens.*
import com.example.ui.theme.ReGainTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "AppCheckInit"
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = context.getSharedPreferences("$DEBUG_STORE_PREFIX$persistenceKey", Context.MODE_PRIVATE)
                prefs.edit().putString(DEBUG_SECRET_KEY, debugToken).commit()
                Log.d(TAG, "App Check debug secret configured successfully.")
            }
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
            Log.d(TAG, "DebugAppCheckProviderFactory installed.")
        } else {
            val resId = context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
            if (resId != 0) {
                val siteKey = context.getString(resId)
                if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(RecaptchaAppCheckProviderFactory.getInstance(siteKey))
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
                }
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

class MainViewModel(applicationContext: Context) : ViewModel() {
    private val database = AppDatabase.getDatabase(applicationContext)
    private val preferencesManager = PreferencesManager(applicationContext)

    val tasks: StateFlow<List<TaskEntity>> = database.taskDao().getAllTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val focusSessions: StateFlow<List<FocusSessionEntity>> = database.focusSessionDao().getAllSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalFocusMinutes: StateFlow<Int?> = database.focusSessionDao().getTotalFocusMinutes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val themeMode: StateFlow<String> = preferencesManager.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "gold")

    val isPremium: StateFlow<Boolean> = preferencesManager.isPremium
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val dailyGoalMinutes: StateFlow<Int> = preferencesManager.dailyGoalMinutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 120)

    val strictModeEnabled: StateFlow<Boolean> = preferencesManager.strictModeEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    var strictModeUninstall by mutableStateOf(false)
    var strictModeSplitScreen by mutableStateOf(false)
    var strictModeFloatingWindow by mutableStateOf(false)

    fun addTask(title: String, priority: String, category: String) {
        viewModelScope.launch {
            database.taskDao().insertTask(TaskEntity(title = title, priority = priority, category = category))
        }
    }

    fun toggleTask(task: TaskEntity) {
        viewModelScope.launch {
            database.taskDao().updateTask(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            database.taskDao().deleteTask(task)
        }
    }

    fun recordFocusSession(minutes: Int, type: String) {
        viewModelScope.launch {
            database.focusSessionDao().insertSession(FocusSessionEntity(durationMinutes = minutes, sessionType = type))
        }
    }

    fun setThemeMode(theme: String) {
        viewModelScope.launch {
            preferencesManager.setThemeMode(theme)
        }
    }

    fun setPremium(premium: Boolean) {
        viewModelScope.launch {
            preferencesManager.setPremium(premium)
        }
    }

    fun setStrictMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setStrictModeEnabled(enabled)
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Onboarding : Screen("onboarding", "Onboarding", Icons.Default.Star)
    object Focus : Screen("focus", "Focus", Icons.Default.Timer)
    object Schedule : Screen("schedule", "Schedule", Icons.Default.CalendarMonth)
    object Blocks : Screen("blocks", "Blocks", Icons.Default.Block)
    object AiCoach : Screen("ai_coach", "AI Coach", Icons.Default.SmartToy)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    object Permissions : Screen("permissions", "Permissions", Icons.Default.Security)
    object AppBlockingSetup : Screen("app_blocking_setup", "App Blocking Setup", Icons.Default.Security)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        val viewModel = MainViewModel(applicationContext)
        val aiCoachViewModel = AiCoachViewModel()

        setContent {
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val isPremium by viewModel.isPremium.collectAsStateWithLifecycle()
            val totalMinutes by viewModel.totalFocusMinutes.collectAsStateWithLifecycle()
            val tasks by viewModel.tasks.collectAsStateWithLifecycle()
            val strictMode by viewModel.strictModeEnabled.collectAsStateWithLifecycle()

            var currentScreen by remember { mutableStateOf<Screen>(Screen.Onboarding) }
            var showBatteryDialog by remember { mutableStateOf(false) }

            ReGainTheme(themeMode = themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (currentScreen == Screen.Onboarding) {
                        OnboardingScreen(
                            onFinishOnboarding = { currentScreen = Screen.Focus }
                        )
                    } else {
                        Scaffold(
                            bottomBar = {
                                if (currentScreen != Screen.Permissions) {
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ) {
                                        val items = listOf(Screen.Focus, Screen.Schedule, Screen.Blocks, Screen.AiCoach, Screen.Settings)
                                        items.forEach { screen ->
                                            NavigationBarItem(
                                                icon = { Icon(screen.icon, contentDescription = screen.title) },
                                                label = { Text(screen.title) },
                                                selected = currentScreen == screen,
                                                onClick = { currentScreen = screen },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Box(modifier = Modifier.padding(innerPadding)) {
                                when (currentScreen) {
                                    is Screen.Focus -> FocusScreen(
                                        onStartTimerClick = { showBatteryDialog = true },
                                        onOpenProfile = { currentScreen = Screen.AiCoach },
                                        onOpenAiCoach = { currentScreen = Screen.AiCoach }
                                    )
                                    is Screen.Schedule -> PlannerScreen(
                                        tasks = tasks,
                                        onCreateScheduleClick = {
                                            viewModel.addTask("Custom Study Schedule", "High", "Study")
                                        },
                                        onAddScheduleClick = {
                                            viewModel.addTask("Evening Study", "High", "Study")
                                        }
                                    )
                                    is Screen.Blocks -> BlocksScreen(
                                        strictModeUninstall = viewModel.strictModeUninstall,
                                        onToggleUninstall = { viewModel.strictModeUninstall = it },
                                        strictModeSplitScreen = viewModel.strictModeSplitScreen,
                                        onToggleSplitScreen = { viewModel.strictModeSplitScreen = it },
                                        strictModeFloatingWindow = viewModel.strictModeFloatingWindow,
                                        onToggleFloatingWindow = { viewModel.strictModeFloatingWindow = it },
                                        onOpenHelp = { currentScreen = Screen.AiCoach },
                                        onAddItem = { item ->
                                            viewModel.addTask("Block: $item", "High", "Security")
                                        }
                                    )
                                    is Screen.AiCoach -> AiCoachChatScreen(
                                        viewModel = aiCoachViewModel,
                                        totalFocusMinutes = totalMinutes ?: 0,
                                        streakDays = 5,
                                        onBack = { currentScreen = Screen.Focus }
                                    )
                                    is Screen.Settings -> SettingsScreen(
                                        currentTheme = themeMode,
                                        onThemeChange = { viewModel.setThemeMode(it) },
                                        isPremium = isPremium,
                                        onUpgradeClick = { viewModel.setPremium(true) },
                                        onOpenAiCoach = { currentScreen = Screen.AiCoach },
                                        strictMode = strictMode,
                                        onStrictChanged = { viewModel.setStrictMode(it) },
                                        onOpenPermissions = { currentScreen = Screen.Permissions }
                                    )
                                    is Screen.Permissions -> PermissionsScreen(
                                        onBack = { currentScreen = Screen.Settings }
                                    )
                                    else -> {}
                                }
                            }
                        }

                        if (showBatteryDialog) {
                            BatteryOptimizationDialog(
                                onDismiss = { showBatteryDialog = false }
                            )
                        }
                    }
                }
            }
        }
    }
}
