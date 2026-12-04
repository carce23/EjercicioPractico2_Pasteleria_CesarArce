package com.dulceantojo.pasteleria.service;

import com.dulceantojo.pasteleria.domain.Pedido;
import com.dulceantojo.pasteleria.repository.PedidoRepository;
import com.dulceantojo.pasteleria.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoService(PedidoRepository pedidoRepository,
            UsuarioRepository usuarioRepository) {

        this.pedidoRepository = pedidoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<Pedido> consultarPedidos(String username) {

        var usuario = usuarioRepository.findByUsernameAndActivoTrue(username)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        return pedidoRepository.findByUsuario_IdUsuarioOrderByFechaDescIdPedidoDesc(
                usuario.getIdUsuario());
    }

    @Transactional(readOnly = true)
    public Optional<Pedido> consultarDetalle(Integer idPedido, String username) {

        var usuario = usuarioRepository.findByUsernameAndActivoTrue(username)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        return pedidoRepository.findByIdPedidoYUsuarioConDetalles(
                idPedido, usuario.getIdUsuario());
    }
}
