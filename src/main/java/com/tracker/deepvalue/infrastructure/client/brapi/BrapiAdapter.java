//package com.tracker.deepvalue.infrastructure.client.brapi;
//
//import com.tracker.deepvalue.infrastructure.client.brapi.vo.BrapiResponseVO;
//import org.springframework.stereotype.Component;
//
//import java.math.BigDecimal;
//
//@Component
//public class BrapiAdapter implements GetAssetPricePort {
//
//    private final BrapiClient brapiClient;
//
//    public BrapiAdapter(BrapiClient brapiClient) {
//        this.brapiClient = brapiClient;
//    }
//
//    @Override
//    public BigDecimal getPriceBySymbol(String symbol) {
//        // 1. Chama o Feign Client (os Headers e Token já foram injetados pelo Interceptor!)
//        BrapiResponseVO response = brapiClient.buscarCotacao(symbol);
//
//        // 2. Validação de segurança para não dar NullPointerException
//        if (response != null && response.results() != null && !response.results().isEmpty()) {
//            // Retorna apenas o número puro para a regra de negócio
//            return response.results().get(0).regularMarketPrice();
//        }
//
//        // 3. Se não achou, lança uma exceção (que o seu Use Case vai capturar)
//        throw new IllegalArgumentException("Preço não encontrado para o ativo: " + symbol);
//    }
//}