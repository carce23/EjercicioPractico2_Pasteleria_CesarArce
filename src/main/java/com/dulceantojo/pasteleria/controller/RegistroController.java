package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.domain.Usuario;
import com.dulceantojo.pasteleria.service.RegistroService;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/registro")
public class RegistroController {

    private final RegistroService registroService;
    private final MessageSource messageSource;

    public RegistroController(RegistroService registroService,
            MessageSource messageSource) {

        this.registroService = registroService;
        this.messageSource = messageSource;
    }

    @InitBinder("usuario")
    public void camposRegistro(WebDataBinder binder) {
        binder.setAllowedFields("username", "password", "nombre", "apellidos", "correo");
    }

    @GetMapping("/nuevo")
    public String formularioRegistro(Model model) {

        model.addAttribute("usuario", new Usuario());

        return "registro/nuevo";
    }

    @PostMapping("/guardar")
    public String registrarCliente(@Valid @ModelAttribute("usuario") Usuario usuario,
            BindingResult resultado, RedirectAttributes atributos) {

        if (resultado.hasErrors()) {
            return "registro/nuevo";
        }

        try {
            registroService.registrarCliente(usuario);

            atributos.addFlashAttribute("todoOk", messageSource.getMessage(
                    "registro.mensaje.activacion.ok", null, Locale.getDefault()));

            return "redirect:/login";

        } catch (IllegalArgumentException e) {

            String clave = "registro.error02".equals(e.getMessage())
                    ? "registro.error02" : "registro.error01";

            resultado.reject(clave);

        } catch (DataIntegrityViolationException e) {

            resultado.reject("registro.error01");

        } catch (MessagingException | MailException | IllegalStateException e) {

            resultado.reject("registro.error03");
        }

        return "registro/nuevo";
    }

    @GetMapping("/activacion/{token}")
    public String activarCuenta(@PathVariable String token,
            RedirectAttributes atributos) {

        if (registroService.activarCuenta(token)) {

            atributos.addFlashAttribute("todoOk", messageSource.getMessage(
                    "registro.activacion.ok", null, Locale.getDefault()));

        } else {

            atributos.addFlashAttribute("error", messageSource.getMessage(
                    "registro.activar.error", null, Locale.getDefault()));
        }

        return "redirect:/login";
    }
}
