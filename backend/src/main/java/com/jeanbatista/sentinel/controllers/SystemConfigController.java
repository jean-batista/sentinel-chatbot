package com.jeanbatista.sentinel.controllers;

import com.jeanbatista.sentinel.controllers.docs.SystemConfigControllerDocs;
import com.jeanbatista.sentinel.domain.enums.SystemConfigKey;
import com.jeanbatista.sentinel.domain.model.SystemConfig;
import com.jeanbatista.sentinel.dto.request.UpdateConfigRequestDto;
import com.jeanbatista.sentinel.dto.response.PublicConfigResponseDto;
import com.jeanbatista.sentinel.services.SystemConfigService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/configs")
@Tag(name = "Configurações do Sistema", description = "Endpoints para gerenciamento de configurações internas do sistema")
public class SystemConfigController implements SystemConfigControllerDocs {

    @Autowired
    private SystemConfigService systemConfigService;

    @GetMapping
    @Override
    public ResponseEntity<List<SystemConfig>> getAllConfigs() {
        return ResponseEntity.ok(systemConfigService.findAll());
    }

    @GetMapping("/{key}")
    @Override
    public ResponseEntity<String> getConfigValue(@PathVariable SystemConfigKey key) {
        return ResponseEntity.ok(systemConfigService.getConfigValue(key, null));
    }

    @PutMapping("/{key}")
    @Override
    public ResponseEntity<Void> updateConfigValue(
            @PathVariable SystemConfigKey key,
            @RequestBody UpdateConfigRequestDto newValue) {
        systemConfigService.updateValue(key, newValue);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/public")
    public ResponseEntity<PublicConfigResponseDto> getPublicConfigs() {
        String activeModel = systemConfigService.getConfigValue(
                SystemConfigKey.ACTIVE_MODEL,
                "llama3.2:3b"
        );
        String broadcastMessage = systemConfigService.getConfigValue(
                SystemConfigKey.SYSTEM_BROADCAST_MSG,
                ""
        );
        return ResponseEntity.ok(new PublicConfigResponseDto(activeModel, broadcastMessage));
    }

}