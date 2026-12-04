package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.service.CategoriaPostreService;
import com.dulceantojo.pasteleria.service.PostreService;
import java.math.BigDecimal;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/consultas")
public class ConsultasPostreController {

    private final CategoriaPostreService categoriaService;
    private final PostreService postreService;
    private final MessageSource messageSource;

    public ConsultasPostreController(CategoriaPostreService categoriaService,
            PostreService postreService, MessageSource messageSource) {

        this.categoriaService = categoriaService;
        this.postreService = postreService;
        this.messageSource = messageSource;
    }

    @GetMapping("/postres")
    public String consultarPostres(@RequestParam(required = false) Integer idCategoria,
            @RequestParam(required = false) BigDecimal precioInf,
            @RequestParam(required = false) BigDecimal precioSup, Model model) {

        model.addAttribute("categorias", categoriaService.consultarCategorias(true));
        model.addAttribute("idCategoria", idCategoria);
        model.addAttribute("precioInf", precioInf);
        model.addAttribute("precioSup", precioSup);

        if (idCategoria != null) {
            model.addAttribute("resultadoCategoria",
                    postreService.consultarPorCategoria(idCategoria));
        }

        if (precioInf != null || precioSup != null) {

            if (precioInf == null || precioSup == null || precioInf.signum() < 0
                    || precioSup.compareTo(precioInf) < 0) {

                model.addAttribute("error", messageSource.getMessage(
                        "consultas.error01", null, Locale.getDefault()));

            } else {
                model.addAttribute("resultadoPrecio",
                        postreService.consultarPorPrecio(precioInf, precioSup));
            }
        }

        return "consultas/listado";
    }

    @GetMapping("/reporte")
    public String consultarReporte(Model model) {

        model.addAttribute("ventas", postreService.consultarVentas());

        return "consultas/reporte";
    }
}
