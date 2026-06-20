package com.example.spendsense

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.ReceiptLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onBack: () -> Unit = {},
    onOpenAnalytics: () -> Unit = {},
    onOpenBudget: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenChat: () -> Unit = {},
    onOpenHistory: () -> Unit

) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.BarChart, contentDescription = "Home")
                    }
                }
            )
        },
        content = { padding ->
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    DashboardHeader()
                }

                item {
                    DashboardCard(
                        title = "Analytics",
                        subtitle = "View spend charts & trends",
                        icon = Icons.Default.BarChart,
                        color = Color(0xFFE8F0FF),
                        onClick = onOpenAnalytics
                    )
                }

                item {
                    DashboardCard(
                        title = "Budget",
                        subtitle = "Set monthly budgets",
                        icon = Icons.Default.AccountBalanceWallet,
                        color = Color(0xFFEFF7EA),
                        onClick = onOpenBudget
                    )
                }

                item {
                    DashboardCard(
                        title = "Chat",
                        subtitle = "Talk to support / assistant",
                        icon = Icons.Default.Chat,
                        color = Color(0xFFFFF3E0),
                        onClick = onOpenChat
                    )
                }

                item {
                    DashboardCard(
                        title = "History",
                        subtitle = "View all transactions",
                        icon = Icons.Default.ReceiptLong,
                        color = Color(0xFF6A1B9A),
                        onClick = onOpenHistory
                    )
                }

                item {
                    DashboardCard(
                        title = "Settings",
                        subtitle = "Profile & preferences",
                        icon = Icons.Default.Settings,
                        color = Color(0xFFF3E8FF),
                        onClick = onOpenSettings
                    )
                }
            }
        }
    )
}

@Composable
private fun DashboardHeader() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Welcome back!", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(6.dp))
        Text("Summary of your finances at a glance", fontSize = 14.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun DashboardCard(
    title: String,
    subtitle: String = "",
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .background(color)
                .padding(16.dp)
                .fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                tonalElevation = 2.dp,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, modifier = Modifier.size(32.dp))
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                if (subtitle.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = subtitle, fontSize = 13.sp, color = Color.Gray)
                }
            }
        }
    }
}
