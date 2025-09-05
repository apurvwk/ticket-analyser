# Ticket Analyser (Spring Boot + Ollama + RAG)

Minimal app that:
- Loads historic Jira-like tickets from JSON
- Embeds them and stores vectors in-memory
- For a new ticket, retrieves similar ones and asks a local LLM to propose a likely root cause/comment

## Prerequisites
- Java 21+
- Maven 3.9+
- Ollama installed and running locally
  - Install (macOS): `brew install ollama`

## Models
We use two models served by Ollama:
- Chat model: `mistral:7b-instruct-q4_K_M` for generating the comment
- Embedding model: `nomic-embed-text` for converting text to vectors

Pull them once (downloads and caches the models locally):
```bash
ollama serve
ollama pull mistral:7b-instruct-q4_K_M
ollama pull nomic-embed-text
```

### What does `ollama pull nomic-embed-text` do?
- Downloads and caches the "nomic-embed-text" embedding model into your local Ollama model store.
- Enables the embeddings endpoint (`/api/embeddings`) to return vectors for inputs using this model.
- Without pulling, requests to create embeddings with this model fail with `model not found` (404).

Quick checks:
```bash
ollama list
curl -s http://localhost:11434/api/embeddings \
  -H 'Content-Type: application/json' \
  -d '{"model":"nomic-embed-text","input":"hello world"}'
```

## Configuration
`src/main/resources/application.yml` controls models and temperature:
```yaml
ollama:
  base-url: http://localhost:11434
  chat:
    model: mistral:7b-instruct-q4_K_M
    temperature: 0.2
  embedding:
    model: nomic-embed-text
```

## Run
From project root:
```bash
mvn spring-boot:run
```

## Test
```bash
curl -s -X POST http://localhost:8080/api/analyse \
  -H "Content-Type: application/json" \
  -d '{
    "title": "NPE in PDF processing path",
    "description": "Crash when metadata is missing on scanned PDFs",
    "component": "pdf-service",
    "tags": ["pdf","parser","metadata"]
  }' | jq
```

## How it works (brief)
- Historic tickets (`src/main/resources/data/historic_tickets.json`) are embedded on startup and stored in an in-memory vector store.
- For a new ticket, we compute its embedding, fetch top-K similar tickets (cosine similarity), and:
  - If very similar and root cause known, return that deterministically.
  - Else, construct a RAG prompt with top neighbors and ask the chat model for a concise comment.

## Resilience
- If Ollama or models aren’t ready, the app logs warnings and returns helpful messages instead of crashing.

## Next steps
- Swap in a persistent vector DB (Qdrant/Milvus/PgVector)
- Field weighting; filters by component/tags
- Tests and prompt tuning
