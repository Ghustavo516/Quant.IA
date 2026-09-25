package com.quantia.login.infrastructure.client.dto;

public record UserRequest(
        String name,
        String username,
        String password,
        String email,
        RoleEnumDto roleEnum,
        Boolean activeUser) {
}
