package com.enroque.usuario.service;

import com.enroque.error.NoEncontradoException;
import com.enroque.error.SinPermisoException;
import com.enroque.usuario.model.Rol;
import com.enroque.usuario.model.Usuario;
import com.enroque.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public Usuario buscarEstudiante(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el usuario " + id));
        if (usuario.getRol() != Rol.ESTUDIANTE) {
            throw new SinPermisoException("Solo un estudiante puede hacer esto");
        }
        return usuario;
    }
}
