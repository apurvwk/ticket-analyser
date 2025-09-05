package com.akproj.ticket.model;

import java.util.List;

/**
 * Domain model representing a Jira-like ticket used as historic context
 * for similarity search and RAG.
 */
public class Ticket {
    /** Unique ticket identifier (e.g., FP-101). */
    public String id;
    /** Short summary/title of the issue. */
    public String title;
    /** Detailed description of the issue. */
    public String description;
    /** Component or subsystem associated with the ticket. */
    public String component;
    /** Optional tags for quick categorization. */
    public List<String> tags;
    /** Current status (e.g., Resolved). */
    public String status;
    /** Root cause if known from the historic record. */
    public String rootCause;
    /** Resolution applied in the historic record. */
    public String resolution;

    /**
     * Flatten the ticket into a single text block suitable for embedding.
     * Title and description contribute most of the semantic signal.
     */
    public String asCorpusText() {
        String tagsStr = tags == null ? "" : String.join(", ", tags);
        return "Title: " + title + "\nDescription: " + description + "\nComponent: " + component + "\nTags: " + tagsStr;
    }
}


