package com.quantia.login.domain.model;

import com.quantia.login.domain.enums.RoleEnum;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
public class LoginDomain {

    private String userId;
    private String username;
    private String password;
    private RoleEnum roleEnum;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public LoginDomain() {}

    public LoginDomain(String userId, String username, String password, RoleEnum roleEnum) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.roleEnum = roleEnum;
    }

    public LoginDomain(String userId, String username, String password, RoleEnum roleEnum,
                       OffsetDateTime createdAt, OffsetDateTime updatedAt) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.roleEnum = roleEnum;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
