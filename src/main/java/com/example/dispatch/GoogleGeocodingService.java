package com.example.dispatch;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class GoogleGeocodingService {

    @Value("${google.maps.api.key}")
    private String apiKey;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public GoogleGeocodingService(ObjectMapper objectMapper) {
        this.restClient = RestClient.create();
        this.objectMapper = objectMapper;
    }

    public Coordinates getCoordinates(String address) {

        try {
            var uri = UriComponentsBuilder
                    .fromHttpUrl(
                        "https://maps.googleapis.com/maps/api/geocode/json"
                    )
                    .queryParam("address", address)
                    .queryParam("components", "country:IN")
                    .queryParam("key", apiKey)
                    .build()
                    .encode()
                    .toUri();

            String response = restClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(response);

            String status = root.path("status").asText();

            if (!"OK".equals(status)) {
                throw new RuntimeException(
                    "Google Geocoding failed: " +
                    status + " - " +
                    root.path("error_message").asText()
                );
            }

            JsonNode location = root
                    .path("results")
                    .get(0)
                    .path("geometry")
                    .path("location");

            double latitude = location.path("lat").asDouble();
            double longitude = location.path("lng").asDouble();

            return new Coordinates(latitude, longitude);

        } catch (Exception e) {
            throw new RuntimeException(
                "Unable to find location: " + address, e
            );
        }
    }

    public record Coordinates(
            double latitude,
            double longitude
    ) {}
}
