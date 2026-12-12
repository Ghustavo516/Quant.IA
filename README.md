# Quant.IA

Assistente pessoal de investimentos em Java 21 e Spring Boot. Pelo Telegram, você organiza carteiras, registra compras e vendas, consulta cotações e acompanha alertas. As operações são registros da carteira; o projeto não envia ordens a corretoras.

O projeto é um monólito modular em `backend/ms-core`, com MySQL para dados duráveis e Ollama para interpretar mensagens. A IA chama ferramentas; os casos de uso Java validam usuário, carteira, campos, preço e saldo antes de persistir alterações.

## Iniciar

1. Copie `.env.example` para `.env` e configure as senhas, `TELEGRAM_TOKEN` e `BRAPI_TOKEN`.
2. Execute `bash docker/setup.sh` na raiz do projeto. O script constrói o core, inicia MySQL e Ollama, baixa `LLM_MODEL` e inicia a aplicação.
3. Defina `TELEGRAM_ENABLED=true` no `.env`, execute o setup novamente e envie `/start` ao bot.

O Compose publica MySQL, Ollama e a API no localhost. Os dados do banco permanecem em volume Docker. Execute somente uma instância de recebimento por token do Telegram.

Para executar o Java fora do Docker, exporte as variáveis do `.env` e use o perfil local:

```bash
set -a
. ./.env
set +a
mvn -pl backend/ms-core spring-boot:run -Dspring-boot.run.profiles=local
```

## Configuração

`.env.example` reúne as variáveis disponíveis. As principais são `DB_HOST`, `DB_USERNAME`, `DB_PASSWORD`, `TELEGRAM_ENABLED`, `TELEGRAM_TOKEN`, `BRAPI_TOKEN`, `OLLAMA_URL` e `LLM_MODEL`. `application-local.properties` traz valores de desenvolvimento; `application.properties` exige credenciais do ambiente.

`QUANTIA_API_ENABLED=true` habilita a API HTTP. `IA_MAX_MENSAGENS`, `IA_MAX_CARACTERES`, `IA_MAX_CONVERSAS` e `IA_MEMORIA_TTL_MINUTOS` controlam o histórico temporário da conversa. Carteiras, lançamentos e notificações ficam no MySQL. O fuso padrão no Compose é `America/Sao_Paulo`.

`DB_DDL_AUTO=update` permite criar tabelas em um banco novo, mas não migra com segurança dados de versões antigas. Antes de atualizar um banco existente, faça backup, teste uma migração em uma cópia isolada e depois use `DB_DDL_AUTO=validate`. O repositório ainda não inclui scripts para migrar esquemas antigos.

## Organização do código

| Diretório | Responsabilidade |
| --- | --- |
| `entrypoint/telegram` | Recebimento e comandos do bot |
| `entrypoint/controllers` | API HTTP |
| `application/usecase` | Regras e validações compartilhadas |
| `application/gateway` e `application/port` | Contratos de integração |
| `domain` | Modelos e tipos do domínio |
| `entrypoint/ai/tools` | Adaptadores das ferramentas chamadas pelo modelo |
| `infrastructure/ai` | Conversa com o modelo e memória temporária |
| `infrastructure/database` | Entidades, repositórios e persistência |
| `infrastructure/client` | Clientes Brapi e Telegram |
| `infrastructure/idempotency` | Registro de operações já executadas |
| `infrastructure/notifications` | Verificação de alertas e entrega de notificações |

O contrato HTTP em `backend/ms-core/src/main/resources/swagger-ui/swagger.yaml` gera interfaces e DTOs na fase Maven `generate-sources`. Não edite `target/generated-sources`.

## Conversa e operações

O modelo recebe as ferramentas disponíveis e escolhe quando chamá-las. A ferramenta de carteira aceita nome ou ID, dados parciais de lançamento e datas como `hoje`, `ontem`, `anteontem`, `dd/MM/aaaa` ou ISO. Dados ausentes geram uma pergunta; o serviço confirma uma alteração somente pelo resultado da ferramenta. Uma resposta livre do modelo sem chamada de ferramenta não comprova execução.

A cotação depende da Brapi e pode estar atrasada. Ao receber um nome em vez do ticker, a ferramenta pode apresentar opções para escolha. Cada conversa mantém contexto temporário por usuário e chat; reiniciar o core pode apagar esse contexto, mas não os dados registrados. O processamento limita chamadas repetidas de ferramentas por mensagem e deduplica operações recebidas novamente do Telegram.

## API HTTP

A documentação interativa fica em `http://localhost:8080/ms-quantia/swagger-ui.html` e o OpenAPI gerado em `/ms-quantia/v3/api-docs`. As rotas de usuário, carteiras e alertas usam `X-Telegram-User-Id` para identificar um usuário já cadastrado. Esse cabeçalho não autentica clientes externos; mantenha a API restrita a clientes confiáveis.

As rotas `/v1/minhas-carteiras`, `/v1/meus-alertas` e `/v1/mercado` permitem consultar e alterar os respectivos recursos. Lançamentos aceitam `ENTRADA` e `SAIDA`; o saldo é validado em ordem cronológica. A data é opcional e, quando omitida, usa o horário do servidor.

## Verificar

```bash
mvn clean verify
bash -n docker/setup.sh
docker-compose --env-file .env.example -f docker/docker-compose.yml config --quiet
```

A suíte padrão usa H2 e clientes simulados. Para executar os cenários opcionais com Ollama: `QUANTIA_TEST_OLLAMA=true mvn -pl backend/ms-core -Dtest=ConversaOllamaIntegrationTest test`. Testes locais não comprovam a entrega no Telegram real, a disponibilidade da Brapi, a interpretação de todas as frases ou a migração de um MySQL existente.
