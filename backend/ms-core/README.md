# Core do Quant.IA

O core mantém ativos de mercado, carteiras, posições, lançamentos, cotações e alertas. O dono das carteiras e dos alertas é identificado pelo `userId` do token de acesso do serviço de login.

## Configuração

Use Java 21 e Maven. Configure as variáveis indicadas em `.env.example` na raiz. `JWT_ACCESS_TOKEN` deve ser a mesma chave usada pelo serviço de login. Para o core, informe também `DB_HOST` como URL JDBC do MySQL, `DB_USERNAME` e `DB_PASSWORD`.

Com o banco disponível:

```bash
mvn -pl backend/ms-core test
mvn -pl backend/ms-core spring-boot:run
```

O endereço padrão é `http://localhost:8080/ms-quantia`. O serviço de login precisa estar configurado para emitir tokens com `userId` numérico.

**Banco existente:** o código anterior foi substituído, mas não há migração automática dos registros antigos para o novo modelo. A configuração atual usa `spring.jpa.hibernate.ddl-auto=update`, que altera o esquema ao iniciar. Faça backup e teste primeiro em um banco separado.

## API

As rotas abaixo exigem `Authorization: Bearer <token>`. O cadastro de ativos e cotações é restrito a administradores.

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
| `POST /v1/telegram/vinculo/codigo` | Gerar código temporário de vínculo |
| `DELETE /v1/telegram/vinculo` | Desvincular o Telegram |

Exemplo de lançamento: `{"ticket":"PETR4","tipo":"ENTRADA","quantidade":10,"precoUnitario":35.50}`. Use `SAIDA` para venda; a venda não pode superar o saldo atual. O preço do lançamento aceita até duas casas decimais. A data é opcional e, quando omitida, usa o horário do servidor.

Exemplo de alerta: `{"ticket":"PETR4","condicao":"MAIOR_IGUAL","precoAlvo":40.00}`. As condições disponíveis são `MAIOR`, `MAIOR_IGUAL`, `MENOR`, `MENOR_IGUAL` e `IGUAL`.

Exemplo de cotação manual: `{"ticket":"PETR4","preco":40.10,"fonte":"manual"}`. A data é opcional. Uma cotação deve informar o horário real do preço para que alertas não usem dados antigos.

## Telegram e IA

Defina `TELEGRAM_ENABLED=true` e `TELEGRAM_TOKEN` com o token do bot. Configure o Ollama em `OLLAMA_URL` e disponibilize o modelo configurado em `spring.ai.ollama.chat.model`.

1. Autentique-se no serviço de login e faça `POST /v1/telegram/vinculo/codigo` com o token de acesso.
2. Envie `/start CODIGO` ao bot em uma conversa privada. O código expira em cinco minutos e só pode ser usado uma vez.
3. Converse com o bot para consultar, criar, renomear ou excluir carteiras, registrar lançamentos, consultar cotações e administrar alertas.

O código de vínculo deve ser mantido privado. Para trocar de conta do Telegram, desvincule a anterior pela API e gere outro código.

## Cotações e alertas

As cotações são registradas pela API. Ainda não há coleta automática de um provedor externo.

Com o Telegram habilitado, os alertas são verificados a cada 60 segundos e disparam uma vez quando a condição é atendida. Por padrão, cotações com mais de 15 minutos não disparam alertas. O preço e a disponibilidade dependem do provedor e podem ter atraso. Em caso de falha logo após o envio ao Telegram, uma tentativa posterior pode repetir a mensagem.
