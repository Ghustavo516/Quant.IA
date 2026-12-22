package com.quantia.infrastructure.idempotency;

import com.quantia.application.port.output.OperacoesIdempotentesPort;
import com.quantia.infrastructure.database.entities.OperacaoExecutadaEntity;
import com.quantia.infrastructure.database.repository.OperacaoExecutadaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.function.Supplier;

/**
 * A operação e seu comprovante são confirmados juntos; a geração de texto fica fora da transação.
 */
@Service
public class OperacoesIdempotentes implements OperacoesIdempotentesPort {
    private final OperacaoExecutadaRepository repository;

    private final TransactionTemplate transaction;

    public OperacoesIdempotentes(
            OperacaoExecutadaRepository repository, PlatformTransactionManager manager) {
        this.repository = repository;
        this.transaction = new TransactionTemplate(manager);
    }

    @Override
    public String executar(String chave, Supplier<String> operacao) {
        String atualizacao = ContextoExecucao.atual();
        if (atualizacao == null) {
            return operacao.get();
        }
        String digest = digest(chave);
        return transaction.execute(
                status ->
                        repository
                                .findByAtualizacaoAndChave(atualizacao, digest)
                                .map(OperacaoExecutadaEntity::getResposta)
                                .orElseGet(
                                        () -> {
                                            String resposta = operacao.get();
                                            var registro = new OperacaoExecutadaEntity();
                                            registro.setAtualizacao(atualizacao);
                                            registro.setChave(digest);
                                            registro.setResposta(resposta);
                                            registro.setCriadaEm(LocalDateTime.now());
                                            repository.saveAndFlush(registro);
                                            return resposta;
                                        }));
    }

    public List<String> resultados(String atualizacao) {
        return repository.findByAtualizacaoOrderByIdAsc(atualizacao).stream()
                .map(OperacaoExecutadaEntity::getResposta)
                .toList();
    }

    private String digest(String valor) {
        try {
            return HexFormat.of()
                    .formatHex(
                            MessageDigest.getInstance("SHA-256")
                                    .digest(valor.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
