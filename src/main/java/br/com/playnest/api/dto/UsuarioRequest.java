package br.com.playnest.api.dto;
import br.com.playnest.api.entity.Role;
import jakarta.validation.constraints.*;
public record UsuarioRequest(@NotBlank @Size(max = 120) String nome, @NotBlank @Email @Size(max = 150) String email, @NotBlank @Size(min = 6, max = 255) String senha, Role role) { }
