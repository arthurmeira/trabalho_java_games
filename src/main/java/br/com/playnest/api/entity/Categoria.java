package br.com.playnest.api.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.*;

@Entity @Table(name = "categorias")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Categoria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 80) private String nome;
    @Column(length = 255) private String descricao;
    @ManyToMany(mappedBy = "categorias") @Builder.Default private Set<Jogo> jogos = new HashSet<>();
}
