package com.example.chatbot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.chatbot.data.FakeChatRepository
import com.example.chatbot.ui.ChatBotApp
import com.example.chatbot.ui.theme.ChatBotTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChatBotTheme {
                ChatBotApp()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ChatBotPreview() {
    ChatBotTheme {
        ChatBotApp(repository = FakeChatRepository())
    }
}
