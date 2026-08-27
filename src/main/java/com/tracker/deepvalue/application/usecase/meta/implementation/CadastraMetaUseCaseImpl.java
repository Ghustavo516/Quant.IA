package com.tracker.deepvalue.application.usecase.meta.implementation;

import com.tracker.deepvalue.application.usecase.meta.CadastraMetaUseCase;
import com.tracker.deepvalue.domain.model.MetaDomain;

public class CadastraMetaUseCaseImpl implements CadastraMetaUseCase {

    private static final String META_DESABILITADA_MESSAGE = "Meta esta desabilitada nesta versao do projeto.";

    @Override
    public MetaDomain cadastraMeta(MetaDomain domain) {
        throw new UnsupportedOperationException(META_DESABILITADA_MESSAGE);
    }
}
