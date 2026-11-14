package com.quantia.entrypoint.controllers;

import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.enums.TipoVariavelEnum;
import com.quantia.domain.model.AtivoLancamentoVariavel;
import com.quantia.domain.model.AtivoPosicaoVariavel;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.infrastructure.config.security.SecurityUtil;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/v1/minhas-carteiras")
public class CarteiraUsuarioController {

    private final CarteiraUsuarioUseCase useCase;
    private final SecurityUtil securityUtil;

    public CarteiraUsuarioController(CarteiraUsuarioUseCase useCase, SecurityUtil securityUtil) {
        this.useCase = useCase;
        this.securityUtil = securityUtil;
    }

    @GetMapping
    public List<CarteiraResponse> listar() {
        return useCase.listar(usuarioAtual()).stream().map(CarteiraResponse::de).toList();
    }

    @GetMapping("/{id}")
    public CarteiraResponse buscar(@PathVariable Long id) {
        return CarteiraResponse.de(useCase.buscar(usuarioAtual(), id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CarteiraResponse criar(@RequestBody CriarCarteiraRequest request) {
        return CarteiraResponse.de(useCase.criar(usuarioAtual(), request.nome()));
    }

    @PutMapping("/{id}")
    public CarteiraResponse renomear(@PathVariable Long id, @RequestBody CriarCarteiraRequest request) {
        return CarteiraResponse.de(useCase.renomear(usuarioAtual(), id, request.nome()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        useCase.excluir(usuarioAtual(), id);
    }

    @PostMapping("/{id}/lancamentos")
    @ResponseStatus(HttpStatus.CREATED)
    public void registrarLancamento(@PathVariable Long id, @RequestBody LancamentoRequest request) {
        useCase.registrarLancamento(usuarioAtual(), id, request.ticket(), request.tipo(),
                request.quantidade(), request.precoUnitario(), request.data());
    }

    private Long usuarioAtual() {
        Long id = securityUtil.getUserId();
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não identificado");
        }
        return id;
    }

    public record CriarCarteiraRequest(String nome) {
    }

    public record LancamentoRequest(String ticket, TipoOperacaoEnum tipo, Integer quantidade,
                                    BigDecimal precoUnitario, LocalDateTime data) {
    }

    public record CarteiraResponse(Long id, String nome, Date dataCriacao, List<PosicaoResponse> posicoes) {
        static CarteiraResponse de(CarteiraDomain carteira) {
            List<PosicaoResponse> posicoes = carteira.getAtivoPosicaoVariavelList() == null ? List.of()
                    : carteira.getAtivoPosicaoVariavelList().stream().map(PosicaoResponse::de).toList();
            return new CarteiraResponse(carteira.getId(), carteira.getNome(), carteira.getDataCriacao(), posicoes);
        }
    }

    public record PosicaoResponse(Long id, Long ativoId, String ticket, String nome, TipoVariavelEnum tipo,
                                  List<LancamentoResponse> lancamentos) {
        static PosicaoResponse de(AtivoPosicaoVariavel posicao) {
            var ativo = posicao.getAtivoVariavel();
            List<LancamentoResponse> lancamentos = posicao.getAtivoLancamentoList() == null ? List.of()
                    : posicao.getAtivoLancamentoList().stream().map(LancamentoResponse::de).toList();
            return new PosicaoResponse(posicao.getId(), ativo.getId(), ativo.getTicket(), ativo.getNome(),
                    ativo.getTipo(), lancamentos);
        }
    }

    public record LancamentoResponse(Long id, TipoOperacaoEnum tipo, Integer quantidade,
                                     BigDecimal precoUnitario, Date data) {
        static LancamentoResponse de(AtivoLancamentoVariavel lancamento) {
            return new LancamentoResponse(lancamento.getId(), lancamento.getTipoOperacao(),
                    lancamento.getQuantidade(), lancamento.getPrecoUnitario(), lancamento.getData());
        }
    }
}
