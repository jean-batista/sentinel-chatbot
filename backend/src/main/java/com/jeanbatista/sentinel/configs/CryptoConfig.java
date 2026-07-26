package com.jeanbatista.sentinel.configs;

import com.jeanbatista.sentinel.security.converters.MessageCryptoConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import jakarta.annotation.PostConstruct;

@Configuration
public class CryptoConfig {

    private static final Logger logger = LoggerFactory.getLogger(CryptoConfig.class);

    @Value("${chat.encryption.secret-key}")
    private String chatEncryptionKey;

    @PostConstruct
    public void init() {
        MessageCryptoConverter.setSecretKey(chatEncryptionKey);
        logger.info("🛡️ Motor de Criptografia AES do Chat inicializado com sucesso.");
    }
}