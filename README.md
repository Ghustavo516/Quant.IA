# Quant.IA

Assistente pessoal de investimentos acessado pelo Telegram e por uma API HTTP. O projeto ajuda a organizar carteiras, acompanhar ativos e preços e receber alertas. Ele registra operações para controle da carteira, mas **não envia ordens de compra ou venda a corretoras**.

## Funcionalidades

### Chatbot do Telegram

O chatbot entende pedidos em linguagem natural e usa ferramentas do próprio sistema para consultar ou alterar dados. Exemplos de pedidos:

- Criar, listar, consultar, renomear e excluir carteiras.
- Cadastrar ativos (ações, FIIs, ETFs e criptomoedas).
- Registrar compras e vendas com ativo, quantidade, preço, carteira e data. O bot pergunta os dados que estiverem faltando; o saldo é validado antes de registrar uma venda.
- Consultar cotações pela Brapi. Também é possível informar o nome da empresa; quando houver mais de um resultado, o bot apresenta opções de ticker.
- Criar, listar e cancelar alertas de preço.
- Receber notificações de alertas pelo Telegram quando a condição de preço for atingida.

Comandos disponíveis no bot: `/start`, `/ajuda` e `/status`. Para começar, abra a conversa com o bot e envie `/start`. Para exemplos de mensagens, envie `/ajuda`.

Ao registrar uma operação, você pode informar a data em linguagem natural, como “hoje” ou “ontem”, ou usar `dd/MM/aaaa` ou ISO 8601. Se algum dado necessário estiver faltando, o bot pergunta antes de prosseguir. O histórico da conversa é temporário; carteiras, operações e alertas ficam salvos no MySQL. As cotações são consultadas na Brapi e podem estar atrasadas.

### Documentação da API

Com a aplicação em execução, acesse:

