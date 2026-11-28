package br.com.playnest.api.exception;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.springframework.http.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.time.Instant;
import java.util.*;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    ResponseEntity<?> naoEncontrado(RecursoNaoEncontradoException e) { return resposta(HttpStatus.NOT_FOUND, e.getMessage()); }
    @ExceptionHandler(RegraDeNegocioException.class)
    ResponseEntity<?> regra(RegraDeNegocioException e) { return resposta(HttpStatus.CONFLICT, e.getMessage()); }
    @ExceptionHandler(FalhaIAException.class)
    ResponseEntity<?> falhaIA(FalhaIAException e) { return resposta(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage()); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> validacao(MethodArgumentNotValidException e) {
        Map<String, String> erros = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(erro -> erros.put(erro.getField(), erro.getDefaultMessage()));
        return erros(erros);
    }
    /** Parâmetros de query validados na camada de service, como nos endpoints de IA. */
    @ExceptionHandler(ParametroInvalidoException.class)
    ResponseEntity<?> parametroInvalido(ParametroInvalidoException e) {
        return erros(Map.of(e.getCampo(), e.getMessage()));
    }
    /** Validações feitas na camada de service (ex.: descrição obrigatória sem geração automática). */
    @ExceptionHandler(ConstraintViolationException.class)
    ResponseEntity<?> violacao(ConstraintViolationException e) {
        Map<String, String> erros = new LinkedHashMap<>();
        e.getConstraintViolations().forEach(v -> erros.putIfAbsent(ultimoNo(v.getPropertyPath()), v.getMessage()));
        return erros(erros);
    }
    @ExceptionHandler(MissingServletRequestParameterException.class)
    ResponseEntity<?> parametroAusente(MissingServletRequestParameterException e) {
        return erros(Map.of(e.getParameterName(), "parâmetro obrigatório"));
    }
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<?> tipoInvalido(MethodArgumentTypeMismatchException e) {
        return erros(Map.of(e.getName(), "valor inválido"));
    }
    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<?> autenticacao(AuthenticationException e) {
        return resposta(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos.");
    }
    private ResponseEntity<Map<String, Object>> resposta(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(Map.of("timestamp", Instant.now().toString(), "status", status.value(), "mensagem", mensagem));
    }
    private ResponseEntity<Map<String, Object>> erros(Map<String, String> erros) {
        return ResponseEntity.badRequest().body(Map.of("status", 400, "erros", erros));
    }
    private String ultimoNo(Path caminho) {
        String nome = "";
        for (Path.Node no : caminho) nome = no.getName();
        return nome;
    }
}
