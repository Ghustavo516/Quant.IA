package com.tracker.deepvalue.domain.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class AlertaNotFoundException extends ResponseStatusException {

    private static final String MESSAGE = "Alerta não encontrada";

    public AlertaNotFoundException() {
        super(HttpStatus.NOT_FOUND, MESSAGE);
    }
}
