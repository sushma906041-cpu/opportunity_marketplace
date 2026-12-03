package main.java.com.platform.ecom.inventory.dto;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class NotZeroValidator implements ConstraintValidator<NotZero, Integer> {

    @Override
    public boolean isValid(
            Integer value,
            ConstraintValidatorContext context
    ) {
        // Let @NotNull handle null values.
        if (value == null) {
            return true;
        }

        return value != 0;
    }
}

