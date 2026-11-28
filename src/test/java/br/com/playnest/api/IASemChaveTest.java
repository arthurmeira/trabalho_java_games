package br.com.playnest.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.model.chat.ChatModel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static br.com.playnest.api.IATestSupport.bearer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Sem OPENAI_API_KEY a aplicação inicia e as funcionalidades tradicionais continuam funcionando. */
@SpringBootTest(properties = "playnest.ia.openai.api-key=")
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class IASemChaveTest {

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private ApplicationContext context;

    @Test
    void aplicacaoIniciaSemChatModel() {
        assertThat(context.getBeanProvider(ChatModel.class).getIfAvailable()).isNull();
    }

    @Test
    void funcionalidadesTradicionaisContinuamDisponiveis() throws Exception {
        String admin = IATestSupport.tokenAdmin(mvc, json);

        mvc.perform(get("/api/jogos")).andExpect(status().isOk());
        mvc.perform(post("/api/jogos").header("Authorization", bearer(admin)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Sem IA\",\"descricao\":\"Cadastro manual.\",\"preco\":10}"))
                .andExpect(status().isCreated());
    }

    @Test
    void recursosDeIaRespondem503ComMensagemClara() throws Exception {
        String admin = IATestSupport.tokenAdmin(mvc, json);

        mvc.perform(get("/api/ia/test").param("prompt", "Olá").header("Authorization", bearer(admin)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.mensagem").value(containsString("OPENAI_API_KEY")));
        mvc.perform(post("/api/jogos").param("autoDescricao", "true").header("Authorization", bearer(admin))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"titulo\":\"Auto sem chave\",\"preco\":10}"))
                .andExpect(status().isServiceUnavailable());
    }
}
