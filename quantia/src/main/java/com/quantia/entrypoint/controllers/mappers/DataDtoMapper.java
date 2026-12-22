package com.quantia.entrypoint.controllers.mappers;

import com.quantia.domain.exception.BadRequestException;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public interface DataDtoMapper {
    default LocalDateTime toData(String data) {
        if (data == null) {
            return null;
        }
        try {
            return LocalDateTime.parse(data);
        } catch (DateTimeParseException exception) {
            throw new BadRequestException("Data e hora inválidas");
        }
    }
}
