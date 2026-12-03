package ua.fitness.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Cross-field validation constraint ensuring that a membership pass end date is strictly after its start date.
 */
@Documented
@Constraint(validatedBy = PassDatesValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPassDates {
    String message() default "Дата завершення абонемента має бути пізніше дати початку";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}