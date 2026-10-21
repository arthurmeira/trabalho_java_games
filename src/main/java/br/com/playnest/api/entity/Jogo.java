package br.com.playnest.api.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Entity @Table(name = "jogos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Jogo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 150) private String titulo;
    @Column(nullable = false, columnDefinition = "TEXT") private String descricao;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal preco;
    private LocalDate dataLancamento;
    @Column(nullable = false) private Boolean ativo;
    @ManyToMany @JoinTable(name = "jogo_categoria", joinColumns = @JoinColumn(name = "jogo_id"), inverseJoinColumns = @JoinColumn(name = "categoria_id")) @Builder.Default
    private Set<Categoria> categorias = new HashSet<>();
}
