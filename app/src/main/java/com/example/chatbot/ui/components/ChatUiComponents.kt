package com.example.chatbot.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.chatbot.ui.theme.AssistantBubble
import com.example.chatbot.ui.theme.BrandTeal
import com.example.chatbot.ui.theme.BrandTealDark
import com.example.chatbot.ui.theme.DividerLine
import com.example.chatbot.ui.theme.TextPrimary
import com.example.chatbot.ui.theme.TextSecondary
import com.example.chatbot.ui.theme.WarningDot

@Composable
fun RobotMark(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(68.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(BrandTeal),
        contentAlignment = Alignment.Center
    ) {
        Text("AI", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
    }
}

@Composable
fun ConversationRow(
    conversation: Conversation,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(Color.White)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(BrandTeal.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = conversation.title.firstOrNull()?.uppercase() ?: "C",
                color = BrandTealDark,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = conversation.title,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(conversation.updatedAt, color = TextSecondary, fontSize = 12.sp)
            }

            Spacer(Modifier.size(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = conversation.lastMessage,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (conversation.unreadCount > 0) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(WarningDot)
                    )
                }
            }
        }
    }

    HorizontalDivider(
        color = DividerLine,
        thickness = 0.8.dp,
        modifier = Modifier.padding(start = 88.dp)
    )
}

@Composable
fun MessageBubble(
    role: MessageRole,
    content: String,
    time: String
) {
    val isUser = role == MessageRole.User
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            if (isUser) {
                Spacer(Modifier.weight(1f))
            } else {
                AssistantAvatar()
            }

            Box(
                modifier = Modifier
                    .widthIn(max = 292.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isUser) BrandTeal else AssistantBubble)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = content,
                    color = if (isUser) Color.White else TextPrimary,
                    fontSize = 15.sp,
                    lineHeight = 22.sp
                )
            }

            if (!isUser) {
                Spacer(Modifier.weight(1f))
            }
        }

        Spacer(Modifier.size(4.dp))

        Text(
            text = time,
            color = TextSecondary,
            fontSize = 12.sp,
            modifier = Modifier.padding(
                start = if (isUser) 0.dp else 48.dp,
                end = if (isUser) 4.dp else 0.dp
            )
        )
    }
}

@Composable
fun EmptyState(
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 88.dp, start = 32.dp, end = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.size(6.dp))
        Text(subtitle, color = TextSecondary, fontSize = 14.sp)
    }
}

@Composable
private fun AssistantAvatar() {
    Box(
        modifier = Modifier
            .padding(end = 10.dp)
            .size(36.dp)
            .clip(CircleShape)
            .background(BrandTeal.copy(alpha = 0.13f)),
        contentAlignment = Alignment.Center
    ) {
        Text("AI", color = BrandTealDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
