package com.example.chatbotbackend.llm;

import java.util.List;

public interface LlmClient {
    String chat(List<LlmMessage> messages);
}
