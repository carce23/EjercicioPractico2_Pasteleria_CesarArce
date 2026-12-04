package com.dulceantojo.pasteleria.repository;

import com.dulceantojo.pasteleria.domain.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByUsernameAndActivoTrue(String username);

    boolean existsByUsernameOrCorreo(String username, String correo);

    Optional<Usuario> findByTokenActivacionAndActivoFalse(String tokenActivacion);
}
