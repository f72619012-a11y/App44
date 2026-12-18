package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Slideshow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.model.LookCategory
import com.example.ui.components.CaptureCategoryDialog
import com.example.ui.components.shareLookToClient
import com.example.ui.screens.ClientShowcaseScreen
import com.example.ui.screens.LookDetailScreen
import com.example.ui.screens.PortfolioScreen
import com.example.ui.screens.StudioSyncSettingsScreen
import com.example.ui.theme.GlamBookTheme
import com.example.ui.theme.LocalAppContext
import com.example.ui.theme.appString
import java.io.File

private object Routes {
    const val PORTFOLIO = "portfolio"
    const val SHOWCASE = "showcase"
    const val SETTINGS = "settings"
    const val DETAIL = "detail/{lookId}"
    fun detailRoute(lookId: Long): String = "detail/$lookId"
}

private enum class PendingPickerAction {
    CAMERA,
    GALLERY,
}

@Composable
fun GlamBookApp(viewModel: GlamBookViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    GlamBookTheme(languageCode = uiState.settings.languageCode) {
        GlamBookAppContent(
            viewModel = viewModel,
            uiState = uiState,
        )
    }
}

@Composable
private fun GlamBookAppContent(
    viewModel: GlamBookViewModel,
    uiState: PortfolioUiState,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.PORTFOLIO

    val snackbarHostState = remember { SnackbarHostState() }
    val appContext = LocalAppContext.current
    val baseContext = LocalContext.current

    var pendingAction by remember { mutableStateOf<PendingPickerAction?>(null) }
    var chosenCategoryForAction by remember { mutableStateOf(LookCategory.BRIDAL) }
    var pendingTempCameraFile by remember { mutableStateOf<File?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        val file = pendingTempCameraFile
        pendingTempCameraFile = null
        if (success && file != null) {
            val catTitle = appContext.getString(chosenCategoryForAction.labelRes)
            viewModel.onPhotoCaptured(
                tempFile = file,
                category = chosenCategoryForAction,
                localizedCategoryTitle = catTitle,
            )
        } else {
            file?.delete()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 30),
    ) { uris ->
        if (uris.isNotEmpty()) {
            val catTitle = appContext.getString(chosenCategoryForAction.labelRes)
            viewModel.onPhotosImported(
                uris = uris,
                category = chosenCategoryForAction,
                localizedCategoryTitle = catTitle,
            )
        }
    }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { treeUri ->
        if (treeUri != null) {
            viewModel.onFolderLinked(treeUri)
        }
    }

    // Automatically check linked folder whenever user opens or returns to GlamBook
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.syncOnResume()
    }

    LaunchedEffect(viewModel, appContext) {
        viewModel.feedback.collect { event ->
            val message = when (event) {
                is UiFeedback.SyncImported -> appContext.getString(R.string.sync_result_imported, event.count)
                UiFeedback.SyncUpToDate -> appContext.getString(R.string.sync_result_up_to_date)
                UiFeedback.LookCaptured -> appContext.getString(R.string.capture_success)
                is UiFeedback.PhotosImported -> appContext.getString(R.string.import_success, event.count)
                UiFeedback.LookUpdated -> appContext.getString(R.string.detail_saved_toast)
            }
            snackbarHostState.showSnackbar(message)
        }
    }

    val showChrome = currentRoute == Routes.PORTFOLIO || currentRoute == Routes.SETTINGS

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showChrome && !useNavigationRail) {
                    GlamBookBottomBar(
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            navController.navigate(route) {
                                popUpTo(Routes.PORTFOLIO) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showChrome && useNavigationRail) {
                    GlamBookNavRail(
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            navController.navigate(route) {
                                popUpTo(Routes.PORTFOLIO) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.PORTFOLIO,
                    ) {
                        composable(Routes.PORTFOLIO) {
                            PortfolioScreen(
                                uiState = uiState,
                                onSelectFilter = viewModel::selectFilter,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onCaptureClick = { pendingAction = PendingPickerAction.CAMERA },
                                onImportClick = { pendingAction = PendingPickerAction.GALLERY },
                                onLinkFolderClick = { folderPickerLauncher.launch(null) },
                                onSyncNowClick = viewModel::syncNow,
                                onOpenClientShowcase = {
                                    navController.navigate(Routes.SHOWCASE) {
                                        launchSingleTop = true
                                    }
                                },
                                onToggleLanguage = {
                                    val nextLang = if (uiState.settings.languageCode == "bn") "en" else "bn"
                                    viewModel.setLanguageCode(nextLang)
                                },
                                onLookClick = { look ->
                                    navController.navigate(Routes.detailRoute(look.id))
                                },
                                onToggleFavorite = viewModel::toggleFavorite,
                            )
                        }

                        composable(Routes.SHOWCASE) {
                            val chooserTitle = appString(R.string.share_chooser_title)
                            ClientShowcaseScreen(
                                allLooks = uiState.allLooks,
                                settings = uiState.settings,
                                onToggleClientLiked = viewModel::toggleClientLiked,
                                onShareLook = { look ->
                                    val shareUri = viewModel.getShareableUri(look.localFilePath)
                                    shareLookToClient(baseContext, shareUri, look.title, chooserTitle)
                                },
                                onExitShowcase = { navController.popBackStack() },
                            )
                        }

                        composable(Routes.SETTINGS) {
                            StudioSyncSettingsScreen(
                                settings = uiState.settings,
                                isSyncing = uiState.isSyncing,
                                onStudioNameChange = viewModel::setStudioName,
                                onLanguageSelected = viewModel::setLanguageCode,
                                onLinkFolderClick = { folderPickerLauncher.launch(null) },
                                onUnlinkFolderClick = viewModel::unlinkFolder,
                                onSyncNowClick = viewModel::syncNow,
                                onAutoSyncOnOpenChange = viewModel::setAutoSyncOnOpen,
                                onDefaultCategorySelected = viewModel::setDefaultCategory,
                                onRequirePinChange = viewModel::setRequireShowcasePin,
                                onShowcasePinChange = viewModel::setShowcasePin,
                            )
                        }

                        composable(
                            route = Routes.DETAIL,
                            arguments = listOf(navArgument("lookId") { type = NavType.LongType }),
                        ) { entry ->
                            val lookId = entry.arguments?.getLong("lookId") ?: -1L
                            val look by viewModel.observeLook(lookId).collectAsStateWithLifecycle(initialValue = null)
                            val chooserTitle = appString(R.string.share_chooser_title)

                            look?.let { currentLook ->
                                LookDetailScreen(
                                    look = currentLook,
                                    onBack = { navController.popBackStack() },
                                    onSave = { updated ->
                                        viewModel.updateLook(updated)
                                    },
                                    onShare = { target ->
                                        val shareUri = viewModel.getShareableUri(target.localFilePath)
                                        shareLookToClient(baseContext, shareUri, target.title, chooserTitle)
                                    },
                                    onDelete = { target ->
                                        viewModel.deleteLook(target)
                                        navController.popBackStack()
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val activeAction = pendingAction
    if (activeAction != null) {
        CaptureCategoryDialog(
            initialCategory = LookCategory.fromKey(uiState.settings.defaultCategoryKey),
            onCategoryChosen = { selected ->
                chosenCategoryForAction = selected
                pendingAction = null
                when (activeAction) {
                    PendingPickerAction.CAMERA -> {
                        val (uri, tempFile) = viewModel.createCameraTarget()
                        pendingTempCameraFile = tempFile
                        takePictureLauncher.launch(uri)
                    }
                    PendingPickerAction.GALLERY -> {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    }
                }
            },
            onDismiss = { pendingAction = null },
        )
    }
}

@Composable
private fun GlamBookBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        NavigationBarItem(
            selected = currentRoute == Routes.PORTFOLIO,
            onClick = { onNavigate(Routes.PORTFOLIO) },
            icon = {
                Icon(
                    imageVector = if (currentRoute == Routes.PORTFOLIO) {
                        Icons.Filled.PhotoLibrary
                    } else {
                        Icons.Outlined.PhotoLibrary
                    },
                    contentDescription = null,
                )
            },
            label = { Text(appString(R.string.nav_portfolio)) },
            modifier = Modifier.testTag("nav_portfolio"),
        )
        NavigationBarItem(
            selected = currentRoute == Routes.SHOWCASE,
            onClick = { onNavigate(Routes.SHOWCASE) },
            icon = {
                Icon(
                    imageVector = if (currentRoute == Routes.SHOWCASE) {
                        Icons.Filled.Slideshow
                    } else {
                        Icons.Outlined.Slideshow
                    },
                    contentDescription = null,
                )
            },
            label = { Text(appString(R.string.nav_client_mode)) },
            modifier = Modifier.testTag("nav_client_mode"),
        )
        NavigationBarItem(
            selected = currentRoute == Routes.SETTINGS,
            onClick = { onNavigate(Routes.SETTINGS) },
            icon = {
                Icon(
                    imageVector = if (currentRoute == Routes.SETTINGS) {
                        Icons.Filled.Settings
                    } else {
                        Icons.Outlined.Settings
                    },
                    contentDescription = null,
                )
            },
            label = { Text(appString(R.string.nav_studio_sync)) },
            modifier = Modifier.testTag("nav_studio_sync"),
        )
    }
}

@Composable
private fun GlamBookNavRail(
    currentRoute: String,
    onNavigate: (String) -> Unit,
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        NavigationRailItem(
            selected = currentRoute == Routes.PORTFOLIO,
            onClick = { onNavigate(Routes.PORTFOLIO) },
            icon = {
                Icon(
                    imageVector = if (currentRoute == Routes.PORTFOLIO) {
                        Icons.Filled.PhotoLibrary
                    } else {
                        Icons.Outlined.PhotoLibrary
                    },
                    contentDescription = null,
                )
            },
            label = { Text(appString(R.string.nav_portfolio)) },
            modifier = Modifier.testTag("rail_portfolio"),
        )
        NavigationRailItem(
            selected = currentRoute == Routes.SHOWCASE,
            onClick = { onNavigate(Routes.SHOWCASE) },
            icon = {
                Icon(
                    imageVector = if (currentRoute == Routes.SHOWCASE) {
                        Icons.Filled.Slideshow
                    } else {
                        Icons.Outlined.Slideshow
                    },
                    contentDescription = null,
                )
            },
            label = { Text(appString(R.string.nav_client_mode)) },
            modifier = Modifier.testTag("rail_client_mode"),
        )
        NavigationRailItem(
            selected = currentRoute == Routes.SETTINGS,
            onClick = { onNavigate(Routes.SETTINGS) },
            icon = {
                Icon(
                    imageVector = if (currentRoute == Routes.SETTINGS) {
                        Icons.Filled.Settings
                    } else {
                        Icons.Outlined.Settings
                    },
                    contentDescription = null,
                )
            },
            label = { Text(appString(R.string.nav_studio_sync)) },
            modifier = Modifier.testTag("rail_studio_sync"),
        )
    }
}
