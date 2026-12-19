package com.enroque.config;

import com.enroque.catalogo.model.Comision;
import com.enroque.catalogo.model.Materia;
import com.enroque.catalogo.model.Turno;
import com.enroque.catalogo.repository.ComisionRepository;
import com.enroque.catalogo.repository.MateriaRepository;
import com.enroque.usuario.model.Rol;
import com.enroque.usuario.model.Usuario;
import com.enroque.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Carga el catálogo y los usuarios de ejemplo al arrancar, solo si la base está vacía. */
@Component
@RequiredArgsConstructor
public class DatosDeEjemplo implements CommandLineRunner {

    private final MateriaRepository materiaRepository;
    private final ComisionRepository comisionRepository;
    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (materiaRepository.count() > 0 || usuarioRepository.count() > 0) {
            return;
        }

        Materia analisis = materia("Análisis Matemático I", 1);
        comision(analisis, "1K1", Turno.MANANA, "Lun y Mié 8:00 a 11:45");
        comision(analisis, "1K2", Turno.TARDE, "Lun y Mié 13:30 a 17:15");
        comision(analisis, "1K3", Turno.NOCHE, "Lun y Mié 18:30 a 22:15");
        comision(analisis, "1K4", Turno.NOCHE, "Mar y Jue 18:30 a 22:15");

        Materia algebra = materia("Álgebra y Geometría Analítica", 1);
        comision(algebra, "1K1", Turno.MANANA, "Mar y Jue 8:00 a 11:45");
        comision(algebra, "1K2", Turno.TARDE, "Mar y Jue 13:30 a 17:15");
        comision(algebra, "1K3", Turno.NOCHE, "Mar y Vie 18:30 a 22:15");

        Materia fisica = materia("Física II", 2);
        comision(fisica, "2K1", Turno.MANANA, "Lun y Vie 8:00 a 11:45");
        comision(fisica, "2K2", Turno.TARDE, "Lun y Vie 13:30 a 17:15");
        comision(fisica, "2K3", Turno.NOCHE, "Lun y Vie 18:30 a 22:15");

        estudiante("10001", "Ana", "ana@example.com");
        estudiante("10002", "Bruno", "bruno@example.com");
        estudiante("10003", "Caro", "caro@example.com");
        estudiante("10004", "Diego", "diego@example.com");
        usuarioRepository.save(Usuario.builder()
                .nombre("Responsable").email("responsable@example.com").rol(Rol.RESPONSABLE).build());
    }

    private Materia materia(String nombre, int anio) {
        return materiaRepository.save(Materia.builder().nombre(nombre).anio(anio).build());
    }

    private void comision(Materia materia, String codigo, Turno turno, String horario) {
        comisionRepository.save(Comision.builder()
                .materia(materia).codigo(codigo).turno(turno).horario(horario).build());
    }

    private void estudiante(String legajo, String nombre, String email) {
        usuarioRepository.save(Usuario.builder()
                .legajo(legajo).nombre(nombre).email(email).rol(Rol.ESTUDIANTE).build());
    }
}
