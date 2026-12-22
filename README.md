# Quant.IA

Assistente pessoal para organizar carteiras, registrar compras e vendas, consultar preços e acompanhar alertas pelo Telegram e por uma API HTTP. O backend executa as regras de negócio e persiste os dados em MySQL. A IA local interpreta os pedidos e solicita operações por ferramentas.

O registro de compras e vendas serve ao controle da carteira. A aplicação não envia ordens a corretoras.

## Iniciar com Docker

### Requisitos

- Docker Engine com Docker Compose v2.
- GPU NVIDIA acessível pelos contêineres através do NVIDIA Container Toolkit.
- Bash para executar o script de inicialização.
- Internet no primeiro início para baixar imagens e os pesos do modelo.

A configuração fornecida foi ajustada em uma RTX 2050 de 4 GiB. Os parâmetros de inferência visam aproximadamente 2 GiB de VRAM. O consumo depende do modelo, contexto e runtime.

Consulte a [instalação do NVIDIA Container Toolkit](https://docs.nvidia.com/datacenter/cloud-native/container-toolkit/latest/install-guide.html).

### Configurar e executar

Na raiz do repositório, copie a configuração de exemplo.

```bash
cp .env.example .env
```

Edite o arquivo criado.

| Variável | Configuração |
| --- | --- |
| `DB_PASSWORD` | Senha do usuário MySQL da aplicação |
| `MYSQL_ROOT_PASSWORD` | Senha administrativa do MySQL |
| `TELEGRAM_ENABLED` | Use `true` para receber mensagens no bot |
| `TELEGRAM_TOKEN` | Token do bot criado no BotFather |
| `BRAPI_TOKEN` | Token para pesquisa de empresas e cotações |

O arquivo `.env` é local e está ignorado pelo Git.

```bash
bash setup.sh
```

O script valida a configuração, constrói a imagem do backend e inicia os serviços. O Compose aguarda os healthchecks de MySQL e Ollama antes de iniciar o core. O primeiro início baixa o modelo, o que pode levar vários minutos.

Os comandos deste README usam `docker compose`. Instalações com o executável independente podem usar `docker-compose`. O script `setup.sh` reconhece as duas formas.

### Acessar

| Recurso | Endereço |
| --- | --- |
| Disponibilidade do backend | http://localhost:8080/ms-quantia/ping |
| Swagger UI | http://localhost:8080/ms-quantia/swagger-ui.html |
| OpenAPI em JSON | http://localhost:8080/ms-quantia/v3/api-docs |
| Ollama | http://localhost:11434 |

```bash
curl --fail http://localhost:8080/ms-quantia/ping
docker compose ps
docker compose logs -f core
```

Com o Telegram habilitado, envie `/start` e `/ajuda` em uma conversa privada. Mantenha uma instância do bot por token.

## Experimentar o bot

Envie os pedidos separadamente para verificar cada resultado.

1. `Cadastre PETR4, Petrobras, como ação.`
2. `Crie uma carteira chamada Principal.`
3. `Quais são as minhas carteiras?`
4. `Registre uma compra de 10 PETR4 por R$ 35,50 cada na carteira de ID 1.`
5. `Mostre a carteira de ID 1.`
6. `Qual é a cotação de Petrobras?`
7. `Crie um alerta para PETR4 quando o preço for maior ou igual a R$ 40.`
8. `Liste meus alertas.`

Use o ID efetivamente retornado ao criar a carteira. Operações e alertas exigem um ativo cadastrado no catálogo. `/status` informa o estado da fila.

A pesquisa de preços aceita nome da empresa ou ticker. Quando há um único ativo identificado, a ferramenta consulta o preço e registra a seleção na sessão. Em pesquisas ambíguas, ela apresenta as opções. Uma cotação recente e o fechamento diário são informações distintas. A ferramenta atual retorna a última cotação disponível, com data e fonte.

## API HTTP

O contrato está em [swagger.yaml](quantia/src/main/resources/swagger-ui/swagger.yaml). O OpenAPI Generator cria interfaces e DTOs em `quantia/target/generated-sources/swagger` durante `generate-sources`. Edite o contrato de origem para alterar a API.

As operações pessoais usam `X-Telegram-User-Id`, com o identificador de um usuário cadastrado pelo bot.

```bash
curl --fail   -H 'X-Telegram-User-Id: 123456789'   http://localhost:8080/ms-quantia/v1/minhas-carteiras
```

Esse cabeçalho identifica o usuário e não autentica um cliente externo. Os serviços ficam publicados em `127.0.0.1` no Compose. A API foi projetada para uso pessoal em ambiente confiável. A exposição pública exige autenticação.

## Arquitetura

O projeto tem um único módulo executável, organizado em camadas de Clean Architecture. As dependências de negócio apontam para o domínio e para os contratos da aplicação.

```text
entrypoint ───────> application ───────> domain
                          ^
                          |
                   infrastructure
```

| Camada | Responsabilidade |
| --- | --- |
| `domain` | Modelos de negócio, enums e exceções |
| `application/usecase` | Validações e orquestração das operações |
| `application/port` e `application/gateway` | Contratos de entrada, integrações, fila e persistência |
| `application/model` | Estado transitório das interações |
| `entrypoint/controllers` | API HTTP, DTOs e tradução de erros |
| `entrypoint/telegram` | Recebimento de mensagens e comandos |
| `entrypoint/ai/tools` | Operações expostas ao modelo |
| `infrastructure/ai` | Spring AI, sessões limitadas e Ollama |
| `infrastructure/database` | JPA, entidades, mapeadores e implementações de consultas |
| `infrastructure/client` | Clientes HTTP de mercado e Telegram |
| `infrastructure/telegram` | Fila durável e recuperação das mensagens |
| `infrastructure/idempotency` | Execução e comprovantes transacionais |
| `infrastructure/notifications` | Agendamento, tentativas e entrega de alertas |
| `infrastructure/config` | Composição das integrações |

Os casos de uso mantêm anotações Spring para composição e transações. Eles dependem dos contratos internos para acesso a dados e serviços externos. Os DTOs específicos da Brapi ficam no adaptador HTTP. A aplicação recebe apenas a cotação necessária ao negócio.

As consultas JPQL explícitas ficam nas implementações dos fragments em `infrastructure/database/repository/implementation`. As interfaces Spring Data mantêm contratos e consultas derivadas.

### Processamento de uma mensagem

O listener confirma o recebimento depois de persistir a mensagem na fila. O worker identifica o usuário, chama o chatbot e fornece ao modelo as ferramentas permitidas. A ferramenta chama um caso de uso que valida a operação e acessa os gateways.

Alterações e comprovantes de execução são confirmados juntos. Se houver reprocessamento de uma mensagem, os resultados registrados são recuperados. A entrega da resposta e das notificações acontece fora da transação de negócio, com tentativas de reenvio.

A propriedade dos recursos e os saldos são validados no backend. A IA interpreta o texto e escolhe ferramentas, enquanto as regras de carteira continuam nos casos de uso e na persistência.

## IA local

O perfil `quantia-qwen3:fast` usa Qwen3 4B Instruct 2507 quantizado em `IQ3_XS`. O arquivo [Modelfile](ollama/Modelfile) define o modelo e seu formato de chamadas de ferramentas.

O [script de inicialização](ollama/start.sh) prepara o modelo, aplica o Modelfile e inicia o servidor. Os pesos são carregados na primeira solicitação. O cache de compilação CUDA permanece no volume do Ollama.

| Parâmetro | Padrão | Efeito |
| --- | --- | --- |
| `LLM_NUM_GPU` | `37` | Quantidade de camadas executadas na GPU |
| `LLM_NUM_CTX` | `3840` | Janela de contexto |
| `LLM_NUM_BATCH` | `64` | Lote de processamento do prompt |
| `LLM_NUM_THREAD` | `4` | Threads de inferência na CPU |
| `LLM_NUM_PREDICT` | `256` | Limite de tokens gerados por rodada |
| `OLLAMA_KV_CACHE_TYPE` | `q4_0` | Quantização do cache de atenção |
| `OLLAMA_SPEC_TYPE` | `ngram-cache` | Especulação com sequências já observadas |
| `OLLAMA_KEEP_ALIVE` | `1m` | Tempo ocioso antes de descarregar os pesos |

A especulação usa até oito tokens candidatos por rodada. O modelo verifica os candidatos. O ganho depende do reaproveitamento das sequências e é maior em algumas chamadas de ferramentas. Seu cache cresce enquanto o modelo está carregado. Use `OLLAMA_SPEC_TYPE=none` para desativar.

Um minuto ocioso libera o modelo. A próxima solicitação inclui um novo carregamento. Redis pode armazenar sessões ou dados consultados, mas os pesos de inferência precisam permanecer em RAM ou VRAM durante o processamento. A implementação atual mantém as sessões na aplicação, com TTL e limites de mensagens, caracteres e quantidade de conversas.

### Precisão e desempenho

As ferramentas devolvem os resultados diretamente, evitando uma nova inferência para reescrever dados de carteira e cotações. A pesquisa usa a Brapi para resolver o código de negociação, com cache limitado de pesquisas. Preços são consultados novamente.

Respostas explicativas e a seleção de ferramentas continuam probabilísticas. A quantização reduz memória e pode prejudicar a precisão. O backend não deve considerar uma frase de sucesso gerada pelo modelo como comprovante de uma alteração. Os comprovantes das operações ficam no banco.

Na avaliação local com i5-12500H e RTX 2050, foram observados cerca de 2.028 MiB de VRAM. Lotes anteriores chegaram a aproximadamente 45 tokens/s nas chamadas de ferramenta e 33 tokens/s em geração convencional. Repetir os prompts aquece os caches e altera esses resultados.

O experimento com meta de 80 tokens/s apresentou picos acima desse valor, acompanhados de chamadas de ferramenta em formato inválido. A meta de 80 tokens/s sustentados com precisão ainda não foi comprovada. Os experimentos enviam pedidos sintéticos à API do Ollama e não executam as operações Java.

O log `Conversa processada` informa duração total, tokens de entrada, tokens de saída e taxa de geração. A taxa usa o tempo de geração informado pelo Ollama. Ela não inclui todo o tempo de carregamento, rede, consultas e processamento das ferramentas.

```bash
docker compose logs -f ollama core
docker compose exec ollama ollama ps
nvidia-smi
```

## Desenvolvimento local

Instale JDK 21. O repositório inclui Maven Wrapper.

```bash
cp .env.example .env
# Preencha as credenciais antes de continuar.
docker compose up -d mysql ollama
./mvnw -pl quantia spring-boot:run -Dspring-boot.run.profiles=local
```

O perfil `local` importa o `.env` da raiz. O backend deve ser iniciado com o diretório de trabalho na raiz do repositório. Seus endereços de banco e Ollama apontam para `localhost`. O Compose fornece os nomes internos dos serviços ao core.

Execute o backend pelo Compose ou pela IDE. Duas instâncias na mesma porta entram em conflito. Se o bot estiver habilitado, o token também deve ser usado por uma única instância.

## Build e verificações

```bash
./mvnw -pl quantia package
./mvnw -pl quantia test
```

A suíte usa H2 e integrações simuladas. A avaliação opcional do modelo real usa Ollama e pode ser iniciada explicitamente.

```bash
QUANTIA_TEST_OLLAMA=true ./mvnw -pl quantia   -Dtest=ConversaOllamaIntegrationTest test
```

A pipeline em [.github/workflows/verify.yml](.github/workflows/verify.yml) executa `verify`, valida os scripts e verifica o Compose. A presença da pipeline não substitui um resultado de execução.

Os fontes Java usam quatro espaços, linhas de até 120 caracteres e continuação de oito espaços. Os parâmetros são agrupados até o limite da linha. O perfil [formatter.xml](config/formatter.xml) pode ser importado pela IDE e é usado pelo formatter Maven.

```bash
./mvnw -pl quantia formatter:format
./mvnw -pl quantia formatter:validate
```

A [.editorconfig](.editorconfig) registra as convenções básicas. Os arquivos gerados ficam em `target`.

## Operação

```bash
# Acompanhar os serviços.
docker compose ps
docker compose logs -f core

# Aplicar mudanças de configuração do Ollama.
docker compose up -d --no-deps ollama

# Reconstruir o backend após mudanças Java.
docker compose up -d --build core

# Encerrar os serviços preservando os volumes.
docker compose down
```

| Volume | Conteúdo |
| --- | --- |
| `mysql_data` | Dados de usuários, carteiras, operações, fila e alertas |
| `ollama_data` | Pesos, modelos derivados e cache CUDA |

Os nomes reais dos volumes recebem o prefixo do projeto Compose. Remover volumes apaga os respectivos dados. A aplicação usa `DB_DDL_AUTO=update` e ainda não possui migrações versionadas. Faça backup antes de alterar um banco existente.

| Sintoma | Verificação |
| --- | --- |
| GPU indisponível no contêiner | Execute `nvidia-smi` no host e revise o NVIDIA Container Toolkit |
| Primeiro início demorado | Acompanhe `docker compose logs -f ollama` para verificar o download |
| Bot sem receber mensagens | Verifique `TELEGRAM_ENABLED`, token e outra instância usando o mesmo bot |
| Brapi indisponível | Verifique token, conectividade e limites de requisições |
| Consulta retorna preço antigo | Confira a data retornada pela fonte |
| Contexto perdido após reiniciar o core | O histórico da conversa é temporário, os dados de negócio ficam no MySQL |
| Resposta curta ou incompleta | Confira o limite de geração e peça uma explicação em partes |
