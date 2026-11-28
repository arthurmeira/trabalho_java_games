package br.com.playnest.api;

import br.com.playnest.api.repository.JogoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.exception.RateLimitException;
import dev.langchain4j.model.chat.ChatModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static br.com.playnest.api.IATestSupport.bearer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Endpoints de IA, permissões e cadastro de jogos com ChatModel simulado (sem consumir créditos da OpenAI). */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class IAIntegracaoTest {

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private JogoRepository jogoRepository;
    @MockitoBean private ChatModel chatModel;

    private String admin;
    private String usuario;

    @BeforeEach
    void setUp() throws Exception {
        admin = IATestSupport.tokenAdmin(mvc, json);
        usuario = IATestSupport.tokenUsuario(mvc, json);
    }

    // ---------- Funcionalidades ----------

    @Test
    void testeDaIaRetornaTexto() throws Exception {
        when(chatModel.chat("Olá")).thenReturn("Olá! Como posso ajudar?");

        mvc.perform(get("/api/ia/test").param("prompt", "Olá").header("Authorization", bearer(usuario)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.texto").value("Olá! Como posso ajudar?"));
    }

    @Test
    void geraDescricao() throws Exception {
        when(chatModel.chat(anyString())).thenReturn("Construa e explore um mundo aberto feito de blocos.");

        mvc.perform(get("/api/ia/descricao").param("titulo", "Minecraft").param("preco", "99.90")
                        .header("Authorization", bearer(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.texto").value("Construa e explore um mundo aberto feito de blocos."));
    }

    @Test
    void sugereCategoriasComoArrayJson() throws Exception {
        when(chatModel.chat(anyString())).thenReturn("[\"Sobrevivência\", \"Sandbox\", \"Aventura\"]");

        mvc.perform(get("/api/ia/categorias").param("termo", "Minecraft").header("Authorization", bearer(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0]").value("Sobrevivência"));
        mvc.perform(get("/api/categorias/sugerir").param("termo", "Minecraft").header("Authorization", bearer(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[2]").value("Aventura"));
    }

    @Test
    void comparaJogos() throws Exception {
        when(chatModel.chat(anyString())).thenReturn("Primeiro parágrafo.\n\nSegundo parágrafo.");

        mvc.perform(get("/api/ia/comparar").param("jogoA", "Minecraft").param("jogoB", "Terraria")
                        .header("Authorization", bearer(usuario)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.texto").value("Primeiro parágrafo.\n\nSegundo parágrafo."));
    }

    // ---------- Validação e erros ----------

    @Test
    void validaParametros() throws Exception {
        mvc.perform(get("/api/ia/descricao").param("titulo", " ").param("preco", "10").header("Authorization", bearer(admin)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.erros.titulo").exists());
        mvc.perform(get("/api/ia/descricao").param("titulo", "Minecraft").param("preco", "-1").header("Authorization", bearer(admin)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.erros.preco").exists());
        mvc.perform(get("/api/ia/descricao").param("titulo", "Minecraft").param("preco", "abc").header("Authorization", bearer(admin)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.erros.preco").value("valor inválido"));
        mvc.perform(get("/api/ia/comparar").param("jogoA", "Minecraft").header("Authorization", bearer(usuario)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.erros.jogoB").value("parâmetro obrigatório"));
        mvc.perform(get("/api/categorias/sugerir").param("termo", "").header("Authorization", bearer(admin)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.erros.termo").exists());
        verify(chatModel, never()).chat(anyString());
    }

    @Test
    void falhaDaIaRetorna503() throws Exception {
        when(chatModel.chat(anyString())).thenThrow(new RateLimitException("Rate limit reached"));

        mvc.perform(get("/api/ia/test").param("prompt", "Olá").header("Authorization", bearer(usuario)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.mensagem").value(containsString("Limite de requisições")));
    }

    // ---------- Cadastro de jogos ----------

    @Test
    void cadastroManualMantemFuncionamentoAtual() throws Exception {
        mvc.perform(post("/api/jogos").header("Authorization", bearer(admin)).contentType(MediaType.APPLICATION_JSON)
                        .content(jogo("Jogo Manual", "Descrição escrita pelo administrador.")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.descricao").value("Descrição escrita pelo administrador."));
        verify(chatModel, never()).chat(anyString());
    }

    @Test
    void cadastroManualSemDescricaoRetorna400() throws Exception {
        long antes = jogoRepository.count();

        mvc.perform(post("/api/jogos").header("Authorization", bearer(admin)).contentType(MediaType.APPLICATION_JSON)
                        .content(jogo("Sem Descrição", null)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.descricao").exists());
        mvc.perform(post("/api/jogos").param("autoDescricao", "false").header("Authorization", bearer(admin))
                        .contentType(MediaType.APPLICATION_JSON).content(jogo("Sem Descrição", " ")))
                .andExpect(status().isBadRequest());
        assertThat(jogoRepository.count()).isEqualTo(antes);
    }

    @Test
    void cadastroComDescricaoAutomatica() throws Exception {
        when(chatModel.chat(anyString())).thenReturn("Descrição gerada pela IA.");

        String resposta = mvc.perform(post("/api/jogos").param("autoDescricao", "true").header("Authorization", bearer(admin))
                        .contentType(MediaType.APPLICATION_JSON).content(jogo("Jogo Automático", null)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.descricao").value("Descrição gerada pela IA."))
                .andReturn().getResponse().getContentAsString();

        long id = json.readTree(resposta).get("id").asLong();
        assertThat(jogoRepository.findById(id)).get().extracting("descricao").isEqualTo("Descrição gerada pela IA.");
    }

    @Test
    void falhaDaIaNoCadastroRetorna503ENaoSalva() throws Exception {
        when(chatModel.chat(anyString())).thenThrow(new RuntimeException("falha"));
        long antes = jogoRepository.count();

        mvc.perform(post("/api/jogos").param("autoDescricao", "true").header("Authorization", bearer(admin))
                        .contentType(MediaType.APPLICATION_JSON).content(jogo("Jogo Que Não Salva", null)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.mensagem").exists());
        assertThat(jogoRepository.count()).isEqualTo(antes);
    }

    @Test
    void atualizacaoContinuaExigindoDescricao() throws Exception {
        Long id = jogoRepository.findAll().get(0).getId();

        mvc.perform(put("/api/jogos/{id}", id).header("Authorization", bearer(admin)).contentType(MediaType.APPLICATION_JSON)
                        .content(jogo("Atualizado", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.descricao").exists());
    }

    // ---------- Permissões ----------

    @Test
    void endpointsDeIaNaoSaoAcessiveisAnonimamente() throws Exception {
        mvc.perform(get("/api/ia/test").param("prompt", "Olá")).andExpect(status().isForbidden());
        mvc.perform(get("/api/ia/descricao").param("titulo", "Minecraft").param("preco", "1")).andExpect(status().isForbidden());
        mvc.perform(get("/api/ia/categorias").param("termo", "Minecraft")).andExpect(status().isForbidden());
        mvc.perform(get("/api/ia/comparar").param("jogoA", "A").param("jogoB", "B")).andExpect(status().isForbidden());
        mvc.perform(get("/api/categorias/sugerir").param("termo", "Minecraft")).andExpect(status().isForbidden());
        mvc.perform(post("/api/jogos").param("autoDescricao", "true").contentType(MediaType.APPLICATION_JSON)
                .content(jogo("Anônimo", null))).andExpect(status().isForbidden());
        verify(chatModel, never()).chat(anyString());
    }

    @Test
    void operacoesAdministrativasDeIaExigemAdmin() throws Exception {
        mvc.perform(get("/api/ia/descricao").param("titulo", "Minecraft").param("preco", "1").header("Authorization", bearer(usuario)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/ia/categorias").param("termo", "Minecraft").header("Authorization", bearer(usuario)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/categorias/sugerir").param("termo", "Minecraft").header("Authorization", bearer(usuario)))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/jogos").param("autoDescricao", "true").header("Authorization", bearer(usuario))
                .contentType(MediaType.APPLICATION_JSON).content(jogo("Usuário", null))).andExpect(status().isForbidden());
        verify(chatModel, never()).chat(anyString());
    }

    @Test
    void cadastroDeCategoriaContinuaValidandoOCorpo() throws Exception {
        mvc.perform(post("/api/categorias").header("Authorization", bearer(admin)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.nome").exists());
    }

    @Test
    void leituraPublicaDeJogosECategoriasContinuaLiberada() throws Exception {
        mvc.perform(get("/api/jogos")).andExpect(status().isOk());
        mvc.perform(get("/api/categorias")).andExpect(status().isOk());
        Long id = jogoRepository.findAll().get(0).getId();
        mvc.perform(get("/api/jogos/{id}", id)).andExpect(status().isOk());
    }

    private String jogo(String titulo, String descricao) throws Exception {
        Map<String, Object> corpo = new HashMap<>();
        corpo.put("titulo", titulo);
        corpo.put("descricao", descricao);
        corpo.put("preco", 49.90);
        corpo.put("ativo", true);
        return json.writeValueAsString(corpo);
    }
}
