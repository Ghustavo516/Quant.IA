# Quant.IA

Monorepo com serviços Spring Boot:

- `backend/ms-core`: carteiras, ativos, cotações, alertas e integração com Telegram.
- `backend/ms-login`: autenticação.
- `backend/ms-usuario`: usuários.

## Build

Na raiz do repositorio:

```bash
mvn test
```

Para executar um modulo especifico:

```bash
mvn -pl backend/ms-core spring-boot:run
mvn -pl backend/ms-login spring-boot:run
```

Configuração e endpoints do core: [README do ms-core](backend/ms-core/README.md).
