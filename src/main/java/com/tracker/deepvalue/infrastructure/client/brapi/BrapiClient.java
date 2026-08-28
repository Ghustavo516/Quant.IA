//package com.tracker.deepvalue.infrastructure.client.brapi;
//
//import com.tracker.deepvalue.infrastructure.client.brapi.config.AuthHeaderInterceptor;
//import com.tracker.deepvalue.infrastructure.client.brapi.config.BrapiErrorDecoder;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//
//@Feigh(
//        name = "brapiClient",
//        url = "https://api.exemplo.com/v1",
//        configuration = {AuthHeaderInterceptor.class, BrapiErrorDecoder.class} // Ativa os dois!
//)
//public class BrapiClient {
//
//    @GetMapping("/quote/{symbol}")
//    AssetPriceVO fetchQuote(@PathVariable("symbol") String symbol);
//}
