package com.quantia.infrastructure.client.brapi.vo;

import java.math.BigDecimal;

public record BrapiQuoteVO(
        String symbol,
        BigDecimal regularMarketPrice
) {}