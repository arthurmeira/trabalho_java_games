package br.com.playnest.api.repository;
import br.com.playnest.api.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
public interface UsuarioRepository extends JpaRepository<Usuario, Long> { boolean existsByEmail(String email); }
