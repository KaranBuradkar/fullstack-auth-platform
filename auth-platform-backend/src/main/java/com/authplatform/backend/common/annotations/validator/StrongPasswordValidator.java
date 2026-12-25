package com.authplatform.backend.common.annotations.validator;

import com.authplatform.backend.common.annotations.StrongPassword;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class StrongPasswordValidator
        implements ConstraintValidator<StrongPassword, String> {

    private static final String PASSWORD_PATTERN =
            "^(?=.*[a-z])" +
            "(?=.*[A-Z])" +
            "(?=.*\\d)" +
            "(?=.*[@$!%*?&#^()_+\\-=])" +
            ".{8,}$";

    @Override
    public boolean isValid(
            String password,
            ConstraintValidatorContext context) {

        // Let @NotBlank handle null and blank values.
        if (password == null || password.isBlank()) {
            return true;
        }

        return password.matches(PASSWORD_PATTERN);
    }
}