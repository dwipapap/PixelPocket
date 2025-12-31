package com.pixelpocket.app.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.pixelpocket.app.presentation.screens.dashboard.DashboardScreen
import com.pixelpocket.app.presentation.screens.finance.FinanceScreen
import com.pixelpocket.app.presentation.screens.finance.AddTransactionScreen
import com.pixelpocket.app.presentation.screens.budget.BudgetScreen
import com.pixelpocket.app.presentation.screens.statistics.StatisticsScreen
import com.pixelpocket.app.presentation.screens.habits.HabitsScreen
import com.pixelpocket.app.presentation.screens.habits.AddHabitScreen
import com.pixelpocket.app.presentation.screens.wishlist.WishlistScreen
import com.pixelpocket.app.presentation.screens.wishlist.WishlistDetailScreen
import com.pixelpocket.app.presentation.screens.wishlist.AddWishlistScreen
import com.pixelpocket.app.presentation.screens.character.CharacterScreen
import com.pixelpocket.app.presentation.screens.character.CustomizationScreen
import com.pixelpocket.app.presentation.screens.settings.SettingsScreen
import com.pixelpocket.app.presentation.theme.PixelSurfaceDark
import com.pixelpocket.app.presentation.theme.PixelOrange
import com.pixelpocket.app.presentation.theme.PixelTextPrimary
import com.pixelpocket.app.presentation.theme.PixelTextSecondary

private const val ANIMATION_DURATION = 300

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Dashboard, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavItem(Screen.Finance, "Finance", Icons.Filled.Wallet, Icons.Outlined.Wallet),
    BottomNavItem(Screen.Habits, "Habits", Icons.Filled.Checklist, Icons.Outlined.Checklist),
    BottomNavItem(Screen.Wishlist, "Wishlist", Icons.Filled.Star, Icons.Outlined.Star),
    BottomNavItem(Screen.Character, "Character", Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun NavGraph(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    
    val showBottomBar = bottomNavItems.any { it.screen.route == currentDestination?.route }
    
    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = PixelSurfaceDark
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any { it.route == item.screen.route } == true
                        
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) },
                            selected = selected,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PixelOrange,
                                selectedTextColor = PixelTextPrimary,
                                unselectedIconColor = PixelTextSecondary,
                                unselectedTextColor = PixelTextSecondary,
                                indicatorColor = PixelOrange.copy(alpha = 0.2f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(ANIMATION_DURATION)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(ANIMATION_DURATION)
                )
            },
            popEnterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(ANIMATION_DURATION)
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(ANIMATION_DURATION)
                )
            }
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    onNavigateToFinance = { navController.navigate(Screen.Finance.route) },
                    onNavigateToHabits = { navController.navigate(Screen.Habits.route) },
                    onNavigateToWishlist = { navController.navigate(Screen.Wishlist.route) },
                    onNavigateToCharacter = { navController.navigate(Screen.Character.route) },
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
                )
            }
            
            composable(Screen.Finance.route) {
                FinanceScreen(
                    onNavigateToAddTransaction = { navController.navigate(Screen.AddTransaction.route) },
                    onNavigateToEditTransaction = { transactionId ->
                        navController.navigate(Screen.EditTransaction.createRoute(transactionId))
                    },
                    onNavigateToStatistics = { navController.navigate(Screen.Statistics.route) },
                    onNavigateToBudget = { navController.navigate(Screen.Budget.route) }
                )
            }
            
            composable(Screen.AddTransaction.route) {
                AddTransactionScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            
            composable(
                route = Screen.EditTransaction.route,
                arguments = listOf(
                    navArgument(NavArgs.TRANSACTION_ID) { type = NavType.LongType }
                )
            ) {
                AddTransactionScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            
            composable(Screen.Budget.route) {
                BudgetScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            
            composable(Screen.Statistics.route) {
                StatisticsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            
            composable(Screen.Habits.route) {
                HabitsScreen(
                    onNavigateToAddHabit = { navController.navigate(Screen.AddHabit.route) },
                    onNavigateToEditHabit = { habitId ->
                        navController.navigate(Screen.EditHabit.createRoute(habitId))
                    }
                )
            }
            
            composable(Screen.AddHabit.route) {
                AddHabitScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            
            composable(
                route = Screen.EditHabit.route,
                arguments = listOf(
                    navArgument(NavArgs.HABIT_ID) { type = NavType.LongType }
                )
            ) {
                AddHabitScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            
            composable(Screen.Wishlist.route) {
                WishlistScreen(
                    onNavigateToAddWishlist = { navController.navigate(Screen.AddWishlist.route) },
                    onNavigateToEditWishlist = { wishlistId ->
                        navController.navigate(Screen.EditWishlist.createRoute(wishlistId))
                    },
                    onNavigateToDetail = { wishlistId ->
                        navController.navigate(Screen.WishlistDetail.createRoute(wishlistId))
                    }
                )
            }
            
            composable(Screen.AddWishlist.route) {
                AddWishlistScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            
            composable(
                route = Screen.EditWishlist.route,
                arguments = listOf(
                    navArgument(NavArgs.WISHLIST_ID) { type = NavType.LongType }
                )
            ) {
                AddWishlistScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            
            composable(
                route = Screen.WishlistDetail.route,
                arguments = listOf(
                    navArgument(NavArgs.WISHLIST_ID) { type = NavType.LongType }
                )
            ) {
                WishlistDetailScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToEdit = { wishlistId ->
                        navController.navigate(Screen.EditWishlist.createRoute(wishlistId))
                    }
                )
            }
            
            composable(Screen.Character.route) {
                CharacterScreen(
                    onNavigateToCustomization = { navController.navigate(Screen.Customization.route) }
                )
            }
            
            composable(Screen.Customization.route) {
                CustomizationScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
