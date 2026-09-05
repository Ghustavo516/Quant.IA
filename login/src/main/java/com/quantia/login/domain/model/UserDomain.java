package com.quantia.login.domain.model;

import com.quantia.login.domain.enums.RoleEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserDomain {

    private String userId;
    private String name;
    private String username;
    private String password;
    private String email;
    private Boolean activeUser;
    private RoleEnum roleEnum;

    public UserDomain(String userId, String name, String username, String password, String email,
                      Boolean activeUser, RoleEnum roleEnum) {
        this.userId = userId;
        this.name = name;
        this.username = username;
        this.password = password;
        this.email = email;
        this.activeUser = activeUser;
        this.roleEnum = roleEnum;
    }
}
