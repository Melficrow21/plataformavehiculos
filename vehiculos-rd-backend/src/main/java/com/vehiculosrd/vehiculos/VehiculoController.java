package com.vehiculosrd.vehiculos;

import com.vehiculosrd.vehiculos.dto.VehiculoCreateRequest;
import com.vehiculosrd.vehiculos.dto.VehiculoResponse;
import com.vehiculosrd.vehiculos.dto.VehiculoUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/vehiculos")
public class VehiculoController {

    private final VehiculoService vehiculoService;

    public VehiculoController(VehiculoService vehiculoService) {
        this.vehiculoService = vehiculoService;
    }

// GET /api/vehiculos/mios -> publicaciones del usuario autenticado
@GetMapping("/mios")
public Page<VehiculoResponse> listarMios(
        @AuthenticationPrincipal UserDetails principal,
        @PageableDefault(size = 20, sort = "fechaCreacion") Pageable pageable
) {
    return vehiculoService.listarMios(principal, pageable);
}
    // GET /api/vehiculos -> catalogo publico, solo publicaciones DISPONIBLE, con filtros opcionales
    @GetMapping
    public Page<VehiculoResponse> listar(
            @RequestParam(required = false) String marca,
            @RequestParam(required = false) String modelo,
            @RequestParam(required = false) Provincia provincia,
            @RequestParam(required = false) CondicionVehiculo condicion,
            @RequestParam(required = false) TipoTransmision transmision,
            @RequestParam(required = false) TipoCombustible combustible,
            @RequestParam(required = false) Integer anioMin,
            @RequestParam(required = false) Integer anioMax,
            @RequestParam(required = false) BigDecimal precioMin,
            @RequestParam(required = false) BigDecimal precioMax,
            @PageableDefault(size = 20, sort = "fechaCreacion") Pageable pageable
    ) {
        VehiculoFiltro filtro = new VehiculoFiltro(
                marca, modelo, provincia, condicion, transmision, combustible,
                anioMin, anioMax, precioMin, precioMax
        );
        return vehiculoService.listar(filtro, pageable);
    }

    // GET /api/vehiculos/{id} -> detalle. Publico si esta DISPONIBLE; si no, solo dueno/admin.
    @GetMapping("/{id}")
    public VehiculoResponse detalle(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserDetails principal
    ) {
        return vehiculoService.obtenerDetalle(id, principal);
    }

    // POST /api/vehiculos -> crear publicacion (requiere auth; queda PENDIENTE_REVISION)
    @PostMapping
    public ResponseEntity<VehiculoResponse> crear(
            @Valid @RequestBody VehiculoCreateRequest request,
            @AuthenticationPrincipal UserDetails principal
    ) {
        VehiculoResponse creado = vehiculoService.crear(request, principal);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // PUT /api/vehiculos/{id} -> editar (requiere auth; solo el dueno o un admin)
    @PutMapping("/{id}")
    public VehiculoResponse actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody VehiculoUpdateRequest request,
            @AuthenticationPrincipal UserDetails principal
    ) {
        return vehiculoService.actualizar(id, request, principal);
    }

    // DELETE /api/vehiculos/{id} -> eliminar (requiere auth; solo el dueno o un admin)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserDetails principal
    ) {
        vehiculoService.eliminar(id, principal);
        return ResponseEntity.noContent().build();
    }
}
