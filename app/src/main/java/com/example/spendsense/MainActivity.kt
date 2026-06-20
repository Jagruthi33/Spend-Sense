package com.example.spendsense

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation.compose.*
import com.example.spendsense.ui.analytics.AnalyticsScreen
import com.example.spendsense.ui.theme.SpendSenseTheme
import kotlinx.coroutines.delay
import com.example.spendsense.ui.BudgetScreen
import com.example.spendsense.ui.TransactionHistoryScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            var isDarkMode by rememberSaveable { mutableStateOf(false) }

            SpendSenseTheme(darkTheme = isDarkMode) {

                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "splash"
                ) {

                    // 🔹 Splash
                    composable("splash") {
                        SplashScreen()
                        LaunchedEffect(Unit) {
                            delay(1500)
                            navController.navigate("login") {
                                popUpTo("splash") { inclusive = true }
                            }
                        }
                    }

                    // 🔹 Login
                    composable("login") {
                        LoginScreen(
                            onLoginSuccess = {
                                navController.navigate("dashboard") {
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                            onRegisterClick = { navController.navigate("register") },
                            onForgotPassword = { navController.navigate("forgot") }
                        )
                    }

                    // 🔹 Register
                    composable("register") {
                        RegisterScreen(
                            onRegisterClick = {},
                            onLoginClick = { navController.popBackStack() }
                        )
                    }

                    // 🔹 Forgot Password
                    composable("forgot") {
                        ForgotPasswordScreen(
                            onPasswordResetClick = { navController.popBackStack() },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    // 🔹 Dashboard
                    composable("dashboard") {
                        DashboardScreen(
                            onBack = {},
                            onOpenAnalytics = { navController.navigate("analytics") },
                            onOpenBudget = { navController.navigate("budget") },
                            onOpenSettings = { navController.navigate("settings") },
                            onOpenHistory = { navController.navigate("history") },
                            onOpenChat = { navController.navigate("chat") }
                        )
                    }

                    // 🔹 Analytics (FIXED)
                    composable(route = "analytics") {
                        AnalyticsScreen()
                    }



                    // 🔹 Budget
                    composable("budget") {
                        BudgetScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }

                    // 🔹 Chat
                    composable("chat") {
                        ChatScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(route = "history") {
                        TransactionHistoryScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }

                    // 🔹 Settings
                    composable("settings") {
                        SettingsScreen(
                            onThemeChange = { isDarkMode = it },
                            onNavigateInfo = { page ->
                                navController.navigate("info/$page")
                            },
                            onLogout = {
                                navController.navigate("login") {
                                    popUpTo("dashboard") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("about") {
                        InfoScreen("About SpendSense") }

                    composable("privacy") {
                        InfoScreen("Privacy Policy") }

                    composable("terms") {
                        InfoScreen("Terms & Conditions") }

                }
            }
        }
    }
}
