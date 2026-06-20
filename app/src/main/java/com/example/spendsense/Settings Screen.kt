package com.example.spendsense

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

/* ===================== SETTINGS SCREEN ===================== */

@Composable
fun SettingsScreen(
    onThemeChange: (Boolean) -> Unit,
    onNavigateInfo: (String) -> Unit,
    onLogout: () -> Unit
) {
    val auth = FirebaseAuth.getInstance()

    var userName by remember { mutableStateOf("Jagruthi P") }
    var email by remember { mutableStateOf("jagruthi@gmail.com") }
    var phone by remember { mutableStateOf("") }

    var darkMode by remember { mutableStateOf(false) }
    var currency by remember { mutableStateOf("INR ₹") }
    var language by remember { mutableStateOf("English") }

    var expenseReminder by remember { mutableStateOf(true) }
    var weeklySummary by remember { mutableStateOf(true) }

    var showEditDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {

        Text("Settings", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        /* ---------- PROFILE ---------- */
        Card(shape = RoundedCornerShape(16.dp)) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        userName.first().toString(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                }

                Spacer(Modifier.width(16.dp))

                Column(Modifier.weight(1f)) {
                    Text(userName, fontWeight = FontWeight.SemiBold)
                    Text(email, fontSize = 13.sp, color = Color.Gray)
                }

                TextButton(onClick = { showEditDialog = true }) {
                    Text("Edit")
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        SectionTitle("App Preferences")

        SettingSwitch("Dark Mode", darkMode) {
            darkMode = it
            onThemeChange(it)
        }

        SettingDropdown(
            title = "Currency",
            selected = currency,
            options = listOf("INR ₹", "USD $", "EUR €", "GBP £"),
            onSelected = { currency = it }
        )

        SettingDropdown(
            title = "Language",
            selected = language,
            options = listOf("English", "Kannada", "Telugu", "Tamil"),
            onSelected = { language = it }
        )

        Spacer(Modifier.height(24.dp))
        SectionTitle("Notifications")

        SettingSwitch("Expense Reminders", expenseReminder) {
            expenseReminder = it
        }

        SettingSwitch("Weekly Summary", weeklySummary) {
            weeklySummary = it
        }

        Spacer(Modifier.height(24.dp))
        SectionTitle("About")

        InfoRow("About") { onNavigateInfo("about") }
        InfoRow("Privacy Policy") { onNavigateInfo("privacy") }
        InfoRow("Terms & Conditions") { onNavigateInfo("terms") }

        Spacer(Modifier.height(30.dp))

        Button(
            onClick = { showLogoutDialog = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
        ) {
            Text("Logout", color = Color.White)
        }
    }

    /* ---------- DIALOGS ---------- */

    if (showEditDialog) {
        EditProfileDialog(
            name = userName,
            email = email,
            phone = phone,
            onSave = { n, e, p ->
                userName = n
                email = e
                phone = p
                showEditDialog = false
            },
            onDismiss = { showEditDialog = false }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout") },
            text = { Text("Are you sure you want to logout?") },
            confirmButton = {
                TextButton(onClick = {
                    auth.signOut()
                    showLogoutDialog = false
                    onLogout()
                }) { Text("Logout") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/* ===================== REUSABLE UI ===================== */

@Composable
fun SectionTitle(text: String) {
    Text(text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    Spacer(Modifier.height(8.dp))
}

@Composable
fun SettingSwitch(
    title: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Card(shape = RoundedCornerShape(16.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title)
            Switch(checked = checked, onCheckedChange = onChange)
        }
    }
    Spacer(Modifier.height(10.dp))
}

@Composable
fun SettingDropdown(
    title: String,
    selected: String,
    options: List<String>,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(shape = RoundedCornerShape(16.dp)) {
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = true }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(title)
                Text(
                    selected,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                options.forEach {
                    DropdownMenuItem(
                        text = { Text(it) },
                        onClick = {
                            onSelected(it)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(10.dp))
}

@Composable
fun InfoRow(title: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title)
            Text("View", color = MaterialTheme.colorScheme.primary)
        }
    }
    Spacer(Modifier.height(10.dp))
}

@Composable
fun EditProfileDialog(
    name: String,
    email: String,
    phone: String,
    onSave: (String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var n by remember { mutableStateOf(name) }
    var e by remember { mutableStateOf(email) }
    var p by remember { mutableStateOf(phone) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onSave(n, e, p) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = { Text("Edit Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(n, { n = it }, label = { Text("Name") })
                OutlinedTextField(e, { e = it }, label = { Text("Email") })
                OutlinedTextField(p, { p = it }, label = { Text("Phone") })
            }
        }
    )
}
