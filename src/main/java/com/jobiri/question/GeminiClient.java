package com.jobiri.question;

import com.jobiri.common.HelperService;
import java.net.http.HttpClient;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.databind.JsonNode;

/** Sends one request to Google Gemini and returns its JSON text. The key stays on the server. */
@Slf4j
@Component
public class GeminiClient {

    private static final Duration CONNECT_LIMIT = Duration.ofSeconds(10);
    private static final Duration ANSWER_LIMIT = Duration.ofSeconds(30);
    /** No new try starts after this. Busy models often recover within seconds, so the list is tried twice. */
    private static final Duration TOTAL_LIMIT = Duration.ofSeconds(45);
    private static final int ROUNDS = 2;

    private final GeminiProperties properties;
    private final HelperService helper;
    private final RestClient restClient;

    public GeminiClient(GeminiProperties properties, HelperService helper) {
        this.properties = properties;
        this.helper = helper;
        JdkClientHttpRequestFactory requests = new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(CONNECT_LIMIT).build());
        requests.setReadTimeout(ANSWER_LIMIT);
        this.restClient = RestClient.builder().baseUrl(properties.url()).requestFactory(requests).build();
    }

    public void checkReady() {
        if (properties.apiKey().isBlank()) {
            throw helper.unavailable("Add GEMINI_API_KEY to the .env file and restart the backend, so the AI can write questions.");
        }
    }

    /** Moves to the next model when one is busy, gone, or out of free requests. */
    public String ask(String instructions, String input) {
        checkReady();
        Map<String, Object> body = Map.of(
                "systemInstruction", Map.of("parts", List.of(Map.of("text", instructions))),
                "contents", List.of(Map.of("role", "user", "parts", List.of(Map.of("text", input)))),
                "generationConfig", Map.of("responseMimeType", MediaType.APPLICATION_JSON_VALUE, "thinkingConfig", Map.of("thinkingLevel", "LOW")));
        Instant deadline = Instant.now().plus(TOTAL_LIMIT);
        List<String> tries = Collections.nCopies(ROUNDS, properties.models()).stream().flatMap(List::stream).toList();
        for (String model : tries) {
            if (Instant.now().isAfter(deadline)) {
                break;
            }
            try {
                JsonNode reply = restClient.post().uri("/v1beta/models/{model}:generateContent", model)
                        .header("x-goog-api-key", properties.apiKey()).contentType(MediaType.APPLICATION_JSON).body(body)
                        .retrieve().body(JsonNode.class);
                String text = textOf(reply);
                if (!text.isBlank()) {
                    return text;
                }
                log.warn("{} sent an empty answer", model);
            } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden error) {
                throw wrongKey(error);
            } catch (HttpClientErrorException.BadRequest error) {
                if (error.getResponseBodyAsString().contains("API key")) {
                    throw wrongKey(error);
                }
                log.warn("{} refused the request: {}", model, error.getStatusText());
            } catch (RestClientException error) {
                log.warn("{} did not answer: {}", model, error.getMessage());
            }
        }
        throw helper.unavailable("The AI is busy or its free limit is used up. Wait a minute, then try again.");
    }

    private RuntimeException wrongKey(HttpClientErrorException error) {
        log.warn("Gemini refused the key: {}", error.getStatusCode());
        return helper.unavailable("Google did not accept GEMINI_API_KEY. Check it in the .env file, then restart the backend.");
    }

    private String textOf(JsonNode reply) {
        return reply == null ? "" : StreamSupport.stream(reply.path("candidates").path(0).path("content").path("parts").spliterator(), false)
                .map(part -> part.path("text").asString("")).collect(Collectors.joining());
    }
}
