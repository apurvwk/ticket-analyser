package com.akproj.ticket.model;

import java.util.List;

/**
 * Response payload returned by the analysis endpoint containing
 * the generated comment and retrieval diagnostics.
 */
public class AnalysisResponse {
    /** Final comment to post back to the ticket. */
    public String comment;
    /** If a strong match was found, its ticket id. */
    public String matchedTicketId;
    /** Cosine similarity score of the best match. */
    public Double matchedSimilarity;
    /** All considered ticket ids (top-K) for transparency/debugging. */
    public List<String> consideredTicketIds;
}


