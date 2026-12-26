package com.jeanbatista.sentinel.services;

import com.jeanbatista.sentinel.clients.DynamicOllamaClientHolder;
import com.jeanbatista.sentinel.clients.OllamaClient;
import com.jeanbatista.sentinel.domain.enums.SystemConfigKey;
import com.jeanbatista.sentinel.domain.model.SystemConfig;
import com.jeanbatista.sentinel.domain.repositories.SystemConfigRepository;
import com.jeanbatista.sentinel.dto.request.UpdateConfigRequestDto;
import com.jeanbatista.sentinel.dto.response.PublicConfigResponseDto;
import com.jeanbatista.sentinel.exceptions.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SystemConfigService {

    @Autowired
    private SystemConfigRepository repository;

    @Autowired
    private OllamaClient ollamaClient;

    @Autowired
    private DynamicOllamaClientHolder ollamaClientHolder;

    @Transactional(readOnly = true)
    public String getConfigValue(SystemConfigKey key, String defaultValue) {
        return repository.findByConfigKey(key)
                .map(SystemConfig::getConfigValue)
                .orElseGet(() -> defaultValue);
    }

    public Integer getInteger(SystemConfigKey key, Integer defaultValue) {
        String val = getConfigValue(key, null);
        if (val == null) return defaultValue;
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public Boolean getBoolean(SystemConfigKey key, Boolean defaultValue) {
        String val = getConfigValue(key, null);
        if (val == null) return defaultValue;
        return Boolean.parseBoolean(val);
    }

    @Transactional
    public void updateValue(SystemConfigKey key, UpdateConfigRequestDto updateConfigRequestDto) {
        SystemConfig config = repository.findByConfigKey(key)
                .orElseThrow(() -> new ResourceNotFoundException("Configuration not found for the key: " + key));

        String newValue = updateConfigRequestDto.value();
        config.setConfigValue(newValue);
        repository.save(config);

        if (key == SystemConfigKey.OLLAMA_ENDPOINT) {
            ollamaClientHolder.updateEndpoint(newValue);
        }

        if (key == SystemConfigKey.ACTIVE_MODEL) {
            ollamaClientHolder.updateActiveModel(newValue);
        }
    }

    public PublicConfigResponseDto getPublicConfigs() {
        String activeModel = getConfigValue(
                SystemConfigKey.ACTIVE_MODEL,
                "llama3.2:3b"
        );
        String broadcastMessage = getConfigValue(
                SystemConfigKey.SYSTEM_BROADCAST_MSG,
                ""
        );
        return new PublicConfigResponseDto(activeModel, broadcastMessage);
    }

    @Transactional(readOnly = true)
    public List<SystemConfig> findAll() {
        return repository.findAll();
    }

    public List<String> getAvailableOllamaModels() {
        String endpoint = getConfigValue(
                SystemConfigKey.OLLAMA_ENDPOINT,
                "http://localhost:11434"
        );
        return ollamaClient.listAvailableModels(endpoint);
    }

}