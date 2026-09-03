package com.quantia.infrastructure.client.brapi.vo;

import java.util.List;

public record BrapiResponseVO(
        List<BrapiQuoteVO> results
) {}
