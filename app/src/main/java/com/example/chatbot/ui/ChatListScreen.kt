package com.example.chatbot.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chatbot.model.Conversation
import com.example.chatbot.ui.components.ConversationRow
import com.example.chatbot.ui.components.EmptyState
import com.example.chatbot.ui.theme.BrandTeal
import com.example.chatbot.ui.theme.BrandTealDark
import com.example.chatbot.ui.theme.PageBackground
import com.example.chatbot.ui.theme.TextPrimary

@Composable
fun ChatListScreen(
    conversations: List<Conversation>,
    onOpenConversation: (String) -> Unit,
    onCreateConversation: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var pinnedOnly by remember { mutableStateOf(false) }

    val filteredConversations = conversations.filter { conversation ->
        val matchesQuery = conversation.title.contains(query, ignoreCase = true) ||
            conversation.lastMessage.contains(query, ignoreCase = true)
        val matchesPinned = !pinnedOnly || conversation.isPinned
        matchesQuery && matchesPinned
    }

    Scaffold(
        containerColor = PageBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateConversation,
                containerColor = BrandTeal,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Text("+", fontSize = 28.sp)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ChatBot",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(":", fontSize = 28.sp, color = TextPrimary)
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search conversations") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )

            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !pinnedOnly,
                    onClick = { pinnedOnly = false },
                    label = { Text("All") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrandTeal.copy(alpha = 0.16f),
                        selectedLabelColor = BrandTealDark
                    )
                )
                FilterChip(
                    selected = pinnedOnly,
                    onClick = { pinnedOnly = true },
                    label = { Text("Pinned") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrandTeal.copy(alpha = 0.16f),
                        selectedLabelColor = BrandTealDark
                    )
                )
            }

            when {
                conversations.isEmpty() -> EmptyState(
                    title = "No conversations yet",
                    subtitle = "Start a new chat to get answers."
                )

                filteredConversations.isEmpty() -> EmptyState(
                    title = "No matching conversations",
                    subtitle = "Try another keyword."
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(filteredConversations, key = { it.id }) { conversation ->
                        ConversationRow(
                            conversation = conversation,
                            onClick = { onOpenConversation(conversation.id) }
                        )
                    }
                }
            }
        }
    }
}
