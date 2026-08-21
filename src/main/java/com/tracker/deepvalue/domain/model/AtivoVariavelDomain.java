package com.tracker.deepvalue.domain.model;

import com.tracker.deepvalue.domain.enums.CategoriaEnum;
import com.tracker.deepvalue.domain.enums.TipoVariavelEnum;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class AtivoVariavelDomain extends AtivoDomain {

    private String codigo;
    private TipoVariavelEnum tipoVariavelEnum;
    private String setor;
    private List<CotacaoDomain> cotacoes;
    private List<EventoCorporativoDomain> eventosCorporativos;
    private List<LancamentoVariavelDomain> lancamentos;
    private List<AlertaDomain> alertas;

    public AtivoVariavelDomain() {
        setCategoriaEnum(CategoriaEnum.VARIAVEL);
    }
}
