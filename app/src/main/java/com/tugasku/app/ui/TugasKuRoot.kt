package com.tugasku.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tugasku.app.TugasKuApp
import com.tugasku.app.BuildConfig
import com.tugasku.app.data.NAV_STYLE_GLASS
import com.tugasku.app.data.NAV_STYLE_LITE
import com.tugasku.app.ui.components.TugasKuBottomBar
import com.tugasku.app.ui.components.TugasKuIcons
import com.tugasku.app.ui.components.TugasKuNavItem
import com.tugasku.app.ui.components.bottomBarContentPadding
import com.tugasku.app.ui.components.rememberAnimatorDurationScale
import com.tugasku.app.ui.courses.CoursesScreen
import com.tugasku.app.ui.history.HistoryScreen
import com.tugasku.app.ui.profile.ProfileScreen
import com.tugasku.app.ui.schedule.KrsImportScreen
import com.tugasku.app.ui.schedule.ScheduleEditScreen
import com.tugasku.app.ui.schedule.ScheduleScreen
import com.tugasku.app.ui.settings.SettingsScreen
import com.tugasku.app.ui.tasks.TaskDetailScreen
import com.tugasku.app.ui.tasks.TaskEditScreen
import com.tugasku.app.ui.tasks.TaskListScreen
import com.tugasku.app.ui.theme.TugasKuTheme
import com.tugasku.app.ui.update.UpdateSheet
import com.tugasku.app.ui.update.openInstallPermissionSettings
import com.tugasku.app.ui.update.UpdateViewModel
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val topLevelDestinations = listOf(
    TugasKuNavItem("tasks", "Tugas", TugasKuIcons.TaskAlt),
    TugasKuNavItem("jadwal", "Jadwal", TugasKuIcons.CalendarMonth),
    TugasKuNavItem("search", "Cari", Icons.Filled.Search),
    TugasKuNavItem("courses", "Mata Kuliah", TugasKuIcons.MenuBook),
    TugasKuNavItem("settings", "Pengaturan", Icons.Filled.Settings),
)

private val bottomBarRoutes = setOf(
    "tasks",
    "jadwal",
    "search",
    "courses",
    "settings",
    "task_detail",
    "history",
    "profile",
)

