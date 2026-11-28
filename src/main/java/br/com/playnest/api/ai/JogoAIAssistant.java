package br.com.playnest.api.ai;

import java.math.BigDecimal;
import java.util.List;

/**
 * Operações de IA disponíveis para o catálogo de jogos.
 * A implementação ({@code IAService}) usa PromptTemplate do LangChain4j e o ChatModel da OpenAI.
 */
public interface JogoAIAssistant {

    /** Gera uma descrição de até 300 caracteres, em português, para o jogo informado. */
    String gerarDescricao(String titulo, BigDecimal preco);

    /** Retorna três sugestões de categorias relacionadas ao termo. Não cria categorias no banco. */
    List<String> sugerirCategorias(String termo);

    /** Compara dois jogos em dois pequenos parágrafos. */
    String compararJogos(String jogoA, String jogoB);
}
