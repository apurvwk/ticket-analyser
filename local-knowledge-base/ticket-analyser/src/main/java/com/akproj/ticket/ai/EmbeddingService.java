package com.akproj.ticket.ai;

import org.springframework.stereotype.Service;

/**
 * Embedding service backed by {@link OllamaClient}.
 */
@Service
public class EmbeddingService {
    private final OllamaClient ollama;

    public EmbeddingService(OllamaClient ollama) {
        this.ollama = ollama;
    }

    /** Compute an embedding for the supplied text. */
    public float[] embed(String text) {
        return ollama.embed(text);
    }
}


