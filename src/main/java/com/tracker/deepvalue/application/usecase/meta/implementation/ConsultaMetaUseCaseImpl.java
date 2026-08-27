package com.tracker.deepvalue.application.usecase.meta.implementation;

import com.tracker.deepvalue.application.usecase.meta.ConsultaMetaUseCase;
import com.tracker.deepvalue.domain.model.MetaDomain;

public class ConsultaMetaUseCaseImpl implements ConsultaMetaUseCase {

    private static final String META_DESABILITADA_MESSAGE = "Meta esta desabilitada nesta versao do projeto.";

    @Override
    public MetaDomain consultaMeta(Long id) {
        throw new UnsupportedOperationException(META_DESABILITADA_MESSAGE);
    }
}
