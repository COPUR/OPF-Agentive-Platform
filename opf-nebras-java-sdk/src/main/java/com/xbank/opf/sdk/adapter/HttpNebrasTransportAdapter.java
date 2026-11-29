package com.xbank.opf.sdk.adapter;

import com.xbank.opf.sdk.port.NebrasResponse;
import com.xbank.opf.sdk.port.NebrasTransportPort;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * JDK {@link HttpClient}-backed implementation of {@link NebrasTransportPort}
 * for calling live Nebras / Open Finance gateway endpoints.
 */
public class HttpNebrasTransportAdapter implements NebrasTransportPort {

    private static final Pattern INTENT_ID_PATTERN = Pattern.compile("\"intentId\"\\s*:\\s*\"([^\"]+)\"");

    private final String baseUrl;
    private final HttpClient httpClient;

    public HttpNebrasTransportAdapter(String baseUrl) {
        this(baseUrl, HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build());
    }

    public HttpNebrasTransportAdapter(String baseUrl, HttpClient httpClient) {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException("baseUrl must not be blank");
        }
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient must not be null");
    }

    @Override
    public NebrasResponse send(String httpMethod, String endpointPath, String jsonPayload, Map<String, String> headers) {
        String normalizedPath = endpointPath.startsWith("/") ? endpointPath : "/" + endpointPath;
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + normalizedPath))
                .timeout(Duration.ofSeconds(15))
                .method(httpMethod, HttpRequest.BodyPublishers.ofString(jsonPayload == null ? "" : jsonPayload));

        if (headers != null) {
            headers.forEach(builder::header);
        }

        try {
            HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            String body = response.body() == null ? "" : response.body();
            String intentId = extractIntentId(body);
            return new NebrasResponse(response.statusCode(), intentId, body);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while calling Nebras endpoint " + normalizedPath, ex);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to call Nebras endpoint " + normalizedPath + ": " + ex.getMessage(), ex);
        }
    }

    private String extractIntentId(String body) {
        Matcher matcher = INTENT_ID_PATTERN.matcher(body);
        return matcher.find() ? matcher.group(1) : null;
    }
}
