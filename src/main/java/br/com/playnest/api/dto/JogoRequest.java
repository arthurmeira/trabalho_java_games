package br.com.playnest.api.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
/**
 * A descrição só é obrigatória no grupo {@link DescricaoObrigatoria}: ele é aplicado na atualização
 * e no cadastro manual. No cadastro com {@code autoDescricao=true} a descrição é gerada pela IA.
 */
public record JogoRequest(@NotBlank @Size(max = 150) String titulo, @NotBlank(groups = JogoRequest.DescricaoObrigatoria.class) String descricao, @NotNull @DecimalMin("0.00") BigDecimal preco, LocalDate dataLancamento, Boolean ativo, Set<Long> categoriaIds) {
    /** Grupo de validação usado quando a descrição precisa ser informada pelo usuário. */
    public interface DescricaoObrigatoria { }
}
