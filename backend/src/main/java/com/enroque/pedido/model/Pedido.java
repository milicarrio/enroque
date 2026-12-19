package com.enroque.pedido.model;

import java.time.LocalDateTime;

import com.enroque.catalogo.model.Comision;
import com.enroque.convocatoria.model.Convocatoria;
import com.enroque.error.ReglaDeNegocioException;
import com.enroque.usuario.model.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** La comisión asignada y el intercambio se agregan en la etapa 2, junto con el matcheo. */
@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Pedido {

    public static final int LARGO_MAXIMO_COMENTARIO = 300;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Convocatoria convocatoria;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Usuario estudiante;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Comision comisionActual;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Comision primeraOpcion;

    /** Puede repetir la primera. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Comision segundaOpcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPedido estado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Motivo motivo;

    /** Obligatorio si el motivo es OTRO. */
    @Column(length = LARGO_MAXIMO_COMENTARIO)
    private String comentario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPrioridad estadoPrioridad;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    public void cancelar() {
        if (estado != EstadoPedido.PENDIENTE) {
            throw new ReglaDeNegocioException("Solo se puede cancelar un pedido pendiente");
        }
        estado = EstadoPedido.CANCELADO;
    }
}
