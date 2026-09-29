package br.com.playnest.api.repository;
import br.com.playnest.api.entity.Biblioteca;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface BibliotecaRepository extends JpaRepository<Biblioteca, Long> { Optional<Biblioteca> findByUsuarioId(Long usuarioId); }
