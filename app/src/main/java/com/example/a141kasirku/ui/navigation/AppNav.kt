@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.a141kasirku.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.a141kasirku.data.model.User
import com.example.a141kasirku.ui.auth.AuthViewModel
import com.example.a141kasirku.ui.auth.LoginScreen
import com.example.a141kasirku.ui.auth.RegisterScreen
import com.example.a141kasirku.ui.auth.Session
import com.example.a141kasirku.ui.cashier.CashierScreen
import com.example.a141kasirku.ui.common.appViewModel
import com.example.a141kasirku.ui.crud.CategoryScreen
import com.example.a141kasirku.ui.crud.CustomerScreen
import com.example.a141kasirku.ui.crud.HistoryScreen
import com.example.a141kasirku.ui.crud.ProductScreen
import com.example.a141kasirku.ui.crud.UserScreen
import kotlinx.coroutines.launch

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val CASHIER = "cashier"
    const val HISTORY = "history"
    const val PRODUCTS = "products"
    const val CATEGORIES = "categories"
    const val CUSTOMERS = "customers"
    const val USERS = "users"
}

private data class MenuItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val roles: Set<String>
)


private val ALL = setOf("admin", "kasir")
private val ADMIN_ONLY = setOf("admin")

// Role-based UI: menu yang tampil bergantung pada role user
private val menuItems = listOf(
    MenuItem(Routes.CASHIER, "Kasir", Icons.Default.ShoppingCart, ALL),
    MenuItem(Routes.HISTORY, "Riwayat Transaksi", Icons.Default.History, ALL),
    MenuItem(Routes.PRODUCTS, "Produk", Icons.Default.Inventory2, ALL),
    MenuItem(Routes.CATEGORIES, "Kategori", Icons.Default.Category, ADMIN_ONLY),
    MenuItem(Routes.CUSTOMERS, "Pelanggan", Icons.Default.People, ALL),
    MenuItem(Routes.USERS, "Pengguna", Icons.Default.ManageAccounts, ADMIN_ONLY)
)

@Composable
fun AppNav() {
    val nav = rememberNavController()
    val authVm = appViewModel { AuthViewModel(it) }
    val session by authVm.session.collectAsStateWithLifecycle()

    // Sesi berubah (login / logout / refresh token gagal) -> arahkan ke halaman yang sesuai
    LaunchedEffect(session) {
        val current = nav.currentDestination?.route
        when (session) {
            Session.Loading -> Unit
            Session.LoggedOut ->
                if (current != null && current != Routes.LOGIN && current != Routes.REGISTER) {
                    nav.navigate(Routes.LOGIN) { popUpTo(nav.graph.id) { inclusive = true } }
                }
            is Session.In ->
                if (current == Routes.LOGIN || current == Routes.REGISTER) {
                    nav.navigate(Routes.CASHIER) { popUpTo(nav.graph.id) { inclusive = true } }
                }
        }
    }

    if (session is Session.Loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    } else {
        AppNavHost(nav, authVm, loggedIn = session is Session.In)
    }
}

/** Semua halaman memakai Navigation Compose (satu NavHost). */
@Composable
private fun AppNavHost(nav: NavHostController, authVm: AuthViewModel, loggedIn: Boolean) {
    // Hanya dihitung sekali, saat sesi sudah diketahui (bukan Loading)
    val startDestination = remember { if (loggedIn) Routes.CASHIER else Routes.LOGIN }

    NavHost(navController = nav, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            LoginScreen(authVm, onGoRegister = { nav.navigate(Routes.REGISTER) })
        }
        composable(Routes.REGISTER) {
            RegisterScreen(authVm, onGoLogin = { nav.popBackStack() })
        }
        composable(Routes.CASHIER) { MainScaffold(nav, authVm) { CashierScreen() } }
        composable(Routes.HISTORY) { MainScaffold(nav, authVm) { HistoryScreen(it.role) } }
        composable(Routes.PRODUCTS) { MainScaffold(nav, authVm) { ProductScreen(it.role) } }
        composable(Routes.CATEGORIES) { MainScaffold(nav, authVm) { CategoryScreen() } }
        composable(Routes.CUSTOMERS) { MainScaffold(nav, authVm) { CustomerScreen(it.role) } }
        composable(Routes.USERS) { MainScaffold(nav, authVm) { UserScreen() } }
    }
}

/** Kerangka halaman utama: drawer menu (sesuai role) + top bar. */
@Composable
private fun MainScaffold(
    nav: NavHostController,
    authVm: AuthViewModel,
    content: @Composable (User) -> Unit
) {
    val session by authVm.session.collectAsStateWithLifecycle()
    val user = (session as? Session.In)?.user
    if (user == null) {
        Box(Modifier.fillMaxSize()) // sedang proses logout
    } else {
        MainContent(nav, user, authVm::logout) { content(user) }
    }
}

@Composable
private fun MainContent(
    nav: NavHostController,
    user: User,
    onLogout: () -> Unit,
    content: @Composable () -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    val title = menuItems.firstOrNull { it.route == route }?.label ?: "KasirKu"

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(user.name, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(start = 24.dp, top = 24.dp))
                Text(
                    "@${user.username} • ${user.role}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 24.dp, bottom = 16.dp)
                )
                HorizontalDivider()
                menuItems.filter { user.role in it.roles }.forEach { item ->
                    NavigationDrawerItem(
                        label = { Text(item.label) },
                        icon = { Icon(item.icon, contentDescription = null) },
                        selected = route == item.route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            if (route != item.route) {
                                nav.navigate(item.route) {
                                    popUpTo(Routes.CASHIER)
                                    launchSingleTop = true
                                }
                            }
                        },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                NavigationDrawerItem(
                    label = { Text("Keluar") },
                    icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onLogout()
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(title) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            }
        ) { padding ->
            Box(Modifier.padding(padding)) { content() }
        }
    }
}

