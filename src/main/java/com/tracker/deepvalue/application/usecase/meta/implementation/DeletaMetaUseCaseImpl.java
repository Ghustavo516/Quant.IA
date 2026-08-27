package com.tracker.deepvalue.application.usecase.meta.implementation;

import com.tracker.deepvalue.application.usecase.meta.DeletaMetaUseCase;

public class DeletaMetaUseCaseImpl implements DeletaMetaUseCase {

    private static final String META_DESABILITADA_MESSAGE = "Meta esta desabilitada nesta versao do projeto.";

    @Override
    public void deletaMeta(Long id) {
        throw new UnsupportedOperationException(META_DESABILITADA_MESSAGE);
    }
}
