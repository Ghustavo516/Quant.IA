package com.quantia.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UsuarioDomain {

    private Long idUsuario;
    private Long idTelegramUsuario;
    private Long idConversaTelegram;
    private List<CarteiraDomain> carteiras;
    private List<AlertaDomain> alertaDomains;
}
