package com.example.dispatch;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Base64;

@Service
public class BasePicService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    private static final String API_URL =
            "https://basepic.com/api/v1/images";

    public BasePicService(
            RestTemplateBuilder builder,
            ObjectMapper objectMapper) {

        this.restTemplate = builder.build();
        this.objectMapper = objectMapper;
    }

    // Upload JPEG bytes to BasePic
    public String uploadImage(byte[] imageBytes, String filename) {

        try {
            URI uri = UriComponentsBuilder
                    .fromUriString(API_URL)
                    .queryParam("filename", filename)
                    .build()
                    .encode()
                    .toUri();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_JPEG);

            HttpEntity<byte[]> request =
                    new HttpEntity<>(imageBytes, headers);

            ResponseEntity<String> response =
                    restTemplate.exchange(
                            uri,
                            HttpMethod.POST,
                            request,
                            String.class
                    );

            if (!response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null) {
                throw new RuntimeException(
                        "BasePic upload failed: " + response.getStatusCode()
                );
            }

            JsonNode json = objectMapper.readTree(response.getBody());

            String imageUrl = json.path("image_url").asText();

            if (imageUrl == null || imageUrl.isBlank()) {
                throw new RuntimeException(
                        "BasePic did not return image_url: "
                                + response.getBody()
                );
            }

            return imageUrl;

        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to upload image to BasePic", e
            );
        }
    }

    // Use this when your existing map is already Base64
    public String uploadBase64Image(String base64Image) {

        try {
            // Remove data URI prefix if present
            if (base64Image.contains(",")) {
                base64Image = base64Image.substring(
                        base64Image.indexOf(",") + 1
                );
            }

            byte[] imageBytes =
                    Base64.getMimeDecoder().decode(base64Image);

            return uploadImage(imageBytes, "route-map.jpg");

        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to decode and upload map image", e
            );
        }
    }
}