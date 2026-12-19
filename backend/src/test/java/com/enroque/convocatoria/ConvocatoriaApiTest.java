package com.enroque.convocatoria;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import com.enroque.convocatoria.model.Convocatoria;
import com.enroque.convocatoria.model.EstadoConvocatoria;
import com.enroque.convocatoria.repository.ConvocatoriaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** Con @Transactional, lo que guarda cada test se deshace al terminar. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ConvocatoriaApiTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ConvocatoriaRepository convocatoriaRepository;

    @Test
    void creaUnaConvocatoriaYLaMuestraComoActual() throws Exception {
        mockMvc.perform(post("/api/admin/convocatorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre": "1er cuatrimestre", "fechaCierre": "%s"}
                                """.formatted(LocalDateTime.now().plusDays(7))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ABIERTA"));

        mockMvc.perform(get("/api/convocatorias/actual"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("1er cuatrimestre"));
    }

    @Test
    void sinNombreNiFechaDa400YDiceQueCamposFaltan() throws Exception {
        mockMvc.perform(post("/api/admin/convocatorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("fechaCierre: es obligatoria; nombre: es obligatorio"));
    }

    @Test
    void alCerrarlaDejaDeSerLaActual() throws Exception {
        Long id = guardar(EstadoConvocatoria.ABIERTA);

        mockMvc.perform(patch("/api/admin/convocatorias/{id}/cerrar", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CERRADA"));

        mockMvc.perform(get("/api/convocatorias/actual"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("No hay una convocatoria abierta"));
    }

    @Test
    void cerrarUnaYaCerradaDa409() throws Exception {
        Long id = guardar(EstadoConvocatoria.CERRADA);

        mockMvc.perform(patch("/api/admin/convocatorias/{id}/cerrar", id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    private Long guardar(EstadoConvocatoria estado) {
        return convocatoriaRepository.save(Convocatoria.builder()
                .nombre("1er cuatrimestre").fechaCierre(LocalDateTime.now().plusDays(7)).estado(estado)
                .build()).getId();
    }
}
