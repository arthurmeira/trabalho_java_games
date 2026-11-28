package br.com.playnest.api.config;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.util.StringUtils;

import java.time.Duration;

/**
 * Configuração do ChatModel da OpenAI (LangChain4j).
 *
 * <p>A chave é lida da variável de ambiente {@code OPENAI_API_KEY} (via application.yml)
 * e nunca deve ser escrita no código. Quando a chave não está configurada, o bean
 * não é criado: a aplicação inicia normalmente e apenas os recursos de IA respondem
 * com HTTP 503.</p>
 */
@Configuration
public class OpenAiConfig {

    static final String PROPRIEDADE_CHAVE = "playnest.ia.openai.api-key";

    @Bean
    @Conditional(ChaveOpenAiConfigurada.class)
    public ChatModel chatModel(
            @Value("${" + PROPRIEDADE_CHAVE + "}") String apiKey,
            @Value("${playnest.ia.openai.model:gpt-4o-mini}") String modelo,
            @Value("${playnest.ia.openai.temperature:0.2}") double temperatura,
            @Value("${playnest.ia.openai.timeout-seconds:30}") long timeoutSegundos,
            @Value("${playnest.ia.openai.max-retries:1}") int maxTentativas
    ) {
        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .modelName(modelo)
                .temperature(temperatura)
                .timeout(Duration.ofSeconds(timeoutSegundos))
                .maxRetries(maxTentativas)
                .build();
    }

    /** Só cria o ChatModel quando existe uma chave não vazia. */
    static class ChaveOpenAiConfigurada implements Condition {
        @Override
        public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
            return StringUtils.hasText(context.getEnvironment().getProperty(PROPRIEDADE_CHAVE));
        }
    }
}
