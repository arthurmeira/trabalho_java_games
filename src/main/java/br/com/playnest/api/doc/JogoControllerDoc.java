package br.com.playnest.api.doc;

import br.com.playnest.api.dto.JogoRequest;
import br.com.playnest.api.dto.JogoResponse;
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

@Tag(name = "Jogos", description = "Operações de jogos.")
public interface JogoControllerDoc {

    @Operation(summary = "Criar jogo", description = "Aceita os IDs de categorias existentes. O jogo fica ativo por padrão. "
            + "Com autoDescricao=true, a descrição pode ser omitida e é gerada pela IA antes de salvar; "
            + "sem esse parâmetro, a descrição é obrigatória. Requer o perfil ADMIN.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Registro criado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = JogoResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros ou dados inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Token ausente, inválido ou sem perfil ADMIN", content = @Content),
        @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class))),
        @ApiResponse(responseCode = "503", description = "Falha da IA na geração automática; o jogo não é salvo",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    ResponseEntity<JogoResponse> criar(JogoRequest request,
            @Parameter(description = "Gera a descrição automaticamente com IA") boolean autoDescricao);

    @SecurityRequirements
    @Operation(summary = "Listar jogos", description = "Retorna a lista de jogos cadastrados no sistema.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação concluída",
                content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = JogoResponse.class))))
    })
    List<JogoResponse> listar();

    @SecurityRequirements
    @Operation(summary = "Consultar jogo", description = "Busca por ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação concluída",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = JogoResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros ou dados inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    JogoResponse buscar(@Parameter(description = "ID do registro") Long id);

    @Operation(summary = "Atualizar jogo", description = "Substitui os dados e as categorias do jogo. Requer o perfil ADMIN.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação concluída",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = JogoResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros ou dados inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Token ausente, inválido ou sem perfil ADMIN", content = @Content),
        @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    JogoResponse atualizar(@Parameter(description = "ID do registro") Long id, JogoRequest request);

    @Operation(summary = "Excluir jogo", description = "Remove o registro pelo ID. Requer o perfil ADMIN.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Registro removido",
                content = @Content),
        @ApiResponse(responseCode = "400", description = "Parâmetros ou dados inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Token ausente, inválido ou sem perfil ADMIN", content = @Content),
        @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    void excluir(@Parameter(description = "ID do registro") Long id);
}
