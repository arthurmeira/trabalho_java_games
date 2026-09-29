package br.com.playnest.api.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
public record JogoRequest(@NotBlank @Size(max = 160) String titulo, @NotBlank String descricao, @NotNull @DecimalMin("0.00") BigDecimal preco, LocalDate dataLancamento, Boolean ativo, Set<Long> categoriaIds) { }
