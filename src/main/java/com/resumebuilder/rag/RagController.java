package com.resumebuilder.rag;

import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.util.List;
import java.util.Map;



@ConditionalOnProperty(
	    name = "app.rag.enabled",
	    havingValue = "true",
	    matchIfMissing = true
	)
@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/documents")
    public Map<String, String> addDocument(
            @RequestBody Map<String, Object> request) {

        String content = (String) request.get("content");

        @SuppressWarnings("unchecked")
        Map<String, Object> metadata =
                (Map<String, Object>) request.getOrDefault(
                        "metadata",
                        Map.of()
                );

        ragService.addDocument(content, metadata);

        return Map.of(
                "message",
                "Document added to RAG vector store"
        );
    }

    @GetMapping("/search")
    public List<Document> search(
            @RequestParam String query,
            @RequestParam(defaultValue = "5") int topK) {

        return ragService.search(query, topK);
    }
}