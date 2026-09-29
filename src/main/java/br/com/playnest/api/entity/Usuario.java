package br.com.playnest.api.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "usuarios")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 120) private String nome;
    @Column(nullable = false, unique = true, length = 150) private String email;
    @Column(nullable = false) private String senha;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private Role role;
    @OneToOne(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true) private Biblioteca biblioteca;
}
