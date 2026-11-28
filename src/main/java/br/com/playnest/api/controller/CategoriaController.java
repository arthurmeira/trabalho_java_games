package br.com.playnest.api.controller;

import br.com.playnest.api.doc.CategoriaControllerDoc;
import br.com.playnest.api.dto.*; import br.com.playnest.api.service.CategoriaService; import br.com.playnest.api.service.IAService;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/categorias") @RequiredArgsConstructor public class CategoriaController implements CategoriaControllerDoc {
 private final CategoriaService service; private final IAService iaService;
 @PostMapping public ResponseEntity<CategoriaResponse> criar(@Valid @RequestBody CategoriaRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(r));}
 @GetMapping public List<CategoriaResponse> listar(){return service.listar();}
 @GetMapping("/sugerir") public List<String> sugerir(@RequestParam String termo){return iaService.sugerirCategorias(termo);}
 @GetMapping("/{id}") public CategoriaResponse buscar(@PathVariable Long id){return service.buscar(id);}
 @PutMapping("/{id}") public CategoriaResponse atualizar(@PathVariable Long id,@Valid @RequestBody CategoriaRequest r){return service.atualizar(id,r);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluir(@PathVariable Long id){service.excluir(id);}
}
