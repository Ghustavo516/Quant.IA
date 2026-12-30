package com.quantia.infrastructure.client.brapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BrapiAtivoDto(
        String symbol,
        BigDecimal regularMarketPrice,
        Instant regularMarketTime
) { }
