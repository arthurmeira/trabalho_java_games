package br.com.playnest.api.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.*;

@Entity @Table(name = "bibliotecas")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Biblioteca {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @OneToOne(optional = false) @JoinColumn(name = "usuario_id", nullable = false, unique = true) private Usuario usuario;
    @Column(nullable = false)
    private LocalDateTime dataCriacao;
    @OneToMany(mappedBy = "biblioteca", cascade = CascadeType.ALL, orphanRemoval = true) @Builder.Default
    private List<BibliotecaJogo> jogos = new ArrayList<>();

    @PrePersist
    private void definirDataCriacao() {
        if (dataCriacao == null) dataCriacao = LocalDateTime.now();
    }
}
