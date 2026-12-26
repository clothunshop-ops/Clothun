
package com.example.dispatch;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.UriUtils;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

@Service
public class GoogleRouteMapService {

    @Value("${google.maps.api.key}")
    private String apiKey;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final GoogleGeocodingService geocodingService;

    public GoogleRouteMapService(
            ObjectMapper objectMapper,
            GoogleGeocodingService geocodingService) {

        this.restClient = RestClient.create();
        this.objectMapper = objectMapper;
        this.geocodingService = geocodingService;
    }

    public double getRouteDistanceKm(String origin, String destination) {

    System.out.println("========== ROUTE DEBUG ==========");
    System.out.println("ORIGIN      : " + origin);
    System.out.println("DESTINATION : " + destination);

    String url = "https://routes.googleapis.com/directions/v2:computeRoutes";

    Map<String, Object> request = new HashMap<>();

    request.put("origin", Map.of("address", origin));
    request.put("destination", Map.of("address", destination));
    request.put("travelMode", "DRIVE");
    request.put("routingPreference", "TRAFFIC_UNAWARE");
    request.put("units", "METRIC");

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.set("X-Goog-Api-Key", apiKey);
    headers.set("X-Goog-FieldMask", "routes.distanceMeters");

    HttpEntity<Map<String, Object>> entity =
            new HttpEntity<>(request, headers);

    RestTemplate restTemplate = new RestTemplate();

    ResponseEntity<Map> response = restTemplate.exchange(
            url,
            HttpMethod.POST,
            entity,
            Map.class
    );

    Map body = response.getBody();

    List<Map> routes = (List<Map>) body.get("routes");

    if (routes == null || routes.isEmpty()) {
        throw new RuntimeException("No driving route found");
    }

    Number meters = (Number) routes.get(0).get("distanceMeters");

    double km = meters.doubleValue() / 1000.0;

    System.out.println("DISTANCE METERS: " + meters);
    System.out.println("DISTANCE KM: " + km);
    System.out.println("=================================");

    return Math.round((meters.doubleValue() / 1000.0) * 100.0) / 100.0;
}

    public String generateRouteMap(String from, String to) {

        System.out.println("***** : "+ from);
        System.out.println("***** : "+ to);
        

        try {
            // 1. Get start coordinates
            var start = geocodingService.getCoordinates(from);

            // 2. Get destination coordinates
            var end = geocodingService.getCoordinates(to);

            // 3. Prepare Routes API request

            Map<String, Object> origin = Map.of(
                "location", Map.of(
                    "latLng", Map.of(
                        "latitude", start.latitude(),
                        "longitude", start.longitude()
                    )
                )
            );

            Map<String, Object> destination = Map.of(
                "location", Map.of(
                    "latLng", Map.of(
                        "latitude", end.latitude(),
                        "longitude", end.longitude()
                    )
                )
            );

            Map<String, Object> request = Map.of(
                "origin", origin,
                "destination", destination,
                "travelMode", "DRIVE",
                "routingPreference", "TRAFFIC_UNAWARE",
                "polylineQuality", "OVERVIEW",
                "languageCode", "en-IN",
                "units", "METRIC"
            );

            // 4. Call Routes API

            String response = restClient.post()
                .uri("https://routes.googleapis.com/directions/v2:computeRoutes")
                .header("X-Goog-Api-Key", apiKey)
                .header(
                    "X-Goog-FieldMask",
                    "routes.polyline.encodedPolyline,routes.distanceMeters,routes.duration"
                )
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(String.class);

            JsonNode root = objectMapper.readTree(response);

            JsonNode routes = root.path("routes");

            if (!routes.isArray() || routes.isEmpty()) {
                throw new RuntimeException("No route found");
            }

            String polyline = routes.get(0)
                .path("polyline")
                .path("encodedPolyline")
                .asText();

            if (polyline.isBlank()) {
                throw new RuntimeException("Route polyline is empty");
            }

            // 5. Create route path

           String path =
    "weight:6|color:0x1769FFFF|enc:" + polyline;

            // 6. Create S and E markers

   String startMarker =
        "size:mid|color:0x22A06B|label:S|" +
        start.latitude() + "," + start.longitude();

String endMarker =
        "size:mid|color:0xE5484D|label:E|" +
        end.latitude() + "," + end.longitude();
        System.out.println("END MARKER: " + endMarker);

            // 7. Generate static map URL

           // 7. Generate Static Maps URL safely

String baseUrl =
        "https://maps.googleapis.com/maps/api/staticmap";

String staticMapUrl = baseUrl
        + "?size=640x640"
        + "&scale=2"
        + "&maptype=roadmap"
        + "&language=en"
        + "&region=IN"
        + "&path=" + UriUtils.encodeQueryParam(path, StandardCharsets.UTF_8)
        + "&markers=" + UriUtils.encodeQueryParam(startMarker, StandardCharsets.UTF_8)
        + "&markers=" + UriUtils.encodeQueryParam(endMarker, StandardCharsets.UTF_8)
        + "&key=" + UriUtils.encodeQueryParam(apiKey, StandardCharsets.UTF_8);





if (staticMapUrl.length() > 16000) {
    throw new RuntimeException(
            "Static Maps URL is too long: " + staticMapUrl.length()
    );
}

URI uri = URI.create(staticMapUrl);

            // 8. Download map image

            byte[] image = restClient.get()
                .uri(uri)
                .retrieve()
                .body(byte[].class);

            if (image == null || image.length == 0) {
                throw new RuntimeException("Map image is empty");
            }


            // 9. Convert to Base64 for Thymeleaf

            return "data:image/png;base64," +
                Base64.getEncoder().encodeToString(image);

        } catch (Exception e) {
            throw new RuntimeException(
                "Route map generation failed: " + e.getMessage(), e
            );
        }
    }
}
