package com.tracker.deepvalue.domain.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class CarteiraNotFoundException extends ResponseStatusException {

    private static final String MESSAGE = "Carteira não encontrada";

    public CarteiraNotFoundException() {

        super(HttpStatus.NOT_FOUND, MESSAGE);
    }
}
