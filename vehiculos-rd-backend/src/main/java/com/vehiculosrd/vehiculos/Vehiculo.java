package com.vehiculosrd.vehiculos;

import com.vehiculosrd.imagenes.ImagenVehiculo;
import com.vehiculosrd.usuarios.Usuario;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Publicacion de un vehiculo en venta.
 */
@Entity
@Table(name = "vehiculos", indexes = {
        @Index(name = "idx_vehiculos_estado", columnList = "estado"),
        @Index(name = "idx_vehiculos_provincia", columnList = "provincia"),
        @Index(name = "idx_vehiculos_marca_modelo", columnList = "marca, modelo")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    @ToString.Exclude
    private Usuario usuario;

    @NotBlank
    @Column(nullable = false, length = 60)
    private String marca;

    @NotBlank
    @Column(nullable = false, length = 60)
    private String modelo;

    @NotNull
    @Min(1950)
    @Column(nullable = false)
    private Integer anio;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer kilometraje;

    @NotNull
    @Positive
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Provincia provincia;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private CondicionVehiculo condicion = CondicionVehiculo.USADO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private TipoTransmision transmision;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private TipoCombustible combustible;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private EstadoVehiculo estado = EstadoVehiculo.PENDIENTE_REVISION;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;

    @Column(name = "fecha_actualizacion", nullable = false)
    private Instant fechaActualizacion;

    @OneToMany(mappedBy = "vehiculo", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden ASC")
    @Builder.Default
    private List<ImagenVehiculo> imagenes = new ArrayList<>();

    @PrePersist
    protected void alPersistir() {
        Instant ahora = Instant.now();
        if (fechaCreacion == null) {
            fechaCreacion = ahora;
        }
        fechaActualizacion = ahora;
    }

    @PreUpdate
    protected void alActualizar() {
        fechaActualizacion = Instant.now();
    }

    @Transient
    public boolean esAnioValido() {
        return anio != null && anio <= Year.now().getValue() + 1;
    }
}
