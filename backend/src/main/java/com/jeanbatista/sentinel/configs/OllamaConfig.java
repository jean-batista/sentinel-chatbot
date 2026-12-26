package com.jeanbatista.sentinel.configs;

import com.jeanbatista.sentinel.clients.DynamicOllamaClientHolder;
import com.jeanbatista.sentinel.domain.enums.SystemConfigKey;
import com.jeanbatista.sentinel.services.SystemConfigService;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OllamaConfig {

    private final SystemConfigService systemConfigService;
    private final DynamicOllamaClientHolder ollamaClientHolder;

    public OllamaConfig(SystemConfigService systemConfigService, DynamicOllamaClientHolder ollamaClientHolder) {
        this.systemConfigService = systemConfigService;
        this.ollamaClientHolder = ollamaClientHolder;
    }

    @PostConstruct
    public void init() {
        String initialEndpoint = systemConfigService.getConfigValue(
                SystemConfigKey.OLLAMA_ENDPOINT,
                "http://localhost:11434"
        );
        String initialModel = systemConfigService.getConfigValue(
                SystemConfigKey.ACTIVE_MODEL,
                "llama3.2:3b"
        );

        ollamaClientHolder.updateEndpoint(initialEndpoint);
        ollamaClientHolder.updateActiveModel(initialModel);
    }

}
