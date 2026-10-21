package br.com.playnest.api.config;

import br.com.playnest.api.entity.Biblioteca;
import br.com.playnest.api.entity.Categoria;
import br.com.playnest.api.entity.Jogo;
import br.com.playnest.api.entity.Role;
import br.com.playnest.api.entity.Usuario;
import br.com.playnest.api.repository.BibliotecaRepository;
import br.com.playnest.api.repository.CategoriaRepository;
import br.com.playnest.api.repository.JogoRepository;
import br.com.playnest.api.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Configuration
@Profile("dev")
public class DevDataConfiguration {

    @Bean
    CommandLineRunner carregarDadosDeDemonstracao(
            UsuarioRepository usuarioRepository,
            BibliotecaRepository bibliotecaRepository,
            CategoriaRepository categoriaRepository,
            JogoRepository jogoRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (usuarioRepository.existsByEmail("admin@playnest.local")) return;

            Usuario admin = usuarioRepository.save(Usuario.builder()
                    .nome("Admin PlayNest")
                    .email("admin@playnest.local")
                    .senha(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .ativo(true)
                    .build());
            bibliotecaRepository.save(Biblioteca.builder().usuario(admin).build());

            Categoria aventura = categoriaRepository.save(Categoria.builder()
                    .nome("Aventura")
                    .descricao("Exploração, narrativa e descobertas")
                    .build());
            Categoria rpg = categoriaRepository.save(Categoria.builder()
                    .nome("RPG")
                    .descricao("Progressão de personagem e escolhas")
                    .build());
            Categoria indie = categoriaRepository.save(Categoria.builder()
                    .nome("Indie")
                    .descricao("Experiências autorais e criativas")
                    .build());

            jogoRepository.save(Jogo.builder()
                    .titulo("Horizonte de Cristal")
                    .descricao("Uma aventura de exploração em um planeta com cidades suspensas.")
                    .preco(new BigDecimal("89.90"))
                    .dataLancamento(LocalDate.of(2025, 10, 18))
                    .ativo(true)
                    .categorias(Set.of(aventura, indie))
                    .build());
            jogoRepository.save(Jogo.builder()
                    .titulo("Crônicas de Elaris")
                    .descricao("Forje alianças e escolha o destino de um reino em conflito.")
                    .preco(new BigDecimal("129.90"))
                    .dataLancamento(LocalDate.of(2024, 6, 7))
                    .ativo(true)
                    .categorias(Set.of(rpg, aventura))
                    .build());
            jogoRepository.save(Jogo.builder()
                    .titulo("Neon Circuit")
                    .descricao("Corridas de precisão em uma metrópole iluminada por neon.")
                    .preco(new BigDecimal("59.90"))
                    .dataLancamento(LocalDate.of(2026, 2, 20))
                    .ativo(true)
                    .categorias(Set.of(indie))
                    .build());
        };
    }
}
