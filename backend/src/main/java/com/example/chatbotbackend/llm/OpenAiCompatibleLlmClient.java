package com.example.chatbotbackend.llm;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class OpenAiCompatibleLlmClient implements LlmClient {
    private final WebClient webClient;
    private final String apiKey;
    private final String model;

    public OpenAiCompatibleLlmClient(
        WebClient.Builder webClientBuilder,
        @Value("${llm.base-url:https://api.openai.com/v1}") String baseUrl,
        @Value("${llm.api-key:}") String apiKey,
        @Value("${llm.model:gpt-4.1-mini}") String model
    ) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
        this.apiKey = apiKey;
        this.model = model;
    }

    @Override
    @SuppressWarnings("unchecked")
    public String chat(List<LlmMessage> messages) {
        if (apiKey == null || apiKey.isBlank()) {
            return "I received your message. Configure LLM_API_KEY on the backend to enable real AI replies.";
        }

        List<Map<String, String>> requestMessages = messages.stream()
            .map(message -> Map.of("role", message.role(), "content", message.content()))
            .toList();
        Map<String, Object> body = Map.of(
            "model", model,
            "messages", requestMessages,
            "temperature", 0.7
        );

        Map<String, Object> response = webClient.post()
            .uri("/chat/completions")
            .header("Authorization", "Bearer " + apiKey)
            .bodyValue(body)
            .retrieve()
            .bodyToMono(Map.class)
            .block();

        if (response == null) {
            throw new IllegalStateException("AI service returned an empty response");
        }
        List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
        if (choices == null || choices.isEmpty()) {
            throw new IllegalStateException("AI service returned no choices");
        }
        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
        Object content = message == null ? null : message.get("content");
        if (content == null || content.toString().isBlank()) {
            throw new IllegalStateException("AI service returned an empty message");
        }
        return content.toString();
    }
}
