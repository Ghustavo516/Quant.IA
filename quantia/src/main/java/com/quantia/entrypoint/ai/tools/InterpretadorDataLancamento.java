package com.quantia.entrypoint.ai.tools;

import com.quantia.domain.exception.BadRequestException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public final class InterpretadorDataLancamento {

    private static final DateTimeFormatter DATA_BRASIL =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private InterpretadorDataLancamento() {}

    public static LocalDateTime interpretar(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String data = valor.strip();
        return switch (data.toLowerCase(java.util.Locale.ROOT)) {
            case "hoje" -> LocalDateTime.now();
            case "ontem" -> LocalDate.now().minusDays(1).atStartOfDay();
            case "anteontem" -> LocalDate.now().minusDays(2).atStartOfDay();
            default -> interpretarAbsoluta(data);
        };
    }

    private static LocalDateTime interpretarAbsoluta(String data) {
        for (DateTimeFormatter formato :
                new DateTimeFormatter[] {DATA_BRASIL, DateTimeFormatter.ISO_LOCAL_DATE}) {
            try {
                return LocalDate.parse(data, formato).atStartOfDay();
            } catch (DateTimeParseException ignored) {
            }
        }
        try {
            return OffsetDateTime.parse(data)
                    .atZoneSameInstant(ZoneId.systemDefault())
                    .toLocalDateTime();
        } catch (DateTimeParseException ignored) {
            try {
                return LocalDateTime.parse(data);
            } catch (DateTimeParseException exception) {
                throw new BadRequestException(
                        "Qual foi a data da operação? Informe dia/mês/ano ou uma data ISO.");
            }
        }
    }
}