- [Swagger UI](http://localhost:8080/ms-quantia/swagger-ui.html) para explorar e testar os endpoints.
- [Especificação OpenAPI](http://localhost:8080/ms-quantia/v3/api-docs) em JSON.

O arquivo-fonte da especificação fica em `quantia/src/main/resources/swagger-ui/swagger.yaml`.

As rotas de recursos do usuário usam o cabeçalho `X-Telegram-User-Id` para identificar um usuário previamente cadastrado pelo Telegram. Esse cabeçalho identifica o usuário, mas **não autentica** clientes externos; mantenha a API acessível somente a clientes confiáveis.

## Arquitetura

O backend é um **monólito modular**: os módulos de domínio e aplicação estão no mesmo serviço Spring Boot, organizados por responsabilidade. Docker Compose executa esse serviço junto dos componentes externos necessários.

```text
Telegram ─┐
          ├─> Entrypoints (bot e API HTTP)
Cliente ──┘             │
                        v
                 Casos de uso
                        │
                        v
                 Domínio e validações
                        │
            Portas e gateways (contratos)
                        │
                        v
       Infraestrutura (MySQL, Ollama, Brapi,
                       Telegram)
```

No código em `quantia/src/main/java/com/quantia`:

| Pacote | Responsabilidade |
| --- | --- |
| `entrypoint/telegram` | Recebe atualizações do Telegram, roteia comandos e controla a fila de mensagens. |
| `entrypoint/ai/tools` | Expõe ao modelo as operações permitidas, como carteiras, ativos, cotações e alertas. |
| `entrypoint/controllers` | Expõe os endpoints HTTP e converte DTOs para os modelos da aplicação. |
| `application/usecase` | Implementa os casos de uso e validações de carteira, operações, mercado e alertas. |
| `application/port` e `application/gateway` | Definem contratos para integrações e acesso a dados. |
| `domain` | Contém os modelos, tipos e exceções centrais do negócio. |
| `infrastructure/ai` | Integra Spring AI com Ollama e mantém o contexto temporário das conversas. |
| `infrastructure/database` | Implementa persistência MySQL com Spring Data JPA e Hibernate. |
| `infrastructure/client` | Implementa clientes para Telegram e Brapi. |
| `infrastructure/notifications` | Verifica condições de alertas e despacha notificações. |
| `infrastructure/idempotency` | Evita repetir alterações quando uma mensagem é reprocessada. |

O caminho de uma mensagem do chatbot é: Telegram → fila/roteador → caso de uso do chatbot → Ollama escolhe uma ferramenta → ferramenta chama um caso de uso Java → validação e persistência no MySQL → resposta ao Telegram. O modelo interpreta a intenção; regras e validações de negócio são executadas pelo backend.

O contrato OpenAPI gera interfaces e DTOs durante a fase Maven `generate-sources`. Os arquivos gerados ficam em `quantia/target/generated-sources`; altere o YAML de origem em vez dos arquivos gerados.

## Tecnologias

- **Java** e **Spring Boot** para o backend.
- **Maven** para build, dependências e geração de código OpenAPI.
- **Spring AI** e **Ollama** para conversas com modelo local e chamadas de ferramentas.
- **MySQL**, **Spring Data JPA** e **Hibernate** para persistência.
- **Telegram Bot API** para interação e entrega de notificações.
- **Brapi** para consulta de ativos e cotações.
- **OpenAPI Generator** e **Springdoc** para contrato e documentação da API.
- **Docker** e **Docker Compose** para executar a aplicação e suas dependências.
- **MapStruct** e **Lombok** para mapeamento e redução de código repetitivo.
- **JUnit/Spring Boot Test** e **H2** para testes automatizados.

## Execução do projeto com Docker Compose

### Pré-requisitos

| Requisito | Uso |
| --- | --- |
| Docker Engine e Docker Compose | Executam os containers do MySQL, Ollama e aplicação. |
| Bash | Necessário para executar `setup.sh`. Disponível no Linux/macOS e no WSL ou Git Bash no Windows. |
| GPU NVIDIA configurada no Docker | Necessária pela configuração atual do serviço Ollama no Compose. |
| Git | Necessário para clonar este projeto, caso ainda não esteja no computador. |
| JDK 21 e Maven | Necessários somente para executar o backend fora do Docker; consulte [ambiente de desenvolvimento](#executar-em-ambiente-de-desenvolvimento). |
| Postman e DBeaver | Opcionais: Postman para testar a API e DBeaver para consultar o MySQL. |

É necessária conexão com a internet para baixar imagens Docker e o modelo de IA. O primeiro início pode demorar.

### 1. Criar e configurar o `.env`

O arquivo `.env` deve ficar na pasta principal do projeto, ao lado do `README.md` e do `pom.xml`:

```text
Quant.IA/
├── .env          # será criado aqui
├── .env.example
├── pom.xml
└── README.md
```

No terminal, a partir dessa pasta, copie o modelo:

```bash
cp .env.example .env
```

Edite `.env` e troque `DB_PASSWORD` e `MYSQL_ROOT_PASSWORD` por senhas próprias. Para usar o bot, defina `TELEGRAM_ENABLED=true` e informe `TELEGRAM_TOKEN`. Para consultar cotações, informe `BRAPI_TOKEN`. O `.env` contém credenciais: não o compartilhe nem o envie ao Git.

### 2. Iniciar os serviços

**Linux ou macOS:** na pasta principal do projeto, execute:

```bash
bash setup.sh
```

**Windows:** abra o projeto no WSL ou Git Bash, com o Docker disponível nesse terminal, e execute o mesmo comando:

```bash
bash setup.sh
```

O projeto não inclui `setup.bat`; o script de inicialização é `setup.sh`.

### O que o script faz

O script valida o arquivo `.env` e a configuração do Compose, constrói a imagem da aplicação e inicia os serviços nesta ordem:

1. **MySQL:** banco de dados da aplicação.
2. **Ollama.** No primeiro uso, o serviço prepara o modelo definido por `LLM_MODEL` no volume. Os pesos entram na GPU na primeira conversa.
3. **Core:** API HTTP e chatbot do Telegram.

O perfil `quantia-qwen3:fast` usa o Qwen3 4B Instruct 2507 com pesos `IQ3_XS`. O [Modelfile](ollama/Modelfile) usa o formato de chamadas de ferramentas do Qwen. O perfil usa as 37 camadas da inferência na GPU, contexto de 3.840 tokens, lote de 64 e cache de atenção `q4_0`. Confira o pico de VRAM com `nvidia-smi` durante uma resposta.

`OLLAMA_KEEP_ALIVE=1m` libera o modelo após um minuto sem uso. Os kernels compilados pelo CUDA ficam no volume para o próximo carregamento. O log da aplicação expõe a duração total da conversa e a taxa de geração calculada com os tempos do Ollama. Ao mudar as variáveis do Ollama, recrie o serviço com `docker compose up -d --no-deps ollama`.

`OLLAMA_SPEC_TYPE=ngram-cache` ativa a decodificação especulativa por sequências de tokens já observadas, sem carregar um modelo auxiliar. O ganho costuma aparecer nas chamadas de ferramentas que compartilham trechos de saída. O cache cresce enquanto o modelo está carregado. O padrão é `none`.

### Acessar e acompanhar

Quando a inicialização terminar:

- Chatbot: envie `/start` ao bot, se o Telegram estiver configurado no `.env`.

Os comandos abaixo usam o plugin `docker compose`. Se sua instalação usa o executável independente, troque por `docker-compose`.

Para verificar o estado e acompanhar os logs:

```bash
docker compose --env-file .env -f docker-compose.yml ps
docker compose --env-file .env -f docker-compose.yml logs -f
```

Para parar os containers sem apagar os dados:

```bash
docker compose --env-file .env -f docker-compose.yml down
```

### Dados e estrutura do projeto

O Compose cria os volumes `mysql_data` (banco) e `ollama_data` (modelo). Eles preservam os dados quando os containers são parados. A execução do script não clona outros repositórios nem cria um Compose novo; usa os arquivos que já estão no projeto:

```text
Quant.IA/
├── .mvn/wrapper/          # configuração do Maven Wrapper
├── quantia/               # aplicação Java e Dockerfile
├── .env                   # configuração local (criada por você)
├── .env.example           # modelo da configuração
├── mvnw                   # Maven Wrapper para Linux/macOS
├── mvnw.cmd               # Maven Wrapper para Windows
├── pom.xml                # POM agregador
├── docker-compose.yml     # serviços e volumes
├── setup.sh               # inicialização do ambiente
└── README.md
```

Execute apenas uma instância do chatbot por token do Telegram.

## Executar em ambiente de desenvolvimento

O perfil de desenvolvimento é `local`, definido em `quantia/src/main/resources/application-local.properties`. O arquivo `application.properties` é a configuração padrão de produção. Para desenvolvimento, ative explicitamente o perfil `local`; não execute o backend sem esse perfil esperando que as configurações locais sejam aplicadas.

O caminho mais simples usa Docker para MySQL e Ollama e executa somente o Java na máquina:

1. Crie e configure o `.env` conforme descrito acima. Os valores locais padrão de `DB_HOST` e `OLLAMA_URL` apontam para serviços em `localhost`.
2. Inicie os serviços de infraestrutura (MySQL e Ollama). Na raiz:

   ```bash
   docker compose --env-file .env -f docker-compose.yml up -d mysql ollama
   ```

   Aguarde o MySQL ficar saudável e o modelo Ollama estar disponível:

   ```bash
   docker compose --env-file .env -f docker-compose.yml ps
   docker compose --env-file .env -f docker-compose.yml logs -f ollama
   ```

3. Em outro terminal, na raiz do projeto, inicie a aplicação com o perfil local:

   ```bash
   mvn -pl quantia spring-boot:run -Dspring-boot.run.profiles=local
   ```

   Ou use o Maven Wrapper incluído:

   ```bash
   ./mvnw -pl quantia spring-boot:run -Dspring-boot.run.profiles=local
   ```

4. Acesse a API em [http://localhost:8080/ms-quantia/swagger-ui.html](http://localhost:8080/ms-quantia/swagger-ui.html). O bot só recebe mensagens se `TELEGRAM_ENABLED=true` e `TELEGRAM_TOKEN` estiverem definidos.

O perfil local importa o `.env` na inicialização. Os serviços do Compose e a aplicação Java usam essa configuração. Se executar MySQL e Ollama fora do Compose, ajuste `DB_HOST` e `OLLAMA_URL` para os endereços correspondentes. Para usar `quantia-qwen3:fast` no Ollama instalado na máquina, inicie o servidor com `OLLAMA_GO_TEMPLATE=1`, baixe o modelo indicado em `FROM` e crie o alias com `ollama create quantia-qwen3:fast -f ollama/Modelfile`.

Para rodar apenas o backend, os serviços necessários dependem dos recursos usados: MySQL é necessário para persistência; Ollama para o chatbot; Brapi e Telegram dependem das integrações habilitadas. Não inicie simultaneamente o serviço `core` no Compose e a aplicação local, pois ambos tentam usar a porta 8080.

## Configuração por ambiente

- **Produção:** `application.properties` é a configuração padrão. O Docker fornece à aplicação os valores definidos no `.env`.
- **Desenvolvimento:** execute com o perfil `local` para usar `application-local.properties`. O comando para ativá-lo está na seção [Executar em ambiente de desenvolvimento](#executar-em-ambiente-de-desenvolvimento). Esse perfil lê o `.env` da raiz do projeto.
- **Variáveis:** `.env.example` lista as opções disponíveis. Copie-o para `.env` e preencha as credenciais necessárias antes de iniciar.

O Hibernate usa `DB_DDL_AUTO=update` por padrão. Faça backup antes de iniciar o projeto com um banco que já contenha dados; o repositório não inclui scripts para migração do esquema.

## Build e testes

Para compilar o módulo:

```bash
mvn -pl quantia package
```

Para executar a suíte automatizada:

```bash
mvn -pl quantia test
```

Há testes que usam H2 e integrações simuladas. Os testes opcionais que verificam a conversa real com Ollama podem ser habilitados com:

```bash
QUANTIA_TEST_OLLAMA=true mvn -pl quantia -Dtest=ConversaOllamaIntegrationTest test
```

## Organização do código Java

```text
quantia/
├── src/main/java/       # Código da aplicação
├── src/main/resources/  # Configurações Spring e contrato OpenAPI
├── src/test/            # Testes automatizados
└── Dockerfile           # Build da imagem da aplicação
```

## Observações operacionais

- O core registra compras e vendas para calcular posições e validar saldo; não se conecta a corretoras para executar ordens.
- A cotação é obtida da Brapi e pode estar atrasada, indisponível ou sujeita aos limites do serviço.
- A memória conversacional é temporária. Reiniciar o core pode remover o contexto em andamento; os dados persistidos no MySQL permanecem nos volumes Docker.
- A API não fornece autenticação de clientes externos por meio do cabeçalho `X-Telegram-User-Id`; restrinja sua exposição à rede confiável.
- Antes de alterar o esquema de um banco existente, faça backup e teste o procedimento em uma cópia dos dados.
