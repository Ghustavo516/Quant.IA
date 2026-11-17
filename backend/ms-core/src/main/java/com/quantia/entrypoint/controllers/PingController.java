package com.quantia.entrypoint.controllers;

import com.quantia.application.port.output.BrapiPort;
import com.quantia.generated.api.PingApi;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PingController implements PingApi {

    private final BrapiPort port;

    public PingController(BrapiPort port) {
        this.port = port;
    }

    @Override
    public ResponseEntity<String> ping() {

        port.consultaByAtivo("PETR4");
        return ResponseEntity.ok("ok");
    }
}
