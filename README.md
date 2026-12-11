# Quant.IA

Assistente pessoal de investimentos em Java 21 e Spring Boot. Você conversa pelo Telegram para organizar carteiras, registrar compras/vendas, consultar cotações e acompanhar alertas. Ollama interpreta linguagem livre; os serviços Java validam e executam as tarefas. O projeto registra operações da carteira, sem enviar ordens a corretoras.

A aplicação é um monólito modular em `backend/ms-core`, acompanhado de MySQL e Ollama. Todos os comandos abaixo partem da raiz.

## Começar

1. Copie `.env.example` para `.env` e configure senhas, `TELEGRAM_TOKEN` e `BRAPI_TOKEN`.
2. Execute `bash docker/setup.sh` para usar a GPU NVIDIA; exige driver e NVIDIA Container Toolkit. Para CPU: `bash docker/setup.sh --cpu`.
3. Habilite `TELEGRAM_ENABLED=true` no `.env` e execute o setup novamente para aplicar. Envie `/start` e `/ajuda` ao bot.

O script constrói o core, inicia o banco e o Ollama, baixa `LLM_MODEL` e inicia o core. A primeira carga do modelo pode demorar. Os dados permanecem em volumes Docker.

**Banco já existente:** consulte [operação e atualização do banco](docs/operacao.md) antes de iniciar uma nova versão. O diagnóstico e os scripts versionados são manuais; não há conversão automática de registros antigos.

Para executar o Java fora do Docker, disponibilize as variáveis no ambiente ou use o perfil local que lê o `.env`:

```bash
mvn -pl backend/ms-core spring-boot:run -Dspring-boot.run.profiles=local
```

## Verificar

```bash
mvn verify
bash -n docker/setup.sh
```

A suíte padrão usa H2 e integrações simuladas. Nove cenários com Ollama são optativos; instruções e limites estão em [avaliação e medições](docs/benchmarks.md). O workflow de CI executa build, testes e validação das configurações sem enviar mensagens reais.

## Documentação

- [Conversa e execução de tarefas](docs/conversa.md): continuidade, datas, esclarecimentos e limites.
- [Arquitetura](docs/arquitetura.md): responsabilidades e localização do código.
- [Configuração](docs/configuracao.md): variáveis, memória, recursos e modelos.
- [Operação](docs/operacao.md): Docker, banco, falhas e notificações.
- [API](docs/api.md): rotas opcionais e acesso HTTP.
- [Avaliação e medições](docs/benchmarks.md): como comparar qualidade, latência e consumo.

A API fica desabilitada por padrão e os serviços Docker são publicados apenas no localhost. Quando habilitada, configure `QUANTIA_API_TOKEN` e `QUANTIA_API_TELEGRAM_USER_ID`; o token pessoal é vinculado ao dono informado.

Preços dependem da disponibilidade e do atraso da Brapi. A IA pode interpretar incorretamente mensagens; as validações do serviço continuam obrigatórias e a confirmação deve refletir a operação efetivamente registrada. Testes não garantem compreensão de todas as frases nem entrega externa exatamente uma vez.
