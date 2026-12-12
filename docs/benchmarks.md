# Avaliação e medições

Não há promessa de tempo de resposta ou consumo fixo. Separe a primeira resposta com o modelo descarregado das respostas com o modelo carregado.

Para comparar duas configurações, use o mesmo modelo/digest, hardware, mensagens e dados. Registre:

- Tarefas concluídas corretamente e alterações indevidas.
- Perguntas desnecessárias e continuidade após correções/mudança de assunto.
- Chamadas ao modelo, tokens de entrada/saída, duração total e espera na fila.
- Tempo Brapi/SQL e RAM/VRAM, com e sem modelo carregado.

Execute `mvn verify` para a suíte sem serviços externos. Para incluir os cenários optativos de Ollama: `QUANTIA_TEST_OLLAMA=true mvn -pl backend/ms-core -Dtest=ConversaOllamaIntegrationTest test`. Alguns cenários são resolvidos pelo caminho direto; não conte todos como evidência da interpretação pelo modelo.

Sugestões de avaliação manual com banco de teste: criar carteira em duas mensagens; trocar de assunto após pedir nome; registrar compra com data; corrigir quantidade antes de executar; escolher entre PETR3/PETR4; pedir cotação e depois alerta para o mesmo ativo; repetir atualização após reinício.

## Histórico anterior às mudanças atuais

As observações abaixo são registros históricos, não resultados da versão atual nem especificação de recursos necessários.

Na revisão local, o modelo de 4 bilhões de parâmetros ocupou aproximadamente 3,5 GiB de RAM no Ollama e 2,7 GiB de VRAM ocupada na GPU durante uso. Essas medições são pontuais, anteriores aos novos limites, e variam com hardware, modelo e contexto. O projeto exige alguns GiB de memória; não promete consumo muito baixo nem latência fixa. A primeira resposta com o modelo descarregado é mais lenta. As mensagens do Telegram são processadas em sequência; o projeto prioriza uso pessoal e mantém uma geração por vez no modelo.

Em uma medição isolada, com o modelo já carregado e uma pergunta de duas frases enviada diretamente à API Ollama, foram observados 3,04 a 3,35 segundos e aproximadamente 28 tokens/s após esses ajustes; antes, uma solicitação quente equivalente levou 3,94 segundos (23 tokens/s). São poucas amostras, com respostas que variam: não representam garantia de latência nem medição completa do Telegram. O Docker reportou aproximadamente 1,4 GiB de memória no container do Ollama após o teste, contra 3,5 GiB observados antes; page cache e o estado de carregamento influenciam essa leitura. A GPU continua sendo usada parcialmente em conjunto com a CPU nesta RTX 2050 de 4 GB.

Na rodada de 10 de dezembro de 2026, `mvn -o verify` concluiu compilação, testes e empacotamento: 123 testes contabilizados, 115 executados com sucesso e oito cenários de Ollama ignorados por não habilitar `QUANTIA_TEST_OLLAMA`. As regressões novas cobrem saldo acumulado acima do limite de `int`, preços com expoentes extremos, métodos de entidades sem acesso a associações lazy, perguntas de cotação com acentos/pontuação, continuidade da escolha PN/ON e comandos com o nome do bot. O script de instalação passou por verificação de sintaxe e cenários com Docker simulado; os containers e os serviços externos não foram validados nesta rodada.

Na rodada de 9 de dezembro de 2026, `QUANTIA_TEST_OLLAMA=true mvn -o -q -pl backend/ms-core test` executou 106 testes, sem falhas, erros ou testes ignorados. Oito cenários de conversa foram executados com o Ollama habilitado; as integrações externas dos testes de alerta foram simuladas. As verificações de erro incluem HTTP 404/429, falha de rede, envio rejeitado, texto longo com emoji, saldo insuficiente e condições de preço. Os dados dos testes de persistência ficam em H2, não no MySQL pessoal.

## Validação das melhorias em 10/12/2026

`mvn -o verify` concluiu compilação, testes e empacotamento: 164 testes contabilizados, 155 executados com sucesso, nove cenários Ollama desabilitados e nenhuma falha ou erro. O cenário real de compra em etapas com carteira por nome e data relativa foi executado separadamente com `QUANTIA_TEST_OLLAMA=true` e passou; usa H2 e Telegram desabilitado. Isso não é uma medição comparativa de desempenho nem validação do banco MySQL pessoal.

O perfil local tem configuração completa para desenvolvimento. Este repositório não inclui scripts de migração para bancos antigos; valide qualquer mudança de esquema em uma cópia isolada antes de usar o banco pessoal.
