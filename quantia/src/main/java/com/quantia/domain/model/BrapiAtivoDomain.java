package com.quantia.domain.model;

import java.math.BigDecimal;
import java.time.Instant;

public record BrapiAtivoDomain(
        String symbol,
        String shortName,
        String longName,
        String currency,
        BigDecimal regularMarketPrice,
        BigDecimal regularMarketDayHigh,
        BigDecimal regularMarketDayLow,
        String regularMarketDayRange,
        BigDecimal regularMarketChange,
        BigDecimal regularMarketChangePercent,
        Instant regularMarketTime,
        Long marketCap,
        Long regularMarketVolume,
        BigDecimal regularMarketPreviousClose,
        BigDecimal regularMarketOpen,
        String fiftyTwoWeekRange,
        BigDecimal fiftyTwoWeekLow,
        BigDecimal fiftyTwoWeekHigh,
        BigDecimal priceEarnings,
        BigDecimal earningsPerShare
) {}
