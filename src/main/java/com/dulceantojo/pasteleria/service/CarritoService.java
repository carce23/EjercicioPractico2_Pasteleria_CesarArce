package com.dulceantojo.pasteleria.service;

import com.dulceantojo.pasteleria.domain.DetallePedido;
import com.dulceantojo.pasteleria.domain.EstadoPedido;
import com.dulceantojo.pasteleria.domain.ItemPostre;
import com.dulceantojo.pasteleria.domain.Pedido;
import com.dulceantojo.pasteleria.repository.DetallePedidoRepository;
import com.dulceantojo.pasteleria.repository.PedidoRepository;
import com.dulceantojo.pasteleria.repository.PostreRepository;
import com.dulceantojo.pasteleria.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarritoService {

    private final PostreRepository postreRepository;
    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detalleRepository;
    private final UsuarioRepository usuarioRepository;

    private static final BigDecimal IVA = new BigDecimal("0.13");
    private static final BigDecimal ENVIO = new BigDecimal("1500.00");

    public CarritoService(PostreRepository postreRepository,
            PedidoRepository pedidoRepository,
            DetallePedidoRepository detalleRepository,
            UsuarioRepository usuarioRepository) {

        this.postreRepository = postreRepository;
        this.pedidoRepository = pedidoRepository;
        this.detalleRepository = detalleRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @SuppressWarnings("unchecked")
    public List<ItemPostre> consultarCarrito(HttpSession session) {

        List<ItemPostre> carrito = (List<ItemPostre>) session.getAttribute("carrito");

        if (carrito == null) {
            carrito = new ArrayList<>();
        }

        return carrito;
    }

    @Transactional(readOnly = true)
    public void agregarPostre(HttpSession session, Integer idPostre) {

        synchronized (session) {

            var postre = postreRepository.findById(idPostre)
                    .orElseThrow(() -> new IllegalArgumentException("Postre no encontrado"));

            var carrito = consultarCarrito(session);

            var encontrado = carrito.stream()
                    .filter(i -> idPostre.equals(i.getPostre().getIdPostre()))
                    .findFirst();

            int cantidad = encontrado.isPresent()
                    ? encontrado.get().getCantidad() + 1 : 1;

            if (!postre.isActivo() || cantidad > postre.getExistencias()) {
                throw new IllegalArgumentException("Existencias insuficientes");
            }

            if (encontrado.isPresent()) {
                encontrado.get().setCantidad(cantidad);
                encontrado.get().setPostre(postre);
            } else {
                var item = new ItemPostre();

                item.setPostre(postre);
                item.setPrecioHistorico(postre.getPrecio());
                item.setCantidad(cantidad);

                carrito.add(item);
            }

            session.setAttribute("carrito", carrito);
        }
    }

    @Transactional(readOnly = true)
    public void cambiarCantidad(HttpSession session, Integer idPostre,
            int cantidad) {

        synchronized (session) {

            var carrito = consultarCarrito(session);

            var item = carrito.stream()
                    .filter(i -> idPostre.equals(i.getPostre().getIdPostre()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(
                    "Postre no encontrado en el carrito"));

            var postre = postreRepository.findById(idPostre)
                    .orElseThrow(() -> new IllegalArgumentException("Postre no encontrado"));

            if (cantidad <= 0 || !postre.isActivo()
                    || cantidad > postre.getExistencias()) {

                throw new IllegalArgumentException("Cantidad no disponible");
            }

            item.setCantidad(cantidad);
            item.setPostre(postre);

            session.setAttribute("carrito", carrito);
        }
    }

    public void quitarPostre(HttpSession session, Integer idPostre) {

        synchronized (session) {

            var carrito = consultarCarrito(session);

            carrito.removeIf(i -> idPostre.equals(i.getPostre().getIdPostre()));

            session.setAttribute("carrito", carrito);
        }
    }

    public BigDecimal calcularSubtotal(List<ItemPostre> carrito) {

        return carrito.stream()
                .map(ItemPostre::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calcularImpuesto(List<ItemPostre> carrito) {

        return calcularSubtotal(carrito)
                .multiply(IVA)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calcularEnvio(List<ItemPostre> carrito) {

        return carrito.isEmpty() ? BigDecimal.ZERO.setScale(2) : ENVIO;
    }

    public BigDecimal calcularTotal(List<ItemPostre> carrito) {

        return calcularSubtotal(carrito)
                .add(calcularImpuesto(carrito))
                .add(calcularEnvio(carrito));
    }

    @Transactional
    public Pedido confirmarPedido(List<ItemPostre> carrito, String username) {

        if (carrito.isEmpty()) {
            throw new IllegalArgumentException("Carrito vacío");
        }

        var usuario = usuarioRepository.findByUsernameAndActivoTrue(username)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        var pedido = new Pedido();

        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDateTime.now());
        pedido.setSubtotal(calcularSubtotal(carrito));
        pedido.setImpuesto(calcularImpuesto(carrito));
        pedido.setEnvio(calcularEnvio(carrito));
        pedido.setTotal(calcularTotal(carrito));
        pedido.setEstado(EstadoPedido.Activo);

        pedido = pedidoRepository.save(pedido);

        var items = new ArrayList<>(carrito);
        items.sort(Comparator.comparing(i -> i.getPostre().getIdPostre()));

        for (var item : items) {

            var postre = postreRepository.buscarParaPedido(
                    item.getPostre().getIdPostre())
                    .orElseThrow(() -> new IllegalArgumentException("Postre no encontrado"));

            if (!postre.isActivo() || item.getCantidad() <= 0
                    || item.getCantidad() > postre.getExistencias()) {

                throw new IllegalArgumentException(
                        "Existencias insuficientes: " + postre.getNombre());
            }

            var detalle = new DetallePedido();

            detalle.setPedido(pedido);
            detalle.setPostre(postre);
            detalle.setPrecioHistorico(item.getPrecioHistorico());
            detalle.setCantidad(item.getCantidad());

            detalleRepository.save(detalle);

            postre.setExistencias(postre.getExistencias() - item.getCantidad());

            postreRepository.save(postre);
        }

        detalleRepository.flush();

        return pedido;
    }
}
