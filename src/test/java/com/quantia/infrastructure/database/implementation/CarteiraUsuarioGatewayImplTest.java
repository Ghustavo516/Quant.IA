package com.quantia.infrastructure.database.implementation;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.enums.TipoVariavelEnum;
import com.quantia.infrastructure.database.entities.AtivoMercadoEntity;
import com.quantia.infrastructure.database.entities.AtivoPosicaoEntity;
import com.quantia.infrastructure.database.entities.CarteiraEntity;
import com.quantia.infrastructure.database.entities.LancamentoVariavelEntity;
import com.quantia.infrastructure.database.mappers.AtivoEntityMapperImpl;
import com.quantia.infrastructure.database.mappers.CarteiraEntityMapper;
import com.quantia.infrastructure.database.mappers.CarteiraEntityMapperImpl;
import com.quantia.infrastructure.database.mappers.DataEntityMapper;
import com.quantia.infrastructure.database.repository.AtivoMercadoRepository;
import com.quantia.infrastructure.database.repository.AtivoPosicaoRepository;
import com.quantia.infrastructure.database.repository.CarteiraRepository;
import com.quantia.infrastructure.database.repository.LancamentoRendaVariavelRepository;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

class CarteiraUsuarioGatewayImplTest {

    private final CarteiraRepository repository = mock(CarteiraRepository.class);

    private final AtivoMercadoRepository ativoRepository = mock(AtivoMercadoRepository.class);

    private final AtivoPosicaoRepository posicaoRepository = mock(AtivoPosicaoRepository.class);

    private final LancamentoRendaVariavelRepository lancamentoRepository =
            mock(LancamentoRendaVariavelRepository.class);

    private final CarteiraUsuarioGatewayImpl gateway = new CarteiraUsuarioGatewayImpl(
        repository,
        ativoRepository,
        posicaoRepository,
        lancamentoRepository,
        carteiraMapper());

    private static CarteiraEntityMapper carteiraMapper() {
        return new CarteiraEntityMapperImpl(new AtivoEntityMapperImpl(), new DataEntityMapper());
    }

    @Test
    void consultaCarteiraPeloIdEDonoEMapeiaPosicao() {
        AtivoMercadoEntity ativo = new AtivoMercadoEntity();
        ativo.setId(5L);
        ativo.setCodigo("PETR4");
        ativo.setNome("Petrobras");
        ativo.setTipoVariavelEnum(TipoVariavelEnum.ACAO);
        LancamentoVariavelEntity lancamento = new LancamentoVariavelEntity();
        lancamento.setQuantidade(new BigDecimal("10"));
        lancamento.setTipoOperacaoEnum(TipoOperacaoEnum.ENTRADA);
        AtivoPosicaoEntity posicao = new AtivoPosicaoEntity();
        posicao.setId(7L);
        lancamento.setPosicao(posicao);
        posicao.setAtivoMercado(ativo);
        posicao.setLancamentos(List.of(lancamento));
        CarteiraEntity carteira = new CarteiraEntity();
        carteira.setId(9L);
        carteira.setPosicoes(List.of(posicao));
        when(repository.findByIdAndIdUsuario(9L, 1L)).thenReturn(Optional.of(carteira));
        when(posicaoRepository.findByCarteiraId(9L)).thenReturn(List.of(posicao));
        when(lancamentoRepository.findByPosicaoIdInOrderByDataAscIdAsc(List.of(7L))).thenReturn(List.of(lancamento));

        var resultado = gateway.buscar(1L, 9L).orElseThrow();

        assertEquals("PETR4", resultado.getAtivoPosicaoVariavelList().getFirst().getAtivoVariavel().getTicket());

        var quantidade =
                resultado.getAtivoPosicaoVariavelList().getFirst().getAtivoLancamentoList().getFirst().getQuantidade();

        assertEquals(10, quantidade);
        verify(repository).findByIdAndIdUsuario(9L, 1L);
        assertTrue(gateway.buscar(2L, 9L).isEmpty());
    }

    @Test
    void criaCarteiraComDonoInformadoPeloServidor() {
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        gateway.criar(4L, "Principal");
        verify(repository)
                .save(argThat(entity -> entity.getIdUsuario().equals(4L) && entity.getNome().equals("Principal")));
    }
}
