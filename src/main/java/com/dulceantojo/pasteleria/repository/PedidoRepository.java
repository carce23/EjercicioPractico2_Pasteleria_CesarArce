package com.dulceantojo.pasteleria.repository;

import com.dulceantojo.pasteleria.domain.Pedido;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    List<Pedido> findByUsuario_IdUsuarioOrderByFechaDescIdPedidoDesc(Integer idUsuario);

    @Query("SELECT p FROM Pedido p "
            + "LEFT JOIN FETCH p.detalles d "
            + "LEFT JOIN FETCH d.postre "
            + "WHERE p.idPedido = :idPedido AND p.usuario.idUsuario = :idUsuario")
    Optional<Pedido> findByIdPedidoYUsuarioConDetalles(@Param("idPedido") Integer idPedido,
            @Param("idUsuario") Integer idUsuario);
}