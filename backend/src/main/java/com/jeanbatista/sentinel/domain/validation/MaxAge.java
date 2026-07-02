package com.jeanbatista.sentinel.domain.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = MaxAgeValidator.class)
@Documented
public @interface MaxAge {
    String message() default "A idade não pode ser superior a {value} anos";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    int value();
}