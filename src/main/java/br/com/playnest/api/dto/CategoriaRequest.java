package br.com.playnest.api.dto;
import jakarta.validation.constraints.*;
public record CategoriaRequest(@NotBlank @Size(max = 80) String nome, @Size(max = 255) String descricao) { }
