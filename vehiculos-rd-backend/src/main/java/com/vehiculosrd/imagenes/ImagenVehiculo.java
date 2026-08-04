package com.vehiculosrd.imagenes;

import com.vehiculosrd.vehiculos.Vehiculo;
import jakarta.persistence.*;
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
 * Imagen asociada a una publicacion de vehiculo. La imagen en si vive en el
 * storage externo (R2/S3); aqui solo se guarda la referencia (url/key) y el
 * orden de despliegue en la galeria.
 */
@Entity
@Table(name = "imagenes_vehiculo", indexes = {
        @Index(name = "idx_imagenes_vehiculo_id", columnList = "vehiculo_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImagenVehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehiculo_id", nullable = false)
    @ToString.Exclude
    private Vehiculo vehiculo;

    // URL publica (o key del bucket) en el storage R2/S3.
    @NotBlank
    @Column(nullable = false, length = 500)
    private String url;

    // Orden de despliegue en la galeria (0 = portada).
    @NotNull
    @Column(nullable = false)
    @Builder.Default
    private Integer orden = 0;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;

    @PrePersist
    protected void alPersistir() {
        if (fechaCreacion == null) {
            fechaCreacion = Instant.now();
        }
    }
}
