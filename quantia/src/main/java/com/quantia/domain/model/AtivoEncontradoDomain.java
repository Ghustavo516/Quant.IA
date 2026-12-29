package com.quantia.domain.model;

public record AtivoEncontradoDomain(String ticket, String nome, String bolsa, String setor, String fonte, String tipo) {

    public AtivoEncontradoDomain(String ticket, String nome, String bolsa, String setor, String fonte) {
        this(ticket, nome, bolsa, setor, fonte, null);
    }

    public AtivoEncontradoDomain(String ticket, String nome) {
        this(ticket, nome, "B3", null, "BRAPI", null);
    }
}
