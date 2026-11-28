package br.com.playnest.api.controller;

import br.com.playnest.api.doc.IAControllerDoc;
import br.com.playnest.api.dto.IATextoResponse;
import br.com.playnest.api.service.IAService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/ia")
@RequiredArgsConstructor
public class IAController implements IAControllerDoc {
    private final IAService service;

    @GetMapping("/test")
    public IATextoResponse testar(@RequestParam String prompt) {
        return new IATextoResponse(service.testar(prompt));
    }

    @GetMapping("/descricao")
    public IATextoResponse gerarDescricao(@RequestParam String titulo, @RequestParam BigDecimal preco) {
        return new IATextoResponse(service.gerarDescricao(titulo, preco));
    }

    @GetMapping("/categorias")
    public List<String> sugerirCategorias(@RequestParam String termo) {
        return service.sugerirCategorias(termo);
    }

    @GetMapping("/comparar")
    public IATextoResponse compararJogos(@RequestParam String jogoA, @RequestParam String jogoB) {
        return new IATextoResponse(service.compararJogos(jogoA, jogoB));
    }
}
