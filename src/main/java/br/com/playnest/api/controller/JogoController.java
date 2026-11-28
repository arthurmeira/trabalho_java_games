package br.com.playnest.api.controller;

import br.com.playnest.api.doc.JogoControllerDoc;
import br.com.playnest.api.dto.*; import br.com.playnest.api.service.JogoService;
import jakarta.validation.Valid; import jakarta.validation.groups.Default; import lombok.RequiredArgsConstructor; import org.springframework.http.*; import org.springframework.validation.annotation.Validated; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/jogos") @RequiredArgsConstructor public class JogoController implements JogoControllerDoc {
 private final JogoService service;
 @PostMapping public ResponseEntity<JogoResponse> criar(@Valid @RequestBody JogoRequest r,@RequestParam(defaultValue="false") boolean autoDescricao){return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(r,autoDescricao));}
 @GetMapping public List<JogoResponse> listar(){return service.listar();}
 @GetMapping("/{id}") public JogoResponse buscar(@PathVariable Long id){return service.buscar(id);}
 @PutMapping("/{id}") public JogoResponse atualizar(@PathVariable Long id,@Validated({Default.class,JogoRequest.DescricaoObrigatoria.class}) @RequestBody JogoRequest r){return service.atualizar(id,r);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluir(@PathVariable Long id){service.excluir(id);}
}
