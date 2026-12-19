package com.enroque.convocatoria.controller;

import com.enroque.convocatoria.dto.ConvocatoriaResponse;
import com.enroque.convocatoria.service.ConvocatoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/convocatorias")
@RequiredArgsConstructor
public class ConvocatoriaController {

    private final ConvocatoriaService convocatoriaService;

    @GetMapping("/actual")
    public ConvocatoriaResponse verActual() {
        return convocatoriaService.verActual();
    }
}
