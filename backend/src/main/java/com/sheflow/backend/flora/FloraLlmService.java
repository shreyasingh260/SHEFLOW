
package com.sheflow.backend.flora;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class FloraLlmService {

    private static final Logger log =
            LoggerFactory.getLogger(FloraLlmService.class);

    private final String webhookUrl;
    private final boolean enabled;
    private final RestTemplate restTemplate;

    public FloraLlmService(
            RestTemplateBuilder restTemplateBuilder,

            @Value("${app.flora.n8n.webhook-url:}")
            String webhookUrl,

            @Value("${app.flora.ai.timeout-ms:30000}")
            long timeoutMs,

            @Value("${app.flora.ai.enabled:true}")
            boolean enabled
    ) {
        this.webhookUrl = webhookUrl;
        this.enabled = enabled;

        this.restTemplate = restTemplateBuilder
                .setConnectTimeout(Duration.ofMillis(timeoutMs))
                .setReadTimeout(Duration.ofMillis(timeoutMs))
                .build();
    }

    // Response structure
    public record LlmGenerationResult(
            String reply,
            String modelUsed,
            boolean isFallback
    ) {}

    // Expected n8n response
    public record N8nWebhookResponse(
            String reply
    ) {}

    // Main AI response generation method
    public LlmGenerationResult generateReply(
            String userMessage,
            FloraUserContextService.AnonymizedUserCycleContext userContext,
            List<FloraKnowledgeDoc> retrievedDocs
    ) {

        if (!enabled || webhookUrl == null || webhookUrl.isBlank()) {

            log.warn("Flora n8n integration is disabled or webhook URL is missing.");

            return generateGroundedFallback(
                    userMessage,
                    userContext,
                    retrievedDocs
            );
        }

        try {

            String systemPrompt = buildSystemPrompt(
                    userContext,
                    retrievedDocs
            );

            // Prepare request for n8n
            Map<String, Object> requestBody = Map.of(
                    "message", userMessage,
                    "systemPrompt", systemPrompt
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity =
                    new HttpEntity<>(requestBody, headers);

            // Send request to n8n webhook
            ResponseEntity<N8nWebhookResponse> response =
                    restTemplate.postForEntity(
                            webhookUrl,
                            entity,
                            N8nWebhookResponse.class
                    );

            if (response.getStatusCode().is2xxSuccessful()
                    && response.getBody() != null
                    && response.getBody().reply() != null
                    && !response.getBody().reply().isBlank()) {

                log.info("Flora response successfully received from n8n.");

                return new LlmGenerationResult(
                        response.getBody().reply().trim(),
                        "claude-sonnet-via-n8n",
                        false
                );
            }

            log.warn("n8n returned an empty or invalid response.");

        } catch (Exception ex) {

            log.error(
                    "Flora n8n request failed: {}",
                    ex.getMessage()
            );
        }

        // Offline fallback
        return generateGroundedFallback(
                userMessage,
                userContext,
                retrievedDocs
        );
    }

    // Flora system prompt
    private String buildSystemPrompt(
            FloraUserContextService.AnonymizedUserCycleContext userContext,
            List<FloraKnowledgeDoc> retrievedDocs
    ) {

        StringBuilder sb = new StringBuilder();

        sb.append(
                "You are Flora, a warm, supportive, empathetic, "
                + "and knowledgeable menstrual-health companion "
                + "inside the SheFlow app.\n"
        );

        sb.append(
                "Your role is to educate, provide comfort, and "
                + "explain menstrual physiology. You are NOT a doctor "
                + "and cannot diagnose medical conditions.\n\n"
        );

        sb.append("GUIDELINES:\n");

        sb.append(
                "1. Tone: Warm, validating, non-judgmental, clear, "
                + "and reassuring without false promises.\n"
        );

        sb.append(
                "2. Language: Mirror the user's language. If they "
                + "write in English, reply in English. If they write "
                + "in Hinglish, reply naturally in warm Hinglish.\n"
        );

        sb.append(
                "3. Medical Safety: Never diagnose a disease. "
                + "Never recommend stopping prescribed medications. "
                + "Never claim calendar predictions guarantee birth control.\n"
        );

        sb.append(
                "4. Distinguish Data Types:\n"
                + "   - Recorded: past logged dates and symptoms.\n"
                + "   - Calculated: current cycle day and cycle length.\n"
                + "   - Estimated: predicted next period date and fertile "
                + "window. Always clarify these are statistical estimations.\n\n"
        );

        // User cycle context
        sb.append("USER CYCLE CONTEXT:\n");

        if (userContext != null) {
            sb.append(userContext.toPromptString()).append("\n");
        } else {
            sb.append("No user cycle context is currently available.\n");
        }

        // Retrieved RAG documents
        sb.append("\n--- APPROVED CLINICAL RAG EVIDENCE ---\n");

        if (retrievedDocs == null || retrievedDocs.isEmpty()) {

            sb.append(
                    "No specific retrieved clinical documents are available. "
                    + "Do not invent research citations or medical evidence. "
                    + "Use cautious general health education where appropriate.\n"
            );

        } else {

            for (FloraKnowledgeDoc doc : retrievedDocs) {

                sb.append("• [")
                        .append(doc.getDocId())
                        .append("] ")
                        .append(doc.getTitle())
                        .append(" (Source: ")
                        .append(doc.getPublisher())
                        .append("):\n");

                sb.append("  ")
                        .append(doc.getContent())
                        .append("\n\n");
            }
        }

        sb.append("--------------------------------------\n\n");

        sb.append(
                "Answer the user concisely, ideally under 120 words. "
                + "Ground your answer in the provided clinical evidence "
                + "and user cycle context. If information is insufficient, "
                + "say so honestly. For severe or urgent symptoms, "
                + "recommend appropriate medical care."
        );

        return sb.toString();
    }

    // Grounded offline fallback engine
    private LlmGenerationResult generateGroundedFallback(
            String userMessage,
            FloraUserContextService.AnonymizedUserCycleContext userContext,
            List<FloraKnowledgeDoc> docs
    ) {

        String lower = userMessage.toLowerCase();

        boolean isHinglish =
                lower.contains("hai")
                || lower.contains("kya")
                || lower.contains("dard")
                || lower.contains("mujhe")
                || lower.contains("mera")
                || lower.contains("pet");

        int cycleDay = userContext != null
                ? userContext.currentCycleDay() : 0;

        String cyclePhase = userContext != null
                ? userContext.cyclePhase() : "unknown";

        StringBuilder reply = new StringBuilder();

        // 1. Cramps / Pain
        if (lower.contains("cramp")
                || lower.contains("pain")
                || lower.contains("ache")
                || lower.contains("dard")) {

            if (isHinglish) {

                reply.append("Aapko cramps ho rahe hain toh lower belly par ")
                        .append("15-20 minute ke liye heating pad lagana ")
                        .append("aur gentle stretching helpful ho sakti hai. ")
                        .append("Agar pain severe, unusual ya persistent hai, ")
                        .append("toh gynecologist se consult karein.");

            } else {

                reply.append("Cramps can occur due to uterine contractions ")
                        .append("and prostaglandins. Applying a heating pad ")
                        .append("for 15-20 minutes and trying gentle stretching ")
                        .append("may help. If the pain is severe, unusual, ")
                        .append("or persistent, please consult your gynecologist.");
            }

            return new LlmGenerationResult(
                    reply.toString(),
                    "flora-fallback-engine",
                    true
            );
        }

        // 2. Cycle Phase / Predictions
        if (lower.contains("phase")
                || lower.contains("predict")
                || lower.contains("period")
                || lower.contains("next")
                || lower.contains("kab")) {

            if (userContext == null) {
                return new LlmGenerationResult(
                        "I don't have enough cycle information to estimate "
                                + "your next period yet. You can log your period "
                                + "dates in SheFlow so I can help.",
                        "flora-fallback-engine",
                        true
                );
            }

            if (isHinglish) {

                reply.append("Aapka estimated cycle phase abhi **")
                        .append(cyclePhase)
                        .append("** hai (Day ")
                        .append(cycleDay)
                        .append("). ");

                reply.append("Aapka agla period approximately **")
                        .append(userContext.predictedNextPeriodDate())
                        .append("** ko expected hai (~")
                        .append(userContext.daysUntilNextPeriod())
                        .append(" din baad). ");

                reply.append(
                        "Dhyan rahe ki yeh statistical estimate hai, "
                        + "guaranteed date nahi."
                );

            } else {

                reply.append("You are currently in your estimated **")
                        .append(cyclePhase)
                        .append("** (Day ")
                        .append(cycleDay)
                        .append("). ");

                reply.append("Your next period is predicted for **")
                        .append(userContext.predictedNextPeriodDate())
                        .append("** (approximately ")
                        .append(userContext.daysUntilNextPeriod())
                        .append(" days away). ");

                reply.append(
                        "This is a statistical estimate based on your "
                        + "logged history, not a guaranteed date."
                );
            }

            return new LlmGenerationResult(
                    reply.toString(),
                    "flora-fallback-engine",
                    true
            );
        }

        // 3. Fertility / Ovulation
        if (lower.contains("ovulat")
                || lower.contains("fertile")
                || lower.contains("pregnant")
                || lower.contains("pregnancy")) {

            if (userContext == null) {

                return new LlmGenerationResult(
                        "I need your logged cycle history to estimate "
                                + "your fertile window. Remember that calendar "
                                + "predictions are not reliable contraception.",
                        "flora-fallback-engine",
                        true
                );
            }

            if (isHinglish) {

                reply.append("Aapki estimated fertile window **")
                        .append(userContext.estimatedFertileWindow())
                        .append("** ke aas-paas hai. ");

                reply.append(
                        "Fertile window generally ovulation se lagbhag "
                        + "5 din pehle aur ovulation ke din tak hoti hai. "
                        + "Calendar predictions contraceptive guarantee nahi hain."
                );

            } else {

                reply.append("Your estimated fertile window spans **")
                        .append(userContext.estimatedFertileWindow())
                        .append("**. ");

                reply.append(
                        "The biological fertile window typically includes "
                        + "the five days leading up to ovulation and ovulation day. "
                        + "Calendar calculations are not reliable contraception."
                );
            }

            return new LlmGenerationResult(
                    reply.toString(),
                    "flora-fallback-engine",
                    true
            );
        }

        // 4. Food / Nutrition / Exercise
        if (lower.contains("food")
                || lower.contains("eat")
                || lower.contains("diet")
                || lower.contains("exercise")
                || lower.contains("workout")
                || lower.contains("khana")) {

            if (isHinglish) {

                reply.append(
                        "Aapki cycle ke dauran balanced nutrition aur "
                        + "hydration important hain. Iron-rich foods jaise "
                        + "spinach aur daal include karein. Gentle movement "
                        + "jaise walking ya light stretching bhi helpful ho sakti hai."
                );

            } else {

                reply.append(
                        "Balanced nutrition and hydration support your "
                        + "overall well-being throughout your cycle. Include "
                        + "iron-rich foods like spinach and lentils, and try "
                        + "gentle movement such as walking or restorative stretching."
                );
            }

            return new LlmGenerationResult(
                    reply.toString(),
                    "flora-fallback-engine",
                    true
            );
        }

        // 5. General RAG fallback
        if (docs != null && !docs.isEmpty()) {

            FloraKnowledgeDoc top = docs.get(0);

            String content = top.getContent() != null
                    ? top.getContent() : "";

            String excerpt = content.substring(
                    0,
                    Math.min(240, content.length())
            );

            if (isHinglish) {

                reply.append("Aapke sawal ke sandarbh mein: ")
                        .append(excerpt)
                        .append("...");

            } else {

                reply.append(excerpt)
                        .append("...");
            }

            return new LlmGenerationResult(
                    reply.toString(),
                    "flora-fallback-engine",
                    true
            );
        }

        // 6. Default response
        String fallback = isHinglish
                ? "Main yahan hoon! Aap apni cycle, periods, symptoms ya "
                  + "menstrual health ke baare mein mujhse kuch bhi pooch sakti hain."
                : "I'm here for you! You can ask me about your menstrual "
                  + "cycle, periods, symptoms, or menstrual health. "
                  + "How can I support you today?";

        return new LlmGenerationResult(
                fallback,
                "flora-default-engine",
                true
        );
    }
}
