package com.enroque.pedido;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import com.enroque.catalogo.repository.ComisionRepository;
import com.enroque.convocatoria.model.Convocatoria;
import com.enroque.convocatoria.model.EstadoConvocatoria;
import com.enroque.convocatoria.repository.ConvocatoriaRepository;
import com.enroque.pedido.model.Pedido;
import com.enroque.pedido.repository.PedidoRepository;
import com.enroque.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/** Usa los datos de DatosDeEjemplo. Con @Transactional, lo que guarda cada test se deshace al terminar. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PedidoApiTest {

    private static final String USUARIO = "X-Usuario-Id";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private ComisionRepository comisionRepository;
    @Autowired
    private ConvocatoriaRepository convocatoriaRepository;
    @Autowired
    private PedidoRepository pedidoRepository;

    private Long ana;
    private Long bruno;
    private Long responsable;

    @BeforeEach
    void abrirUnaConvocatoria() {
        ana = usuario("ana@example.com");
        bruno = usuario("bruno@example.com");
        responsable = usuario("responsable@example.com");
        convocatoriaRepository.save(Convocatoria.builder()
                .nombre("1er cuatrimestre").fechaCierre(LocalDateTime.now().plusDays(7))
                .estado(EstadoConvocatoria.ABIERTA).build());
    }

    @Test
    void creaUnPedidoYLoMuestraEnLosMios() throws Exception {
        crear(ana, pedido("Análisis Matemático I", "1K1", "1K3", "TRABAJO", "Trabajo de 8 a 14"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.estadoPrioridad").value("PENDIENTE"));

        mockMvc.perform(get("/api/pedidos/mios").header(USUARIO, ana))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].materia.nombre").value("Análisis Matemático I"))
                .andExpect(jsonPath("$[0].comisionActual.codigo").value("1K1"))
                .andExpect(jsonPath("$[0].comentario").value("Trabajo de 8 a 14"));

        mockMvc.perform(get("/api/pedidos/mios").header(USUARIO, bruno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void sePuedePedirCambioEnVariasMaterias() throws Exception {
        crear(ana, pedidoDeAnalisis()).andExpect(status().isCreated());
        crear(ana, pedido("Física II", "2K1", "2K2", "NINGUNO", "")).andExpect(status().isCreated());
    }

    @Test
    void unSegundoPedidoActivoEnLaMismaMateriaDa409() throws Exception {
        crear(ana, pedidoDeAnalisis()).andExpect(status().isCreated());

        crear(ana, pedidoDeAnalisis())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("Ya tenés un pedido activo para esta materia"));
    }

    @Test
    void despuesDeCancelarSePuedePedirDeNuevo() throws Exception {
        crear(ana, pedidoDeAnalisis()).andExpect(status().isCreated());

        mockMvc.perform(patch("/api/pedidos/{id}/cancelar", unicoPedido().getId()).header(USUARIO, ana))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADO"));

        crear(ana, pedidoDeAnalisis()).andExpect(status().isCreated());
    }

    @Test
    void cancelarUnPedidoAjenoDa403() throws Exception {
        crear(ana, pedidoDeAnalisis()).andExpect(status().isCreated());

        mockMvc.perform(patch("/api/pedidos/{id}/cancelar", unicoPedido().getId()).header(USUARIO, bruno))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void unResponsableNoPuedeCrearPedidos() throws Exception {
        crear(responsable, pedidoDeAnalisis()).andExpect(status().isForbidden());
    }

    @Test
    void sinElHeaderDeUsuarioDa400() throws Exception {
        mockMvc.perform(get("/api/pedidos/mios"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Falta el header X-Usuario-Id"));
    }

    @Test
    void unComentarioDeMasDe300CaracteresDa400() throws Exception {
        crear(ana, pedido("Análisis Matemático I", "1K1", "1K3", "OTRO", "a".repeat(300)))
                .andExpect(status().isCreated());

        crear(bruno, pedido("Análisis Matemático I", "1K1", "1K3", "OTRO", "a".repeat(301)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("comentario: puede tener hasta 300 caracteres"));
    }

    @Test
    void unMotivoQueNoExisteDa400() throws Exception {
        crear(ana, pedido("Análisis Matemático I", "1K1", "1K3", "VACACIONES", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    private ResultActions crear(Long usuarioId, String json) throws Exception {
        return mockMvc.perform(post("/api/pedidos")
                .header(USUARIO, usuarioId).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private String pedidoDeAnalisis() {
        return pedido("Análisis Matemático I", "1K1", "1K3", "NINGUNO", "");
    }

    /** La segunda opción repite la primera. */
    private String pedido(String materia, String actual, String opcion, String motivo, String comentario) {
        Long opcionId = comision(materia, opcion);
        return """
                {"comisionActualId": %d, "primeraOpcionId": %d, "segundaOpcionId": %d,
                 "motivo": "%s", "comentario": "%s"}
                """.formatted(comision(materia, actual), opcionId, opcionId, motivo, comentario);
    }

    private Pedido unicoPedido() {
        return pedidoRepository.findAll().getFirst();
    }

    private Long usuario(String email) {
        return usuarioRepository.findAll().stream()
                .filter(u -> u.getEmail().equals(email)).findFirst().orElseThrow().getId();
    }

    private Long comision(String materia, String codigo) {
        return comisionRepository.findAll().stream()
                .filter(c -> c.getMateria().getNombre().equals(materia) && c.getCodigo().equals(codigo))
                .findFirst().orElseThrow().getId();
    }
}
