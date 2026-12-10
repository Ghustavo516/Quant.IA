# Quant.IA

Projeto pessoal de um chatbot de investimentos em Java 21 e Spring Boot. Integra Telegram, Brapi, Ollama e MySQL para organizar carteiras, registrar compras e vendas, consultar cotações e acompanhar alertas. O código da aplicação fica em `backend/ms-core`.

Este é o README único do projeto. Todos os comandos abaixo partem da raiz do repositório.

## Build e testes

Use Java 21 e Maven:

```bash
mvn -pl backend/ms-core test
mvn -pl backend/ms-core -DskipTests package
```

Para incluir os testes que conversam com o modelo instalado no Ollama:

```bash
QUANTIA_TEST_OLLAMA=true mvn -pl backend/ms-core test
```

Os testes de integração usam H2 e dados fictícios. Os testes de alertas simulam Brapi e Telegram; não comprovam a entrega de mensagens no serviço externo.

O core mantém ativos de mercado, carteiras, posições, lançamentos, cotações e alertas. O usuário é criado ou localizado pelo identificador recebido do Telegram em conversa privada.

## Configuração

Para executar fora do Docker, disponibilize as variáveis no ambiente do terminal ou da IDE. Use Java 21 e Maven. Configure `DB_HOST` como URL JDBC do MySQL, `DB_USERNAME`, `DB_PASSWORD`, `TELEGRAM_ENABLED`, `TELEGRAM_TOKEN`, `BRAPI_TOKEN`, `OLLAMA_URL` e `LLM_MODEL`. Consulte `.env.example` na raiz. O token Brapi pode ser necessário conforme o ativo e o plano; sem ele a API pode recusar consultas.

## Docker Compose

