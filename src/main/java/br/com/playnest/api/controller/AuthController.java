package br.com.playnest.api.controller;

import br.com.playnest.api.doc.AuthControllerDoc;

import br.com.playnest.api.config.TokenConfig;
import br.com.playnest.api.dto.LoginRequest;
import br.com.playnest.api.dto.LoginResponse;
import br.com.playnest.api.dto.RegistroRequest;
import br.com.playnest.api.dto.UsuarioResponse;
import br.com.playnest.api.entity.Usuario;
import br.com.playnest.api.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController implements AuthControllerDoc {
    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final TokenConfig tokenConfig;

    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(request));
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.senha()));
        Usuario usuario = (Usuario) authentication.getPrincipal();
        return new LoginResponse(tokenConfig.generateToken(usuario), "Bearer");
    }
}
