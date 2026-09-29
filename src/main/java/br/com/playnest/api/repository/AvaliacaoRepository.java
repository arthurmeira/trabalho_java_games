package br.com.playnest.api.repository;
import br.com.playnest.api.entity.Avaliacao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Long> {
    List<Avaliacao> findByJogoId(Long jogoId);
    boolean existsByUsuarioIdAndJogoId(Long usuarioId, Long jogoId);
}