Na raiz do repositório, copie `.env.example` para `.env` e configure as senhas do banco, o token da Brapi e o token do bot. Configure `TELEGRAM_ENABLED=true` para receber mensagens e alertas. O projeto tem um único arquivo Compose (`docker/docker-compose.yml`) e executa o Ollama na GPU NVIDIA. Antes de iniciar, instale um driver NVIDIA compatível e o NVIDIA Container Toolkit, e configure o Docker conforme a [documentação do Ollama](https://docs.ollama.com/docker).

```bash
docker-compose --env-file .env -f docker/docker-compose.yml up -d mysql ollama
docker-compose --env-file .env -f docker/docker-compose.yml exec ollama ollama pull qwen3:4b-instruct-2507-q4_K_M
docker-compose --env-file .env -f docker/docker-compose.yml up -d --build core
docker-compose --env-file .env -f docker/docker-compose.yml logs -f core
```

Depois de configurar o `.env`, também é possível executar `bash docker/setup.sh`. O script usa o Compose deste repositório, constrói o core, inicia MySQL e Ollama, aguarda o Ollama e baixa o modelo definido por `LLM_MODEL` antes de iniciar o core. Ele aceita `docker compose` e `docker-compose`, sem baixar configurações externas.

Após enviar uma mensagem ao bot, confira a coluna `PROCESSOR` com `docker-compose --env-file .env -f docker/docker-compose.yml exec ollama ollama ps`. A distribuição do processamento entre CPU e GPU depende da memória disponível e do modelo. O modelo permanece carregado por 15 minutos após o uso; ajuste `OLLAMA_KEEP_ALIVE` no `.env` se necessário. O primeiro download e a primeira resposta após o carregamento podem demorar.

O MySQL e o Ollama ficam disponíveis apenas no localhost; o banco e os modelos ficam em volumes Docker. Para parar sem apagar os dados, use `docker-compose --env-file .env -f docker/docker-compose.yml down`.

Com o banco disponível:

```bash
mvn -pl backend/ms-core test
mvn -pl backend/ms-core spring-boot:run
```

O endereço padrão é `http://localhost:8080/ms-quantia`.

**Banco existente:** não há migração automática dos registros antigos para o novo modelo. O identificador `id_usuario` da tabela `usuario` precisa ser gerado automaticamente pelo banco para permitir o cadastro de novos usuários do Telegram. Usuários existentes sem Telegram associado não são vinculados automaticamente. A configuração atual usa `spring.jpa.hibernate.ddl-auto=update`, que altera o esquema ao iniciar. Faça backup e teste primeiro em um banco separado.

## API

O contrato usado pelo gerador está em `backend/ms-core/src/main/resources/swagger-ui/swagger.yaml`. O Maven gera as interfaces e os DTOs na fase `generate-sources`, dentro de `target/generated-sources/swagger`; não edite os arquivos gerados. A documentação interativa fica em `http://localhost:8080/ms-quantia/swagger-ui.html` e o OpenAPI gerado em `/ms-quantia/v3/api-docs`.

A API fica desabilitada por padrão; configure `QUANTIA_API_ENABLED=true` para habilitar os controladores. As rotas de usuário, carteiras e alertas exigem o cabeçalho `X-Telegram-User-Id` com o identificador de um usuário que já iniciou uma conversa privada. As APIs não têm autenticação ou controle de acesso.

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
| `POST /v1/meus-alertas` | Criar alerta |
| `POST /v1/meus-alertas/{id}/cancelar` | Cancelar alerta |

Exemplo de lançamento: `{"ticket":"PETR4","tipo":"ENTRADA","quantidade":10,"precoUnitario":35.50}`. Use `SAIDA` para venda. O saldo é verificado em ordem cronológica: uma venda não pode deixar a posição negativa na data informada nem em lançamentos posteriores. No mesmo instante, os lançamentos já registrados são considerados primeiro. O preço do lançamento aceita até duas casas decimais. A data é opcional e, quando omitida, usa o horário do servidor.

Exemplo de alerta: `{"ticket":"PETR4","condicao":"MAIOR_IGUAL","precoAlvo":40.00}`. As condições disponíveis são `MAIOR`, `MAIOR_IGUAL`, `MENOR`, `MENOR_IGUAL` e `IGUAL`.

Exemplo de cotação manual: `{"ticket":"PETR4","preco":40.10,"fonte":"manual"}`. A data é opcional. Uma cotação deve informar o horário real do preço para que alertas não usem dados antigos.

## Telegram e IA

O Telegram é o canal de conversa com a inteligência financeira do Quant.IA. Configure `TELEGRAM_ENABLED=true`, `TELEGRAM_TOKEN`, `OLLAMA_URL` e `LLM_MODEL` com um modelo instalado no Ollama.

Pedidos completos no formato abaixo são executados diretamente pelo serviço de carteira, sem depender da escolha de ferramenta pelo modelo. A confirmação só é retornada após o registro; saldo insuficiente ou carteira de outro usuário são rejeitados:

```text
Registre uma compra de 10 unidades de PETR4 por R$ 35,50 cada na carteira de ID 1.
Registre a venda de 3 unidades de PETR4 por R$ 40,00 cada na carteira de ID 1.
```

Esses comandos registram a data atual. Cadastre o ativo antes de registrar operações. Outras formas de pedido passam pelo modelo e podem exigir esclarecimento ou não executar a ferramenta; confira a resposta e os lançamentos. A IA local pode produzir respostas incorretas.

Para reduzir o processamento, o histórico enviado ao modelo usa uma janela de 12 mensagens por padrão. Configure `IA_MAX_MENSAGENS` no `.env` para alterá-la: valores menores reduzem o contexto disponível, e valores maiores exigem mais processamento. As respostas das ferramentas são devolvidas diretamente, evitando uma nova chamada ao modelo. O bot também responde a saudações simples e ao comando `/ajuda` sem consultar a IA.

Quando reconhece um pedido de alteração ou uma consulta às próprias carteiras ou alertas, o core verifica se houve execução de uma ferramenta de alteração ou de consulta, respectivamente. Essa identificação é baseada em palavras e não cobre todas as formas de expressão, portanto não elimina o risco de respostas incorretas nem garante que a ferramenta escolhida corresponda ao pedido.

Ao iniciar uma conversa privada ou enviar a primeira mensagem, o core cria ou localiza automaticamente o usuário pelo identificador do Telegram. A IA recebe o identificador interno desse usuário para consultar e alterar suas carteiras e alertas; não é necessário cadastro no site nem código de vínculo.

As APIs HTTP ficam disponíveis quando habilitadas. O cabeçalho que informa o usuário é apenas um identificador: qualquer cliente com acesso à API pode informá-lo. O acesso ao próprio Telegram usa o token configurado no core.

Para verificar a integração com um Ollama local já iniciado, execute `QUANTIA_TEST_OLLAMA=true mvn -pl backend/ms-core -Dtest=ConversaOllamaIntegrationTest test`. Os demais testes não dependem do modelo estar em execução.

## Cotações e alertas

Ao consultar um preço pelo chat, o serviço busca a cotação na Brapi. Com o Telegram habilitado, a cada 60 segundos ele consulta uma vez cada ativo com alertas ativos, salva o preço e avalia os alertas correspondentes. Uma falha na consulta impede a avaliação daquele ativo na rodada. Por padrão, cotações com mais de 15 minutos não disparam alertas; `quantia.alertas.intervalo-ms` e `quantia.alertas.maximo-minutos-cotacao` ajustam esses limites. A coleta é por polling, não um fluxo contínuo: o preço e a disponibilidade dependem da Brapi e podem ter atraso. Os alertas disparam uma vez; em caso de falha logo após o envio ao Telegram, uma tentativa posterior pode repetir a mensagem. Para usar exclusivamente cotações cadastradas manualmente, configure `quantia.alertas.coletar-brapi=false`.

Se o nome ou ticker informado não corresponder a uma cotação, o bot pesquisa alternativas na Brapi e pede o ticker para confirmação. A busca pode sugerir nomes parecidos, mas não identifica automaticamente a empresa desejada.

Antes de criar alertas ou registrar operações para um ativo, cadastre-o informando ticket, nome e tipo pela API ou pelo chat. Na API, `GET /v1/mercado/cotacoes/{ticket}` retorna a última cotação salva; `POST /v1/mercado/cotacoes` registra uma cotação manual.

## Recursos computacionais

O Compose limita RAM/CPU do MySQL a 1 GiB/1 CPU, core a 1 GiB/2 CPUs e Ollama a 6 GiB/4 CPUs. São tetos de uso, não consumo garantido. Ajuste `MYSQL_MEMORY_LIMIT`, `MYSQL_CPUS`, `CORE_MEMORY_LIMIT`, `CORE_CPUS`, `OLLAMA_MEMORY_LIMIT` e `OLLAMA_CPUS` no `.env` conforme a máquina. O limite RAM não limita a VRAM. Memória insuficiente pode encerrar o container; limites de CPU podem aumentar a latência.

O Ollama carrega um modelo e processa uma geração por vez, com fila de até oito solicitações. O core limita o heap a 65% da memória disponível e usa um pool de até cinco conexões de banco. A listagem de nomes das carteiras no chat não carrega os lançamentos.

O histórico mantém até 12 mensagens por conversa e até 200 conversas. Após 30 minutos sem atividade, o histórico expira e é removido no próximo acesso ao repositório de memória. Ao atingir o limite, a conversa menos recente é removida. Ajuste `IA_MAX_CONVERSAS` e `IA_MEMORIA_TTL_MINUTOS`; as carteiras e operações no MySQL permanecem salvas.

Na revisão local, o modelo de 4 bilhões de parâmetros ocupou aproximadamente 3,5 GiB de RAM no Ollama e 2,7 GiB de VRAM ocupada na GPU durante uso. Essas medições são pontuais, anteriores aos novos limites, e variam com hardware, modelo e contexto. O projeto exige alguns GiB de memória; não promete consumo muito baixo nem latência fixa. A primeira resposta com o modelo descarregado é mais lenta. As mensagens do Telegram são processadas em sequência; o projeto prioriza uso pessoal e mantém uma geração por vez no modelo.

Alertas rejeitam preços com mais de 15 minutos por padrão. Um plano Brapi com atraso maior pode impedir disparos; ajuste a tolerância conscientemente. Uma falha entre envio ao Telegram e confirmação no banco pode repetir o aviso. Não há retenção automática das cotações persistidas.

### Ajustes de desempenho da LLM

O Ollama usa Flash Attention e cache KV `q8_0`, mantendo contexto de 4096 tokens. O cache em 8 bits reduz o uso de memória do contexto, mas pode alterar a precisão; configure `OLLAMA_KV_CACHE_TYPE=f16` para usar o cache sem quantização. Consulte a [documentação do Ollama](https://docs.ollama.com/faq#how-can-i-set-the-quantization-type-for-the-kv-cache).

O limite padrão de saída é 256 tokens e o modelo usa quatro threads de CPU. Configure `LLM_NUM_PREDICT` se precisar de respostas mais longas e `LLM_NUM_THREAD` conforme o hardware. Uma resposta que alcance o teto pode ser truncada. O histórico continua limitado, e o modelo permanece carregado por 15 minutos: manter o modelo em memória reduz a demora nas próximas solicitações, mas ocupa RAM/VRAM nesse período.

Consultas explícitas como `minhas carteiras`, `liste meus alertas`, `mostre a carteira de ID 1` e `qual é a cotação de PETR4?` acessam diretamente as ferramentas, sem gerar texto com a LLM. Cotações são consultadas na fonte a cada pedido; não há cache de preços nessa rota.

O Compose configura rotação de logs (três arquivos de até 10 MB por serviço) e o MySQL usa buffer InnoDB de 256 MB e até 30 conexões. A imagem do core executa com usuário sem privilégios administrativos. Os limites novos só passam a valer após recriar os containers; não remova os volumes para aplicar a configuração.

Em uma medição isolada, com o modelo já carregado e uma pergunta de duas frases enviada diretamente à API Ollama, foram observados 3,04 a 3,35 segundos e aproximadamente 28 tokens/s após esses ajustes; antes, uma solicitação quente equivalente levou 3,94 segundos (23 tokens/s). São poucas amostras, com respostas que variam: não representam garantia de latência nem medição completa do Telegram. O Docker reportou aproximadamente 1,4 GiB de memória no container do Ollama após o teste, contra 3,5 GiB observados antes; page cache e o estado de carregamento influenciam essa leitura. A GPU continua sendo usada parcialmente em conjunto com a CPU nesta RTX 2050 de 4 GB.

## Comportamento em falhas

Respostas longas são divididas em mensagens menores para envio ao Telegram, preservando os emojis. Uma falha na resposta de uma atualização não interrompe as demais mensagens do lote. Após processar o lote, o listener confirma seu recebimento: uma falha de envio é registrada no log e não provoca repetição automática das operações financeiras. Isso não garante entrega da resposta ao usuário nem deduplicação após uma queda do processo antes da confirmação do lote.

O cadastro de ativos rejeita nomes acima de 255 caracteres e tickers com caracteres inválidos. A consulta completa de uma carteira carrega as posições e os lançamentos em lote; a listagem de nomes no chat usa a consulta resumida.

### Alterações de carteira com ID explícito

Estes pedidos completos também usam diretamente o serviço de carteira, sem geração de texto pela LLM:

```text
Renomeie a carteira de ID 1 para Aposentadoria.
Exclua minha carteira de ID 1.
```

A exclusão remove a carteira e seus lançamentos. O ID sempre é consultado junto com o usuário autenticado pelo Telegram. Pedidos negados ou com instruções extras não correspondem ao formato direto e seguem o fluxo de interpretação da IA.

## Limites da validação

A suíte verifica cadastro, carteiras, compra/venda, saldo histórico, isolamento entre usuários, condições de alerta, cotações antigas/futuras e falhas simuladas de Brapi e Telegram. Há testes com o Ollama real para cadastro de ativo, criação/renomeação/exclusão de carteira, compra/venda e alertas. A consulta completa de uma carteira com três posições é verificada com limite de três consultas SQL, sem uma consulta adicional por posição.

Testes automatizados não cobrem todas as frases possíveis nem garantem ausência de alucinações. A entrega de alertas pelo Telegram real, limites do plano Brapi, recuperação após queda do processo e uso simultâneo por muitas pessoas exigem validação adicional. As APIs habilitadas não têm autenticação própria; o Compose as publica apenas no localhost. A unicidade de ticker é verificada na aplicação, mas ainda não existe restrição única no banco para impedir cadastros concorrentes. O esquema usa atualização automática do Hibernate, sem migrações versionadas.

### Resultado da revisão local

Na rodada de 10 de dezembro de 2026, `mvn -o verify` concluiu compilação, testes e empacotamento: 123 testes contabilizados, 115 executados com sucesso e oito cenários de Ollama ignorados por não habilitar `QUANTIA_TEST_OLLAMA`. As regressões novas cobrem saldo acumulado acima do limite de `int`, preços com expoentes extremos, métodos de entidades sem acesso a associações lazy, perguntas de cotação com acentos/pontuação, continuidade da escolha PN/ON e comandos com o nome do bot. O script de instalação passou por verificação de sintaxe e cenários com Docker simulado; os containers e os serviços externos não foram validados nesta rodada.

Na rodada de 9 de dezembro de 2026, `QUANTIA_TEST_OLLAMA=true mvn -o -q -pl backend/ms-core test` executou 106 testes, sem falhas, erros ou testes ignorados. Oito cenários de conversa foram executados com o Ollama habilitado; as integrações externas dos testes de alerta foram simuladas. As verificações de erro incluem HTTP 404/429, falha de rede, envio rejeitado, texto longo com emoji, saldo insuficiente e condições de preço. Os dados dos testes de persistência ficam em H2, não no MySQL pessoal.

O build Docker usa cache de dependências Maven pelo BuildKit. A primeira construção baixa as dependências; as seguintes podem reutilizá-las mesmo quando o código mudar.

### Nome obrigatório na criação de carteira

Ao receber `quero criar uma carteira`, o bot pergunta `Qual nome você quer dar à carteira?` e não grava nenhum cadastro nesse momento. O nome informado na resposta seguinte é verificado antes da criação. Também é possível solicitar `Crie uma carteira chamada Principal.`. A ferramenta rejeita nomes inventados pelo modelo ou ausentes da mensagem do usuário.

Perguntas como `qual o valor de bradesco` e `qual o preço do banco do brasil hoje?` são pesquisadas pelo nome. Se houver várias opções na Brapi (por exemplo, ações ordinárias, preferenciais ou lotes fracionários), o bot apresenta os tickers para escolha, sem assumir qual ativo o usuário deseja. O preço e o horário só são apresentados após consultar a cotação do ativo escolhido.

### Continuidade da consulta de cotação

A consulta mantém por conversa as opções encontradas e o ticker escolhido, por até 30 minutos e com limite de 200 conversas. Esse estado guarda identificadores, não preços. Por exemplo: `qual o valor da ação do Itaú` → `Itaú Unibanco` → escolha de `ITUB3` ou `ITUB4` (ou da classe, quando for inequívoca) → cotação. Perguntas como `qual o preço?` ou `quanto está?` consultam novamente a Brapi. Cancelar a consulta ou mudar de assunto encerra esse contexto; conversas diferentes não compartilham a seleção.

Na simulação local também foi verificado, com a Brapi real, o fluxo Itaú → Itaú Unibanco → ação preferencial → cotação → acompanhamento → pesquisa por Itaú banco. As operações da carteira permanecem nos serviços e ferramentas existentes, com nomes informados pelo usuário e validação no banco.

### Reconexão com o Telegram

O recebimento usa long polling de 30 segundos para aguardar novas mensagens, sem consultar continuamente o servidor. Em HTTP 429, o core espera pelo menos o tempo de `retry_after` informado pelo Telegram. Falhas de rede e erros temporários usam espera progressiva de 2, 4, 8, 16 e até 30 segundos; ao processar novas mensagens, esse intervalo é reiniciado. Encerrar o core libera imediatamente a espera.

Um erro 409 interrompe o recebimento e registra a orientação de verificar outra instância ou webhook; não execute a IDE e o container do core com o mesmo bot ao mesmo tempo. Erros 401/404 interrompem o recebimento até que a configuração de acesso seja corrigida e o core reiniciado. A recuperação não garante disponibilidade do serviço Telegram.
