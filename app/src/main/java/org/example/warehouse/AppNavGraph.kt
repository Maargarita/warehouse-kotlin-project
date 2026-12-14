package org.example.warehouse

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.example.warehouse.core.di.AppContainer
import org.example.warehouse.core.theme.White
import org.example.warehouse.core.ui.AppDrawer
import org.example.warehouse.core.ui.AppTopBar
import org.example.warehouse.core.ui.clearFocusOnTap
import org.example.warehouse.features.auth.LoginScreen
import org.example.warehouse.features.movements.MovementsScreen
import org.example.warehouse.features.products.ProductsScreen
import org.example.warehouse.features.scanner.ScannerScreen

class AppViewModel : ViewModel() {
    val user = AppContainer.session.currentUser
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val isOnline = AppContainer.networkMonitor.isOnline
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val pendingCount = AppContainer.syncManager.unsyncedCount()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)
}

@Composable
fun AppNavGraph(appViewModel: AppViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    val navController = rememberNavController()
    val user by appViewModel.user.collectAsState()
    val isOnline by appViewModel.isOnline.collectAsState()
    val pendingCount by appViewModel.pendingCount.collectAsState()
    val scope = rememberCoroutineScope()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    LaunchedEffect(Unit) {
        AppContainer.session.unauthorized.collect { invalid ->
            if (invalid && navController.currentDestination?.route != "login") {
                AppContainer.session.resetUnauthorized()
                navController.navigate("login") { popUpTo(0) { inclusive = true } }
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {

            Surface(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                color = White,
            ) {
                AppDrawer(
                    user = user,
                    current = navController.currentDestination?.route ?: "products",
                    isOnline = isOnline,
                    pendingCount = pendingCount,
                    onNavigate = { route ->
                        scope.launch { drawerState.close() }
                        when (route) {
                            "scanner" -> navController.navigate("scanner")
                            "products", "movements" -> {
                                if (navController.currentDestination?.route != route) {
                                    navController.navigate(route) { popUpTo("products") { saveState = true } }
                                }
                            }
                        }
                    },
                    onLogout = {
                        scope.launch { drawerState.close() }
                        navController.navigate("login") { popUpTo(0) { inclusive = true } }
                    },
                )
            }
        },
    ) {
        NavHost(
            modifier = Modifier.clearFocusOnTap(),
            navController = navController,
            startDestination = if (user == null) "login" else "products",
        ) {
            composable("login") {
                LoginScreen(
                    onLoggedIn = {
                        navController.navigate("products") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                )
            }

            composable("products") {

                val scanned = navController.currentBackStackEntry
                    ?.savedStateHandle
                    ?.getStateFlow("scanned_barcode", "")
                    ?.collectAsState()?.value.orEmpty()

                Column(Modifier.fillMaxSize()) {
                    AppTopBar(
                        title = "Товары",
                        onMenu = { scope.launch { drawerState.open() } },
                    )
                    ProductsScreen(
                        user = user,
                        isOnline = isOnline,
                        scannedBarcode = scanned,
                        onScanHandled = {
                            navController.currentBackStackEntry
                                ?.savedStateHandle?.remove<String>("scanned_barcode")
                        },
                        onScan = { navController.navigate("scanner") },
                        onLogout = {
                            navController.navigate("login") { popUpTo(0) { inclusive = true } }
                        },

                        onNewOperation = { barcode ->
                            navController.navigate("movements") { popUpTo("products") { saveState = true } }
                            navController.currentBackStackEntry
                                ?.savedStateHandle
                                ?.apply {
                                    set("open_new_operation", true)
                                    set("new_operation_barcode", barcode ?: "")
                                }
                        },
                    )
                }
            }

            composable("movements") {
                val scanned = navController.currentBackStackEntry
                    ?.savedStateHandle
                    ?.getStateFlow("scanned_barcode", "")
                    ?.collectAsState()?.value.orEmpty()
                val openNewOperation = navController.currentBackStackEntry
                    ?.savedStateHandle
                    ?.getStateFlow("open_new_operation", false)
                    ?.collectAsState()?.value ?: false
                val newOperationBarcode = navController.currentBackStackEntry
                    ?.savedStateHandle
                    ?.getStateFlow("new_operation_barcode", "")
                    ?.collectAsState()?.value.orEmpty()

                Column(Modifier.fillMaxSize()) {
                    AppTopBar(
                        title = "Складские операции",
                        onMenu = { scope.launch { drawerState.open() } },
                    )
                    MovementsScreen(
                        user = user,
                        isOnline = isOnline,
                        scannedBarcode = scanned,
                        onScanHandled = {
                            navController.currentBackStackEntry
                                ?.savedStateHandle?.remove<String>("scanned_barcode")
                        },
                        onScan = { navController.navigate("scanner") },
                        onLogout = {
                            navController.navigate("login") { popUpTo(0) { inclusive = true } }
                        },
                        openNewOperation = openNewOperation,
                        newOperationBarcode = newOperationBarcode,
                        onOpenHandled = {
                            navController.currentBackStackEntry
                                ?.savedStateHandle?.apply {
                                    remove<Boolean>("open_new_operation")
                                    remove<String>("new_operation_barcode")
                                }
                        },
                    )
                }
            }

            composable(
                "scanner",
                arguments = listOf(navArgument("mode") { type = NavType.StringType; defaultValue = "product" }),
            ) {
                ScannerScreen(
                    onClose = { navController.popBackStack() },
                    onBarcode = { barcode ->
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("scanned_barcode", barcode)
                        navController.popBackStack()
                    },
                )
            }
        }
    }
}
