package com.quantia.infrastructure.client.brapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BrapiResponseDto(List<BrapiAtivoDto> results) {
}
