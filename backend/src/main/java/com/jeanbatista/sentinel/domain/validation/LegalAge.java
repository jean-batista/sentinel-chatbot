package com.jeanbatista.sentinel.domain.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = LegalAgeValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface LegalAge {
    String message() default "O usuário deve ter no mínimo 18 anos de idade para se registrar";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}