package com.akproj.ticket.ai;

import com.akproj.ticket.model.AnalysisRequest;
import com.akproj.ticket.model.AnalysisResponse;
import com.akproj.ticket.data.TicketRepository;
import com.akproj.ticket.model.Ticket;
import com.akproj.ticket.vector.InMemoryVectorStore;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Core service implementing the RAG flow: vector retrieval + LLM prompt.
 */
@Service
public class RagService {
    private final RagIndexer indexer;
    private final EmbeddingService embeddingService;
    private final TicketRepository ticketRepository;
    private final OllamaClient ollama;

    public RagService(RagIndexer indexer, EmbeddingService embeddingService, TicketRepository ticketRepository, OllamaClient ollama) {
        this.indexer = indexer;
        this.embeddingService = embeddingService;
        this.ticketRepository = ticketRepository;
        this.ollama = ollama;
    }

    /**
     * Analyse a new ticket request. If a highly similar historic ticket exists,
     * return its known root cause. Otherwise, use top-K neighbors as context
     * for a concise LLM-generated suggestion.
     */
    public AnalysisResponse analyse(AnalysisRequest req) {
        String queryText = "Title: " + req.title + "\nDescription: " + req.description + "\nComponent: " + req.component +
                "\nTags: " + (req.tags == null ? "" : String.join(", ", req.tags));
        float[] qvec;
        try {
            qvec = embeddingService.embed(queryText);
        } catch (Exception e) {
            AnalysisResponse resp = new AnalysisResponse();
            resp.comment = "Embedding model unavailable: " + e.getMessage() + ". Ensure Ollama is running and models are pulled.";
            return resp;
        }

        InMemoryVectorStore.ScoredRecord top = null;
        List<InMemoryVectorStore.ScoredRecord> topK = indexer.store().topK(qvec, 5);
        if (!topK.isEmpty()) top = topK.get(0);

        AnalysisResponse resp = new AnalysisResponse();
        resp.consideredTicketIds = topK.stream().map(s -> s.record.id).collect(Collectors.toList());

        double threshold = 0.82;
        Map<String, Ticket> map = ticketRepository.loadHistoricTickets().stream().collect(Collectors.toMap(t -> t.id, t -> t));
        if (top != null && top.score >= threshold) {
            Ticket matched = map.get(top.record.id);
            resp.matchedTicketId = matched.id;
            resp.matchedSimilarity = top.score;
            if (matched.rootCause != null && !matched.rootCause.isBlank()) {
                resp.comment = "Similar to " + matched.id + " (sim=" + String.format(Locale.US,"%.3f", top.score) + "). Root cause: " + matched.rootCause +
                        ". Resolution: " + matched.resolution;
                return resp;
            }
        }

        String context = topK.stream().limit(3).map(s -> {
            Ticket t = map.get(s.record.id);
            return "- ID: " + t.id + "\n  Title: " + t.title + "\n  Description: " + t.description + "\n  RootCause: " + t.rootCause + "\n  Resolution: " + t.resolution + "\n  Similarity: " + String.format(Locale.US, "%.3f", s.score);
        }).collect(Collectors.joining("\n\n"));

        String system = "You are a senior engineer. Given a new incident and similar historic tickets, propose a likely root cause. If unsure, be explicit about uncertainty. Keep response under 120 words. Prefer actionable suggestions.";
        String user = "New Ticket:\n" + queryText + "\n\nHistoric Similar Tickets:\n" + context + "\n\nTask: Propose the most likely root cause (or probable causes) and a brief next step.";

        String llm;
        try {
            llm = ollama.chat(system, user);
        } catch (Exception e) {
            llm = "LLM unavailable: " + e.getMessage() + ". Consider checking Ollama service and model availability.";
        }

        resp.comment = llm;
        return resp;
    }
}


