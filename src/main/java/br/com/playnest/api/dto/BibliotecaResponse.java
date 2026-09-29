package br.com.playnest.api.dto;
import java.util.List;
public record BibliotecaResponse(Long id, Long usuarioId, List<BibliotecaJogoResponse> jogos) { }
