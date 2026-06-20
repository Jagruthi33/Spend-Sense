@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.spendsense

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

// ======================= CHAT HISTORY MODEL =======================

data class ChatHistoryItem(
    val chatId: String = "",
    val lastMessage: String = "",
    val timestamp: Long = 0L
)

// ======================= CHAT HISTORY SCREEN =======================

@Composable
fun ChatHistoryScreen(
    onBack: () -> Unit = {},
    onChatSelected: (String) -> Unit
) {
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val userId = auth.currentUser?.uid

    var chatHistory by remember { mutableStateOf(listOf<ChatHistoryItem>()) }

    LaunchedEffect(Unit) {
        if (userId == null) return@LaunchedEffect

        db.collection("users")
            .document(userId)
            .collection("chats")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    chatHistory = snapshot.documents.map {
                        ChatHistoryItem(
                            chatId = it.id,
                            lastMessage = it.getString("lastMessage") ?: "New chat",
                            timestamp = it.getLong("timestamp") ?: 0L
                        )
                    }
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Chat History", fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->

        if (chatHistory.isEmpty()) {
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No previous chats", fontSize = 16.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
            ) {
                items(chatHistory) { chat ->
                    ChatHistoryItemView(
                        chat = chat,
                        onOpen = {
                            onChatSelected(chat.chatId)
                        },
                        onDelete = {
                            deleteChat(db, userId, chat.chatId)
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

// ======================= CHAT HISTORY ITEM =======================

@Composable
fun ChatHistoryItemView(
    chat: ChatHistoryItem,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onOpen() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Chat,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(chat.lastMessage, fontWeight = FontWeight.Medium)
                    Text(
                        formatTime(chat.timestamp),
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete chat",
                    tint = Color.Red
                )
            }
        }
    }
}

// ======================= FIREBASE DELETE =======================

private fun deleteChat(
    db: FirebaseFirestore,
    userId: String?,
    chatId: String
) {
    if (userId == null) return

    val chatRef = db.collection("users")
        .document(userId)
        .collection("chats")
        .document(chatId)

    chatRef.collection("messages")
        .get()
        .addOnSuccessListener { snapshot ->
            snapshot.documents.forEach { it.reference.delete() }
            chatRef.delete()
        }
}
private fun formatTime(timestamp: Long): String {
    val minutes = (timestamp / 60000) % 60
    val hours = (timestamp / 3600000) % 24
    return String.format("%02d:%02d", hours, minutes)
}
