# Quant.IA

Chatbot de investimentos em Spring Boot, com carteiras, cotações e alertas via Telegram, Brapi e Ollama. O serviço disponível neste repositório é `backend/ms-core`.

## Build

Na raiz do repositorio:

```bash
mvn test
```

Para executar um modulo especifico:

```bash
mvn -pl backend/ms-core spring-boot:run
```

Configuração e endpoints do core: [README do ms-core](backend/ms-core/README.md).
