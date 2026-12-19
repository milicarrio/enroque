package com.enroque.pedido.controller;

import java.util.List;

import com.enroque.pedido.dto.CrearPedidoRequest;
import com.enroque.pedido.dto.PedidoResponse;
import com.enroque.pedido.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Hasta la etapa 3 el estudiante se identifica con un header. Después lo reemplaza el token. */
@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private static final String HEADER_USUARIO = "X-Usuario-Id";

    private final PedidoService pedidoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse crear(
            @RequestHeader(HEADER_USUARIO) Long estudianteId, @Valid @RequestBody CrearPedidoRequest request) {
        return pedidoService.crear(estudianteId, request);
    }

    @GetMapping("/mios")
    public List<PedidoResponse> listarMios(@RequestHeader(HEADER_USUARIO) Long estudianteId) {
        return pedidoService.listarMios(estudianteId);
    }

    @PatchMapping("/{id}/cancelar")
    public PedidoResponse cancelar(@RequestHeader(HEADER_USUARIO) Long estudianteId, @PathVariable Long id) {
        return pedidoService.cancelar(estudianteId, id);
    }
}
