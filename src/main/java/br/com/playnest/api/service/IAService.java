package br.com.playnest.api.service;

import br.com.playnest.api.ai.JogoAIAssistant;
import br.com.playnest.api.exception.FalhaIAException;
import br.com.playnest.api.exception.ParametroInvalidoException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.exception.AuthenticationException;
import dev.langchain4j.exception.ModelNotFoundException;
import dev.langchain4j.exception.RateLimitException;
import dev.langchain4j.exception.TimeoutException;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.input.PromptTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Regras da integração com IA: preenche os templates de prompt, chama o ChatModel
 * e valida/normaliza as respostas. Todas as falhas viram {@link FalhaIAException} (HTTP 503).
 */
@Slf4j
@Service
public class IAService implements JogoAIAssistant {

    public static final int LIMITE_DESCRICAO = 300;
    static final String MENSAGEM_SEM_CHAVE =
            "A integração com IA não está configurada. Defina a variável de ambiente OPENAI_API_KEY e reinicie a aplicação.";

    private static final int QUANTIDADE_CATEGORIAS = 3;
    private static final int TAMANHO_MAXIMO_CATEGORIA = 80;
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private final Optional<ChatModel> chatModel;
    private final ObjectMapper objectMapper;
    private final PromptTemplate templateDescricao;
    private final PromptTemplate templateCategorias;
    private final PromptTemplate templateComparacao;

    public IAService(Optional<ChatModel> chatModel, ObjectMapper objectMapper) {
        this.chatModel = chatModel;
        this.objectMapper = objectMapper;
        this.templateDescricao = carregarTemplate("prompts/gerar-descricao.st");
        this.templateCategorias = carregarTemplate("prompts/sugerir-categorias.st");
        this.templateComparacao = carregarTemplate("prompts/comparar-jogos.st");
        if (chatModel.isEmpty()) {
            log.info("OPENAI_API_KEY não configurada: os recursos de IA ficarão indisponíveis (HTTP 503).");
        }
    }

    /** Envia um prompt livre ao modelo. Usado pelo endpoint de teste. */
    public String testar(String prompt) {
        return executar(validarTexto("prompt", prompt, 500));
    }

    @Override
    public String gerarDescricao(String titulo, BigDecimal preco) {
        validarTexto("titulo", titulo, 150);
        if (preco == null) throw new ParametroInvalidoException("preco", "não deve ser nulo");
        if (preco.signum() < 0) throw new ParametroInvalidoException("preco", "deve ser maior ou igual a 0");
        String preenchido = templateDescricao.apply(Map.of(
                "titulo", titulo.trim(),
                "preco", NumberFormat.getCurrencyInstance(PT_BR).format(preco)
        )).text();
        String descricao = executar(preenchido)
                .replaceAll("\\s+", " ")
                .replaceAll("^[\"“”']+|[\"“”']+$", "")
                .trim();
        if (descricao.isEmpty()) throw new FalhaIAException("A IA retornou uma descrição vazia.");
        return limitar(descricao, LIMITE_DESCRICAO);
    }

    @Override
    public List<String> sugerirCategorias(String termo) {
        validarTexto("termo", termo, 100);
        String preenchido = templateCategorias.apply(Map.of("termo", termo.trim())).text();
        return lerCategorias(executar(preenchido));
    }

    @Override
    public String compararJogos(String jogoA, String jogoB) {
        validarTexto("jogoA", jogoA, 150);
        validarTexto("jogoB", jogoB, 150);
        String preenchido = templateComparacao.apply(Map.of("jogoA", jogoA.trim(), "jogoB", jogoB.trim())).text();
        return executar(preenchido).replaceAll("\\n\\s*\\n+", "\n\n");
    }

    /** Valida os parâmetros antes de chamar a IA, evitando consumo desnecessário de créditos. */
    private static String validarTexto(String campo, String valor, int tamanhoMaximo) {
        if (valor == null || valor.isBlank()) throw new ParametroInvalidoException(campo, "não deve estar em branco");
        if (valor.trim().length() > tamanhoMaximo) {
            throw new ParametroInvalidoException(campo, "deve ter no máximo " + tamanhoMaximo + " caracteres");
        }
        return valor.trim();
    }

    private String executar(String prompt) {
        ChatModel modelo = chatModel.orElseThrow(() -> new FalhaIAException(MENSAGEM_SEM_CHAVE));
        String resposta;
        try {
            resposta = modelo.chat(prompt);
        } catch (RuntimeException e) {
            throw traduzirFalha(e);
        }
        if (resposta == null || resposta.isBlank()) throw new FalhaIAException("A IA retornou uma resposta vazia.");
        return resposta.trim();
    }

