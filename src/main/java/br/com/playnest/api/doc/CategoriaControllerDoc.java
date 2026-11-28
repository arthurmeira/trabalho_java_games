package br.com.playnest.api.doc;

import br.com.playnest.api.dto.CategoriaRequest;
import br.com.playnest.api.dto.CategoriaResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.List;

@Tag(name = "Categorias", description = "Operações de categorias.")
public interface CategoriaControllerDoc {

    @Operation(summary = "Criar categoria", description = "O nome da categoria deve ser único. Requer o perfil ADMIN.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Registro criado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = CategoriaResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros ou dados inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Token ausente, inválido ou sem perfil ADMIN", content = @Content),
        @ApiResponse(responseCode = "409", description = "Conflito com uma regra de negócio",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    ResponseEntity<CategoriaResponse> criar(CategoriaRequest request);

    @SecurityRequirements
    @Operation(summary = "Listar categorias", description = "Retorna a lista de categorias cadastrados no sistema.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação concluída",
                content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = CategoriaResponse.class))))
    })
    List<CategoriaResponse> listar();

    @Operation(summary = "Sugerir categorias com IA",
            description = "Retorna três sugestões de categorias relacionadas ao termo, em um array JSON. "
                    + "As sugestões não são gravadas no banco. Requer o perfil ADMIN.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sugestões geradas",
                content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = String.class)),
                        examples = @ExampleObject(value = "[\"Sobrevivência\", \"Sandbox\", \"Aventura\"]"))),
        @ApiResponse(responseCode = "400", description = "Parâmetros inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Token ausente, inválido ou sem perfil ADMIN", content = @Content),
        @ApiResponse(responseCode = "503", description = "IA indisponível ou resposta em formato inválido",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    List<String> sugerir(@Parameter(description = "Termo ou título de jogo (até 100 caracteres)", example = "Minecraft") String termo);

    @SecurityRequirements
    @Operation(summary = "Consultar categoria", description = "Busca por ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação concluída",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = CategoriaResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros ou dados inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    CategoriaResponse buscar(@Parameter(description = "ID do registro") Long id);

    @Operation(summary = "Atualizar categoria", description = "Altera o nome e a descrição da categoria. Requer o perfil ADMIN.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação concluída",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = CategoriaResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros ou dados inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Token ausente, inválido ou sem perfil ADMIN", content = @Content),
        @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class))),
        @ApiResponse(responseCode = "409", description = "Conflito com uma regra de negócio",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    CategoriaResponse atualizar(@Parameter(description = "ID do registro") Long id, CategoriaRequest request);

    @Operation(summary = "Excluir categoria", description = "Remove o registro pelo ID. Requer o perfil ADMIN.")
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
