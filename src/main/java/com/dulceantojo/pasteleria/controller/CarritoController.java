package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.service.CarritoService;
import jakarta.servlet.http.HttpSession;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/carrito")
public class CarritoController {

    private final CarritoService carritoService;
    private final MessageSource messageSource;

    public CarritoController(CarritoService carritoService,
            MessageSource messageSource) {

        this.carritoService = carritoService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String verCarrito(HttpSession session, Model model) {

        var carrito = carritoService.consultarCarrito(session);

        model.addAttribute("carritoItems", carrito);
        model.addAttribute("subtotal", carritoService.calcularSubtotal(carrito));
        model.addAttribute("impuesto", carritoService.calcularImpuesto(carrito));
        model.addAttribute("envio", carritoService.calcularEnvio(carrito));
        model.addAttribute("total", carritoService.calcularTotal(carrito));

        return "carrito/listado";
    }

    @PostMapping("/agregar")
    public String agregarPostre(@RequestParam Integer idPostre,
            HttpSession session, RedirectAttributes atributos) {

        try {
            carritoService.agregarPostre(session, idPostre);

            atributos.addFlashAttribute("todoOk", messageSource.getMessage(
                    "carrito.agregado", null, Locale.getDefault()));

        } catch (IllegalArgumentException e) {

            atributos.addFlashAttribute("error", messageSource.getMessage(
                    "carrito.error01", null, Locale.getDefault()));
        }

        return "redirect:/postres/catalogo";
    }

    @PostMapping("/actualizar")
    public String actualizarCarrito(@RequestParam Integer idPostre,
            @RequestParam int cantidad, HttpSession session,
            RedirectAttributes atributos) {

        try {
            carritoService.cambiarCantidad(session, idPostre, cantidad);

            atributos.addFlashAttribute("todoOk", messageSource.getMessage(
                    "mensaje.actualizado", null, Locale.getDefault()));

        } catch (IllegalArgumentException e) {

            atributos.addFlashAttribute("error", messageSource.getMessage(
                    "carrito.error01", null, Locale.getDefault()));
        }

        return "redirect:/carrito/listado";
    }

    @PostMapping("/eliminar")
    public String quitarPostre(@RequestParam Integer idPostre,
            HttpSession session, RedirectAttributes atributos) {

        carritoService.quitarPostre(session, idPostre);

        atributos.addFlashAttribute("todoOk", messageSource.getMessage(
                "carrito.eliminado", null, Locale.getDefault()));

        return "redirect:/carrito/listado";
    }

    @PostMapping("/confirmar")
    public String confirmarPedido(HttpSession session,
            Authentication autenticacion, RedirectAttributes atributos) {

        synchronized (session) {

            try {
                var pedido = carritoService.confirmarPedido(
                        carritoService.consultarCarrito(session),
                        autenticacion.getName());

                session.removeAttribute("carrito");

                atributos.addAttribute("idPedido", pedido.getIdPedido());

                atributos.addFlashAttribute("todoOk", messageSource.getMessage(
                        "pedido.confirmacion", null, Locale.getDefault()));

                return "redirect:/pedidos/mis-pedidos";

            } catch (IllegalArgumentException | org.springframework.dao.DataAccessException e) {

                atributos.addFlashAttribute("error", messageSource.getMessage(
                        "carrito.error02", null, Locale.getDefault()));

                return "redirect:/carrito/listado";
            }
        }
    }
}
