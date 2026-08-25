package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.infrastructure.database.mappers.HistoricoPrecoEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.HistoricoPrecoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class HistoricoPrecoGatewayImpl implements HistoricoPrecoGateway {

    private final HistoricoPrecoRepository historicoPrecoRepository;
    private final HistoricoPrecoEntityMapper mapper;

    @Override
    public Optional<HistoricoPrecoDomain> findById(Long id) {
        return historicoPrecoRepository.findById(id)
                .map(mapper::toHistoricoPrecoDomain);
    }

    @Override
    public List<HistoricoPrecoDomain> findByTicketId(Long idTicket, LocalDateTime dataInicio, LocalDateTime dataFim) {
        List<HistoricoPrecoEntity> entities;

        if (dataInicio != null && dataFim != null) {
            entities = historicoPrecoRepository.findByTicketIdAndDatahoraBetween(idTicket, dataInicio, dataFim);
        } else if (dataInicio != null) {
            entities = historicoPrecoRepository.findByTicketIdAndDatahoraGreaterThanEqual(idTicket, dataInicio);
        } else if (dataFim != null) {
            entities = historicoPrecoRepository.findByTicketIdAndDatahoraLessThanEqual(idTicket, dataFim);
        } else {
            entities = historicoPrecoRepository.findByTicketId(idTicket);
        }

        return entities.stream()
                .map(mapper::toHistoricoPrecoDomain)
                .toList();
    }

    @Override
    public HistoricoPrecoDomain save(HistoricoPrecoDomain domain) {
        HistoricoPrecoEntity entity = mapper.toHistoricoPrecoEntity(domain);
        return mapper.toHistoricoPrecoDomain(historicoPrecoRepository.save(entity));
    }

    @Override
    public void delete(HistoricoPrecoDomain domain) {
        HistoricoPrecoEntity entity = mapper.toHistoricoPrecoEntity(domain);
        historicoPrecoRepository.delete(entity);
    }
}
