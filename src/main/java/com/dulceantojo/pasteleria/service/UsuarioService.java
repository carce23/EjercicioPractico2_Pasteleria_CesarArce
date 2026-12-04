package com.dulceantojo.pasteleria.service;

import com.dulceantojo.pasteleria.domain.Rol;
import com.dulceantojo.pasteleria.domain.Usuario;
import com.dulceantojo.pasteleria.repository.RolRepository;
import com.dulceantojo.pasteleria.repository.UsuarioRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;

    public UsuarioService(UsuarioRepository usuarioRepository,
            RolRepository rolRepository) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
    }

    @Transactional(readOnly = true)
    public List<Usuario> consultarUsuarios() {

        var usuarios = usuarioRepository.findAll();

        for (Usuario usuario : usuarios) {
            usuario.getRoles().size();
        }

        return usuarios;
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> buscarUsuario(Integer idUsuario) {

        var usuario = usuarioRepository.findById(idUsuario);
        usuario.ifPresent(u -> u.getRoles().size());

        return usuario;
    }

    @Transactional(readOnly = true)
    public List<Rol> consultarRoles() {
        return rolRepository.findAll();
    }

    @Transactional
    public void actualizarUsuario(Integer idUsuario, String nombre,
            String apellidos, String correo, boolean activo,
            List<Integer> idsRoles) {

        var usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        if (nombre.isBlank() || nombre.length() > 40
                || apellidos.isBlank() || apellidos.length() > 60
                || correo.isBlank() || correo.length() > 75
                || idsRoles == null || idsRoles.isEmpty()) {

            throw new IllegalArgumentException("Datos de usuario inválidos");
        }

        var roles = rolRepository.findAllById(idsRoles);

        if (roles.size() != new HashSet<>(idsRoles).size()) {
            throw new IllegalArgumentException("Roles inválidos");
        }

        usuario.setNombre(nombre.trim());
        usuario.setApellidos(apellidos.trim());
        usuario.setCorreo(correo.trim());
        usuario.setActivo(activo);
        usuario.setRoles(new HashSet<>(roles));

        if (activo) {
            usuario.setTokenActivacion(null);
        }

        usuarioRepository.saveAndFlush(usuario);
    }

    @Transactional
    public void eliminarUsuario(Integer idUsuario) {

        var usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        usuario.getRoles().clear();

        usuarioRepository.delete(usuario);
        usuarioRepository.flush();
    }
}