@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.spendsense

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Send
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
import com.google.firebase.firestore.SetOptions

/* ======================= CHAT SCREEN ======================= */

@Composable
fun ChatScreen(
    onBack: () -> Unit,
    onOpenHistory: () -> Unit = {},
    chatId: String? = null
) {
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()

    // ✅ Works even without login (important for demo)
    val userId = auth.currentUser?.uid ?: "demo_user"

    var userInput by remember { mutableStateOf("") }
    var chatMessages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var currentChatId by remember { mutableStateOf("") }

    /* ---------- INIT CHAT ---------- */
    LaunchedEffect(chatId) {
        currentChatId = chatId ?: db.collection("tmp").document().id

        if (chatId == null) {
            chatMessages = listOf(
                ChatMessage(
                    text = "Hi! I’m your SpendSense assistant 👋\nAsk me about budgets, expenses, or saving tips!",
                    isUser = false
                )
            )
        }
    }

    /* ---------- LOAD MESSAGES ---------- */
    LaunchedEffect(currentChatId) {
        if (currentChatId.isEmpty()) return@LaunchedEffect

        db.collection("users")
            .document(userId)
            .collection("chats")
            .document(currentChatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    chatMessages = snapshot.documents.mapNotNull {
                        it.toObject(ChatMessage::class.java)
                    }
                }
            }
    }

    /* ---------- UI ---------- */
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text("SpendSense Assistant", fontWeight = FontWeight.Bold)
                        Text(
                            "Your personal finance helper",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenHistory) {
                        Icon(Icons.Default.History, contentDescription = "History")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF9F9F9))
        ) {

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
            ) {
                items(chatMessages) { msg ->
                    ChatBubble(msg)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            ChatInput(
                message = userInput,
                onMessageChange = { userInput = it },
                onSend = {
                    if (userInput.isNotBlank()) {

                        // ✅ Show user message instantly
                        chatMessages = chatMessages + ChatMessage(
                            text = userInput,
                            isUser = true
                        )

                        // ✅ Show bot reply instantly
                        chatMessages = chatMessages + ChatMessage(
                            text = getBotReply(userInput),
                            isUser = false
                        )

                        // 🔥 Save to Firebase
                        sendMessage(
                            db = db,
                            userId = userId,
                            chatId = currentChatId,
                            text = userInput
                        )

                        userInput = ""
                    }
                }
            )
        }
    }
}

/* ======================= UI COMPONENTS ======================= */

@Composable
fun ChatBubble(message: ChatMessage) {
    val isUser = message.isUser
    val bubbleColor = if (isUser) Color(0xFF7E57C2) else Color(0xFFEDE7F6)
    val textColor = if (isUser) Color.White else Color.Black
    val alignment = if (isUser) Arrangement.End else Arrangement.Start

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = alignment
    ) {
        Column(
            modifier = Modifier
                .background(bubbleColor, RoundedCornerShape(14.dp))
                .padding(12.dp)
                .widthIn(max = 260.dp)
        ) {
            Text(message.text, color = textColor, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                formatTime(message.timestamp),
                fontSize = 10.sp,
                color = textColor.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun ChatInput(
    message: String,
    onMessageChange: (String) -> Unit,
    onSend: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
            .background(Color.White, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = message,
            onValueChange = onMessageChange,
            placeholder = { Text("Type a message…") },
            modifier = Modifier.weight(1f),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )

        IconButton(onClick = onSend) {
            Icon(
                Icons.Default.Send,
                contentDescription = "Send",
                tint = Color(0xFF7E57C2)
            )
        }
    }
}

/* ======================= DATA & HELPERS ======================= */

data class ChatMessage(
    val text: String = "",
    val isUser: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

private fun sendMessage(
    db: FirebaseFirestore,
    userId: String,
    chatId: String,
    text: String
) {
    val chatDoc = db.collection("users")
        .document(userId)
        .collection("chats")
        .document(chatId)

    chatDoc.set(
        mapOf(
            "lastMessage" to text,
            "timestamp" to System.currentTimeMillis()
        ),
        SetOptions.merge()
    )

    chatDoc.collection("messages").add(
        ChatMessage(text, true)
    )

    chatDoc.collection("messages").add(
        ChatMessage(getBotReply(text), false)
    )
}

private fun getBotReply(input: String): String {
    val text = input.lowercase()

    return when {
        text.contains("budget") -> {
            "Great question! 📊\n\n" +
                    "Budgeting helps you control your spending and plan your finances better. " +
                    "A popular method is the 50/30/20 rule:\n" +
                    "• 50% for needs\n" +
                    "• 30% for wants\n" +
                    "• 20% for savings\n\n" +
                    "You can set monthly and weekly budgets in the Budget section of this app."
        }

        text.contains("expense") -> {
            "Tracking expenses is a smart habit 💡\n\n" +
                    "By recording daily expenses, you can understand where your money is going, " +
                    "identify unnecessary spending, and stay within your budget.\n\n" +
                    "SpendSense helps you track expenses category-wise for better clarity."
        }

        text.contains("save") || text.contains("saving") -> {
            "Saving money is essential for financial security 💰\n\n" +
                    "Experts recommend saving at least 20% of your income. " +
                    "Even small savings made consistently can grow over time.\n\n" +
                    "Try reducing unnecessary expenses and setting savings goals."
        }

        text.contains("analytics") -> {
            "Analytics provide valuable insights 📈\n\n" +
                    "The Analytics section shows charts and summaries of your spending patterns. " +
                    "This helps you analyze expenses by category and make informed financial decisions."
        }

        text.contains("hello") || text.contains("hi") -> {
            "Hello! 👋\nI’m your SpendSense Assistant.\n\n" +
                    "You can ask me about budgets, expenses, savings, or analytics."
        }

        else -> {
            "I’m here to help! 😊\n\n" +
                    "You can ask questions related to:\n" +
                    "• Budget planning\n" +
                    "• Expense tracking\n" +
                    "• Savings tips\n" +
                    "• Analytics insights\n\n" +
                    "Try asking something like:\n\"How can I manage my budget?\""
        }
    }
}


private fun formatTime(timestamp: Long): String {
    val minutes = (timestamp / 60000) % 60
    val hours = (timestamp / 3600000) % 24
    return String.format("%02d:%02d", hours, minutes)
}
