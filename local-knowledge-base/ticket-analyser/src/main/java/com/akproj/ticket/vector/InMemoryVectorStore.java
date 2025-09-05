package com.akproj.ticket.vector;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Minimal in-memory vector store supporting top-K cosine similarity search.
 *
 * <p>This intentionally simple implementation demonstrates how a vector
 * database works conceptually without external dependencies. For production,
 * swap in a persistent ANN store like Qdrant, Milvus, or PgVector.</p>
 */
public class InMemoryVectorStore {
    private final List<VectorRecord> store = new ArrayList<>();

    /** Insert or replace a record by id. */
    public void upsert(VectorRecord record) {
        store.removeIf(r -> r.id.equals(record.id));
        store.add(record);
    }

    /** Return the top-K most similar records for a query vector. */
    public List<ScoredRecord> topK(float[] query, int k) {
        return store.stream()
            .map(r -> new ScoredRecord(r, cosineSim(query, r.vector)))
            .sorted(Comparator.comparingDouble((ScoredRecord s) -> s.score).reversed())
            .limit(k)
            .collect(Collectors.toList());
    }

    private static double cosineSim(float[] a, float[] b) {
        double dot = 0.0, na = 0.0, nb = 0.0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }
        return dot / (Math.sqrt(na) * Math.sqrt(nb) + 1e-10);
    }

    /** Pairing of a record and its similarity score. */
    public static class ScoredRecord {
        public final VectorRecord record;
        public final double score;
        public ScoredRecord(VectorRecord record, double score) {
            this.record = record; this.score = score;
        }
    }
}


