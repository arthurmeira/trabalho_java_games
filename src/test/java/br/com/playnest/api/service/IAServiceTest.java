package br.com.playnest.api.service;

import br.com.playnest.api.exception.FalhaIAException;
import br.com.playnest.api.exception.ParametroInvalidoException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.exception.AuthenticationException;
import dev.langchain4j.exception.LangChain4jException;
import dev.langchain4j.exception.RateLimitException;
import dev.langchain4j.exception.TimeoutException;
import dev.langchain4j.model.chat.ChatModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.net.ConnectException;
import java.net.http.HttpTimeoutException;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Testes unitários do IAService com ChatModel simulado (não consome créditos da OpenAI). */
class IAServiceTest {

    private ChatModel chatModel;
    private IAService service;

    @BeforeEach
    void setUp() {
        chatModel = mock(ChatModel.class);
        service = new IAService(Optional.of(chatModel), new ObjectMapper());
    }

    @Test
    void geraDescricaoPreenchendoOTemplateComTituloEPreco() {
        when(chatModel.chat(anyString())).thenReturn("  \"Construa e explore um mundo aberto feito de blocos.\"  ");

        String descricao = service.gerarDescricao("Minecraft", new BigDecimal("99.90"));

        assertThat(descricao).isEqualTo("Construa e explore um mundo aberto feito de blocos.");
        ArgumentCaptor<String> prompt = ArgumentCaptor.forClass(String.class);
        verify(chatModel).chat(prompt.capture());
        assertThat(prompt.getValue())
                .contains("Título: Minecraft")
                .contains("99,90")
                .contains("300 caracteres")
                .doesNotContain("{{");
    }

    @Test
    void limitaDescricaoA300Caracteres() {
        when(chatModel.chat(anyString())).thenReturn("palavra ".repeat(80));

        String descricao = service.gerarDescricao("Jogo longo", BigDecimal.TEN);

        assertThat(descricao).hasSizeLessThanOrEqualTo(IAService.LIMITE_DESCRICAO).endsWith("…");
    }

    @Test
    void sugereTresCategoriasEmJson() {
        when(chatModel.chat(anyString())).thenReturn("[\"Sobrevivência\", \"Sandbox\", \"Aventura\"]");

        assertThat(service.sugerirCategorias("Minecraft")).containsExactly("Sobrevivência", "Sandbox", "Aventura");
    }

    @Test
    void aceitaCategoriasDentroDeBlocoMarkdown() {
        when(chatModel.chat(anyString())).thenReturn("```json\n[\"RPG\", \"Ação\", \"Fantasia\", \"Extra\"]\n```");

        assertThat(service.sugerirCategorias("Elden Ring")).isEqualTo(List.of("RPG", "Ação", "Fantasia"));
    }

    @Test
    void recusaCategoriasEmFormatoInvalido() {
        when(chatModel.chat(anyString())).thenReturn("Sugiro Aventura, Ação e RPG.");

        assertThatThrownBy(() -> service.sugerirCategorias("Zelda"))
                .isInstanceOf(FalhaIAException.class)
                .hasMessageContaining("formato inválido");
    }

    @Test
    void recusaMenosDeTresCategorias() {
        when(chatModel.chat(anyString())).thenReturn("[\"Ação\", \"Ação\"]");

        assertThatThrownBy(() -> service.sugerirCategorias("Doom")).isInstanceOf(FalhaIAException.class);
    }

    @Test
    void comparaDoisJogos() {
        when(chatModel.chat(anyString())).thenReturn("Minecraft é um jogo de construção.\n\n\n\nTerraria é um jogo em 2D.");

        String comparacao = service.compararJogos("Minecraft", "Terraria");

        assertThat(comparacao).isEqualTo("Minecraft é um jogo de construção.\n\nTerraria é um jogo em 2D.");
        ArgumentCaptor<String> prompt = ArgumentCaptor.forClass(String.class);
        verify(chatModel).chat(prompt.capture());
        assertThat(prompt.getValue()).contains("\"Minecraft\"").contains("\"Terraria\"").contains("Perfil de jogador");
    }

    @Test
    void semChaveConfiguradaInformaQueAIaEstaIndisponivel() {
        IAService semChave = new IAService(Optional.empty(), new ObjectMapper());

        assertThatThrownBy(() -> semChave.testar("Olá"))
                .isInstanceOf(FalhaIAException.class)
                .hasMessageContaining("OPENAI_API_KEY");
    }

    @Test
    void respostaVaziaEhInvalida() {
        when(chatModel.chat(anyString())).thenReturn("   ");

        assertThatThrownBy(() -> service.testar("Olá")).isInstanceOf(FalhaIAException.class).hasMessageContaining("vazia");
    }

    @Test
    void traduzLimiteDeRequisicoes() {
        when(chatModel.chat(anyString())).thenThrow(new RateLimitException("Rate limit reached for requests"));

        assertThatThrownBy(() -> service.testar("Olá")).isInstanceOf(FalhaIAException.class).hasMessageContaining("Limite de requisições");
    }

    @Test
    void traduzCotaInsuficiente() {
        when(chatModel.chat(anyString())).thenThrow(new RateLimitException(
                "{\"error\": {\"message\": \"You exceeded your current quota\", \"code\": \"insufficient_quota\"}}"));

        assertThatThrownBy(() -> service.testar("Olá")).isInstanceOf(FalhaIAException.class).hasMessageContaining("sem saldo ou cota");
    }

    @Test
    void traduzChaveInvalida() {
        when(chatModel.chat(anyString())).thenThrow(new AuthenticationException("Incorrect API key provided"));

        assertThatThrownBy(() -> service.testar("Olá")).isInstanceOf(FalhaIAException.class).hasMessageContaining("chave da OpenAI é inválida");
    }

    @Test
    void traduzTimeout() {
        when(chatModel.chat(anyString())).thenThrow(new TimeoutException("timeout"));
        assertThatThrownBy(() -> service.testar("Olá")).hasMessageContaining("timeout");

        doThrow(new LangChain4jException(new RuntimeException(new HttpTimeoutException("request timed out"))))
                .when(chatModel).chat(anyString());
        assertThatThrownBy(() -> service.testar("Olá")).hasMessageContaining("timeout");
    }

    @Test
    void validaParametrosAntesDeChamarAIa() {
        assertThatThrownBy(() -> service.gerarDescricao(" ", BigDecimal.ONE))
                .isInstanceOf(ParametroInvalidoException.class).extracting("campo").isEqualTo("titulo");
        assertThatThrownBy(() -> service.gerarDescricao("Minecraft", new BigDecimal("-1")))
                .isInstanceOf(ParametroInvalidoException.class).extracting("campo").isEqualTo("preco");
        assertThatThrownBy(() -> service.sugerirCategorias("x".repeat(101)))
                .isInstanceOf(ParametroInvalidoException.class).hasMessageContaining("100");
        assertThatThrownBy(() -> service.compararJogos("Minecraft", null))
                .isInstanceOf(ParametroInvalidoException.class).extracting("campo").isEqualTo("jogoB");
        verifyNoInteractions(chatModel);
    }

    @Test
    void traduzFalhaDeComunicacao() {
        when(chatModel.chat(anyString())).thenThrow(new LangChain4jException(new RuntimeException(new ConnectException("Connection refused"))));

        assertThatThrownBy(() -> service.testar("Olá")).isInstanceOf(FalhaIAException.class).hasMessageContaining("Falha de comunicação");
    }
}
