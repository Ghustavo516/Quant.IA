package com.quantia.infrastructure.client.brapi.dto;

import java.util.List;

public record BrapiBuscaResponseDto(List<Ativo> stocks) {

    public record Ativo(String stock, String name) {
    }
}
