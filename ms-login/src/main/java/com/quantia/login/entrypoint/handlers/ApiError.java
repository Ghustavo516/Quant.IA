package com.quantia.login.entrypoint.handlers;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApiError {

    private int status;
    private String error;
    private String message;
    private String path;
}
