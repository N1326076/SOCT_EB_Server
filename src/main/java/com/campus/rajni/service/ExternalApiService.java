package com.campus.rajni.service;

import com.campus.rajni.model.GeoPoint;
import com.campus.rajni.util.PropertiesLoader;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Server-side external API (cwk part B-e)
 *   - Skiddle: public event search
 *   - OSM Nominatim: venue address -> lat/lng
 */
public class ExternalApiService {

    private final OkHttpClient http = new OkHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public GeoPoint geocodeAddress(String address) throws IOException {
        String baseUrl = PropertiesLoader.getProperty("nominatim.base-url");
        String userAgent = PropertiesLoader.getProperty("nominatim.user-agent");
        String encoded = URLEncoder.encode(address, StandardCharsets.UTF_8);
        String url = baseUrl + "/search?q=" + encoded + "&format=json&limit=1";

        Request request = new Request.Builder()
                .url(url)
                .header("User-Agent", userAgent)
                .get()
                .build();

        try (Response response = http.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) return null;
            JsonNode root = mapper.readTree(response.body().string());
            if (!root.isArray() || root.isEmpty()) return null;
            JsonNode first = root.get(0);
            return new GeoPoint(first.path("lat").asDouble(), first.path("lon").asDouble());
        }
    }

    // Skiddle search results
    public String searchSkiddleEvents(String keyword) throws IOException {
        String apiKey = PropertiesLoader.getProperty("skiddle.api-key");
        String baseUrl = PropertiesLoader.getProperty("skiddle.base-url");
        String encoded = URLEncoder.encode(keyword == null ? "" : keyword, StandardCharsets.UTF_8);
        String url = baseUrl + "/events/search/?api_key=" + apiKey + "&keyword=" + encoded;

        Request request = new Request.Builder().url(url).get().build();
        try (Response response = http.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                return "{\"error\":\"Skiddle request failed\"}";
            }
            return response.body().string();
        }
    }
}
