package br.com.playnest.api.service;
import br.com.playnest.api.dto.*;
import br.com.playnest.api.entity.*;
import br.com.playnest.api.exception.*;
import br.com.playnest.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service @RequiredArgsConstructor
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final BibliotecaRepository bibliotecaRepository;
    private final PasswordEncoder passwordEncoder;
    @Transactional public UsuarioResponse criar(UsuarioRequest r) {
        if (usuarioRepository.existsByEmail(r.email())) throw new RegraDeNegocioException("Já existe usuário cadastrado com este e-mail.");
        Usuario usuario = usuarioRepository.save(Usuario.builder().nome(r.nome()).email(r.email()).senha(passwordEncoder.encode(r.senha())).role(r.role() == null ? Role.USUARIO : r.role()).build());
        Biblioteca biblioteca = bibliotecaRepository.save(Biblioteca.builder().usuario(usuario).build());
        usuario.setBiblioteca(biblioteca);
        return resposta(usuario);
    }
    @Transactional(readOnly = true) public List<UsuarioResponse> listar() { return usuarioRepository.findAll().stream().map(this::resposta).toList(); }
    @Transactional(readOnly = true) public UsuarioResponse buscar(Long id) { return resposta(entidade(id)); }
    @Transactional public UsuarioResponse atualizar(Long id, UsuarioRequest r) {
        Usuario u = entidade(id);
        if (!u.getEmail().equalsIgnoreCase(r.email()) && usuarioRepository.existsByEmail(r.email())) throw new RegraDeNegocioException("Já existe usuário cadastrado com este e-mail.");
        u.setNome(r.nome()); u.setEmail(r.email()); u.setSenha(passwordEncoder.encode(r.senha())); if (r.role() != null) u.setRole(r.role());
        return resposta(usuarioRepository.save(u));
    }
    @Transactional public void excluir(Long id) { usuarioRepository.delete(entidade(id)); }
    private Usuario entidade(Long id) { return usuarioRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado.")); }
    private UsuarioResponse resposta(Usuario u) { return new UsuarioResponse(u.getId(), u.getNome(), u.getEmail(), u.getRole(), u.getBiblioteca() == null ? null : u.getBiblioteca().getId()); }
}
