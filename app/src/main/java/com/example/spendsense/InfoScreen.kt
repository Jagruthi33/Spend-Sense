package com.example.spendsense


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoScreen(title: String) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(title, fontWeight = FontWeight.Bold)
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = when (title) {
                    "About SpendSense" ->
                        """
                        SpendSense is a smart expense tracking application designed to help users manage their daily expenses, analyze spending habits, and plan budgets efficiently.
                        
                        It provides analytics, budgeting tools, and an intuitive user interface.
                        """.trimIndent()

                    "Privacy Policy" ->
                        """
                        Your privacy is important to us.
                        
                        SpendSense does not share personal data with third parties. All sensitive information is securely stored.
                        """.trimIndent()

                    "Terms & Conditions" ->
                        """
                        By using SpendSense, you agree to use the application responsibly.
                        
                        The app is intended only for personal financial tracking.
                        """.trimIndent()

                    else -> ""
                },
                fontSize = 16.sp
            )
        }
    }
}
