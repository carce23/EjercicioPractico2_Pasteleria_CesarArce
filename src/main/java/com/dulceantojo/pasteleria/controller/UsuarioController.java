package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.service.UsuarioService;
import java.util.List;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    public UsuarioController(UsuarioService usuarioService,
            MessageSource messageSource) {

        this.usuarioService = usuarioService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String verUsuarios(Model model) {

        var usuarios = usuarioService.consultarUsuarios();

        model.addAttribute("usuarios", usuarios);
        model.addAttribute("totalUsuarios", usuarios.size());

        return "usuario/listado";
    }

    @GetMapping("/modificar/{idUsuario}")
    public String editarUsuario(@PathVariable Integer idUsuario,
            Model model, RedirectAttributes atributos) {

        var usuario = usuarioService.buscarUsuario(idUsuario);

        if (usuario.isEmpty()) {

            atributos.addFlashAttribute("error", messageSource.getMessage(
                    "usuario.error01", null, Locale.getDefault()));

            return "redirect:/usuarios/listado";
        }

        model.addAttribute("usuario", usuario.get());
        model.addAttribute("roles", usuarioService.consultarRoles());

        return "usuario/modifica";
    }

    @PostMapping("/guardar")
    public String actualizarUsuario(@RequestParam Integer idUsuario,
            @RequestParam String nombre, @RequestParam String apellidos,
            @RequestParam String correo,
            @RequestParam(defaultValue = "false") boolean activo,
            @RequestParam(required = false) List<Integer> idsRoles,
            RedirectAttributes atributos) {

        try {
            usuarioService.actualizarUsuario(
                    idUsuario, nombre, apellidos, correo, activo, idsRoles);

            atributos.addFlashAttribute("todoOk", messageSource.getMessage(
                    "mensaje.actualizado", null, Locale.getDefault()));

            return "redirect:/usuarios/listado";

        } catch (IllegalArgumentException | jakarta.validation.ConstraintViolationException e) {

            atributos.addFlashAttribute("error", messageSource.getMessage(
                    "usuario.error03", null, Locale.getDefault()));

        } catch (DataIntegrityViolationException e) {

            atributos.addFlashAttribute("error", messageSource.getMessage(
                    "usuario.error04", null, Locale.getDefault()));
        }

        return "redirect:/usuarios/modificar/" + idUsuario;
    }

    @PostMapping("/eliminar")
    public String eliminarUsuario(@RequestParam Integer idUsuario,
            RedirectAttributes atributos) {

        try {
            usuarioService.eliminarUsuario(idUsuario);

            atributos.addFlashAttribute("todoOk", messageSource.getMessage(
                    "mensaje.eliminado", null, Locale.getDefault()));

        } catch (IllegalArgumentException e) {

            atributos.addFlashAttribute("error", messageSource.getMessage(
                    "usuario.error01", null, Locale.getDefault()));

        } catch (DataIntegrityViolationException e) {

            atributos.addFlashAttribute("error", messageSource.getMessage(
                    "usuario.error02", null, Locale.getDefault()));
        }

        return "redirect:/usuarios/listado";
    }
}
