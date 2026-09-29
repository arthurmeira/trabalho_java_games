package br.com.playnest.api.dto;
import br.com.playnest.api.entity.StatusJogoBiblioteca;
import jakarta.validation.constraints.NotNull;
public record BibliotecaJogoRequest(@NotNull Long jogoId, StatusJogoBiblioteca status) { }
