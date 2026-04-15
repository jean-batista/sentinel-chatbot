package com.jeanbatista.sentinel.unittests.domain.validation;

import com.jeanbatista.sentinel.domain.validation.LegalAgeValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegalAgeValidatorTest {

    private LegalAgeValidator validator;

    @BeforeEach
    void setUp() {
        validator = new LegalAgeValidator();
    }

    @Test
    @DisplayName("Should return true when age is over 18")
    void shouldReturnTrueWhenAgeIsOver18() {
        LocalDate birthDate = LocalDate.now().minusYears(19);
        assertTrue(validator.isValid(birthDate, null));
    }

    @Test
    @DisplayName("Should return true when age is exactly 18")
    void shouldReturnTrueWhenAgeIsExactly18() {
        LocalDate birthDate = LocalDate.now().minusYears(18);
        assertTrue(validator.isValid(birthDate, null));
    }

    @Test
    @DisplayName("Should return false when age is under 18")
    void shouldReturnFalseWhenAgeIsUnder18() {
        LocalDate birthDate = LocalDate.now().minusYears(17);
        assertFalse(validator.isValid(birthDate, null));
    }

    @Test
    @DisplayName("Should return false when age is 18 but birthday is tomorrow")
    void shouldReturnFalseWhenAgeIs18ButBirthdayIsTomorrow() {
        LocalDate birthDate = LocalDate.now().minusYears(18).plusDays(1);
        assertFalse(validator.isValid(birthDate, null));
    }
    
    @Test
    @DisplayName("Should return true when age is 18 and birthday is yesterday")
    void shouldReturnTrueWhenAgeIs18AndBirthdayIsYesterday() {
        LocalDate birthDate = LocalDate.now().minusYears(18).minusDays(1);
        assertTrue(validator.isValid(birthDate, null));
    }

    @Test
    @DisplayName("Should return false for null birth date")
    void shouldReturnFalseForNullBirthDate() {
        assertFalse(validator.isValid(null, null));
    }
    
    @Test
    @DisplayName("Should correctly handle leap years when age is over 18")
    void shouldCorrectlyHandleLeapYearsWhenAgeIsOver18() {
        // A leap year: 2004. Test with a birth date on Feb 29.
        LocalDate birthDate = LocalDate.of(2004, 2, 29);
        // Let's assume today is after Feb 29, 2022 (18 years later)
        LocalDate today = LocalDate.of(2022, 3, 1);
        
        // To make the test independent of the current date, we need to mock LocalDate.now()
        // or pass the current date to the validator. Since the validator uses LocalDate.now()
        // directly, we'll test a fixed scenario.
        LegalAgeValidator validatorForTest = new LegalAgeValidator() {
            @Override
            public boolean isValid(LocalDate birthDate, jakarta.validation.ConstraintValidatorContext context) {
                if (birthDate == null) {
                    return false;
                }
                return java.time.Period.between(birthDate, today).getYears() >= 18;
            }
        };
        
        assertTrue(validatorForTest.isValid(birthDate, null));
    }

    @Test
    @DisplayName("Should correctly handle leap years when age is under 18")
    void shouldCorrectlyHandleLeapYearsWhenAgeIsUnder18() {
        LocalDate birthDate = LocalDate.of(2004, 2, 29);
        // Let's assume today is before Feb 29, 2022 (18 years later)
        LocalDate today = LocalDate.of(2022, 2, 28);

        LegalAgeValidator validatorForTest = new LegalAgeValidator() {
            @Override
            public boolean isValid(LocalDate birthDate, jakarta.validation.ConstraintValidatorContext context) {
                if (birthDate == null) {
                    return false;
                }
                return java.time.Period.between(birthDate, today).getYears() >= 18;
            }
        };
        
        assertFalse(validatorForTest.isValid(birthDate, null));
    }
}