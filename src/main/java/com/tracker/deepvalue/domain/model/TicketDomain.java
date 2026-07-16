package com.tracker.deepvalue.domain.model;

import com.tracker.deepvalue.domain.enums.CondicaoEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class TicketDomain {

    private Long id;
    private String nome;

    //todo: verificar se vou continuar com essa lista
//    private List<HistoricoPrecoDomain> historicoPrecoDomains;
}
