package br.com.playnest.api.dto;
import jakarta.validation.constraints.*;
public record AvaliacaoRequest(@NotNull Long usuarioId, @NotNull Long jogoId, @NotNull @Min(1) @Max(5) Short nota, @Size(max = 1000) String comentario) { }
