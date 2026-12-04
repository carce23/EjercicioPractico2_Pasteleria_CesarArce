package com.dulceantojo.pasteleria.repository;

import com.dulceantojo.pasteleria.domain.Postre;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PostreRepository extends JpaRepository<Postre, Integer> {

    List<Postre> findAllByActivoTrue();

    List<Postre> findByCategoriaPostre_IdCategoriaAndActivoTrueOrderByNombreAsc(
            Integer idCategoria);

    @Query("SELECT p FROM Postre p WHERE p.existencias > 0 "
            + "AND p.precio BETWEEN :precioMinimo AND :precioMaximo ORDER BY p.precio ASC")
    List<Postre> buscarConExistenciasPorPrecio(
            @Param("precioMinimo") BigDecimal precioMinimo,
            @Param("precioMaximo") BigDecimal precioMaximo);

    @Query(value = "SELECT p.nombre, SUM(d.cantidad), "
            + "SUM(d.cantidad * d.precio_historico) "
            + "FROM postre p JOIN detalle_pedido d ON p.id_postre = d.id_postre "
            + "JOIN pedido pe ON d.id_pedido = pe.id_pedido "
            + "WHERE pe.estado IN ('Activo', 'Pagado') "
            + "GROUP BY p.id_postre, p.nombre ORDER BY p.nombre",
            nativeQuery = true)
    List<Object[]> reporteVentas();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Postre p WHERE p.idPostre = :idPostre")
    Optional<Postre> buscarParaPedido(@Param("idPostre") Integer idPostre);
}
