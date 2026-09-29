package br.com.playnest.api.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name = "biblioteca_jogo", uniqueConstraints = @UniqueConstraint(columnNames = {"biblioteca_id", "jogo_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BibliotecaJogo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "biblioteca_id", nullable = false) private Biblioteca biblioteca;
    @ManyToOne(optional = false) @JoinColumn(name = "jogo_id", nullable = false) private Jogo jogo;
    @Column(nullable = false) private LocalDateTime dataAdicao;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30) private StatusJogoBiblioteca status;
}
