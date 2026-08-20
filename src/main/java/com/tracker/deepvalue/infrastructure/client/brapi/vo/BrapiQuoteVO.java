package com.tracker.deepvalue.infrastructure.client.brapi.vo;

public record BrapiQuoteVO(
        String symbol,
        BigDecimal regularMarketPrice
) {}