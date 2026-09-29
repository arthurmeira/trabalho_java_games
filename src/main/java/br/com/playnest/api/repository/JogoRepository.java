package br.com.playnest.api.repository;
import br.com.playnest.api.entity.Jogo;
import org.springframework.data.jpa.repository.JpaRepository;
public interface JogoRepository extends JpaRepository<Jogo, Long> { }
