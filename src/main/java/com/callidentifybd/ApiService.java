
package com.callidentifybd;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.*;

public class ApiService {

    public static String validate(String phone) throws Exception {

        String key = System.getenv("ABSTRACT_API_KEY");

        // If API key is not configured, return empty text
        if (key == null || key.isBlank()) {
            return "";
        }

        String url =
            "https://phonevalidation.abstractapi.com/v1/?api_key="
            + URLEncoder.encode(key, StandardCharsets.UTF_8)
            + "&phone="
            + URLEncoder.encode(phone, StandardCharsets.UTF_8);

        HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

        HttpRequest req = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .timeout(Duration.ofSeconds(20))
            .GET()
            .build();

        HttpResponse<String> res = client.send(
            req,
            HttpResponse.BodyHandlers.ofString()
        );

        if (res.statusCode() != 200) {
            return "";
        }

        String json = res.body();

        return "ONLINE PHONE VALIDATION\n\n"
            + "Validity: " + get(json, "valid")
            + "\nCountry: " + get(json, "country")
            + "\nCarrier: " + get(json, "carrier")
            + "\nLine type: " + get(json, "type")
            + "\n\nNote: Validation does not reveal the owner's identity or confirm spam status.";
    }

    private static String get(String json, String key) {

        Matcher m = Pattern.compile(
            "\"" + key + "\"\\s*:\\s*(?:\"([^\"]*)\"|(true|false|null))"
        ).matcher(json);

        return m.find()
            ? (m.group(1) == null ? m.group(2) : m.group(1))
            : "Not available";
    }
}
