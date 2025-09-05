package com.akproj.ticket.model;

import java.util.List;

/**
 * Request payload for analysing a new ticket.
 *
 * <p>Fields intentionally mirror the historic {@link Ticket} subset required
 * to compute similarity and provide context to the LLM.</p>
 */
public class AnalysisRequest {
    public String title;
    public String description;
    public String component;
    public List<String> tags;
}


