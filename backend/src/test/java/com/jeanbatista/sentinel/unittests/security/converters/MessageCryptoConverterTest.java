package com.jeanbatista.sentinel.unittests.security.converters;

import com.jeanbatista.sentinel.security.converters.MessageCryptoConverter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MessageCryptoConverterTest {

    private MessageCryptoConverter converter;

    @BeforeEach
    void setUp() {
        converter = new MessageCryptoConverter();
        MessageCryptoConverter.setSecretKey("super-secret-key");
    }

    @Test
    @DisplayName("Should encrypt and decrypt successfully")
    void shouldEncryptAndDecryptSuccessfully() {
        String originalText = "This is a super secret message!";
        String encryptedText = converter.convertToDatabaseColumn(originalText);
        String decryptedText = converter.convertToEntityAttribute(encryptedText);

        assertNotNull(encryptedText);
        assertNotEquals(originalText, encryptedText);
        assertTrue(encryptedText.matches("^[A-Za-z0-9+/=]+$"));
        assertEquals(originalText, decryptedText);
    }

    @Test
    @DisplayName("Should return null converting to database column when plain text is null")
    void shouldReturnNullConvertingToDatabaseColumnWhenPlainTextIsNull() {
        String encryptedText = converter.convertToDatabaseColumn(null);

        assertNull(encryptedText);
    }

    @Test
    @DisplayName("Should return null converting to entity attribute when encrypted text is null")
    void shouldReturnNullConvertingToEntityAttributeWhenEncryptedTextIsNull() {
        String plainText = converter.convertToEntityAttribute(null);

        assertNull(plainText);
    }

    @Test
    @DisplayName("Should throw Exception when secret key is null")
    void shouldThrowExceptionWhenSecretKeyIsNull() {
        MessageCryptoConverter.setSecretKey(null);

        Exception exception = assertThrows(
                RuntimeException.class,
                () -> converter.convertToDatabaseColumn("Plain Text Test")
        );

        assertEquals("Erro interno de encriptação", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw Exception when secret key is empty")
    void shouldThrowExceptionWhenSecretKeyIsEmpty() {
        MessageCryptoConverter.setSecretKey("");

        Exception exception = assertThrows(
                RuntimeException.class,
                () -> converter.convertToDatabaseColumn("Plain Text")
        );

        assertEquals("Erro interno de encriptação", exception.getMessage());
    }

    @Test
    @DisplayName("Should return original string if decryption fails")
    void shouldReturnOriginalStringIfDecryptionFails() {
        String legacyUnencryptedText = "Old message on plain text format!";
        String result = converter.convertToEntityAttribute(legacyUnencryptedText);

        assertEquals(legacyUnencryptedText, result);
    }
}