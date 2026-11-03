package br.com.playnest.api.controller;

import br.com.playnest.api.doc.UsuarioControllerDoc;
import br.com.playnest.api.dto.*; import br.com.playnest.api.service.UsuarioService;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/usuarios") @RequiredArgsConstructor public class UsuarioController implements UsuarioControllerDoc {
 private final UsuarioService service;
 @PostMapping public ResponseEntity<UsuarioResponse> criar(@Valid @RequestBody UsuarioRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(r));}
 @GetMapping public List<UsuarioResponse> listar(){return service.listar();}
 @GetMapping("/{id}") public UsuarioResponse buscar(@PathVariable Long id){return service.buscar(id);}
 @PutMapping("/{id}") public UsuarioResponse atualizar(@PathVariable Long id,@Valid @RequestBody UsuarioRequest r){return service.atualizar(id,r);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluir(@PathVariable Long id){service.excluir(id);}
}
