package br.com.playnest.api.service;

import br.com.playnest.api.dto.RegistroRequest;
import br.com.playnest.api.dto.UsuarioResponse;
import br.com.playnest.api.entity.Biblioteca;
import br.com.playnest.api.entity.Role;
import br.com.playnest.api.entity.Usuario;
import br.com.playnest.api.exception.RegraDeNegocioException;
import br.com.playnest.api.repository.BibliotecaRepository;
import br.com.playnest.api.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final BibliotecaRepository bibliotecaRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UsuarioResponse registrar(RegistroRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new RegraDeNegocioException("Já existe usuário cadastrado com este e-mail.");
        }
        Usuario usuario = usuarioRepository.save(Usuario.builder()
                .nome(request.nome())
                .email(request.email())
                .senha(passwordEncoder.encode(request.senha()))
                .role(Role.USUARIO)
                .build());
        Biblioteca biblioteca = bibliotecaRepository.save(Biblioteca.builder().usuario(usuario).build());
        return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getRole(), biblioteca.getId());
    }
}
