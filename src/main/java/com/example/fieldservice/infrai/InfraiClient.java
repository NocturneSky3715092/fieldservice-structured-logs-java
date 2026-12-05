package com.example.fieldservice.infrai;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.example.fieldservice.config.ServiceConfig;

public final class InfraiClient {
    private final ServiceConfig config;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public InfraiClient(ServiceConfig config) { this.config = config; }

    public String post(String path, String json, String idempotencyKey) throws IOException, InterruptedException {
        return request("POST", path, json, idempotencyKey);
    }

    public String get(String path) throws IOException, InterruptedException {
        return request("GET", path, null, null);
    }

    private String request(String method, String path, String json, String idempotencyKey)
            throws IOException, InterruptedException {
        int attempt = 0;
        while (true) {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(config.baseUrl() + path))
                    .timeout(Duration.ofSeconds(30))
                    .header("Authorization", "Bearer " + config.apiKey())
                    .header("Content-Type", "application/json");
            if (idempotencyKey != null) builder.header("Idempotency-Key", idempotencyKey);
            builder.method(method, json == null ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(json));
            HttpResponse<String> response = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            String body = response.body();
            if (!envelopeOk(body)) throw new IllegalStateException("Infrai rejected the request: " + errorText(body));
            if (response.statusCode() == 429 && attempt < 4) {
                long delay = retryAfter(response) > 0 ? retryAfter(response) : 250L * (1L << attempt);
                Thread.sleep(delay);
                attempt++;
                continue;
            }
            if (response.statusCode() >= 500) throw new IOException("Infrai transport status " + response.statusCode());
            return body;
        }
    }

    private static boolean envelopeOk(String body) {
        Matcher m = Pattern.compile("\\\"ok\\\"\\s*:\\s*(true|false)").matcher(body);
        return m.find() && "true".equals(m.group(1));
    }

    private static String errorText(String body) {
        Matcher m = Pattern.compile("\\\"error\\\"\\s*:\\s*(\\{.*?\\}|null)").matcher(body);
        return m.find() ? m.group(1) : body;
    }

    private static long retryAfter(HttpResponse<String> response) {
        try { return Long.parseLong(response.headers().firstValue("Retry-After").orElse("0")) * 1000L; }
        catch (NumberFormatException ignored) { return 0; }
    }
}
