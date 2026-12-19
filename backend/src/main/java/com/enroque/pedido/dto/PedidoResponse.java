package com.enroque.pedido.dto;

import java.time.LocalDateTime;

import com.enroque.catalogo.dto.ComisionResponse;
import com.enroque.catalogo.dto.MateriaResponse;
import com.enroque.pedido.model.EstadoPedido;
import com.enroque.pedido.model.EstadoPrioridad;
import com.enroque.pedido.model.Motivo;
import com.enroque.pedido.model.Pedido;

/** El pedido como lo ve su dueño. Incluye el motivo y el comentario: no usarlo para mostrar pedidos ajenos. */
public record PedidoResponse(
        Long id,
        String convocatoria,
        MateriaResponse materia,
        ComisionResponse comisionActual,
        ComisionResponse primeraOpcion,
        ComisionResponse segundaOpcion,
        EstadoPedido estado,
        Motivo motivo,
        String comentario,
        EstadoPrioridad estadoPrioridad,
        LocalDateTime fechaCreacion) {

    public static PedidoResponse desde(Pedido pedido) {
        return new PedidoResponse(
                pedido.getId(),
                pedido.getConvocatoria().getNombre(),
                MateriaResponse.desde(pedido.getComisionActual().getMateria()),
                ComisionResponse.desde(pedido.getComisionActual()),
                ComisionResponse.desde(pedido.getPrimeraOpcion()),
                ComisionResponse.desde(pedido.getSegundaOpcion()),
                pedido.getEstado(),
                pedido.getMotivo(),
                pedido.getComentario(),
                pedido.getEstadoPrioridad(),
                pedido.getFechaCreacion());
    }
}
