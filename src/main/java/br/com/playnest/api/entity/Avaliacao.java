package br.com.playnest.api.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name = "avaliacoes", uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "jogo_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Avaliacao {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "usuario_id", nullable = false) private Usuario usuario;
    @ManyToOne(optional = false) @JoinColumn(name = "jogo_id", nullable = false) private Jogo jogo;
    @Column(nullable = false) private Short nota;
    @Column(length = 1000) private String comentario;
    @Column(nullable = false) private LocalDateTime dataAvaliacao;
}
