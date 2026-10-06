package br.com.playnest.api.config;

import br.com.playnest.api.entity.Role;

public record JWTUsuarioData(Long usuarioId, String email, Role role) { }
