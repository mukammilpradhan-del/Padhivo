package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.AiCoachViewModel
import com.example.ai.AiUiState
import kotlinx.coroutines.launch

data class ChatMessage(val text: String, val isUser: Boolean)

@Composable
fun AiCoachChatScreen(
    viewModel: AiCoachViewModel,
    totalFocusMinutes: Int,
    streakDays: Int,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var inputMessage by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf(
        ChatMessage("Hello! I am Padhoyo, your AI Focus Coach. I see you have a streak of $streakDays days with $totalFocusMinutes minutes of total focus. How can I help you optimize your deep work today?", false)
    ) }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is AiUiState.Success -> {
                messages.add(ChatMessage(state.text, false))
                coroutineScope.launch { listState.animateScrollToItem(messages.size - 1) }
            }
            is AiUiState.Streaming -> {
                if (messages.lastOrNull()?.isUser == false) {
                    messages[messages.size - 1] = ChatMessage(state.text, false)
                } else {
                    messages.add(ChatMessage(state.text, false))
                }
                coroutineScope.launch { listState.animateScrollToItem(messages.size - 1) }
            }
            is AiUiState.Error -> {
                messages.add(ChatMessage("Error: ${state.message}", false))
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF080808))
    ) {
        // Top App Bar
        Surface(
            color = Color(0xFF161616),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Padhoyo AI Coach",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Streak: $streakDays Days | Total: ${totalFocusMinutes}m",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFFD700)
                        )
                    }
                }
                Icon(Icons.Default.SmartToy, contentDescription = null, tint = Color(0xFFFFD700))
            }
        }

        // Chat Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages) { msg ->
                ChatBubble(message = msg)
            }
        }

        // Quick Prompt Suggestions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SuggestionChip(
                onClick = {
                    val prompt = "How can I maintain my $streakDays-day streak without burnout?"
                    messages.add(ChatMessage(prompt, true))
                    viewModel.askCoach(prompt)
                },
                label = { Text("Streak Tips", fontSize = 12.sp) },
                colors = SuggestionChipDefaults.suggestionChipColors(containerColor = Color(0xFF1E1E1E), labelColor = Color.White)
            )
            SuggestionChip(
                onClick = {
                    val prompt = "Give me a Pomodoro schedule for intense studying."
                    messages.add(ChatMessage(prompt, true))
                    viewModel.askCoach(prompt)
                },
                label = { Text("Pomodoro Plan", fontSize = 12.sp) },
                colors = SuggestionChipDefaults.suggestionChipColors(containerColor = Color(0xFF1E1E1E), labelColor = Color.White)
            )
        }

        // Bottom Input Bar
        Surface(
            color = Color(0xFF161616),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputMessage,
                    onValueChange = { inputMessage = it },
                    placeholder = { Text("Ask Padhoyo about focus & time management...", color = Color(0xFFAAAAAA)) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFFFD700),
                        unfocusedBorderColor = Color(0xFF333333),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )

                IconButton(
                    onClick = {
                        if (inputMessage.isNotBlank()) {
                            val userText = inputMessage
                            messages.add(ChatMessage(userText, true))
                            inputMessage = ""
                            viewModel.askCoach("User has focus streak of $streakDays days and total focus time of $totalFocusMinutes minutes. Question: $userText")
                        }
                    },
                    modifier = Modifier
                        .background(Color(0xFFFFD700), CircleShape)
                        .size(48.dp)
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.Black)
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val backgroundColor = if (message.isUser) Color(0xFFFFD700) else Color(0xFF1E1E1E)
    val textColor = if (message.isUser) Color.Black else Color.White
    val alignment = if (message.isUser) Alignment.End else Alignment.Start

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = backgroundColor,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Text(
                text = message.text,
                color = textColor,
                modifier = Modifier.padding(12.dp),
                fontSize = 14.sp
            )
        }
    }
}