@Composable
fun TugasKuRoot(
    initialTaskId: Long?,
    initialRoute: String?,
    onIntentHandled: () -> Unit,
    onReady: () -> Unit,
) {
    val context = LocalContext.current
    val app = context.applicationContext as TugasKuApp
    val theme by app.settings.theme.collectAsStateWithLifecycle(initialValue = "system")
    val navStyle by app.settings.navStyle.collectAsStateWithLifecycle(initialValue = NAV_STYLE_LITE)
    val weekStart by app.settings.weekStart.collectAsStateWithLifecycle(initialValue = 1)
    var onboardingDone by remember { mutableStateOf<Boolean?>(null) }
    var showPermissionStep by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        onboardingDone = runCatching { app.settings.onboardingDone.first() }.getOrDefault(true)
        onReady()
    }

    fun finishOnboarding() {
        scope.launch {
            app.settings.setOnboardingDone()
            onboardingDone = true
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { finishOnboarding() }

    fun needsNotificationPermission(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED

    fun requestPermissionOrFinish() {
        if (needsNotificationPermission()) {
            showPermissionStep = true
        } else {
            finishOnboarding()
        }
    }

    TugasKuTheme(theme) {
        Surface(Modifier.fillMaxSize()) {
            when (onboardingDone) {
                null -> Unit
                false -> {
                    if (showPermissionStep) {
                        NotificationPermissionScreen(
                            onEnable = {
                                if (needsNotificationPermission()) {
                                    notificationPermissionLauncher.launch(
                                        Manifest.permission.POST_NOTIFICATIONS,
                                    )
                                } else {
                                    finishOnboarding()
                                }
                            },
                            onLater = { finishOnboarding() },
                        )
                    } else {
                        OnboardingScreen(
                            onSkip = { requestPermissionOrFinish() },
                            onFinish = { requestPermissionOrFinish() },
                        )
                    }
                }

                true -> MainScaffold(
                    initialTaskId = initialTaskId,
                    initialRoute = initialRoute,
                    onIntentHandled = onIntentHandled,
                    navStyle = navStyle,
                    weekStart = weekStart,
                )
            }
        }
    }
}

@Composable
private fun MainScaffold(
    initialTaskId: Long?,
    initialRoute: String?,
    onIntentHandled: () -> Unit,
    navStyle: String,
    weekStart: Int,
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val animationScale = rememberAnimatorDurationScale()
    val transitionMillis = (200 * animationScale).toInt().coerceAtLeast(0)
    val snackbarBottomPadding = bottomBarContentPadding(extra = 0.dp)
    val hazeState = rememberHazeState()
    val updateViewModel: UpdateViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val updateState by updateViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Setelah kembali dari layar izin "Install unknown apps", lanjutkan otomatis.
    LifecycleResumeEffect(Unit) {
        updateViewModel.onResumed()
        onPauseOrDispose { }
    }

    LaunchedEffect(initialTaskId, initialRoute) {
        when {
            initialTaskId != null -> {
                navController.navigate("task_detail/$initialTaskId")
                onIntentHandled()
            }

            initialRoute == "jadwal" -> {
                navController.navigate("jadwal") {
                    launchSingleTop = true
                }
                onIntentHandled()
            }

            !initialRoute.isNullOrBlank() -> {
                if (topLevelDestinations.any { it.route == initialRoute }) {
                    navController.navigate(initialRoute) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                } else {
                    navController.navigate(initialRoute) {
                        launchSingleTop = true
                    }
                }
                onIntentHandled()
            }
        }
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val showBottomBar = bottomBarRoutes.any { route ->
        currentRoute == route || (route == "task_detail" && currentRoute?.startsWith("task_detail") == true)
    }
    val activeTabRoute = when {
        currentRoute?.startsWith("task_detail") == true -> "tasks"
        currentRoute == "history" -> "tasks"
        currentRoute == "profile" -> "settings"
        else -> currentRoute.orEmpty()
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                snackbarHostState,
                modifier = Modifier.padding(bottom = snackbarBottomPadding),
            )
        },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            NavHost(
                navController = navController,
                startDestination = "tasks",
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (navStyle == NAV_STYLE_GLASS) {
                            Modifier.hazeSource(hazeState)
                        } else {
                            Modifier
                        },
                    ),
                enterTransition = {
                    val from = topLevelDestinations.indexOfFirst {
                        it.route == initialState.destination.route
                    }
                    val to = topLevelDestinations.indexOfFirst {
                        it.route == targetState.destination.route
                    }
                    if (from >= 0 && to >= 0) {
                        val direction = if (to > from) 1 else -1
                        fadeIn(tween(transitionMillis)) +
                            slideInHorizontally(tween(transitionMillis)) { direction * it / 16 }
                    } else {
                        fadeIn(tween(transitionMillis))
                    }
                },
                exitTransition = { fadeOut(tween(transitionMillis)) },
                popEnterTransition = { fadeIn(tween(transitionMillis)) },
                popExitTransition = { fadeOut(tween(transitionMillis)) },
            ) {
                composable("tasks") {
                    TaskListScreen(
                        snackbarHostState = snackbarHostState,
                        onOpenTask = { id -> navController.navigate("task_detail/$id") },
                        onAddTask = { navController.navigate("task_edit/-1") },
                        onOpenSchedule = { navigateTopLevel("jadwal") },
                        onOpenHistory = { navController.navigate("history") },
                    )
                }
                composable("search") {
                    TaskListScreen(
                        snackbarHostState = snackbarHostState,
                        onOpenTask = { id -> navController.navigate("task_detail/$id") },
                        onAddTask = { navController.navigate("task_edit/-1") },
                        onOpenSchedule = { navigateTopLevel("jadwal") },
                        onOpenHistory = { navController.navigate("history") },
                        searchMode = true,
                    )
                }
                composable("jadwal") {
                    ScheduleScreen(
                        onEditSchedule = { id -> navController.navigate("schedule_edit/$id") },
                        onImportKrs = { navController.navigate("schedule_import") },
                        weekStart = weekStart,
                    )
                }
                composable("courses") {
                    CoursesScreen()
                }
                composable("settings") {
                    SettingsScreen(
                        onOpenProfile = { navController.navigate("profile") },
                        onOpenHistory = { navController.navigate("history") },
                        updateState = updateState,
                        onCheckUpdate = updateViewModel::checkNow,
                    )
                }
                composable("history") {
                    HistoryScreen(
                        onBack = { navController.popBackStack() },
                        onOpenTask = { id -> navController.navigate("task_detail/$id") },
                    )
                }
                composable("profile") {
                    ProfileScreen(onBack = { navController.popBackStack() })
                }
                composable(
                    route = "task_detail/{taskId}",
                    arguments = listOf(
                        navArgument("taskId") { type = NavType.LongType },
                    ),
                ) {
                    TaskDetailScreen(
                        onBack = { navController.popBackStack() },
                        onEdit = {
                            val id = navController.currentBackStackEntry
                                ?.arguments
                                ?.getLong("taskId") ?: -1L
                            if (id > 0) navController.navigate("task_edit/$id")
                        },
                    )
                }
                composable(
                    route = "task_edit/{taskId}",
                    arguments = listOf(
                        navArgument("taskId") {
                            type = NavType.LongType
                            defaultValue = -1L
                        },
                    ),
                ) {
                    TaskEditScreen(onBack = { navController.popBackStack() })
                }
                composable("schedule_import") {
                    KrsImportScreen(
                        onBack = { navController.popBackStack() },
                        onManualAdd = {
                            navController.navigate("schedule_edit/-1") {
                                popUpTo("schedule_import") { inclusive = true }
                            }
                        },
                    )
                }
                composable(
                    route = "schedule_edit/{scheduleId}",
                    arguments = listOf(
                        navArgument("scheduleId") {
                            type = NavType.LongType
                            defaultValue = -1L
                        },
                    ),
                ) {
                    ScheduleEditScreen(onBack = { navController.popBackStack() })
                }
            }

            if (showBottomBar) {
                TugasKuBottomBar(
                    items = topLevelDestinations,
                    currentRoute = activeTabRoute,
                    navStyle = navStyle,
                    onNavigate = { route -> navigateTopLevel(route) },
                    modifier = Modifier.align(Alignment.BottomCenter),
                    animationScale = animationScale,
                    hazeState = hazeState,
                )
            }

            if (updateState.showSheet) {
                updateState.release?.let { release ->
                    UpdateSheet(
                        release = release,
                        installedVersion = BuildConfig.VERSION_NAME,
                        installState = updateState.install,
                        onDismiss = updateViewModel::dismissSheet,
                        onUpdateNow = updateViewModel::startDownload,
                        onCancelDownload = updateViewModel::cancelDownload,
                        onRetry = updateViewModel::retryDownload,
                        onOpenInstallPermission = {
                            openInstallPermissionSettings(context)
                        },
                    )
                }
            }
        }
    }
}
