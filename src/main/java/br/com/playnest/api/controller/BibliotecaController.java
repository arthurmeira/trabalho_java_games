package br.com.playnest.api.controller;

import br.com.playnest.api.doc.BibliotecaControllerDoc;
import br.com.playnest.api.dto.*; import br.com.playnest.api.entity.StatusJogoBiblioteca; import br.com.playnest.api.service.BibliotecaService;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/bibliotecas") @RequiredArgsConstructor public class BibliotecaController implements BibliotecaControllerDoc {
 private final BibliotecaService service;
 @GetMapping public List<BibliotecaResponse> listar(){return service.listar();}
 @GetMapping("/usuario/{usuarioId}") public BibliotecaResponse buscarPorUsuario(@PathVariable Long usuarioId){return service.buscarPorUsuario(usuarioId);}
 @PostMapping("/usuario/{usuarioId}/jogos") public ResponseEntity<BibliotecaJogoResponse> adicionarJogo(@PathVariable Long usuarioId,@Valid @RequestBody BibliotecaJogoRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.adicionarJogo(usuarioId,r));}
 @PatchMapping("/jogos/{vinculoId}/status") public BibliotecaJogoResponse atualizarStatus(@PathVariable Long vinculoId,@RequestParam StatusJogoBiblioteca status){return service.atualizarStatus(vinculoId,status);}
 @DeleteMapping("/jogos/{vinculoId}") @ResponseStatus(HttpStatus.NO_CONTENT) public void removerJogo(@PathVariable Long vinculoId){service.removerJogo(vinculoId);}
}
