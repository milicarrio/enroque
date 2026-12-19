package com.enroque.convocatoria.model;

import java.time.LocalDateTime;

import com.enroque.error.ReglaDeNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Convocatoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private LocalDateTime fechaCierre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoConvocatoria estado;

    /** Pasada la fecha de cierre no acepta cambios, aunque el responsable todavía no la haya cerrado. */
    public boolean aceptaPedidos(LocalDateTime ahora) {
        return estado == EstadoConvocatoria.ABIERTA && !ahora.isAfter(fechaCierre);
    }

    public void cerrar() {
        if (estado != EstadoConvocatoria.ABIERTA) {
            throw new ReglaDeNegocioException("Solo se puede cerrar una convocatoria abierta");
        }
        estado = EstadoConvocatoria.CERRADA;
    }
}
