package com.quantia.domain.model;

import java.time.Instant;
import java.util.List;

public record BrapiDomain(
        List<BrapiAtivoDomain> results,
        Instant requestedAt,
        Long took
) {}
