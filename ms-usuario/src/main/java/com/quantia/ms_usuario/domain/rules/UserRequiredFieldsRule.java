package com.quantia.ms_usuario.domain.rules;

import com.quantia.ms_usuario.domain.model.UserRequestDomain;

public final class UserRequiredFieldsRule {

    private UserRequiredFieldsRule() {
    }

    public static void checkRequiredFields(UserRequestDomain user) {
        if (isBlank(user.name())) {
            throw new IllegalArgumentException("Name is required");
        }
        if (isBlank(user.username())) {
            throw new IllegalArgumentException("Username is required");
        }
        if (isBlank(user.email())) {
            throw new IllegalArgumentException("Email is required");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
