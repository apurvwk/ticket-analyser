package com.akproj.ticket.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * Minimal client for calling a local Ollama server for embeddings and chat.
 */
@Component
public class OllamaClient {
    private final RestClient restClient;
    private final String chatModel;
    private final String embedModel;
    private final double temperature;

    public OllamaClient(
            @Value("${ollama.base-url:http://localhost:11434}") String baseUrl,
            @Value("${ollama.chat.model:mistral}") String chatModel,
            @Value("${ollama.chat.temperature:0.2}") double temperature,
            @Value("${ollama.embedding.model:nomic-embed-text}") String embedModel
    ) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.chatModel = chatModel;
        this.embedModel = embedModel;
        this.temperature = temperature;
    }

    /**
     * Create an embedding vector using Ollama's /api/embeddings endpoint.
     */
    public float[] embed(String text) {
        Map<String, Object> request = Map.of(
                "model", embedModel,
                "input", text
        );
        EmbeddingResponse resp = restClient.post()
                .uri("/api/embeddings")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(EmbeddingResponse.class);
        if (resp == null || resp.embedding == null) {
            throw new IllegalStateException("Failed to get embedding from Ollama");
        }
        float[] vec = new float[resp.embedding.size()];
        for (int i = 0; i < resp.embedding.size(); i++) vec[i] = resp.embedding.get(i).floatValue();
        return vec;
    }

    /**
     * Generate a chat completion using /api/chat with system + user messages.
     */
    public String chat(String system, String user) {
        Map<String, Object> request = Map.of(
                "model", chatModel,
                "messages", List.of(
                        Map.of("role", "system", "content", system),
                        Map.of("role", "user", "content", user)
                ),
                "stream", false,
                "options", Map.of("temperature", temperature)
        );
        ChatResponse resp = restClient.post()
                .uri("/api/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(ChatResponse.class);
        if (resp == null || resp.message == null || resp.message.content == null) {
            throw new IllegalStateException("Failed to get chat response from Ollama");
        }
        return resp.message.content;
    }

    // DTOs for deserialization
    public static class EmbeddingResponse {
        public List<Double> embedding;
    }
    public static class ChatResponse {
        public Message message;
    }
    public static class Message {
        public String role;
        public String content;
    }
}


