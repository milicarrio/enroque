package com.enroque.catalogo;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.enroque.catalogo.repository.MateriaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/** Usa los datos que carga DatosDeEjemplo. */
@SpringBootTest
@AutoConfigureMockMvc
class CatalogoApiTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private MateriaRepository materiaRepository;

    @Test
    void listaLasMateriasOrdenadasPorAnio() throws Exception {
        mockMvc.perform(get("/api/materias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].anio", contains(1, 1, 2)));
    }

    @Test
    void listaLasComisionesDeUnaMateria() throws Exception {
        Long analisis = materiaRepository.findAll().stream()
                .filter(m -> m.getNombre().equals("Análisis Matemático I"))
                .findFirst().orElseThrow().getId();

        mockMvc.perform(get("/api/materias/{id}/comisiones", analisis))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].codigo", contains("1K1", "1K2", "1K3", "1K4")));
    }

    @Test
    void unaMateriaInexistenteDa404ConElFormatoDeError() throws Exception {
        mockMvc.perform(get("/api/materias/{id}/comisiones", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensaje").value("No existe la materia 9999"));
    }

    @Test
    void unIdQueNoEsNumeroDa400ConElFormatoDeError() throws Exception {
        mockMvc.perform(get("/api/materias/{id}/comisiones", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
