package com.akproj.ticket.vector;

/**
 * Immutable record describing one vectorized document in the store.
 */
public class VectorRecord {
    /** Stable identifier (e.g., ticket id). */
    public final String id;
    /** Embedding vector produced by the embedding model. */
    public final float[] vector;
    /** Original text used to produce the embedding (useful for debugging). */
    public final String text;

    public VectorRecord(String id, float[] vector, String text) {
        this.id = id;
        this.vector = vector;
        this.text = text;
    }
}


