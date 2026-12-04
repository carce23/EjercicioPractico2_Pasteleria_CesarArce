package com.dulceantojo.pasteleria.service;

import com.dulceantojo.pasteleria.domain.Usuario;
import com.dulceantojo.pasteleria.repository.UsuarioRepository;
import com.dulceantojo.pasteleria.repository.RolRepository;
import jakarta.mail.MessagingException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistroService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final CorreoService correoService;
    private final PasswordEncoder passwordEncoder;
    private final MessageSource messageSource;

    @Value("${servidor.http}")
    private String servidor;

    public RegistroService(UsuarioRepository usuarioRepository,
            RolRepository rolRepository, CorreoService correoService,
            PasswordEncoder passwordEncoder, MessageSource messageSource) {

        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.correoService = correoService;
        this.passwordEncoder = passwordEncoder;
        this.messageSource = messageSource;
    }

    @Transactional(rollbackFor = MessagingException.class)
    public void registrarCliente(Usuario datos) throws MessagingException {

        if (usuarioRepository.existsByUsernameOrCorreo(
                datos.getUsername().trim(), datos.getCorreo().trim())) {
            throw new IllegalArgumentException("registro.error01");
        }

        if (datos.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("registro.error02");
        }

        var rol = rolRepository.findByNombre("CLIENTE")
                .orElseThrow(() -> new IllegalStateException("El rol CLIENTE no existe"));

        var usuario = new Usuario();

        usuario.setUsername(datos.getUsername().trim());
        usuario.setNombre(datos.getNombre().trim());
        usuario.setApellidos(datos.getApellidos().trim());
        usuario.setCorreo(datos.getCorreo().trim());
        usuario.setPassword(passwordEncoder.encode(datos.getPassword()));
        usuario.setActivo(false);
        usuario.setTokenActivacion(UUID.randomUUID().toString().replace("-", ""));
        usuario.setRoles(new HashSet<>());
        usuario.getRoles().add(rol);

        usuarioRepository.saveAndFlush(usuario);

        String enlace = servidor + "/registro/activacion/"
                + usuario.getTokenActivacion();

        String asunto = messageSource.getMessage(
                "registro.mensaje.activacion", null, Locale.getDefault());

        String contenido = String.format(
                messageSource.getMessage("registro.correo.activar",
                        null, Locale.getDefault()), enlace);

        correoService.enviarActivacion(usuario.getCorreo(), asunto, contenido);
    }

    @Transactional
    public boolean activarCuenta(String token) {

        var usuario = usuarioRepository.findByTokenActivacionAndActivoFalse(token);

        if (usuario.isEmpty()) {
            return false;
        }

        usuario.get().setActivo(true);
        usuario.get().setTokenActivacion(null);

        usuarioRepository.save(usuario.get());

        return true;
    }
}
