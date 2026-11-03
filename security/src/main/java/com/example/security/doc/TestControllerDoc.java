package com.example.security.doc;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Test", description = "Testa se a API tá funcionando")
public interface TestControllerDoc {

    @Operation(
        summary = "Ao chamar esse endpoint ele será testado",
        description = "Retorna uma String com o texto: Testando segurança"
    )
    @ApiResponses(
            {
                @ApiResponse
                (
                    responseCode = "200",
                    description = "Retorna o texto",
                    content = @Content
                                (
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = String.class)
                                )
                ),
                @ApiResponse(responseCode = "401", description = "Não autorizado")
            }
    )
    String test();

}
