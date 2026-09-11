package com.quantia.ms_usuario.infrastructure.config.usecase;

import com.quantia.ms_usuario.application.gateway.UserGateway;
import com.quantia.ms_usuario.application.usecase.implementation.CreateUserUseCaseImpl;
import com.quantia.ms_usuario.application.usecase.implementation.DeleteUserUseCaseImpl;
import com.quantia.ms_usuario.application.usecase.implementation.GetUserUseCaseImpl;
import com.quantia.ms_usuario.application.usecase.implementation.ListUsersUseCaseImpl;
import com.quantia.ms_usuario.application.usecase.implementation.UpdateUserUseCaseImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserUseCaseConfig {

    @Bean
    public CreateUserUseCaseImpl createUserUseCase(UserGateway userGateway) {
        return new CreateUserUseCaseImpl(userGateway);
    }

    @Bean
    public GetUserUseCaseImpl getUserUseCase(UserGateway userGateway) {
        return new GetUserUseCaseImpl(userGateway);
    }

    @Bean
    public ListUsersUseCaseImpl listUsersUseCase(UserGateway userGateway) {
        return new ListUsersUseCaseImpl(userGateway);
    }

    @Bean
    public UpdateUserUseCaseImpl updateUserUseCase(UserGateway userGateway) {
        return new UpdateUserUseCaseImpl(userGateway);
    }

    @Bean
    public DeleteUserUseCaseImpl deleteUserUseCase(UserGateway userGateway) {
        return new DeleteUserUseCaseImpl(userGateway);
    }
}
