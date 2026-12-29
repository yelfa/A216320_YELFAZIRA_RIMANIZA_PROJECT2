package com.example.a216320_yelfazira_rimaniza_project2.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.a216320_yelfazira_rimaniza_project2.data.UserRole
import com.example.a216320_yelfazira_rimaniza_project2.screens.*
import com.example.a216320_yelfazira_rimaniza_project2.viewmodel.FoodViewModel

object AppRoutes {
    const val ROOT = "root"
    const val LOGIN = "login"
    const val SIGN_UP = "sign_up"
    const val HOME = "home"
    const val VENDOR_DASHBOARD = "vendor_dashboard"
    const val FOOD_DETAILS = "food_details"
    const val ADD_FOOD = "add_food"
    const val ADD_SUCCESS = "add_success"
    const val SEARCH = "search"
    const val MY_LISTINGS = "my_listings"
    const val MY_CLAIMS = "my_claims"
    const val PROFILE = "profile"
    const val CHECKOUT = "checkout"
    const val FAKE_PAYMENT = "fake_payment"
    const val PAYMENT_SUCCESS = "payment_success"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val foodViewModel: FoodViewModel = viewModel()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    fun primaryHomeRoute(): String = if (foodViewModel.currentUser?.role == UserRole.VENDOR) AppRoutes.VENDOR_DASHBOARD else AppRoutes.HOME

    fun navigateMain(route: String) {
        navController.navigate(route) {
            popUpTo(primaryHomeRoute()) { inclusive = false }
            launchSingleTop = true
        }
    }

    fun clearAndNavigate(route: String) {
        if (currentRoute == route) return
        navController.navigate(route) {
            popUpTo(AppRoutes.LOGIN) { inclusive = true }
            launchSingleTop = true
        }
    }

    LaunchedEffect(currentRoute, foodViewModel.currentUser) {
        if (foodViewModel.currentUser == null && currentRoute != null && currentRoute != AppRoutes.LOGIN && currentRoute != AppRoutes.SIGN_UP) {
            clearAndNavigate(AppRoutes.LOGIN)
        } else if (foodViewModel.currentUser != null && currentRoute == AppRoutes.LOGIN) {
            clearAndNavigate(primaryHomeRoute())
        }
    }

