
package com.sheflow.backend.flora;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/flora")
public class FloraController {

    private final FloraRagService floraRagService;
    private final FloraLlmService floraLlmService;

    public FloraController(
            FloraRagService floraRagService,
            FloraLlmService floraLlmService
    ) {
        this.floraRagService = floraRagService;
        this.floraLlmService = floraLlmService;
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Flora API is running!");
    }

    @GetMapping("/knowledge/search")
    public ResponseEntity<List<FloraKnowledgeDoc>> searchKnowledge(
            @RequestParam String query) {

        List<FloraKnowledgeDoc> results =
                floraRagService.retrieveRelevantDocs(query, 5);

        return ResponseEntity.ok(results);
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> chat(
            @RequestBody Map<String, String> request
    ) {

        String message = request.get("message");

        if (message == null || message.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Message cannot be empty")
            );
        }

        // Retrieve relevant knowledge
        List<FloraKnowledgeDoc> docs =
                floraRagService.retrieveRelevantDocs(message, 5);

        // Generate Flora response
        FloraLlmService.LlmGenerationResult result =
                floraLlmService.generateReply(
                        message,
                        null,
                        docs
                );

        return ResponseEntity.ok(
                Map.of(
                        "reply", result.reply(),
                        "modelUsed", result.modelUsed(),
                        "isFallback", result.isFallback()
                )
        );
    }
}
