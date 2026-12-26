package com.jeanbatista.sentinel.clients;

import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class DynamicOllamaClientHolder {

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);
    private static final Duration READ_TIMEOUT = Duration.ZERO ;

    private final AtomicReference<OllamaChatModel> chatModelRef = new AtomicReference<>();
    private final AtomicReference<String> currentBaseUrl = new AtomicReference<>();
    private final AtomicReference<String> currentActiveModel = new AtomicReference<>("llama3.2:3b");

    public void updateEndpoint(String baseUrl) {
        String normalizedUrl = normalizeUrl(baseUrl);

        if (normalizedUrl.equals(currentBaseUrl.get()) && chatModelRef.get() != null) {
            return;
        }

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(CONNECT_TIMEOUT);
        requestFactory.setReadTimeout(READ_TIMEOUT);

        RestClient.Builder restClientBuilder = RestClient.builder()
                .requestFactory(requestFactory);

        OllamaApi ollamaApi = OllamaApi.builder()
                .baseUrl(normalizedUrl)
                .restClientBuilder(restClientBuilder)
                .build();

        OllamaChatModel newChatModel = OllamaChatModel.builder()
                .ollamaApi(ollamaApi)
                .build();

        chatModelRef.set(newChatModel);
        currentBaseUrl.set(normalizedUrl);
    }

    public void updateActiveModel(String model) {
        if (model != null && !model.isBlank()) {
            currentActiveModel.set(model.trim());
        }
    }

    public OllamaChatModel getChatModel() {
        return chatModelRef.get();
    }

    public String getActiveModel() {
        return currentActiveModel.get();
    }

    private String normalizeUrl(String url) {
        if (url == null || url.isBlank()) {
            return "http://localhost:11434";
        }
        return url.trim().replaceAll("/+$", "");
    }
}