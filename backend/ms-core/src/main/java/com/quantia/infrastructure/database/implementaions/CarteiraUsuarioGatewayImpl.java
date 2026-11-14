package com.quantia.infrastructure.database.implementaions;

import com.quantia.application.gateway.CarteiraUsuarioGateway;
import com.quantia.domain.enums.FonteEnum;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoLancamentoVariavel;
import com.quantia.domain.model.AtivoPosicaoVariavel;
import com.quantia.domain.model.AtivoVariavel;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.infrastructure.database.entities.AtivoMercadoEntity;
import com.quantia.infrastructure.database.entities.AtivoPosicaoEntity;
import com.quantia.infrastructure.database.entities.CarteiraEntity;
import com.quantia.infrastructure.database.entities.LancamentoVariavelEntity;
import com.quantia.infrastructure.database.repository.AtivoMercadoRepository;
import com.quantia.infrastructure.database.repository.AtivoPosicaoRepository;
import com.quantia.infrastructure.database.repository.CarteiraRepository;
import com.quantia.infrastructure.database.repository.LancamentoRendaVariavelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class CarteiraUsuarioGatewayImpl implements CarteiraUsuarioGateway {

    private final CarteiraRepository repository;
    private final AtivoMercadoRepository ativoRepository;
    private final AtivoPosicaoRepository posicaoRepository;
    private final LancamentoRendaVariavelRepository lancamentoRepository;

    public CarteiraUsuarioGatewayImpl(CarteiraRepository repository, AtivoMercadoRepository ativoRepository,
                                      AtivoPosicaoRepository posicaoRepository,
                                      LancamentoRendaVariavelRepository lancamentoRepository) {
        this.repository = repository;
        this.ativoRepository = ativoRepository;
        this.posicaoRepository = posicaoRepository;
        this.lancamentoRepository = lancamentoRepository;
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
        if (tipo == TipoOperacaoEnum.SAIDA) {
            BigDecimal saldo = lancamentoRepository.findByPosicaoId(posicao.getId()).stream()
                    .map(lancamento -> lancamento.getTipoOperacaoEnum() == TipoOperacaoEnum.ENTRADA
                            ? lancamento.getQuantidade() : lancamento.getQuantidade().negate())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (saldo.compareTo(BigDecimal.valueOf(quantidade)) < 0) {
                throw new BadRequestException("Quantidade de venda maior que a posição");
            }
        }
        LancamentoVariavelEntity lancamento = new LancamentoVariavelEntity();
        lancamento.setCarteira(carteira);
        lancamento.setPosicao(posicao);
        lancamento.setTipoOperacaoEnum(tipo);
        lancamento.setFonteEnum(FonteEnum.MANUAL);
        lancamento.setQuantidade(BigDecimal.valueOf(quantidade));
        lancamento.setPrecoUnitario(precoUnitario);
        lancamento.setData(data);
        lancamentoRepository.save(lancamento);
    }

    private CarteiraDomain paraDomain(CarteiraEntity entity) {
        CarteiraDomain carteira = new CarteiraDomain();
        carteira.setId(entity.getId());
        carteira.setNome(entity.getNome());
        if (entity.getDataCriacao() != null) {
            carteira.setDataCriacao(Date.from(entity.getDataCriacao().atZone(ZoneId.systemDefault()).toInstant()));
        }
        carteira.setAtivoPosicaoVariavelList(entity.getId() == null ? List.of()
                : posicaoRepository.findByCarteiraId(entity.getId()).stream().map(this::paraPosicao).toList());
        return carteira;
    }

    private AtivoPosicaoVariavel paraPosicao(AtivoPosicaoEntity entity) {
        AtivoMercadoEntity mercado = entity.getAtivoMercado();
        AtivoVariavel ativo = new AtivoVariavel();
        ativo.setId(mercado.getId());
        ativo.setTicket(mercado.getCodigo());
        ativo.setNome(mercado.getNome());
        ativo.setTipo(mercado.getTipoVariavelEnum());
        AtivoPosicaoVariavel posicao = new AtivoPosicaoVariavel();
        posicao.setId(entity.getId());
        posicao.setAtivoVariavel(ativo);
        posicao.setAtivoLancamentoList(entity.getId() == null ? List.of()
                : lancamentoRepository.findByPosicaoId(entity.getId()).stream()
                .map(lancamento -> paraLancamento(lancamento, posicao)).toList());
        return posicao;
    }

    private AtivoLancamentoVariavel paraLancamento(LancamentoVariavelEntity entity, AtivoPosicaoVariavel posicao) {
        AtivoLancamentoVariavel lancamento = new AtivoLancamentoVariavel();
        lancamento.setId(entity.getId());
        lancamento.setAtivoPosicao(posicao);
        lancamento.setTipoOperacao(entity.getTipoOperacaoEnum());
        lancamento.setPrecoUnitario(entity.getPrecoUnitario());
        if (entity.getQuantidade() != null) {
            lancamento.setQuantidade(entity.getQuantidade().intValueExact());
        }
        if (entity.getData() != null) {
            lancamento.setData(Date.from(entity.getData().atZone(ZoneId.systemDefault()).toInstant()));
        }
        return lancamento;
    }
}
