package br.com.playnest.api.dto;
import java.time.LocalDateTime;
public record AvaliacaoResponse(Long id, Long usuarioId, String nomeUsuario, Long jogoId, String tituloJogo, Short nota, String comentario, LocalDateTime dataAvaliacao) { }
