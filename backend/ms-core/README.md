# Core do Quant.IA

O core mantém ativos de mercado, carteiras, posições, lançamentos, cotações e alertas. O usuário é criado ou localizado pelo identificador recebido do Telegram em conversa privada.

## Configuração

Use Java 21 e Maven. Configure `DB_HOST` como URL JDBC do MySQL, `DB_USERNAME`, `DB_PASSWORD`, `TELEGRAM_ENABLED`, `TELEGRAM_TOKEN`, `BRAPI_TOKEN`, `OLLAMA_URL` e `LLM_MODEL`. Consulte `.env.example` na raiz. O token Brapi pode ser necessário conforme o ativo e o plano; sem ele a API pode recusar consultas.

## Docker Compose

Na raiz do repositório, copie `.env.example` para `.env` se ainda não existir e preencha as senhas do banco, o token da Brapi e o token do bot. Configure `TELEGRAM_ENABLED=true` para receber mensagens e alertas. Depois execute:

### Opção 1: CPU

```bash
docker-compose --env-file .env -f docker/docker-compose.yml up -d --build
docker-compose --env-file .env -f docker/docker-compose.yml exec ollama ollama pull qwen3:4b-instruct-2507-q4_K_M
docker-compose --env-file .env -f docker/docker-compose.yml logs -f core
```

Se alterar `LLM_MODEL`, baixe o mesmo modelo no Ollama. O primeiro download pode demorar. A aplicação, o MySQL e o Ollama ficam disponíveis apenas no localhost; os dados do banco e do modelo ficam em volumes do Docker. Para parar sem apagar os dados, use `docker-compose --env-file .env -f docker/docker-compose.yml down`.

### Opção 2: GPU NVIDIA

