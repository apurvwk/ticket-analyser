package com.akproj.ticket;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Application entry point for the Ticket Analyser service.
 *
 * <p>This Spring Boot application exposes a REST endpoint for analysing new
 * Jira-like tickets. It demonstrates how to:
 * <ul>
 *   <li>Load historic tickets from JSON</li>
 *   <li>Embed and index them into a simple in-memory vector store</li>
 *   <li>Perform Retrieval Augmented Generation (RAG) using a local LLM via Ollama</li>
 * </ul>
 */
@SpringBootApplication
public class TicketAnalyserApplication {
    public static void main(String[] args) {
        SpringApplication.run(TicketAnalyserApplication.class, args);
    }
}


