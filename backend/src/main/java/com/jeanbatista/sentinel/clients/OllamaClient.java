package com.jeanbatista.sentinel.clients;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Component
public class OllamaClient {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public OllamaClient() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public List<String> listAvailableModels(String baseUrl) {
        String endpoint = baseUrl.replaceAll("/+$", "") + "/api/tags";

        try {
            String response = restTemplate.getForObject(endpoint, String.class);
            if (response == null || response.isBlank()) {
                return List.of();
            }

            JsonNode modelsNode = objectMapper.readTree(response).path("models");
            if (!modelsNode.isArray()) {
                return List.of();
            }

            List<String> modelNames = new ArrayList<>();
            for (JsonNode model : modelsNode) {
                String name = model.path("name").asText("");
                if (!name.isBlank()) {
                    modelNames.add(name);
                }
            }
            return modelNames;
        } catch (Exception e) {
            return List.of();
        }
    }
}