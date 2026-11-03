package br.com.playnest.api.doc;

import br.com.playnest.api.dto.UsuarioRequest;
import br.com.playnest.api.dto.UsuarioResponse;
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

@Tag(name = "Usuários", description = "Operações de usuários.")
public interface UsuarioControllerDoc {

    @Operation(summary = "Criar usuário", description = "Cria também uma biblioteca. O perfil padrão é USUARIO. Requer o perfil ADMIN.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Registro criado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = UsuarioResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros ou dados inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Token ausente, inválido ou sem perfil ADMIN", content = @Content),
        @ApiResponse(responseCode = "409", description = "Conflito com uma regra de negócio",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    ResponseEntity<UsuarioResponse> criar(UsuarioRequest request);

    @Operation(summary = "Listar usuários", description = "Retorna a lista de usuários cadastrados no sistema. Requer o perfil ADMIN.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação concluída",
                content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = UsuarioResponse.class)))),
        @ApiResponse(responseCode = "403", description = "Token ausente, inválido ou sem perfil ADMIN", content = @Content)
    })
    List<UsuarioResponse> listar();

    @Operation(summary = "Consultar usuário", description = "Busca por ID. Requer o perfil ADMIN.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação concluída",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = UsuarioResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros ou dados inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Token ausente, inválido ou sem perfil ADMIN", content = @Content),
        @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    UsuarioResponse buscar(@Parameter(description = "ID do registro") Long id);

    @Operation(summary = "Atualizar usuário", description = "Atualiza os dados e a senha. Quando omitido, o perfil atual é preservado. Requer o perfil ADMIN.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação concluída",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = UsuarioResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros ou dados inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Token ausente, inválido ou sem perfil ADMIN", content = @Content),
        @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class))),
        @ApiResponse(responseCode = "409", description = "Conflito com uma regra de negócio",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    UsuarioResponse atualizar(@Parameter(description = "ID do registro") Long id, UsuarioRequest request);

    @Operation(summary = "Excluir usuário", description = "Remove o registro pelo ID. Requer o perfil ADMIN.")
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
