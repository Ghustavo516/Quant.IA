package com.quantia.application.port.output;

import java.util.function.Supplier;

public interface OperacoesIdempotentesPort {

    String executar(String chave, Supplier<String> operacao);
}
