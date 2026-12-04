package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.service.PedidoService;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping("/mis-pedidos")
    public String verMisPedidos(@RequestParam(required = false) Integer idPedido,
            Authentication autenticacion, Model model) {

        if (idPedido != null) {

            var pedido = pedidoService.consultarDetalle(idPedido, autenticacion.getName());

            if (pedido.isEmpty()) {
                throw new AccessDeniedException("Pedido no disponible");
            }

            model.addAttribute("pedido", pedido.get());

            return "pedido/detalle";
        }

        model.addAttribute("pedidos",
                pedidoService.consultarPedidos(autenticacion.getName()));

        return "pedido/listado";
    }
}
