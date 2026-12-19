package com.enroque.convocatoria.controller;

import com.enroque.convocatoria.dto.ConvocatoriaResponse;
import com.enroque.convocatoria.dto.CrearConvocatoriaRequest;
import com.enroque.convocatoria.service.ConvocatoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Abierto a cualquiera hasta la etapa 3, cuando se controle el rol RESPONSABLE. */
@RestController
@RequestMapping("/api/admin/convocatorias")
@RequiredArgsConstructor
public class ConvocatoriaAdminController {

    private final ConvocatoriaService convocatoriaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ConvocatoriaResponse crear(@Valid @RequestBody CrearConvocatoriaRequest request) {
        return convocatoriaService.crear(request);
    }

    @PatchMapping("/{id}/cerrar")
    public ConvocatoriaResponse cerrar(@PathVariable Long id) {
        return convocatoriaService.cerrar(id);
    }
}
