package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.BacaanCategory
import com.example.data.model.UiState
import com.example.data.preferences.ThemePreferences
import com.example.data.repository.MajelisRepository
import com.example.ui.AdminActionStatus
import com.example.ui.MajelisViewModel
import com.example.ui.screens.AdminLoginScreen
import com.example.ui.screens.BacaanListScreen
import com.example.ui.screens.EditBacaanScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.theme.MajelisSyairTheme

object MajelisRoutes {
    const val HOME = "home"
    const val LIST = "list/{category}"
    const val READER = "reader/{itemId}"
    const val ADMIN_LOGIN = "admin_login"
    const val EDIT_BACAAN = "edit_bacaan?category={category}&itemId={itemId}"

    fun listRoute(category: BacaanCategory) = "list/${category.value}"
    fun readerRoute(itemId: String) = "reader/$itemId"
    fun editRoute(category: BacaanCategory, itemId: String? = null): String =
        if (itemId.isNullOrBlank()) "edit_bacaan?category=${category.value}"
        else "edit_bacaan?category=${category.value}&itemId=$itemId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MajelisViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        MajelisViewModel(
                            repository = MajelisRepository(app),
                            preferences = ThemePreferences(app)
                        )
                    }
                }
            )

            val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

            LaunchedEffect(isDarkMode) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                    navigationBarStyle = if (isDarkMode) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
            }

            MajelisSyairTheme(darkTheme = isDarkMode) {
                MajelisAppNavigation(viewModel = viewModel, isDarkMode = isDarkMode)
            }
        }
    }
}

