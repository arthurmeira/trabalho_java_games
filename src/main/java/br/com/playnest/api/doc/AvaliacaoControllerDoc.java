package br.com.playnest.api.doc;

import br.com.playnest.api.dto.AvaliacaoRequest;
import br.com.playnest.api.dto.AvaliacaoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.List;

@Tag(name = "Avaliações", description = "Operações de avaliações.")
public interface AvaliacaoControllerDoc {

    @Operation(summary = "Criar avaliação", description = "Aceita uma nota de 1 a 5. Cada usuário pode avaliar um jogo uma vez.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Registro criado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = AvaliacaoResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros ou dados inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Token ausente ou inválido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class))),
        @ApiResponse(responseCode = "409", description = "Conflito com uma regra de negócio",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    ResponseEntity<AvaliacaoResponse> criar(AvaliacaoRequest request);

    @SecurityRequirements
    @Operation(summary = "Listar avaliações", description = "Retorna a lista de avaliações cadastrados no sistema.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação concluída",
                content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = AvaliacaoResponse.class))))
    })
    List<AvaliacaoResponse> listar();

    @SecurityRequirements
    @Operation(summary = "Consultar avaliação", description = "Busca por ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação concluída",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = AvaliacaoResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros ou dados inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    AvaliacaoResponse buscar(@Parameter(description = "ID do registro") Long id);

    @Operation(summary = "Atualizar avaliação", description = "Altera a nota e o comentário da avaliação.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação concluída",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = AvaliacaoResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros ou dados inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Token ausente ou inválido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class))),
        @ApiResponse(responseCode = "409", description = "Conflito com uma regra de negócio",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    AvaliacaoResponse atualizar(@Parameter(description = "ID do registro") Long id, AvaliacaoRequest request);

    @Operation(summary = "Excluir avaliação", description = "Remove o registro pelo ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Registro removido",
                content = @Content),
        @ApiResponse(responseCode = "400", description = "Parâmetros ou dados inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Token ausente ou inválido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    void excluir(@Parameter(description = "ID do registro") Long id);

    @SecurityRequirements
    @Operation(summary = "Listar avaliações de um jogo", description = "Retorna as avaliações associadas ao jogo informado.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação concluída",
                content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = AvaliacaoResponse.class)))),
        @ApiResponse(responseCode = "400", description = "Parâmetros ou dados inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    List<AvaliacaoResponse> listarPorJogo(@Parameter(description = "ID do jogo") Long jogoId);
}
