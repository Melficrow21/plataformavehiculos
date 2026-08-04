package com.vehiculosrd.vehiculos;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.Instant;
import java.util.UUID;

/**
 * Mensaje de un interesado hacia el dueno de la publicacion. Se guarda
 * incluso si quien contacta no tiene cuenta (comprador anonimo).
 */
@Entity
@Table(name = "solicitudes_contacto", indexes = {
        @Index(name = "idx_solicitudes_vehiculo_id", columnList = "vehiculo_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolicitudContacto {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehiculo_id", nullable = false)
    @ToString.Exclude
    private Vehiculo vehiculo;

    @NotBlank
    @Column(name = "nombre_contacto", nullable = false, length = 120)
    private String nombreContacto;

    @NotBlank
    @Email
    @Column(name = "email_contacto", nullable = false, length = 160)
    private String emailContacto;

    @Column(name = "telefono_contacto", length = 20)
    private String telefonoContacto;

    @NotBlank
    @Column(nullable = false, columnDefinition = "TEXT")
    private String mensaje;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;

    @PrePersist
    protected void alPersistir() {
        if (fechaCreacion == null) {
            fechaCreacion = Instant.now();
        }
    }
}
