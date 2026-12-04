package com.callidentifybd;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PhoneApiService {
    private final String apiKey;
    private final HttpClient client;

    public PhoneApiService() {
        apiKey = System.getenv("ABSTRACT_API_KEY");
        client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    public String lookup(String phone) throws Exception {
        if (!isConfigured()) {
            return "Online API not configured. Add ABSTRACT_API_KEY to enable it.";
        }

        String encodedPhone = URLEncoder.encode(phone, StandardCharsets.UTF_8);
        String encodedKey = URLEncoder.encode(apiKey, StandardCharsets.UTF_8);
        String url = "https://phonevalidation.abstractapi.com/v1/?api_key="
                + encodedKey + "&phone=" + encodedPhone;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            return "Online API request failed (HTTP " + response.statusCode() + ").";
        }

        String json = response.body();
        String valid = findValue(json, "valid");
        String carrier = findValue(json, "carrier");
        String type = findValue(json, "line_type");
        String country = findValue(json, "country_name");
        String location = findValue(json, "location");

        if (valid == null) {
            valid = findValue(json, "is_valid");
        }

        return "API valid: " + (valid == null ? "Not provided" : valid)
                + "\nCarrier: " + safe(carrier)
                + "\nLine type: " + safe(type)
                + "\nCountry: " + safe(country)
                + "\nLocation: " + safe(location)
                + "\nNote: This API validates phone details; it does not provide the caller's personal name.";
    }

    private String findValue(String json, String key) {
        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(key) + "\"\\s*:\\s*(\"([^\"]*)\"|(true|false)|null)",
                Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) return null;
        if (matcher.group(2) != null) return matcher.group(2);
        if (matcher.group(3) != null) return matcher.group(3);
        return null;
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "Not available" : value;
    }
}
