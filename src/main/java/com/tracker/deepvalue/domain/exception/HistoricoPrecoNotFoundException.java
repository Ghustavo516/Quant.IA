package com.tracker.deepvalue.domain.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class HistoricoPrecoNotFoundException extends ResponseStatusException {

    private static final String MESSAGE = "Histórico de preço não encontrado";

    public HistoricoPrecoNotFoundException() {
        super(HttpStatus.NOT_FOUND, MESSAGE);
    }
}
