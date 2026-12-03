
package com.example.MOVI.Entity;

import com.example.MOVI.Enum.EstadoVinculacion;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(
        name = "solicitudes_vinculacion",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_solicitud_vinculacion_usuario",
                        columnNames = "usuario_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class SolicitudVinculacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "usuario_id",
            nullable = false
    )
    private Usuario usuario;

    @Column(nullable = false, length = 150)
    private String universidad;

    @Column(
            name = "programa_academico",
            nullable = false,
            length = 150
    )
    private String programaAcademico;

    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 20
    )
    private EstadoVinculacion estado =
            EstadoVinculacion.PENDIENTE;

    @Column(
            name = "fecha_solicitud",
            nullable = false
    )
    private Instant fechaSolicitud;


    @Column(name = "fecha_revision")
    private Instant fechaRevision;

    @Column(name = "revisado_por")
    private Long revisadoPor;

    @Column(name = "observacion_revision", length = 500)
    private String observacionRevision;

    @Column(name = "referencia_verificacion", length = 150)
    private String referenciaVerificacion;


    @PrePersist
    public void alCrear() {
        if (fechaSolicitud == null) {
            fechaSolicitud = Instant.now();
        }
    }
}

