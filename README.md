# Quant.IA

Monorepo com dois servicos Spring Boot:

- `engine`: servico principal de dominio e processamento
- `login`: servico de autenticacao

## Build

Na raiz do repositorio:

```bash
mvn test
```

Para executar um modulo especifico:

```bash
mvn -pl engine spring-boot:run
mvn -pl login spring-boot:run
```
