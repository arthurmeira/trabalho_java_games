package br.com.playnest.api.doc;

import br.com.playnest.api.dto.BibliotecaJogoRequest;
import br.com.playnest.api.dto.BibliotecaJogoResponse;
import br.com.playnest.api.dto.BibliotecaResponse;
import br.com.playnest.api.entity.StatusJogoBiblioteca;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.List;

@Tag(name = "Bibliotecas", description = "Consulta de bibliotecas e gerenciamento dos jogos vinculados.")
public interface BibliotecaControllerDoc {

    @Operation(summary = "Listar bibliotecas", description = "Retorna as bibliotecas cadastradas e seus jogos.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação concluída",
                content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = BibliotecaResponse.class)))),
        @ApiResponse(responseCode = "403", description = "Token ausente ou inválido", content = @Content)
    })
    List<BibliotecaResponse> listar();

    @Operation(summary = "Consultar biblioteca de um usuário", description = "Retorna a biblioteca e os jogos vinculados ao usuário informado.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação concluída",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = BibliotecaResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros ou dados inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Token ausente ou inválido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    BibliotecaResponse buscarPorUsuario(@Parameter(description = "ID do usuário") Long usuarioId);

    @Operation(summary = "Adicionar jogo à biblioteca", description = "O status inicial padrão é NAO_INICIADO.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Registro criado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = BibliotecaJogoResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros ou dados inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Token ausente ou inválido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class))),
        @ApiResponse(responseCode = "409", description = "Conflito com uma regra de negócio",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    ResponseEntity<BibliotecaJogoResponse> adicionarJogo(@Parameter(description = "ID do usuário") Long usuarioId,
                                                       BibliotecaJogoRequest request);

    @Operation(summary = "Alterar status de um jogo", description = "Atualiza o progresso usando o ID do vínculo com a biblioteca.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação concluída",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = BibliotecaJogoResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros ou dados inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Token ausente ou inválido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    BibliotecaJogoResponse atualizarStatus(@Parameter(description = "ID do vínculo") Long vinculoId,
                                           @Parameter(description = "Novo status") StatusJogoBiblioteca status);

    @Operation(summary = "Remover jogo da biblioteca", description = "Exclui o vínculo entre o jogo e a biblioteca.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Registro removido",
                content = @Content),
        @ApiResponse(responseCode = "400", description = "Parâmetros ou dados inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Token ausente ou inválido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    void removerJogo(@Parameter(description = "ID do vínculo") Long vinculoId);
}
