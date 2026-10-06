package br.com.playnest.api.exception;
import org.springframework.http.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    ResponseEntity<?> naoEncontrado(RecursoNaoEncontradoException e) { return resposta(HttpStatus.NOT_FOUND, e.getMessage()); }
    @ExceptionHandler(RegraDeNegocioException.class)
    ResponseEntity<?> regra(RegraDeNegocioException e) { return resposta(HttpStatus.CONFLICT, e.getMessage()); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> validacao(MethodArgumentNotValidException e) {
        Map<String, String> erros = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(erro -> erros.put(erro.getField(), erro.getDefaultMessage()));
        return ResponseEntity.badRequest().body(Map.of("status", 400, "erros", erros));
    }
    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<?> autenticacao(AuthenticationException e) {
        return resposta(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos.");
    }
    private ResponseEntity<Map<String, Object>> resposta(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(Map.of("timestamp", Instant.now().toString(), "status", status.value(), "mensagem", mensagem));
    }
}
