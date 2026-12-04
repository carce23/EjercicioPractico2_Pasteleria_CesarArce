package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.domain.CategoriaPostre;
import com.dulceantojo.pasteleria.service.CategoriaPostreService;
import jakarta.validation.Valid;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categorias")
public class CategoriaPostreController {

    private final CategoriaPostreService categoriaService;
    private final MessageSource messageSource;

    public CategoriaPostreController(CategoriaPostreService categoriaService,
            MessageSource messageSource) {
        this.categoriaService = categoriaService;
        this.messageSource = messageSource;
    }

    @InitBinder("categoria")
    public void camposCategoria(WebDataBinder binder) {
        binder.setAllowedFields("idCategoria", "nombre", "descripcion", "activo");
    }

    @GetMapping("/listado")
    public String verCategorias(Model model) {

        model.addAttribute("categoria", new CategoriaPostre());
        cargarListado(model);

        return "categoria/listado";
    }

    @GetMapping("/modificar/{idCategoria}")
    public String editarCategoria(@PathVariable Integer idCategoria,
            Model model, RedirectAttributes atributos) {

        var categoria = categoriaService.buscarCategoria(idCategoria);

        if (categoria.isEmpty()) {
            atributos.addFlashAttribute("error", messageSource.getMessage(
                    "categoria.error01", null, Locale.getDefault()));

            return "redirect:/categorias/listado";
        }

        model.addAttribute("categoria", categoria.get());

        return "categoria/modifica";
    }

    @PostMapping("/guardar")
    public String guardarCategoria(
            @Valid @ModelAttribute("categoria") CategoriaPostre categoria,
            BindingResult resultado, Model model, RedirectAttributes atributos) {

        if (categoria.getNombre() == null || categoria.getNombre().isBlank()) {
            resultado.rejectValue("nombre", "categoria.nombre.requerido");
        }

        if (!resultado.hasErrors()) {
            try {
                categoriaService.guardarCategoria(categoria);

                atributos.addFlashAttribute("todoOk", messageSource.getMessage(
                        "mensaje.actualizado", null, Locale.getDefault()));

                return "redirect:/categorias/listado";

            } catch (DataIntegrityViolationException e) {
                resultado.reject("categoria.error04");
            } catch (IllegalArgumentException e) {
                resultado.reject("categoria.error01");
            }
        }

        if (categoria.getIdCategoria() != null) {
            return "categoria/modifica";
        }

        cargarListado(model);
        model.addAttribute("abrirAgregar", true);

        return "categoria/listado";
    }

    @PostMapping("/eliminar")
    public String eliminarCategoria(@RequestParam Integer idCategoria,
            RedirectAttributes atributos) {

        try {
            categoriaService.eliminarCategoria(idCategoria);

            atributos.addFlashAttribute("todoOk", messageSource.getMessage(
                    "mensaje.eliminado", null, Locale.getDefault()));

        } catch (IllegalArgumentException e) {
            atributos.addFlashAttribute("error", messageSource.getMessage(
                    "categoria.error01", null, Locale.getDefault()));

        } catch (DataIntegrityViolationException e) {
            atributos.addFlashAttribute("error", messageSource.getMessage(
                    "categoria.error02", null, Locale.getDefault()));
        }

        return "redirect:/categorias/listado";
    }

    private void cargarListado(Model model) {

        var categorias = categoriaService.consultarCategorias(false);

        model.addAttribute("categorias", categorias);
        model.addAttribute("totalCategorias", categorias.size());
    }
}
