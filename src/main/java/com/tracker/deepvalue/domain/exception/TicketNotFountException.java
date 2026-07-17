package com.tracker.deepvalue.domain.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class TicketNotFountException extends ResponseStatusException {

    private static final String MESSAGE = "Ticket não encontrado";

    public TicketNotFountException() {
        super(HttpStatus.NOT_FOUND, MESSAGE);
    }
}
