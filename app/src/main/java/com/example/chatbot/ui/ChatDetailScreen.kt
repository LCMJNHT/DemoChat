package com.example.chatbot.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chatbot.model.Conversation
import com.example.chatbot.model.MessageRole
import com.example.chatbot.ui.components.MessageBubble
import com.example.chatbot.ui.theme.BrandTeal
import com.example.chatbot.ui.theme.PageBackground
import com.example.chatbot.ui.theme.TextPrimary
import com.example.chatbot.ui.theme.TextSecondary

@Composable
fun ChatDetailScreen(
    conversation: Conversation,
    onBack: () -> Unit,
    onSend: (String) -> Unit
) {
    var input by remember(conversation.id) { mutableStateOf("") }

    Scaffold(
        containerColor = PageBackground,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "<",
                    fontSize = 36.sp,
                    color = TextPrimary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onBack)
                        .padding(horizontal = 8.dp)
                )
                Text(
                    text = conversation.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(":", fontSize = 28.sp, color = TextPrimary)
            }
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .navigationBarsPadding()
                    .imePadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "+",
                    fontSize = 28.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(end = 10.dp)
                )

                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Message ChatBot...") },
                    singleLine = false,
                    maxLines = 4,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.weight(1f)
                )

                Spacer(Modifier.width(10.dp))

                Button(
                    onClick = {
                        val content = input.trim()
                        if (content.isNotEmpty()) {
                            input = ""
                            onSend(content)
                        }
                    },
                    enabled = input.isNotBlank(),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(52.dp)
                ) {
                    Text(">", fontSize = 20.sp)
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (conversation.messages.isEmpty()) {
                item {
                    MessageBubble(
                        role = MessageRole.Assistant,
                        content = "Hi! I'm your AI assistant. Ask me anything to start this conversation.",
                        time = "Now"
                    )
                }
            } else {
                items(conversation.messages, key = { it.id }) { message ->
                    MessageBubble(
                        role = message.role,
                        content = message.content,
                        time = message.createdAt
                    )
                }
            }
        }
    }
}
