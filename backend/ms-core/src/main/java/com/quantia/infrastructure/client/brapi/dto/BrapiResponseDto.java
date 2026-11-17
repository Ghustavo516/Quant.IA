package com.quantia.infrastructure.client.brapi.dto;

import java.time.Instant;
import java.util.List;

public record BrapiResponseDto(
        List<BrapiAtivoDto> results,
        Instant requestedAt,
        Long took
) {}
