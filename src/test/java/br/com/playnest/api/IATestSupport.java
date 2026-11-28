package br.com.playnest.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Utilitários dos testes de integração: obtêm tokens JWT reais pelo fluxo de login da API. */
final class IATestSupport {

    static final String ADMIN_EMAIL = "admin@playnest.local";
    static final String ADMIN_SENHA = "admin123";

    private IATestSupport() { }

    static String tokenAdmin(MockMvc mvc, ObjectMapper json) throws Exception {
        return login(mvc, json, ADMIN_EMAIL, ADMIN_SENHA);
    }

    static String tokenUsuario(MockMvc mvc, ObjectMapper json) throws Exception {
        String email = "usuario-" + UUID.randomUUID() + "@playnest.local";
        mvc.perform(post("/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("nome", "Usuário Teste", "email", email, "senha", "senha123"))))
                .andExpect(status().isCreated());
        return login(mvc, json, email, "senha123");
    }

    static String bearer(String token) {
        return "Bearer " + token;
    }

    private static String login(MockMvc mvc, ObjectMapper json, String email, String senha) throws Exception {
        String resposta = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", email, "senha", senha))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(resposta).get("token").asText();
    }
}
