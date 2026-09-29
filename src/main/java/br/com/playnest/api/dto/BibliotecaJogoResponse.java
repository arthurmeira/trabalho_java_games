package br.com.playnest.api.dto;
import br.com.playnest.api.entity.StatusJogoBiblioteca;
import java.time.LocalDateTime;
public record BibliotecaJogoResponse(Long id, Long jogoId, String tituloJogo, StatusJogoBiblioteca status, LocalDateTime dataAdicao) { }
