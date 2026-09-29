package br.com.playnest.api.repository;
import br.com.playnest.api.entity.BibliotecaJogo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface BibliotecaJogoRepository extends JpaRepository<BibliotecaJogo, Long> {
    List<BibliotecaJogo> findByBibliotecaId(Long bibliotecaId);
    boolean existsByBibliotecaIdAndJogoId(Long bibliotecaId, Long jogoId);
}
