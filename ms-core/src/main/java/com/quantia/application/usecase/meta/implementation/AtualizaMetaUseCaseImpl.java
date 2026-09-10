package com.quantia.application.usecase.meta.implementation;

import com.quantia.application.usecase.meta.AtualizaMetaUseCase;
import com.quantia.domain.model.MetaDomain;

public class AtualizaMetaUseCaseImpl implements AtualizaMetaUseCase {

    private static final String META_DESABILITADA_MESSAGE = "Meta esta desabilitada nesta versao do projeto.";

    @Override
    public MetaDomain atualizaMeta(MetaDomain domain) {
        throw new UnsupportedOperationException(META_DESABILITADA_MESSAGE);
    }
}
