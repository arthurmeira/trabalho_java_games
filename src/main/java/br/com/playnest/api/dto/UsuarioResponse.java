package br.com.playnest.api.dto;
import br.com.playnest.api.entity.Role;
public record UsuarioResponse(Long id, String nome, String email, Role role, Long bibliotecaId) { }