    NavHost(navController = navController, startDestination = AppRoutes.LOGIN, route = AppRoutes.ROOT) {
        composable(AppRoutes.LOGIN) {
            LoginScreen(foodViewModel, onLoginSuccess = { clearAndNavigate(primaryHomeRoute()) }, onSignUpClick = { navController.navigate(AppRoutes.SIGN_UP) })
        }
        composable(AppRoutes.SIGN_UP) {
            SignUpScreen(foodViewModel, onSignUpSuccess = { clearAndNavigate(primaryHomeRoute()) }, onBackClick = { navController.popBackStack() })
        }
        composable(AppRoutes.HOME) {
            HomeScreen(
                foodViewModel = foodViewModel,
                onFoodClick = { foodViewModel.selectFood(it); navController.navigate(AppRoutes.FOOD_DETAILS) },
                onAddClick = { navController.navigate(AppRoutes.ADD_FOOD) }, onSearchClick = {},
                onMyClaimsClick = { navigateMain(AppRoutes.MY_CLAIMS) },
                onMyListingsClick = { navigateMain(AppRoutes.MY_LISTINGS) },
                onProfileClick = { navigateMain(AppRoutes.PROFILE) }
            )
        }
        composable(AppRoutes.VENDOR_DASHBOARD) {
            VendorDashboardScreen(
                foodViewModel = foodViewModel, onSearchClick = {},
                onAddClick = { navController.navigate(AppRoutes.ADD_FOOD) },
                onMyListingsClick = { navigateMain(AppRoutes.MY_LISTINGS) },
                onProfileClick = { navigateMain(AppRoutes.PROFILE) }
            )
        }
        composable(AppRoutes.FOOD_DETAILS) {
            FoodDetailsScreen(foodViewModel, onBackClick = { navController.popBackStack() }, onBookClick = { navController.navigate(AppRoutes.CHECKOUT) })
        }
        composable(AppRoutes.CHECKOUT) {
            CheckoutScreen(foodViewModel, onBackClick = { navController.popBackStack() }, onProceedPayment = { navController.navigate(AppRoutes.FAKE_PAYMENT) })
        }
        composable(AppRoutes.FAKE_PAYMENT) {
            FakePaymentScreen(
                foodViewModel = foodViewModel,
                onBackClick = { navController.popBackStack() },
                onPaymentSuccess = {
                    val food = foodViewModel.selectedFood
                    if (food != null) {
                        foodViewModel.completeBooking(food.id) { bookingId, error ->
                            if (bookingId != null) {
                                navController.navigate(AppRoutes.PAYMENT_SUCCESS) {
                                    popUpTo(AppRoutes.FOOD_DETAILS) { inclusive = true }
                                }
                            } else {
                                if (error != null) navController.popBackStack(AppRoutes.FOOD_DETAILS, inclusive = false)
                            }
                        }
                    }
                }
            )
        }
        composable(AppRoutes.PAYMENT_SUCCESS) {
            PaymentSuccessScreen(
                foodViewModel = foodViewModel,
                onViewClaims = { navigateMain(AppRoutes.MY_CLAIMS) },
                onHomeClick = { navigateMain(primaryHomeRoute()) }
            )
        }
        composable(AppRoutes.ADD_FOOD) {
            AddFoodScreen(
                foodViewModel = foodViewModel,
                onSubmit = { food, onResult -> foodViewModel.addFood(food, onResult) },
                onSubmitSuccess = { navController.navigate(AppRoutes.ADD_SUCCESS) },
                onBackClick = { navController.popBackStack() },
                onHomeClick = { navigateMain(primaryHomeRoute()) },
                onClaimsClick = { if (foodViewModel.currentUser?.role != UserRole.VENDOR) navigateMain(AppRoutes.MY_CLAIMS) },
                onMyListingsClick = { navigateMain(AppRoutes.MY_LISTINGS) },
                onProfileClick = { navigateMain(AppRoutes.PROFILE) }
            )
        }
        composable(AppRoutes.ADD_SUCCESS) {
            AddSuccessScreen(foodViewModel, onHomeClick = { navigateMain(primaryHomeRoute()) })
        }
        composable(AppRoutes.SEARCH) {
            SearchScreen(
                foodViewModel = foodViewModel,
                onFoodClick = { foodViewModel.selectFood(it); navController.navigate(AppRoutes.FOOD_DETAILS) },
                onPrimaryHomeClick = { navigateMain(primaryHomeRoute()) },
                onAddClick = { navController.navigate(AppRoutes.ADD_FOOD) },
                onSecondaryListClick = { navigateMain(if (foodViewModel.currentUser?.role == UserRole.VENDOR) AppRoutes.MY_LISTINGS else AppRoutes.MY_CLAIMS) },
                onProfileClick = { navigateMain(AppRoutes.PROFILE) }
            )
        }
        composable(AppRoutes.MY_LISTINGS) {
            MyListingsScreen(
                foodViewModel = foodViewModel,
                onFoodClick = { foodViewModel.selectFood(it); navController.navigate(AppRoutes.FOOD_DETAILS) },
                onDashboardClick = { navigateMain(primaryHomeRoute()) }, onSearchClick = {},
                onAddClick = { navController.navigate(AppRoutes.ADD_FOOD) },
                onClaimsClick = { if (foodViewModel.currentUser?.role != UserRole.VENDOR) navigateMain(AppRoutes.MY_CLAIMS) },
                onProfileClick = { navigateMain(AppRoutes.PROFILE) }
            )
        }
        composable(AppRoutes.MY_CLAIMS) {
            MyClaimsScreen(
                foodViewModel = foodViewModel,
                onFoodClick = { foodViewModel.selectFood(it); navController.navigate(AppRoutes.FOOD_DETAILS) },
                onHomeClick = { navigateMain(primaryHomeRoute()) }, onSearchClick = {},
                onAddClick = { navController.navigate(AppRoutes.ADD_FOOD) },
                onMyListingsClick = { navigateMain(AppRoutes.MY_LISTINGS) },
                onProfileClick = { navigateMain(AppRoutes.PROFILE) }
            )
        }
        composable(AppRoutes.PROFILE) {
            ProfileScreen(
                foodViewModel = foodViewModel,
                onPrimaryHomeClick = { navigateMain(primaryHomeRoute()) }, onSearchClick = { navigateMain(AppRoutes.SEARCH) },
                onAddClick = { navController.navigate(AppRoutes.ADD_FOOD) },
                onSecondaryListClick = { navigateMain(if (foodViewModel.currentUser?.role == UserRole.VENDOR) AppRoutes.MY_LISTINGS else AppRoutes.MY_CLAIMS) },
                onMyListingsClick = { navigateMain(AppRoutes.MY_LISTINGS) },
                onLogoutClick = { foodViewModel.logout(); clearAndNavigate(AppRoutes.LOGIN) }
            )
        }
    }
}
