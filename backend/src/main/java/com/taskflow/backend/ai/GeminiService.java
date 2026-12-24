package com.taskflow.backend.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class GeminiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiService.class);

    private static final String INSTRUCTIONS = """
            Tu aides à organiser un projet. À partir de l'objectif donné,
            propose entre 4 et 8 tâches concrètes, dans l'ordre où il faut les faire.
            Chaque tâche est une phrase courte, en français, qui commence par un verbe,
            sans numéro et sans mise en forme.
            """;

    private final RestClient client;
    private final JsonMapper mapper;
    private final String apiKey;
    private final String model;

    public GeminiService(JsonMapper mapper,
                         @Value("${taskflow.gemini.api-key}") String apiKey,
                         @Value("${taskflow.gemini.model}") String model) {
        // Si Gemini est trop lent, on arrête d'attendre
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5_000);
        factory.setReadTimeout(30_000);

        this.client = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com")
                .requestFactory(factory)
                .build();
        this.mapper = mapper;
        this.apiKey = apiKey;
        this.model = model;
    }

    public List<String> suggestTasks(String goal) {
        if (apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "La clé Gemini n'est pas configurée");
        }

        // La lettre envoyée à Gemini
        Map<String, Object> body = Map.of(
                "systemInstruction", Map.of("parts", List.of(Map.of("text", INSTRUCTIONS))),
                "contents", List.of(Map.of("role", "user", "parts", List.of(Map.of("text", goal)))),
                // On exige une liste de textes, rien d'autre
                "generationConfig", Map.of(
                        "responseMimeType", "application/json",
                        "responseSchema", Map.of(
                                "type", "ARRAY",
                                "items", Map.of("type", "STRING"))));

        try {
            GeminiResponse response = client.post()
                    .uri("/v1beta/models/{model}:generateContent", model)
                    .header("x-goog-api-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(GeminiResponse.class);

            String[] titles = mapper.readValue(textOf(response), String[].class);
            return Arrays.stream(titles)
                    .map(String::trim)
                    .filter(title -> !title.isEmpty())
                    .map(title -> title.length() > 150 ? title.substring(0, 150) : title)
                    .limit(8)
                    .toList();
        } catch (RestClientResponseException e) {
            log.warn("Gemini a répondu {} : {}", e.getStatusCode(), e.getResponseBodyAsString());
            String message = e.getStatusCode().value() == 429
                    ? "L'IA est très demandée, réessaie dans une minute"
                    : "L'IA n'a pas pu répondre";
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, message);
        } catch (RuntimeException e) {
            log.warn("Réponse de Gemini inutilisable", e);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "L'IA n'a pas pu répondre");
        }
    }

    private String textOf(GeminiResponse response) {
        return response.candidates().get(0).content().parts().stream()
                .map(Part::text)
                .filter(Objects::nonNull)
                .collect(Collectors.joining());
    }

    // La forme de la réponse de Gemini : des boîtes dans des boîtes
    record GeminiResponse(List<Candidate> candidates) { }
    record Candidate(Content content) { }
    record Content(List<Part> parts) { }
    record Part(String text) { }
}