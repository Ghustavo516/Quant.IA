# Core do Quant.IA

O core mantém ativos de mercado, carteiras, posições, lançamentos, cotações e alertas. O usuário é criado ou localizado pelo identificador recebido do Telegram em conversa privada.

## Configuração

Use Java 21 e Maven. Configure `DB_HOST` como URL JDBC do MySQL, `DB_USERNAME`, `DB_PASSWORD`, `TELEGRAM_ENABLED`, `TELEGRAM_TOKEN`, `OLLAMA_URL` e `LLM_MODEL`.

Com o banco disponível:

```bash
mvn -pl backend/ms-core test
mvn -pl backend/ms-core spring-boot:run
```

O endereço padrão é `http://localhost:8080/ms-quantia`.

**Banco existente:** não há migração automática dos registros antigos para o novo modelo. O identificador `id_usuario` da tabela `usuario` precisa ser gerado automaticamente pelo banco para permitir o cadastro de novos usuários do Telegram. Usuários existentes sem Telegram associado não são vinculados automaticamente. A configuração atual usa `spring.jpa.hibernate.ddl-auto=update`, que altera o esquema ao iniciar. Faça backup e teste primeiro em um banco separado.

## API

O contrato dos endpoints atuais está em `src/main/resources/swagger-ui/quantia-api.yaml`. O Maven gera as interfaces e os DTOs na fase `generate-sources`, dentro de `target/generated-sources/swagger`; não edite os arquivos gerados. A documentação interativa fica em `http://localhost:8080/ms-quantia/swagger-ui.html` e o OpenAPI gerado em `/ms-quantia/v3/api-docs`. O arquivo original `src/main/resources/swagger-ui/swagger.yaml` foi preservado como referência histórica de rotas anteriores.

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

Exemplo de lançamento: `{"ticket":"PETR4","tipo":"ENTRADA","quantidade":10,"precoUnitario":35.50}`. Use `SAIDA` para venda; a venda não pode superar o saldo atual. O preço do lançamento aceita até duas casas decimais. A data é opcional e, quando omitida, usa o horário do servidor.

Exemplo de alertaDomain: `{"ticket":"PETR4","condicao":"MAIOR_IGUAL","precoAlvo":40.00}`. As condições disponíveis são `MAIOR`, `MAIOR_IGUAL`, `MENOR`, `MENOR_IGUAL` e `IGUAL`.

Exemplo de cotação manual: `{"ticket":"PETR4","preco":40.10,"fonte":"manual"}`. A data é opcional. Uma cotação deve informar o horário real do preço para que alertas não usem dados antigos.

## Telegram e IA

O Telegram é o canal de conversa com a inteligência financeira do Quant.IA. Configure `TELEGRAM_ENABLED=true`, `TELEGRAM_TOKEN`, `OLLAMA_URL` e `LLM_MODEL` com um modelo instalado no Ollama.

Ao iniciar uma conversa privada ou enviar a primeira mensagem, o core cria ou localiza automaticamente o usuário pelo identificador do Telegram. A IA recebe o identificador interno desse usuário para consultar e alterar suas carteiras e alertas; não é necessário cadastro no site nem código de vínculo.

As APIs HTTP para testes continuam disponíveis. O cabeçalho que informa o usuário é apenas um identificador: qualquer cliente com acesso à API pode informá-lo. O acesso ao próprio Telegram usa o token configurado no core.

Para verificar a integração com um Ollama local já iniciado, execute `QUANTIA_TEST_OLLAMA=true mvn -pl backend/ms-core -Dtest=ConversaOllamaIntegrationTest test`. Os demais testes não dependem do modelo estar em execução.

## Cotações e alertas

As cotações são registradas pela API. Ainda não há coleta automática de um provedor externo.

Com o Telegram habilitado, os alertas são verificados a cada 60 segundos e disparam uma vez quando a condição é atendida. Por padrão, cotações com mais de 15 minutos não disparam alertas. O preço e a disponibilidade dependem do provedor e podem ter atraso. Em caso de falha logo após o envio ao Telegram, uma tentativa posterior pode repetir a mensagem.
