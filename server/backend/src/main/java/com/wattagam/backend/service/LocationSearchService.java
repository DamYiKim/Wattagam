package com.wattagam.backend.service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wattagam.backend.dto.LocationResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LocationSearchService {

    @Value("${kakao.rest-api-key}")
    private String kakaoApiKey;

    private static final String KAKAO_URL = "https://dapi.kakao.com/v2/local/search/keyword.json?query=";

    public LocationResponse search(String keyword) {
        try {
            String encoded = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(KAKAO_URL + encoded))
                    .header("Authorization", "KakaoAK " + kakaoApiKey)
                    .GET()
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());

            ObjectMapper mapper = new ObjectMapper();
            JsonNode json = mapper.readTree(response.body());
            JsonNode doc = json.get("documents").get(0);  // 첫 번째 결과

            return new LocationResponse(
                    doc.get("place_name").asText(),
                    doc.get("y").asDouble(),   // latitude
                    doc.get("x").asDouble()    // longitude
            );

        } catch (IOException | InterruptedException | NullPointerException e) {
            throw new RuntimeException("Failed to search location", e);
        }
    }
}