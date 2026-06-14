package com.example.chatbot.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chatbot.ui.components.RobotMark
import com.example.chatbot.ui.theme.BrandTeal
import com.example.chatbot.ui.theme.ChatBotTheme
import com.example.chatbot.ui.theme.PageBackground
import com.example.chatbot.ui.theme.TextPrimary
import com.example.chatbot.ui.theme.TextSecondary

@Composable
fun LoginScreen(
    onLogin: (String, String, (String) -> Unit) -> Unit
) {
    var account by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var accountError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var pageError by remember { mutableStateOf<String?>(null) }

    Surface(
        color = PageBackground,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            RobotMark()
            Spacer(Modifier.height(28.dp))
            Text("ChatBot", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text("AI assistant for everyday questions", color = TextSecondary)
            Spacer(Modifier.height(36.dp))

            OutlinedTextField(
                value = account,
                onValueChange = {
                    account = it
                    accountError = null
                    pageError = null
                },
                label = { Text("Email or username") },
                isError = accountError != null,
                supportingText = { accountError?.let { Text(it) } },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    passwordError = null
                    pageError = null
                },
                label = { Text("Password") },
                isError = passwordError != null,
                supportingText = { passwordError?.let { Text(it) } },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            pageError?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    var isValid = true
                    if (account.isBlank()) {
                        accountError = "Please enter account"
                        isValid = false
                    }
                    if (password.isBlank()) {
                        passwordError = "Please enter password"
                        isValid = false
                    }
                    if (isValid) {
                        onLogin(account, password) { pageError = it }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Log in", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(28.dp))
            Text("This is a prototype.", color = TextSecondary, fontSize = 13.sp)
            Text("Some features are simulated.", color = TextSecondary, fontSize = 13.sp)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun LoginScreenPreview() {
    ChatBotTheme {
        LoginScreen(onLogin = { _, _, _ -> })
    }
}
