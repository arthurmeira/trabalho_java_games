package br.com.playnest.api.doc;

import br.com.playnest.api.dto.LoginRequest;
import br.com.playnest.api.dto.LoginResponse;
import br.com.playnest.api.dto.RegistroRequest;
import br.com.playnest.api.dto.UsuarioResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "Autenticação", description = "Cadastro público e emissão de token JWT.")
public interface AuthControllerDoc {

    @SecurityRequirements
    @Operation(summary = "Registrar usuário", description = "Cria uma conta com perfil USUARIO e uma biblioteca vazia.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Registro criado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = UsuarioResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros ou dados inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "409", description = "Conflito com uma regra de negócio",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    ResponseEntity<UsuarioResponse> registrar(RegistroRequest request);

    @SecurityRequirements
    @Operation(summary = "Entrar", description = "Autentica por e-mail e senha e retorna o token JWT.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação concluída",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = LoginResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros ou dados inválidos", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "401", description = "E-mail ou senha incorretos",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroApi.class)))
    })
    LoginResponse login(LoginRequest request);
}
