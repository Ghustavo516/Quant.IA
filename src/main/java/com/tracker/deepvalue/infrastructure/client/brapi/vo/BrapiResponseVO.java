package com.tracker.deepvalue.infrastructure.client.brapi.vo;

import java.util.List;

public record BrapiResponseVO(
        List<BrapiQuoteVO> results
) {}
