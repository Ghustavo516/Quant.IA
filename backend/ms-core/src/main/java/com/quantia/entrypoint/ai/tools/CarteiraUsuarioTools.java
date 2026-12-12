package com.quantia.entrypoint.ai.tools;

import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.infrastructure.ai.ResultadoFerramenta;
import com.quantia.infrastructure.idempotency.OperacoesIdempotentes;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class CarteiraUsuarioTools {

    private final CarteiraUsuarioUseCase useCase;

    @Autowired(required = false)
    private OperacoesIdempotentes operacoes;

    public CarteiraUsuarioTools(CarteiraUsuarioUseCase useCase) {
        this.useCase = useCase;
    }

    private String chave(Object... valores) {
        return Arrays.stream(valores).map(String::valueOf)
                .map(v -> v.length() + ":" + v).collect(Collectors.joining("|"));
    }

    private void selecionarCarteira(ToolContext contexto, CarteiraDomain carteira) {
        var estado = ResultadoFerramenta.estado(contexto);
        if (estado != null) {
            estado.carteira(carteira.getId(), carteira.getNome());
        }
    }

    private Long resolverCarteira(Long id, String nome, ToolContext contexto) {
        if (id != null) {
            return id;
        }
        if (nome != null && !nome.isBlank()) {
            String nomeNormalizado = nome.strip();
            var encontradas = useCase.listarResumo(ResultadoFerramenta.usuarioId(contexto)).stream()
                    .filter(c -> c.getNome().strip().equalsIgnoreCase(nomeNormalizado)).toList();
            if (encontradas.size() != 1) {
                throw new BadRequestException(encontradas.isEmpty()
                        ? "Não encontrei essa carteira. Qual carteira você quer usar?"
                        : "Há mais de uma carteira com esse nome. Informe o ID desejado.");
            }
            selecionarCarteira(contexto, encontradas.getFirst());
            return encontradas.getFirst().getId();
        }
        var estado = ResultadoFerramenta.estado(contexto);
        return estado == null ? null : estado.carteiraId();
    }

    @Tool(name = "listarMinhasCarteiras",
            returnDirect = false, resultConverter = RespostaTextoConverter.class,
            description = "Lista as carteiras do usuário atual.")
    public String listar(ToolContext context) {
        var carteiras = useCase.listarResumo(ResultadoFerramenta.usuarioId(context));
        if (carteiras.isEmpty()) {
            return "Você ainda não possui carteiras.";
        }
        return "Suas carteiras:\n" + carteiras.stream().map(carteira -> carteira.getId() + ": " + carteira.getNome())
                .collect(Collectors.joining("\n"));
    }

    @Tool(name = "consultarMinhaCarteira",
            returnDirect = false, resultConverter = RespostaTextoConverter.class,
            description = "Consulta as posições de uma carteira pelo ID.")
    public String consultar(@ToolParam(required = false, description = "ID da carteira, se conhecido") Long carteiraId,
                            @ToolParam(required = false, description = "Nome da carteira informado pelo usuário") String nomeCarteira,
                            ToolContext context) {
        try {
            carteiraId = resolverCarteira(carteiraId, nomeCarteira, context);
            if (carteiraId == null) {
                return ResultadoFerramenta.faltantes(context, "consultarMinhaCarteira", "Qual carteira você quer consultar?");
            }
            var carteira = useCase.consultarPosicoes(ResultadoFerramenta.usuarioId(context), carteiraId);
            var estado = ResultadoFerramenta.estado(context);
            if (estado != null) {
                estado.carteira(carteira.id(), carteira.nome());
            }
            if (carteira.posicoes().isEmpty()) {
                return "A carteira " + carteira.nome() + " ainda não tem posições.";
            }
            String posicoes = carteira.posicoes().stream()
                    .map(posicao -> posicao.ticket() + ": " + posicao.quantidade().stripTrailingZeros().toPlainString() + " unidade(s)")
                    .collect(Collectors.joining("\n"));
            return "Carteira " + carteira.nome() + ":\n" + posicoes;
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return "Carteira não encontrada.";
        }
    }

    @Tool(name = "criarCarteira",
            returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Cria uma carteira quando solicitado. Se faltar o nome, chame a ferramenta sem nome; " +
                    "ela perguntará. Se a pessoa responder depois com o nome, chame novamente com esse nome.")
    public String criar(@ToolParam(required = false, description = "Nome da carteira; omita se a pessoa ainda não informou") String nome, ToolContext context) {
        if (nome == null || nome.isBlank()) {
            var estado = ResultadoFerramenta.estado(context);
            if (estado != null) {
                estado.aguardarNome();
            }
            return ResultadoFerramenta.faltantes(context, "criarCarteira", "Qual nome você quer dar à carteira?");
        }
        return ResultadoFerramenta.alterar(operacoes, chave("criarCarteira", nome), "criarCarteira", context, () -> {
            CarteiraDomain carteira = useCase.criar(ResultadoFerramenta.usuarioId(context), nome);
            selecionarCarteira(context, carteira);
            return "Carteira " + carteira.getNome() + " criada com ID " + carteira.getId() + ".";
        }, () -> {
            var estado = ResultadoFerramenta.estado(context);
            if (estado != null) {
                estado.concluir();
            }
        });
    }

    @Tool(name = "renomearMinhaCarteira",
            returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Altera o nome de uma carteira do usuário quando ele informar o ID e o novo nome.")
    public String renomear(@ToolParam(description = "ID da carteira") Long carteiraId,
                           @ToolParam(description = "Novo nome") String nome, ToolContext context) {
        return ResultadoFerramenta.alterar(operacoes, chave("renomearMinhaCarteira", carteiraId, nome),
                "renomearMinhaCarteira", context, () -> {
                    CarteiraDomain carteira = useCase.renomear(ResultadoFerramenta.usuarioId(context), carteiraId, nome);
                    selecionarCarteira(context, carteira);
                    return "Carteira renomeada para " + carteira.getNome() + ".";
                });
    }

    @Tool(name = "excluirMinhaCarteira",
            returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Exclui a carteira e seus lançamentos. Use quando a pessoa disser excluir, apagar ou remover " +
                    "uma carteira e informar o nome. Exemplo: 'exclua minha carteira de renda variavel' chama esta ferramenta " +
                    "com carteiraId=12. Só confirme após o resultado da ferramenta.")
    public String excluir(@ToolParam(description = "ID da carteira") Long carteiraId, ToolContext context) {
        return ResultadoFerramenta.alterar(operacoes, chave("excluirMinhaCarteira", carteiraId),
                "excluirMinhaCarteira", context, () -> {
                    useCase.excluir(ResultadoFerramenta.usuarioId(context), carteiraId);
                    return "Carteira e lançamentos excluídos.";
                }, () -> {
            var estado = ResultadoFerramenta.estado(context);
            if (estado != null && carteiraId.equals(estado.carteiraId())) {
                estado.carteira(null, null);
            }
        });
    }

    @Tool(name = "registrarLancamentoCarteira",
            returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Registra cada compra ou venda solicitada, uma chamada por operação. Aceita dados parciais e " +
                    "pergunta os campos que faltarem. Para 'registre uma compra de 10 unidades de TEST4 por R$ 35,50 " +
                    "cada na carteira de ID 2', chame com tipo=ENTRADA, quantidade=10, ticket=TEST4, " +
                    "precoUnitario=35.50 e carteiraId=2. Para venda, use tipo=SAIDA. Se a pessoa disser que já " +
                    "comprou ou vendeu e pedir para registrar, preserve o ticker e o tipo informados mesmo que os " +
                    "outros dados venham em mensagens seguintes. Nunca invente dados nem confirme sem resultado.")
    public String registrar(@ToolParam(required = false, description = "ID da carteira conhecida") Long carteiraId,
                            @ToolParam(required = false, description = "Nome da carteira informado pelo usuário") String nomeCarteira,
                            @ToolParam(required = false, description = "Ticker explícito ou já selecionado") String ticket,
                            @ToolParam(required = false, description = "ENTRADA para compra ou SAIDA para venda") TipoOperacaoEnum tipo,
                            @ToolParam(required = false, description = "Quantidade informada, nunca estime") Integer quantidade,
                            @ToolParam(required = false, description = "Preço unitário informado pelo usuário") BigDecimal precoUnitario,
                            @ToolParam(required = false, description = "Data informada: hoje, ontem, anteontem, yyyy-MM-dd ou yyyy-MM-ddTHH:mm:ss. Omita se não informada.") String data,
                            ToolContext context) {
        try {
            var lancamento = prepararLancamento(carteiraId, nomeCarteira, ticket, tipo, quantidade,
                    precoUnitario, data, context);
            var faltantes = lancamento.faltantes();
            if (!faltantes.isEmpty()) {
                return ResultadoFerramenta.faltantes(context, "registrarLancamentoCarteira",
                        "Para registrar a operação, informe: " + String.join(", ", faltantes) + ".");
            }
            String chave = chave("registrarLancamentoCarteira", lancamento.carteiraId(), lancamento.ticket(),
                    lancamento.tipo(), lancamento.quantidade(), lancamento.preco(), lancamento.data());
            return ResultadoFerramenta.alterar(operacoes, chave, "registrarLancamentoCarteira", context, () -> {
                useCase.registrarLancamento(ResultadoFerramenta.usuarioId(context), lancamento.carteiraId(),
                        lancamento.ticket(), lancamento.tipo(), lancamento.quantidade(),
                        lancamento.preco(), lancamento.data());
                return "Lançamento registrado na carteira.";
            }, () -> {
                var estado = ResultadoFerramenta.estado(context);
                if (estado != null) {
                    estado.concluir();
                }
            });
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return ResultadoFerramenta.erro(context, "registrarLancamentoCarteira", exception.getMessage());
        }
    }

    private DadosLancamento prepararLancamento(Long carteiraId, String nomeCarteira, String ticket,
                                               TipoOperacaoEnum tipo, Integer quantidade, BigDecimal preco,
                                               String data, ToolContext context) {
        Long id = resolverCarteira(carteiraId, nomeCarteira, context);
        LocalDateTime dataInformada = InterpretadorDataLancamento.interpretar(data);
        var estado = ResultadoFerramenta.estado(context);
        if (estado == null) {
            return new DadosLancamento(id, ticket, tipo, quantidade, preco, dataInformada);
        }
        if (id != null) {
            estado.carteira(id, nomeCarteira);
        }
        estado.ticket(ticket);
        estado.lancamento(tipo, quantidade, preco, dataInformada);
        return new DadosLancamento(id, estado.ticket(), estado.tipo(), estado.quantidade(),
                estado.preco(), estado.data());
    }

    private record DadosLancamento(Long carteiraId, String ticket, TipoOperacaoEnum tipo,
                                  Integer quantidade, BigDecimal preco, LocalDateTime data) {

        private List<String> faltantes() {
            var faltantes = new ArrayList<String>();
            if (carteiraId == null) {
                faltantes.add("carteira");
            }
            if (ticket == null || ticket.isBlank()) {
                faltantes.add("ticker");
            }
            if (tipo == null) {
                faltantes.add("compra ou venda");
            }
            if (quantidade == null) {
                faltantes.add("quantidade");
            }
            if (preco == null) {
                faltantes.add("preço por unidade");
            }
            return faltantes;
        }
    }
}
