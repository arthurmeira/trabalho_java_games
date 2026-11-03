package br.com.playnest.api.doc;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resposta de erro de autenticação ou de regra de negócio")
public record ErroApi(
        @Schema(example = "2026-01-01T12:00:00Z", format = "date-time") String timestamp,
        @Schema(example = "404") int status,
        @Schema(example = "Jogo não encontrado.") String mensagem
) {}
