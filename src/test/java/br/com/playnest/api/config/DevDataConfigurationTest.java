package br.com.playnest.api.config;

import br.com.playnest.api.ai.JogoAIAssistant;
import br.com.playnest.api.exception.FalhaIAException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DevDataConfigurationTest {

    private final JogoAIAssistant assistente = mock(JogoAIAssistant.class);

    @Test
    void porPadraoMantemDescricaoEstatica() {
        String descricao = DevDataConfiguration.descricaoDemonstracao(false, assistente, "Jogo", BigDecimal.ONE, "Estática");

        assertThat(descricao).isEqualTo("Estática");
        verifyNoInteractions(assistente);
    }

    @Test
    void usaDescricaoDaIaQuandoHabilitada() {
        when(assistente.gerarDescricao(anyString(), any())).thenReturn("Gerada pela IA");

        assertThat(DevDataConfiguration.descricaoDemonstracao(true, assistente, "Jogo", BigDecimal.ONE, "Estática"))
                .isEqualTo("Gerada pela IA");
    }

    @Test
    void usaDescricaoEstaticaQuandoIaFalha() {
        when(assistente.gerarDescricao(anyString(), any())).thenThrow(new FalhaIAException("sem chave"));

        assertThat(DevDataConfiguration.descricaoDemonstracao(true, assistente, "Jogo", BigDecimal.ONE, "Estática"))
                .isEqualTo("Estática");
    }
}