    /** Converte a resposta da IA em uma lista com 3 categorias, aceitando apenas um array JSON de textos. */
    List<String> lerCategorias(String resposta) {
        int inicio = resposta.indexOf('[');
        int fim = resposta.lastIndexOf(']');
        if (inicio >= 0 && fim > inicio) {
            try {
                List<String> categorias = objectMapper.readValue(resposta.substring(inicio, fim + 1), new TypeReference<List<String>>() { })
                        .stream()
                        .filter(Objects::nonNull)
                        .map(String::trim)
                        .filter(nome -> !nome.isEmpty() && nome.length() <= TAMANHO_MAXIMO_CATEGORIA)
                        .distinct()
                        .limit(QUANTIDADE_CATEGORIAS)
                        .toList();
                if (categorias.size() == QUANTIDADE_CATEGORIAS) return categorias;
            } catch (JsonProcessingException ignored) {
                // Tratado abaixo como resposta inválida.
            }
        }
        throw new FalhaIAException("A IA retornou as sugestões de categorias em um formato inválido. Tente novamente.");
    }

    /** Garante o limite de caracteres, cortando no último espaço para não quebrar palavras. */
    static String limitar(String texto, int limite) {
        if (texto.length() <= limite) return texto;
        String corte = texto.substring(0, limite - 1);
        int ultimoEspaco = corte.lastIndexOf(' ');
        if (ultimoEspaco > limite / 2) corte = corte.substring(0, ultimoEspaco);
        return corte.replaceAll("[\\s,;:.\\-]+$", "") + "…";
    }

    /** Traduz exceções do LangChain4j/HTTP em mensagens claras. Não registra a mensagem original para não expor dados sensíveis. */
    private FalhaIAException traduzirFalha(RuntimeException e) {
        log.warn("Falha ao chamar a OpenAI: {}", e.getClass().getSimpleName());
        if (e instanceof AuthenticationException) {
            return new FalhaIAException("A chave da OpenAI é inválida ou não tem permissão de acesso.");
        }
        if (e instanceof RateLimitException) {
            if (contemNaCausa(e, "insufficient_quota") || contemNaCausa(e, "exceeded your current quota")) {
                return new FalhaIAException("A conta da OpenAI está sem saldo ou cota disponível. Verifique o plano e o faturamento.");
            }
            return new FalhaIAException("Limite de requisições da OpenAI excedido. Aguarde alguns instantes e tente novamente.");
        }
        if (e instanceof ModelNotFoundException) {
            return new FalhaIAException("O modelo de IA configurado não está disponível para esta chave.");
        }
        if (e instanceof TimeoutException || causadoPor(e, HttpTimeoutException.class, SocketTimeoutException.class,
                java.util.concurrent.TimeoutException.class)) {
            return new FalhaIAException("A OpenAI demorou demais para responder (timeout). Tente novamente.");
        }
        if (causadoPor(e, ConnectException.class, UnknownHostException.class, IOException.class)) {
            return new FalhaIAException("Falha de comunicação com a OpenAI. Verifique a conexão e tente novamente.");
        }
        return new FalhaIAException("O serviço de IA está indisponível no momento. Tente novamente mais tarde.");
    }

    @SafeVarargs
    private static boolean causadoPor(Throwable erro, Class<? extends Throwable>... tipos) {
        for (Throwable atual = erro; atual != null; atual = atual.getCause()) {
            for (Class<? extends Throwable> tipo : tipos) {
                if (tipo.isInstance(atual)) return true;
            }
            if (atual.getCause() == atual) break;
        }
        return false;
    }

    private static boolean contemNaCausa(Throwable erro, String trecho) {
        for (Throwable atual = erro; atual != null; atual = atual.getCause()) {
            if (atual.getMessage() != null && atual.getMessage().toLowerCase(Locale.ROOT).contains(trecho)) return true;
            if (atual.getCause() == atual) break;
        }
        return false;
    }

    /** Lê o template pelo classpath, o que funciona tanto na IDE quanto dentro do JAR empacotado. */
    private static PromptTemplate carregarTemplate(String caminho) {
        try (InputStream entrada = new ClassPathResource(caminho).getInputStream()) {
            return PromptTemplate.from(new String(entrada.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Template de prompt não encontrado: " + caminho, e);
        }
    }
}
