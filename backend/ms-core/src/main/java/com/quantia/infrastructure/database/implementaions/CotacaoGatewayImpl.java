package com.quantia.infrastructure.database.implementaions;

import com.quantia.application.gateway.CotacaoGateway;
import com.quantia.domain.model.CotacaoDomain;
import com.quantia.infrastructure.database.mappers.CotacaoEntityMapper;
import com.quantia.infrastructure.database.repository.CotacaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CotacaoGatewayImpl implements CotacaoGateway {

    private final CotacaoRepository repository;

    private final CotacaoEntityMapper mapper;

    @Override
    public Optional<CotacaoDomain> getCotacaoById(Long id) {
        return repository.findById(id).map(mapper::toCotacaoDomain);
    }

    @Override
    public List<CotacaoDomain> getAllCotacoesByAtivoId(Long idAtivo) {
        return repository.buscarPorAtivo(idAtivo).stream()
                .map(mapper::toCotacaoDomain).toList();
    }

    @Override
    public CotacaoDomain saveOrUpdateCotacao(CotacaoDomain domain) {
        var entity = mapper.toCotacaoEntity(domain);
        return mapper.toCotacaoDomain(repository.save(entity));
    }

    @Override
    public void deleteCotacao(CotacaoDomain domain) {
        var entity = mapper.toCotacaoEntity(domain);
        repository.delete(entity);
    }
}
