package com.akproj.ticket.data;

import com.akproj.ticket.model.Ticket;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import java.io.InputStream;
import java.util.List;

/**
 * Repository responsible for loading historic tickets from the classpath
 * JSON resource.
 */
@Repository
public class TicketRepository {
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Reads and deserializes the {@code data/historic_tickets.json} file into a list of tickets.
     *
     * @return list of historic tickets used to build the retrieval index
     */
    public List<Ticket> loadHistoricTickets() {
        try (InputStream is = new ClassPathResource("data/historic_tickets.json").getInputStream()) {
            return mapper.readValue(is, new TypeReference<List<Ticket>>() {});
        } catch (Exception e) {
            throw new RuntimeException("Failed to load historic tickets", e);
        }
    }
}


