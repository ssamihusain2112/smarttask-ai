package com.smarttask.ai;

import com.fasterxml.jackson.databind.*;
import com.smarttask.dto.Dtos.*;
import com.smarttask.entity.Priority;
import com.smarttask.exception.ApiExceptions.AiUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.*;

/**
 * Talks to any OpenAI-compatible "chat completions" API (OpenAI, Groq, OpenRouter, Azure-compatible gateways...).
 * Configure AI_API_KEY, AI_BASE_URL and AI_MODEL on the backend only.
 * Without a key the call fails with a clear 503 message, unless AI_FALLBACK_ENABLED=true, in which case a
 * simple template is returned and labelled source="LOCAL_TEMPLATE" (never presented as real AI output).
 */
@Service
public class AiService {
    private static final Logger log = LoggerFactory.getLogger(AiService.class);
    private static final String FORMAT = """
            Respond with ONLY a JSON object, no markdown, in exactly this shape:
            {"summary": string, "items": [{"dayNumber": integer >= 1, "title": string, "description": string,
            "durationMinutes": integer, "priority": "LOW" | "MEDIUM" | "HIGH"}]}""";

    private final ObjectMapper mapper;
    private final RestClient http;
    private final String apiKey, model;
    private final boolean fallback;

    public AiService(ObjectMapper mapper, @Value("${app.ai.api-key:}") String apiKey,
                     @Value("${app.ai.base-url}") String baseUrl, @Value("${app.ai.model}") String model,
                     @Value("${app.ai.fallback-enabled:false}") boolean fallback) {
        this.mapper = mapper; this.apiKey = apiKey == null ? "" : apiKey.trim(); this.model = model; this.fallback = fallback;
        this.http = RestClient.builder().baseUrl(baseUrl).build();
    }

    public AiPlanRes breakdown(String goal) {
        if (apiKey.isEmpty()) return unavailableOr(() -> templateBreakdown(goal));
        String system = "You are a productivity coach. Break the user's goal into small, actionable tasks. "
                + "Use dayNumber 1 for tasks to start today. Suggest realistic durations and priorities. " + FORMAT;
        return call(system, goal);
    }

    public AiPlanRes studyPlan(StudyPlanAiReq r) {
        if (apiKey.isEmpty()) return unavailableOr(() -> templateStudy(r));
        String system = "You are a study planner. Create a day-by-day plan with one or more items per day, covering every "
                + "day from 1 to the requested number of days, respecting the daily time budget. " + FORMAT;
        String user = "Goal: " + r.goal() + "\nDays: " + r.days() + "\nHours per day: " + r.hoursPerDay()
                + "\nTopics: " + (r.topics() == null ? "(choose sensible topics)" : r.topics())
                + "\nPreferred schedule: " + (r.schedule() == null ? "(none)" : r.schedule());
        return call(system, user);
    }

    private AiPlanRes unavailableOr(java.util.function.Supplier<AiPlanRes> template) {
        if (fallback) return template.get();
        throw new AiUnavailableException("AI is not configured. Set the AI_API_KEY environment variable on the backend "
                + "(see README) and restart, or set AI_FALLBACK_ENABLED=true for an offline template.");
    }

    private AiPlanRes call(String system, String user) {
        try {
            Map<String, Object> body = Map.of("model", model, "temperature", 0.4,
                    "response_format", Map.of("type", "json_object"),
                    "messages", List.of(Map.of("role", "system", "content", system), Map.of("role", "user", "content", user)));
            String raw = http.post().uri("/chat/completions").header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON).body(body).retrieve().body(String.class);
            String content = mapper.readTree(raw).at("/choices/0/message/content").asText("");
            return parse(content);
        } catch (AiUnavailableException e) {
            throw e;
        } catch (Exception e) {
            log.warn("AI provider call failed: {}", e.getClass().getSimpleName()); // never log the key or prompts
            throw new AiUnavailableException("The AI provider request failed or returned an unreadable answer. Please try again.");
        }
    }

    /** Parses and sanitises the model output; package-private so tests can call it. */
    AiPlanRes parse(String content) throws Exception {
        String json = content.trim().replaceAll("^```(?:json)?\\s*|\\s*```$", "");
        JsonNode root = mapper.readTree(json);
        List<AiItem> items = new ArrayList<>();
        for (JsonNode n : root.path("items")) {
            String title = n.path("title").asText("").trim();
            if (title.isEmpty()) continue;
            Priority p;
            try { p = Priority.valueOf(n.path("priority").asText("MEDIUM").toUpperCase()); } catch (Exception e) { p = Priority.MEDIUM; }
            int dur = Math.min(720, Math.max(5, n.path("durationMinutes").asInt(30)));
            items.add(new AiItem(Math.max(1, n.path("dayNumber").asInt(1)), title.length() > 200 ? title.substring(0, 200) : title,
                    n.path("description").asText(""), dur, p));
        }
        if (items.isEmpty()) throw new AiUnavailableException("The AI returned no usable tasks. Please try again.");
        return new AiPlanRes("AI", root.path("summary").asText(""), items);
    }

    private AiPlanRes templateBreakdown(String goal) {
        List<AiItem> items = List.of(
                new AiItem(1, "Define the outcome for: " + trim(goal), "Write down what 'done' looks like.", 20, Priority.HIGH),
                new AiItem(1, "List the main steps", "Break the goal into 3-5 steps.", 30, Priority.HIGH),
                new AiItem(2, "Work on the first step", "Focus on one step without distractions.", 60, Priority.MEDIUM),
                new AiItem(3, "Review progress", "Check what is done and adjust the plan.", 20, Priority.LOW));
        return new AiPlanRes("LOCAL_TEMPLATE", "Offline template - NOT generated by an AI model. Configure AI_API_KEY for real suggestions.", items);
    }

    private AiPlanRes templateStudy(StudyPlanAiReq r) {
        List<String> topics = r.topics() == null || r.topics().isBlank() ? List.of("Core concepts")
                : Arrays.stream(r.topics().split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
        List<AiItem> items = new ArrayList<>();
        int minutes = (int) Math.round(r.hoursPerDay() * 60);
        for (int d = 1; d <= r.days(); d++) {
            String topic = topics.get((d - 1) % topics.size());
            items.add(new AiItem(d, "Study: " + topic, "Learn and practise " + topic + " for goal: " + trim(r.goal()), minutes, Priority.MEDIUM));
        }
        return new AiPlanRes("LOCAL_TEMPLATE", "Offline template - NOT generated by an AI model. Configure AI_API_KEY for real suggestions.", items);
    }

    private static String trim(String s) { return s.length() > 80 ? s.substring(0, 80) + "..." : s; }
}
