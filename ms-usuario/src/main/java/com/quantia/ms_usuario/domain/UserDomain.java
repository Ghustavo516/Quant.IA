package com.quantia.ms_usuario.domain;

import com.quantia.ms_usuario.domain.enums.RoleEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserDomain {

    private Long userId;
    private String name;
    private String username;
    private String password;
    private String email;
    private Boolean activeUser;
    private RoleEnum roleEnum;
}
