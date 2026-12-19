package com.enroque.catalogo.controller;

import java.util.List;

import com.enroque.catalogo.dto.ComisionResponse;
import com.enroque.catalogo.dto.MateriaResponse;
import com.enroque.catalogo.service.CatalogoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/materias")
@RequiredArgsConstructor
public class CatalogoController {

    private final CatalogoService catalogoService;

    @GetMapping
    public List<MateriaResponse> listarMaterias() {
        return catalogoService.listarMaterias();
    }

    @GetMapping("/{id}/comisiones")
    public List<ComisionResponse> listarComisiones(@PathVariable Long id) {
        return catalogoService.listarComisiones(id);
    }
}
