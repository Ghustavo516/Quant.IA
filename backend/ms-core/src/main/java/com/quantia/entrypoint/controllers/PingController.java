package com.quantia.entrypoint.controllers;

import com.quantia.generated.api.PingApi;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PingController implements PingApi {

    @Override
    public ResponseEntity<String> ping() {

        return ResponseEntity.ok("ok");
    }
}
