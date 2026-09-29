package br.com.playnest.api.dto;
import java.math.BigDecimal; import java.time.LocalDate; import java.util.Set;
public record JogoResponse(Long id, String titulo, String descricao, BigDecimal preco, LocalDate dataLancamento, Boolean ativo, Set<String> categorias) { }
