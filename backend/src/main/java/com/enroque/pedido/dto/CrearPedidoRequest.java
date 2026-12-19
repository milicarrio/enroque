package com.enroque.pedido.dto;

import com.enroque.pedido.model.Motivo;
import com.enroque.pedido.model.Pedido;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CrearPedidoRequest(
        @NotNull(message = "es obligatoria") Long comisionActualId,
        @NotNull(message = "es obligatoria") Long primeraOpcionId,
        @NotNull(message = "es obligatoria") Long segundaOpcionId,
        @NotNull(message = "es obligatorio") Motivo motivo,
        @Size(max = Pedido.LARGO_MAXIMO_COMENTARIO, message = "puede tener hasta {max} caracteres") String comentario) {
}
