package br.com.playnest.api.repository;
import br.com.playnest.api.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CategoriaRepository extends JpaRepository<Categoria, Long> { boolean existsByNomeIgnoreCase(String nome); }
