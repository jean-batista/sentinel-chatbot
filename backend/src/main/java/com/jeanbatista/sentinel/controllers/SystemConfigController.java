package com.jeanbatista.sentinel.controllers;

import com.jeanbatista.sentinel.domain.enums.SystemConfigKey;
import com.jeanbatista.sentinel.domain.model.SystemConfig;
import com.jeanbatista.sentinel.services.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/configs")
public class SystemConfigController {

    @Autowired
    private SystemConfigService systemConfigService;

    @GetMapping
    public ResponseEntity<List<SystemConfig>> getAllConfigs() {
        return ResponseEntity.ok(systemConfigService.findAll());
    }

    @GetMapping("/{key}")
    public ResponseEntity<String> getConfigValue(@PathVariable SystemConfigKey key) {
        return ResponseEntity.ok(systemConfigService.getConfigValue(key, null));
    }

    @PutMapping("/{key}")
    public ResponseEntity<Void> updateConfigValue(
            @PathVariable SystemConfigKey key,
            @RequestBody String newValue) {
        systemConfigService.updateValue(key, newValue);
        return ResponseEntity.noContent().build();
    }

}