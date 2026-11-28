package br.com.playnest.api.doc;

import br.com.playnest.api.dto.IATextoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.math.BigDecimal;
import java.util.List;

/**
 * Documentação dos endpoints de IA. Os parâmetros são validados no IAService
 * (texto obrigatório, tamanho máximo e preço não negativo) antes de qualquer chamada à OpenAI.
 */
@Tag(name = "Inteligência Artificial", description = "Recursos de IA com LangChain4j e OpenAI. Exigem autenticação.")
public interface IAControllerDoc {

    @Operation(summary = "Testar a IA", description = "Envia um prompt livre ao modelo configurado. Requer usuário autenticado.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Resposta gerada",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = IATextoResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Token ausente ou inválido", content = @Content),
        @ApiResponse(responseCode = "503", description = "IA indisponível (sem chave, cota, limite, timeout ou falha de comunicação)",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    IATextoResponse testar(
            @Parameter(description = "Texto enviado ao modelo (até 500 caracteres)", example = "Olá")
            String prompt);

    @Operation(summary = "Gerar descrição de jogo",
            description = "Gera uma descrição de até 300 caracteres, em português, a partir do título e do preço. Requer o perfil ADMIN.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Descrição gerada",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = IATextoResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Token ausente, inválido ou sem perfil ADMIN", content = @Content),
        @ApiResponse(responseCode = "503", description = "IA indisponível",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    IATextoResponse gerarDescricao(
            @Parameter(description = "Título do jogo (até 150 caracteres)", example = "Minecraft") String titulo,
            @Parameter(description = "Preço do jogo (maior ou igual a 0)", example = "99.90")
            BigDecimal preco);

    @Operation(summary = "Sugerir categorias",
            description = "Retorna três sugestões de categorias em um array JSON. Não cria categorias no banco. Requer o perfil ADMIN.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sugestões geradas",
                content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = String.class)),
                        examples = @ExampleObject(value = "[\"Sobrevivência\", \"Sandbox\", \"Aventura\"]"))),
        @ApiResponse(responseCode = "400", description = "Parâmetros inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Token ausente, inválido ou sem perfil ADMIN", content = @Content),
        @ApiResponse(responseCode = "503", description = "IA indisponível ou resposta em formato inválido",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    List<String> sugerirCategorias(
            @Parameter(description = "Termo ou título de jogo (até 100 caracteres)", example = "Minecraft") String termo);

    @Operation(summary = "Comparar jogos",
            description = "Compara dois jogos em dois pequenos parágrafos (gênero, jogabilidade, características e perfil de jogador). Requer usuário autenticado.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Comparação gerada",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = IATextoResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Token ausente ou inválido", content = @Content),
        @ApiResponse(responseCode = "503", description = "IA indisponível",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    IATextoResponse compararJogos(
            @Parameter(description = "Título do primeiro jogo (até 150 caracteres)", example = "Minecraft") String jogoA,
            @Parameter(description = "Título do segundo jogo (até 150 caracteres)", example = "Terraria") String jogoB);
}