Instale um driver compatível e o NVIDIA Container Toolkit, configure o Docker conforme a [documentação do Ollama](https://docs.ollama.com/docker) e inicie com os dois arquivos. O segundo adiciona acesso à GPU à configuração base:

```bash
docker-compose --env-file .env -f docker/docker-compose.yml -f docker/docker-compose.gpu.yml up -d --build
docker-compose --env-file .env -f docker/docker-compose.yml -f docker/docker-compose.gpu.yml exec ollama ollama pull qwen3:4b-instruct-2507-q4_K_M
docker-compose --env-file .env -f docker/docker-compose.yml -f docker/docker-compose.gpu.yml exec ollama ollama ps
```

Após enviar uma mensagem ao bot, confira a coluna `PROCESSOR` do `ollama ps`. A distribuição entre CPU e GPU depende da memória disponível e do modelo escolhido. Na opção com GPU, o modelo permanece carregado por 15 minutos após o uso para evitar recarregamentos frequentes; ajuste `OLLAMA_KEEP_ALIVE` no `.env` se necessário. A primeira resposta após o carregamento pode demorar mais.

Com o banco disponível:

```bash
mvn -pl backend/ms-core test
mvn -pl backend/ms-core spring-boot:run
```

O endereço padrão é `http://localhost:8080/ms-quantia`.

**Banco existente:** não há migração automática dos registros antigos para o novo modelo. O identificador `id_usuario` da tabela `usuario` precisa ser gerado automaticamente pelo banco para permitir o cadastro de novos usuários do Telegram. Usuários existentes sem Telegram associado não são vinculados automaticamente. A configuração atual usa `spring.jpa.hibernate.ddl-auto=update`, que altera o esquema ao iniciar. Faça backup e teste primeiro em um banco separado.

## API

O contrato dos endpoints atuais está em `src/main/resources/swagger-ui/api-atual.yaml`. O Maven gera as interfaces e os DTOs na fase `generate-sources`, dentro de `target/generated-sources/swagger`; não edite os arquivos gerados. A documentação interativa fica em `http://localhost:8080/ms-quantia/swagger-ui.html` e o OpenAPI gerado em `/ms-quantia/v3/api-docs`. O arquivo original `src/main/resources/swagger-ui/swagger.yaml` foi preservado como referência histórica de rotas anteriores.

As rotas de usuário, carteiras e alertas exigem o cabeçalho `X-Telegram-User-Id` com o identificador de um usuário que já iniciou uma conversa privada. As APIs não têm autenticação ou controle de acesso.

| Método e caminho | Operação |
| --- | --- |
| `GET /v1/meu-usuario` | Dados do usuário atual, carteiras e alertas |
| `GET /v1/mercado/ativos` | Listar ativos |
| `GET /v1/mercado/ativos/{ticket}` | Consultar ativo |
| `POST /v1/mercado/ativos` | Cadastrar ativo: `{"ticket":"PETR4","nome":"Petrobras","tipo":"ACAO"}` |
| `GET /v1/minhas-carteiras` | Listar carteiras do usuário |
| `POST /v1/minhas-carteiras` | Criar carteira: `{"nome":"Principal"}` |
| `GET /v1/minhas-carteiras/{id}` | Consultar carteira e lançamentos |
| `PUT /v1/minhas-carteiras/{id}` | Alterar nome: `{"nome":"Novo nome"}` |
| `DELETE /v1/minhas-carteiras/{id}` | Excluir carteira, posições e lançamentos |
| `POST /v1/minhas-carteiras/{id}/lancamentos` | Registrar compra ou venda |
| `GET /v1/mercado/cotacoes/{ticket}` | Consultar última cotação registrada |
| `POST /v1/mercado/cotacoes` | Registrar cotação manualmente |
| `GET /v1/meus-alertas` | Listar alertas do usuário |
| `POST /v1/meus-alertas` | Criar alertaDomain |
| `POST /v1/meus-alertas/{id}/cancelar` | Cancelar alertaDomain |

Exemplo de lançamento: `{"ticket":"PETR4","tipo":"ENTRADA","quantidade":10,"precoUnitario":35.50}`. Use `SAIDA` para venda. O saldo é verificado em ordem cronológica: uma venda não pode deixar a posição negativa na data informada nem em lançamentos posteriores. No mesmo instante, os lançamentos já registrados são considerados primeiro. O preço do lançamento aceita até duas casas decimais. A data é opcional e, quando omitida, usa o horário do servidor.

Exemplo de alertaDomain: `{"ticket":"PETR4","condicao":"MAIOR_IGUAL","precoAlvo":40.00}`. As condições disponíveis são `MAIOR`, `MAIOR_IGUAL`, `MENOR`, `MENOR_IGUAL` e `IGUAL`.

Exemplo de cotação manual: `{"ticket":"PETR4","preco":40.10,"fonte":"manual"}`. A data é opcional. Uma cotação deve informar o horário real do preço para que alertas não usem dados antigos.

## Telegram e IA

O Telegram é o canal de conversa com a inteligência financeira do Quant.IA. Configure `TELEGRAM_ENABLED=true`, `TELEGRAM_TOKEN`, `OLLAMA_URL` e `LLM_MODEL` com um modelo instalado no Ollama.

**Limitação conhecida:** em testes com o modelo local, o chatbot informou que havia registrado uma venda sem que o lançamento fosse salvo. Verifique os lançamentos diretamente no banco ou pela API local, quando habilitada. O fluxo de operações pela conversa ainda precisa ser corrigido e validado antes de ser considerado confiável.

Para reduzir o processamento, o histórico enviado ao modelo usa uma janela de 12 mensagens por padrão. Configure `IA_MAX_MENSAGENS` no `.env` para alterá-la: valores menores reduzem o contexto disponível, e valores maiores exigem mais processamento. As respostas das ferramentas são devolvidas diretamente, evitando uma nova chamada ao modelo. O bot também responde a saudações simples e ao comando `/ajuda` sem consultar a IA.

Quando reconhece um pedido de alteração ou uma consulta às próprias carteiras ou alertas, o core verifica se houve execução de uma ferramenta de alteração ou de consulta, respectivamente. Essa identificação é baseada em palavras e não cobre todas as formas de expressão, portanto não elimina o risco de respostas incorretas nem garante que a ferramenta escolhida corresponda ao pedido.

Ao iniciar uma conversa privada ou enviar a primeira mensagem, o core cria ou localiza automaticamente o usuário pelo identificador do Telegram. A IA recebe o identificador interno desse usuário para consultar e alterar suas carteiras e alertas; não é necessário cadastro no site nem código de vínculo.

As APIs HTTP para testes continuam disponíveis. O cabeçalho que informa o usuário é apenas um identificador: qualquer cliente com acesso à API pode informá-lo. O acesso ao próprio Telegram usa o token configurado no core.

Para verificar a integração com um Ollama local já iniciado, execute `QUANTIA_TEST_OLLAMA=true mvn -pl backend/ms-core -Dtest=ConversaOllamaIntegrationTest test`. Os demais testes não dependem do modelo estar em execução.

## Cotações e alertas

Ao consultar um preço pelo chat, o serviço busca a cotação na Brapi. Com o Telegram habilitado, a cada 60 segundos ele consulta uma vez cada ativo com alertas ativos, salva o preço e avalia os alertas correspondentes. Uma falha na consulta impede a avaliação daquele ativo na rodada. Por padrão, cotações com mais de 15 minutos não disparam alertas; `quantia.alertas.intervalo-ms` e `quantia.alertas.maximo-minutos-cotacao` ajustam esses limites. A coleta é por polling, não um fluxo contínuo: o preço e a disponibilidade dependem da Brapi e podem ter atraso. Os alertas disparam uma vez; em caso de falha logo após o envio ao Telegram, uma tentativa posterior pode repetir a mensagem. Para usar exclusivamente cotações cadastradas manualmente, configure `quantia.alertas.coletar-brapi=false`.

Se o nome ou ticker informado não corresponder a uma cotação, o bot pesquisa alternativas na Brapi e pede o ticker para confirmação. A busca pode sugerir nomes parecidos, mas não identifica automaticamente a empresa desejada.

Antes de criar alertas ou registrar operações para um ativo, cadastre-o informando ticket, nome e tipo pela API ou pelo chat. Na API, `GET /v1/mercado/cotacoes/{ticket}` retorna a última cotação salva; `POST /v1/mercado/cotacoes` registra uma cotação manual.
