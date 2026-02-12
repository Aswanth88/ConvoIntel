package com.convointel.service;

import com.convointel.dto.DTOs.*;
import dev.langchain4j.model.chat.ChatLanguageModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class AIAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(AIAnalysisService.class);
    private final ChatLanguageModel chatModel;

    public AIAnalysisService(ChatLanguageModel chatModel) {
        this.chatModel = chatModel;
    }

    @Cacheable(value = "sentimentCache", key = "#text.hashCode()")
    public SentimentResultDTO analyzeSentiment(String text) {
        try {
            String prompt = """
                Analyze the sentiment of the following customer message.
                Respond with EXACTLY this format (no other text):
                SENTIMENT: [POSITIVE|NEGATIVE|NEUTRAL]
                SCORE: [number between -1.0 and 1.0]
                EXPLANATION: [brief one-line explanation]
                
                Message: "%s"
                """.formatted(text);

            String response = chatModel.generate(prompt);
            return parseSentimentResponse(response);
        } catch (Exception e) {
            log.error("Sentiment analysis failed for text: {}", text, e);
            return fallbackSentiment(text);
        }
    }

    @Cacheable(value = "intentCache", key = "#text.hashCode()")
    public IntentResultDTO classifyIntent(String text) {
        try {
            String prompt = """
                Classify the intent of this customer message.
                Choose from: INQUIRY, COMPLAINT, FEEDBACK, SUPPORT_REQUEST, PURCHASE_INTENT, CANCELLATION, GENERAL
                
                Respond with EXACTLY this format (no other text):
                INTENT: [intent]
                CONFIDENCE: [number between 0.0 and 1.0]
                EXPLANATION: [brief one-line explanation]
                
                Message: "%s"
                """.formatted(text);

            String response = chatModel.generate(prompt);
            return parseIntentResponse(response);
        } catch (Exception e) {
            log.error("Intent classification failed for text: {}", text, e);
            return IntentResultDTO.builder()
                    .intent("GENERAL")
                    .confidence(0.5)
                    .explanation("Classification unavailable")
                    .build();
        }
    }

    @Cacheable(value = "conversationSummary", key = "#conversationText.hashCode()")
    public String summarizeConversation(String conversationText) {
        try {
            String prompt = """
                Summarize the following customer conversation in 2-3 sentences.
                Focus on: the customer's issue, key points discussed, and outcome.
                
                Conversation:
                %s
                """.formatted(conversationText);

            return chatModel.generate(prompt);
        } catch (Exception e) {
            log.error("Summarization failed", e);
            return "Summary unavailable.";
        }
    }

    @Async
    public CompletableFuture<SentimentResultDTO> analyzeSentimentAsync(String text) {
        return CompletableFuture.completedFuture(analyzeSentiment(text));
    }

    @Async
    public CompletableFuture<IntentResultDTO> classifyIntentAsync(String text) {
        return CompletableFuture.completedFuture(classifyIntent(text));
    }

    private SentimentResultDTO parseSentimentResponse(String response) {
        try {
            String sentiment = "NEUTRAL";
            double score = 0.0;
            String explanation = "";

            for (String line : response.split("\n")) {
                line = line.trim();
                if (line.startsWith("SENTIMENT:")) {
                    sentiment = line.substring("SENTIMENT:".length()).trim().toUpperCase();
                    if (!sentiment.equals("POSITIVE") && !sentiment.equals("NEGATIVE") && !sentiment.equals("NEUTRAL")) {
                        sentiment = "NEUTRAL";
                    }
                } else if (line.startsWith("SCORE:")) {
                    try {
                        score = Double.parseDouble(line.substring("SCORE:".length()).trim());
                        score = Math.max(-1.0, Math.min(1.0, score));
                    } catch (NumberFormatException e) {
                        score = 0.0;
                    }
                } else if (line.startsWith("EXPLANATION:")) {
                    explanation = line.substring("EXPLANATION:".length()).trim();
                }
            }

            return SentimentResultDTO.builder()
                    .sentiment(sentiment)
                    .score(score)
                    .explanation(explanation)
                    .build();
        } catch (Exception e) {
            return SentimentResultDTO.builder()
                    .sentiment("NEUTRAL")
                    .score(0.0)
                    .explanation("Parse error")
                    .build();
        }
    }

    private IntentResultDTO parseIntentResponse(String response) {
        try {
            String intent = "GENERAL";
            double confidence = 0.5;
            String explanation = "";

            for (String line : response.split("\n")) {
                line = line.trim();
                if (line.startsWith("INTENT:")) {
                    intent = line.substring("INTENT:".length()).trim().toUpperCase();
                } else if (line.startsWith("CONFIDENCE:")) {
                    try {
                        confidence = Double.parseDouble(line.substring("CONFIDENCE:".length()).trim());
                        confidence = Math.max(0.0, Math.min(1.0, confidence));
                    } catch (NumberFormatException e) {
                        confidence = 0.5;
                    }
                } else if (line.startsWith("EXPLANATION:")) {
                    explanation = line.substring("EXPLANATION:".length()).trim();
                }
            }

            return IntentResultDTO.builder()
                    .intent(intent)
                    .confidence(confidence)
                    .explanation(explanation)
                    .build();
        } catch (Exception e) {
            return IntentResultDTO.builder()
                    .intent("GENERAL")
                    .confidence(0.5)
                    .explanation("Parse error")
                    .build();
        }
    }

    private SentimentResultDTO fallbackSentiment(String text) {
        String lower = text.toLowerCase();
        if (lower.matches(".*(great|awesome|love|excellent|amazing|thank|happy|perfect|wonderful).*")) {
            return SentimentResultDTO.builder().sentiment("POSITIVE").score(0.7).explanation("Keyword match").build();
        } else if (lower.matches(".*(bad|terrible|awful|hate|worst|angry|frustrated|disappointing|horrible).*")) {
            return SentimentResultDTO.builder().sentiment("NEGATIVE").score(-0.7).explanation("Keyword match").build();
        }
        return SentimentResultDTO.builder().sentiment("NEUTRAL").score(0.0).explanation("Fallback analysis").build();
    }
}
