
package com.example.MOVI.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(
        name = "desafios_oauth",
        indexes = {
                @Index(
                        name = "idx_desafio_oauth_hash",
                        columnList = "token_hash",
                        unique = true
                ),
                @Index(
                        name = "idx_desafio_oauth_expira",
                        columnList = "expira_en"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class DesafioOAuth {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "token_hash",
            nullable = false,
            unique = true,
            length = 64
    )
    private String tokenHash;

    @Column(
            name = "expira_en",
            nullable = false
    )
    private Instant expiraEn;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
}

