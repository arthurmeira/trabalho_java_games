package br.com.playnest.api.controller;

import br.com.playnest.api.doc.AvaliacaoControllerDoc;
import br.com.playnest.api.dto.*; import br.com.playnest.api.service.AvaliacaoService;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/avaliacoes") @RequiredArgsConstructor public class AvaliacaoController implements AvaliacaoControllerDoc {
 private final AvaliacaoService service;
 @PostMapping public ResponseEntity<AvaliacaoResponse> criar(@Valid @RequestBody AvaliacaoRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(r));}
 @GetMapping public List<AvaliacaoResponse> listar(){return service.listar();}
 @GetMapping("/{id}") public AvaliacaoResponse buscar(@PathVariable Long id){return service.buscar(id);}
 @GetMapping("/jogo/{jogoId}") public List<AvaliacaoResponse> listarPorJogo(@PathVariable Long jogoId){return service.listarPorJogo(jogoId);}
 @PutMapping("/{id}") public AvaliacaoResponse atualizar(@PathVariable Long id,@Valid @RequestBody AvaliacaoRequest r){return service.atualizar(id,r);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluir(@PathVariable Long id){service.excluir(id);}
}
