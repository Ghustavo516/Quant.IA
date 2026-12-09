package com.quantia.infrastructure.database.implementaions;

import com.quantia.application.gateway.CarteiraUsuarioGateway;
import com.quantia.domain.enums.FonteEnum;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoLancamentoVariavelDomain;
import com.quantia.domain.model.AtivoPosicaoVariavelDomain;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.infrastructure.database.entities.AtivoMercadoEntity;
import com.quantia.infrastructure.database.entities.AtivoPosicaoEntity;
import com.quantia.infrastructure.database.entities.CarteiraEntity;
import com.quantia.infrastructure.database.entities.LancamentoVariavelEntity;
import com.quantia.infrastructure.database.mappers.CarteiraEntityMapper;
import com.quantia.infrastructure.database.repository.AtivoMercadoRepository;
import com.quantia.infrastructure.database.repository.AtivoPosicaoRepository;
import com.quantia.infrastructure.database.repository.CarteiraRepository;
import com.quantia.infrastructure.database.repository.LancamentoRendaVariavelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class CarteiraUsuarioGatewayImpl implements CarteiraUsuarioGateway {

    private final CarteiraRepository repository;
    private final AtivoMercadoRepository ativoRepository;
    private final AtivoPosicaoRepository posicaoRepository;
    private final LancamentoRendaVariavelRepository lancamentoRepository;
    private final CarteiraEntityMapper mapper;

    public CarteiraUsuarioGatewayImpl(CarteiraRepository repository, AtivoMercadoRepository ativoRepository,
                                      AtivoPosicaoRepository posicaoRepository,
                                      LancamentoRendaVariavelRepository lancamentoRepository, CarteiraEntityMapper mapper) {
        this.repository = repository;
        this.ativoRepository = ativoRepository;
        this.posicaoRepository = posicaoRepository;
        this.lancamentoRepository = lancamentoRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarteiraDomain> listar(Long usuarioId) {
        return repository.buscarPorUsuario(usuarioId).stream().map(this::paraDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CarteiraDomain> buscar(Long usuarioId, Long carteiraId) {
        return repository.findByIdAndIdUsuario(carteiraId, usuarioId).map(this::paraDomain);
    }

    @Override
    @Transactional
    public CarteiraDomain criar(Long usuarioId, String nome) {
        CarteiraEntity entity = new CarteiraEntity();
        entity.setIdUsuario(usuarioId);
        entity.setNome(nome);
        return paraDomain(repository.save(entity));
    }

    @Override
    @Transactional
    public CarteiraDomain renomear(Long usuarioId, Long carteiraId, String nome) {
        CarteiraEntity carteira = repository.buscarParaAlteracao(carteiraId, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Carteira não encontrada"));
        carteira.setNome(nome);
        return paraDomain(repository.save(carteira));
    }

    @Override
    @Transactional
    public void excluir(Long usuarioId, Long carteiraId) {
        CarteiraEntity carteira = repository.buscarParaAlteracao(carteiraId, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Carteira não encontrada"));

        List<AtivoPosicaoEntity> posicoes = posicaoRepository.findByCarteiraId(carteiraId);
        for (AtivoPosicaoEntity posicao : posicoes) {
            lancamentoRepository.deleteAll(lancamentoRepository.findByPosicaoId(posicao.getId()));
        }
        lancamentoRepository.flush();
        posicaoRepository.deleteAll(posicoes);
        posicaoRepository.flush();
        repository.delete(carteira);
    }

    @Override
    @Transactional
    public void registrarLancamento(Long usuarioId, Long carteiraId, String ticket, TipoOperacaoEnum tipo,
                                    int quantidade, BigDecimal precoUnitario, LocalDateTime data) {

        CarteiraEntity carteira = repository.buscarParaAlteracao(carteiraId, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Carteira não encontrada"));
        AtivoMercadoEntity ativo = ativoRepository.findByCodigoIgnoreCase(ticket)
                .orElseThrow(() -> new ResourceNotFoundException("Ativo não encontrado"));
        AtivoPosicaoEntity posicao = posicaoRepository.findByCarteiraIdAndAtivoMercadoId(carteiraId, ativo.getId())
                .orElse(null);

        if (posicao == null && tipo == TipoOperacaoEnum.SAIDA) {
            throw new BadRequestException("Quantidade de venda maior que a posição");
        }
        if (posicao == null) {
            posicao = new AtivoPosicaoEntity();
            posicao.setCarteira(carteira);
            posicao.setAtivoMercado(ativo);
            posicao = posicaoRepository.save(posicao);

        }
        LocalDateTime dataLancamento = data.truncatedTo(ChronoUnit.MICROS);
        if (tipo == TipoOperacaoEnum.SAIDA) {
            validarSaldoHistorico(posicao.getId(), quantidade, dataLancamento);
        }

        LancamentoVariavelEntity lancamento = new LancamentoVariavelEntity();
        lancamento.setCarteira(carteira);
        lancamento.setPosicao(posicao);
        lancamento.setTipoOperacaoEnum(tipo);
        lancamento.setFonteEnum(FonteEnum.MANUAL);
        lancamento.setQuantidade(BigDecimal.valueOf(quantidade));
        lancamento.setPrecoUnitario(precoUnitario);
        lancamento.setData(dataLancamento);
        lancamentoRepository.save(lancamento);
    }

    private void validarSaldoHistorico(Long posicaoId, int quantidade, LocalDateTime data) {
        BigDecimal saldo = BigDecimal.ZERO;
        BigDecimal venda = BigDecimal.valueOf(quantidade);
        boolean vendaAplicada = false;
        for (LancamentoVariavelEntity existente : lancamentoRepository.findByPosicaoIdOrderByDataAscIdAsc(posicaoId)) {
            if (existente.getData() == null) {
                throw new BadRequestException("Não é possível validar o saldo: há lançamentos sem data");
            }
            // No mesmo instante, os lançamentos já registrados precedem o novo.
            if (!vendaAplicada && existente.getData().isAfter(data)) {
                saldo = saldo.subtract(venda);
                vendaAplicada = true;
                validarSaldoNaoNegativo(saldo);
            }
            saldo = existente.getTipoOperacaoEnum() == TipoOperacaoEnum.ENTRADA
                    ? saldo.add(existente.getQuantidade()) : saldo.subtract(existente.getQuantidade());
            validarSaldoNaoNegativo(saldo);
        }
        if (!vendaAplicada) {
            validarSaldoNaoNegativo(saldo.subtract(venda));
        }
    }

    private void validarSaldoNaoNegativo(BigDecimal saldo) {
        if (saldo.signum() < 0) {
            throw new BadRequestException("Quantidade de venda maior que a posição na data informada ou em data posterior");
        }
    }

    private CarteiraDomain paraDomain(CarteiraEntity entity) {
        CarteiraDomain carteira = mapper.toDomain(entity);
        carteira.setAtivoPosicaoVariavelList(entity.getId() == null ? List.of()
                : posicaoRepository.findByCarteiraId(entity.getId()).stream().map(this::paraPosicao).toList());
        return carteira;
    }

    private AtivoPosicaoVariavelDomain paraPosicao(AtivoPosicaoEntity entity) {
        AtivoPosicaoVariavelDomain posicao = mapper.toDomain(entity);
        posicao.setAtivoLancamentoList(entity.getId() == null ? List.of()
                : lancamentoRepository.findByPosicaoId(entity.getId()).stream()
                .map(lancamento -> paraLancamento(lancamento, posicao)).toList());
        return posicao;
    }

    private AtivoLancamentoVariavelDomain paraLancamento(LancamentoVariavelEntity entity, AtivoPosicaoVariavelDomain posicao) {
        AtivoLancamentoVariavelDomain lancamento = mapper.toDomain(entity);
        lancamento.setAtivoPosicao(posicao);
        return lancamento;
    }
}
