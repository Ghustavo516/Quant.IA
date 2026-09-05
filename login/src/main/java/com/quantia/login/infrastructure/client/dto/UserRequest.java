package com.quantia.login.infrastructure.client.dto;

public record UserRequest(
        String username,
        String name,
        String password,
        String email,
        RoleEnumDto roleEnum,
        Boolean activeUser) {
}
