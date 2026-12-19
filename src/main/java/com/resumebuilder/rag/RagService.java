package com.resumebuilder.rag;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ConditionalOnProperty(
	    name = "app.rag.enabled",
	    havingValue = "true",
	    matchIfMissing = true
	)
@Service
public class RagService {

    private final VectorStore vectorStore;

    // Chunk configuration
    private static final int CHUNK_SIZE = 1000;
    private static final int CHUNK_OVERLAP = 150;

    public RagService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }


    public void addDocument(String content, Map<String, Object> metadata) {

        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Document content cannot be empty");
        }

        Map<String, Object> safeMetadata =
                metadata == null ? Map.of() : metadata;

        List<Document> chunks = splitIntoChunks(content, safeMetadata);

        vectorStore.add(chunks);
    }


    public List<Document> search(String query, int topK) {

        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Search query cannot be empty");
        }

        if (topK < 1 || topK > 20) {
            throw new IllegalArgumentException(
                    "topK must be between 1 and 20"
            );
        }

        return vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(query)
                        .topK(topK)
                        .build()
        );
    }

    private List<Document> splitIntoChunks(
            String content,
            Map<String, Object> metadata) {

        List<Document> chunks = new ArrayList<>();

        int start = 0;
        int chunkNumber = 0;

        while (start < content.length()) {

            int end = Math.min(
                    start + CHUNK_SIZE,
                    content.length()
            );

            String chunkContent =
                    content.substring(start, end).trim();

            if (!chunkContent.isBlank()) {

                Map<String, Object> chunkMetadata =
                        new HashMap<>(metadata);

                chunkMetadata.put("chunkNumber", chunkNumber);
                chunkMetadata.put("chunkStart", start);
                chunkMetadata.put("chunkEnd", end);

                chunks.add(
                        new Document(
                                chunkContent,
                                chunkMetadata
                        )
                );
            }

            chunkNumber++;

            if (end >= content.length()) {
                break;
            }

            start = end - CHUNK_OVERLAP;
        }

        return chunks;
    }
}