@Composable
private fun MajelisAppNavigation(
    viewModel: MajelisViewModel,
    isDarkMode: Boolean
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val majelisConfigState by viewModel.majelisConfigState.collectAsStateWithLifecycle()
    val allBacaanState by viewModel.allBacaanState.collectAsStateWithLifecycle()
    val isAdminActive by viewModel.isAdminActive.collectAsStateWithLifecycle()
    val arabicFontSizeSp by viewModel.arabicFontSizeSp.collectAsStateWithLifecycle()
    val latinFontSizeSp by viewModel.latinFontSizeSp.collectAsStateWithLifecycle()
    val actionStatus by viewModel.adminActionStatus.collectAsStateWithLifecycle()
    val uploadProgress by viewModel.uploadProgress.collectAsStateWithLifecycle()

    LaunchedEffect(actionStatus) {
        if (actionStatus is AdminActionStatus.Success) {
            snackbarHostState.showSnackbar((actionStatus as AdminActionStatus.Success).message)
            viewModel.clearStatus()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = MajelisRoutes.HOME
        ) {
            composable(MajelisRoutes.HOME) {
                HomeScreen(
                    majelisConfigState = majelisConfigState,
                    allBacaanState = allBacaanState,
                    isDarkMode = isDarkMode,
                    isAdminActive = isAdminActive,
                    onToggleTheme = { viewModel.toggleDarkMode() },
                    onOpenAdminLogin = {
                        viewModel.clearStatus()
                        navController.navigate(MajelisRoutes.ADMIN_LOGIN)
                    },
                    onLogoutAdmin = { viewModel.logoutAdmin() },
                    onUpdateMajelisConfig = { name, subtitle ->
                        viewModel.updateMajelisName(name, subtitle) {}
                    },
                    onOpenCategory = { category ->
                        navController.navigate(MajelisRoutes.listRoute(category))
                    }
                )
            }

            composable(
                route = MajelisRoutes.LIST,
                arguments = listOf(navArgument("category") { type = NavType.StringType })
            ) { backStackEntry ->
                val rawCategory = backStackEntry.arguments?.getString("category")
                    ?: BacaanCategory.MAULID.value
                val category = BacaanCategory.fromValue(rawCategory)

                BacaanListScreen(
                    category = category,
                    allBacaanState = allBacaanState,
                    isAdminActive = isAdminActive,
                    onBack = { navController.popBackStack() },
                    onLogoutAdmin = { viewModel.logoutAdmin() },
                    onOpenItem = { item ->
                        navController.navigate(MajelisRoutes.readerRoute(item.id))
                    },
                    onAddItem = {
                        viewModel.clearStatus()
                        navController.navigate(MajelisRoutes.editRoute(category))
                    },
                    onEditItem = { item ->
                        viewModel.clearStatus()
                        navController.navigate(MajelisRoutes.editRoute(category, item.id))
                    },
                    onDeleteItem = { item ->
                        viewModel.deleteBacaanItem(item.id) {}
                    }
                )
            }

            composable(
                route = MajelisRoutes.READER,
                arguments = listOf(navArgument("itemId") { type = NavType.StringType })
            ) { backStackEntry ->
                val itemId = backStackEntry.arguments?.getString("itemId").orEmpty()

                ReaderScreen(
                    itemId = itemId,
                    allBacaanState = allBacaanState,
                    arabicFontSizeSp = arabicFontSizeSp,
                    latinFontSizeSp = latinFontSizeSp,
                    isAdminActive = isAdminActive,
                    onBack = { navController.popBackStack() },
                    onLogoutAdmin = { viewModel.logoutAdmin() },
                    onIncreaseFont = { viewModel.increaseFontSize() },
                    onDecreaseFont = { viewModel.decreaseFontSize() },
                    onEditItem = { item ->
                        viewModel.clearStatus()
                        navController.navigate(
                            MajelisRoutes.editRoute(
                                BacaanCategory.fromValue(item.category),
                                item.id
                            )
                        )
                    },
                    onDeleteItem = { item ->
                        viewModel.deleteBacaanItem(item.id) {
                            navController.popBackStack()
                        }
                    }
                )
            }

            composable(MajelisRoutes.ADMIN_LOGIN) {
                AdminLoginScreen(
                    isAdminActive = isAdminActive,
                    actionStatus = actionStatus,
                    onBack = {
                        viewModel.clearStatus()
                        navController.popBackStack()
                    },
                    onSubmitLogin = { username, password ->
                        viewModel.loginAdmin(username, password) {
                            navController.popBackStack()
                        }
                    },
                    onLogout = {
                        viewModel.logoutAdmin()
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = MajelisRoutes.EDIT_BACAAN,
                arguments = listOf(
                    navArgument("category") {
                        type = NavType.StringType
                        defaultValue = BacaanCategory.MAULID.value
                    },
                    navArgument("itemId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val rawCat = backStackEntry.arguments?.getString("category")
                    ?: BacaanCategory.MAULID.value
                val category = BacaanCategory.fromValue(rawCat)
                val itemId = backStackEntry.arguments?.getString("itemId")

                val allItems = (allBacaanState as? UiState.Success)?.data.orEmpty()
                val existingItem = itemId?.let { id -> allItems.firstOrNull { it.id == id } }
                val nextOrder = (allItems
                    .filter { it.category == category.value }
                    .maxOfOrNull { it.orderIndex } ?: 0L) + 1L

                EditBacaanScreen(
                    initialCategory = category,
                    existingItem = existingItem,
                    defaultOrderIndex = nextOrder,
                    actionStatus = actionStatus,
                    uploadProgress = uploadProgress,
                    onBack = {
                        viewModel.clearStatus()
                        navController.popBackStack()
                    },
                    onUploadAttachment = { ctx, uri, cat, type, name, onUploaded ->
                        viewModel.uploadAttachment(ctx, uri, cat, type, name, onUploaded)
                    },
                    onSave = { existing, cat, title, subtitle, orderIdx, arabic, latin, trans, url, type, name ->
                        viewModel.saveBacaanItem(
                            existingItem = existing,
                            category = cat,
                            title = title,
                            subtitle = subtitle,
                            orderIndex = orderIdx,
                            arabicText = arabic,
                            latinText = latin,
                            translationText = trans,
                            attachmentUrl = url,
                            attachmentType = type,
                            attachmentName = name
                        ) {
                            navController.popBackStack()
                        }
                    }
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp)
        )
    }
}
