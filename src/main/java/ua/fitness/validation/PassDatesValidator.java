package ua.fitness.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ua.fitness.model.MembershipPass;

/**
 * Validates that {@link MembershipPass#getEndDate()} is strictly after {@link MembershipPass#getStartDate()}.
 */
public class PassDatesValidator implements ConstraintValidator<ValidPassDates, MembershipPass> {

    @Override
    public boolean isValid(MembershipPass pass, ConstraintValidatorContext context) {
        if (pass == null || pass.getStartDate() == null || pass.getEndDate() == null) {
            return true;
        }
        return pass.getEndDate().isAfter(pass.getStartDate());
    }
}