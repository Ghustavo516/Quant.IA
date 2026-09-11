package com.quantia.ms_usuario.domain.model;

import com.quantia.ms_usuario.domain.enums.RoleEnum;

public record UserRequestDomain(
        String name,
        String username,
        String password,
        String email,
        RoleEnum roleEnum,
        Boolean activeUser
) {
}
