package com.quantia.application.usecase.ativo.implementation;

import com.quantia.application.gateway.CurrentUserGateway;
import com.quantia.application.usecase.ativo.ConsultaAllAtivoUseCase;
import com.quantia.domain.domainService.AtivoDomainService;
import com.quantia.domain.exception.ForbiddenException;
import com.quantia.domain.model.AtivoDomain;

import java.util.List;

public class ConsultaAllAtivosUseCaseImpl implements ConsultaAllAtivoUseCase {

    private final AtivoDomainService ativoDomainService;
    private final CurrentUserGateway currentUserGateway;

    public ConsultaAllAtivosUseCaseImpl(AtivoDomainService ativoDomainService,
                                        CurrentUserGateway currentUserGateway) {
        this.ativoDomainService = ativoDomainService;
        this.currentUserGateway = currentUserGateway;
    }

    @Override
    public List<AtivoDomain> consultaAllAtivos() {
        if (currentUserGateway.isCurrentUserAdmin()) {
            return ativoDomainService.getAll();
        }
        Long idUsuario = currentUserGateway.getCurrentUserId();
        if (idUsuario == null) {
            throw new ForbiddenException("Token sem identificação de usuário");
        }
        return ativoDomainService.getAllByUsuarioId(idUsuario);
    }
}
