package com.jeanbatista.sentinel.unittests.domain.validation;

import com.jeanbatista.sentinel.domain.validation.MaxAge;
import com.jeanbatista.sentinel.domain.validation.MaxAgeValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

class MaxAgeValidatorTest {

    private MaxAgeValidator validator;
    private ConstraintValidatorContext context;

    @BeforeEach
    void setUp() {
        validator = new MaxAgeValidator();
        context = Mockito.mock(ConstraintValidatorContext.class);

        MaxAge maxAgeAnnotation = Mockito.mock(MaxAge.class);
        when(maxAgeAnnotation.value()).thenReturn(100);
        validator.initialize(maxAgeAnnotation);
    }

    @Test
    @DisplayName("Should return true when date is null")
    void shouldReturnTrueWhenDateIsNull() {
        assertTrue(validator.isValid(null, context));
    }

    @Test
    @DisplayName("Should return true when date is future")
    void shouldReturnTrueWhenDateIsFuture() {
        assertTrue(validator.isValid(LocalDate.now().plusDays(1), context));
    }

    @Test
    @DisplayName("Should return true when age is exactly max age")
    void shouldReturnTrueWhenAgeIsExactlyMaxAge() {
        LocalDate birthDate = LocalDate.now().minusYears(100);
        assertTrue(validator.isValid(birthDate, context));
    }

    @Test
    @DisplayName("Should return true when age is less than max age")
    void shouldReturnTrueWhenAgeIsLessThanMaxAge() {
        LocalDate birthDate = LocalDate.now().minusYears(50);
        assertTrue(validator.isValid(birthDate, context));
    }

    @Test
    @DisplayName("Should return false when age is greater than max age")
    void shouldReturnFalseWhenAgeIsGreaterThanMaxAge() {
        LocalDate birthDate = LocalDate.now().minusYears(101);
        assertFalse(validator.isValid(birthDate, context));
    }
}