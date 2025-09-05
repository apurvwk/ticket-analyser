package com.akproj.ticket.web;

import com.akproj.ticket.ai.RagService;
import com.akproj.ticket.model.AnalysisRequest;
import com.akproj.ticket.model.AnalysisResponse;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing a single endpoint to analyse new tickets.
 */
@RestController
@RequestMapping("/api")
public class TicketController {
    private final RagService ragService;

    public TicketController(RagService ragService) {
        this.ragService = ragService;
    }

    /**
     * POST /api/analyse accepts ticket details and returns a suggested comment.
     */
    @PostMapping(value="/analyse", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public AnalysisResponse analyse(@Valid @RequestBody AnalysisRequest req) {
        return ragService.analyse(req);
    }
}


