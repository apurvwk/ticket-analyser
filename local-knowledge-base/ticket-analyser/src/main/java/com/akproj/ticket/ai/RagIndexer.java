package com.akproj.ticket.ai;

import com.akproj.ticket.data.TicketRepository;
import com.akproj.ticket.model.Ticket;
import com.akproj.ticket.vector.InMemoryVectorStore;
import com.akproj.ticket.vector.VectorRecord;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Component that builds the vector index of historic tickets at startup.
 */
@Component
public class RagIndexer {
    private static final Logger log = LoggerFactory.getLogger(RagIndexer.class);
    private final TicketRepository ticketRepository;
    private final EmbeddingService embeddingService;
    private final InMemoryVectorStore vectorStore;

    public RagIndexer(TicketRepository ticketRepository, EmbeddingService embeddingService) {
        this.ticketRepository = ticketRepository;
        this.embeddingService = embeddingService;
        this.vectorStore = new InMemoryVectorStore();
    }

    /**
     * Load historic tickets, embed them, and upsert into the vector store.
     */
    @PostConstruct
    public void buildIndex() {
        List<Ticket> tickets = ticketRepository.loadHistoricTickets();
        int success = 0;
        for (Ticket t : tickets) {
            try {
                String text = t.asCorpusText();
                float[] vec = embeddingService.embed(text);
                vectorStore.upsert(new VectorRecord(t.id, vec, text));
                success++;
            } catch (Exception e) {
                log.warn("Embedding failed for ticket {}: {}. Skipping.", t.id, e.getMessage());
            }
        }
        log.info("Indexed {}/{} tickets", success, tickets.size());
    }

    /**
     * Expose the in-memory store for retrieval operations.
     */
    public InMemoryVectorStore store() {
        return vectorStore;
    }
}


