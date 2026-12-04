package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.domain.Postre;
import com.dulceantojo.pasteleria.service.CategoriaPostreService;
import com.dulceantojo.pasteleria.service.PostreService;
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
@RequestMapping("/postres")
public class PostreController {

    private final PostreService postreService;
    private final CategoriaPostreService categoriaService;
    private final MessageSource messageSource;

    public PostreController(PostreService postreService,
            CategoriaPostreService categoriaService, MessageSource messageSource) {

        this.postreService = postreService;
        this.categoriaService = categoriaService;
        this.messageSource = messageSource;
    }

    @InitBinder("postre")
    public void camposPostre(WebDataBinder binder) {
        binder.setAllowedFields("idPostre", "nombre", "descripcion",
                "precio", "existencias", "activo");
    }

    @GetMapping("/catalogo")
    public String verCatalogo(Model model) {

        model.addAttribute("postres", postreService.consultarPostres(true));

        return "postre/catalogo";
    }

    @GetMapping("/listado")
    public String verPostres(Model model) {

        model.addAttribute("postre", new Postre());
        cargarListado(model);
        cargarCategorias(model, null);

        return "postre/listado";
    }

    @GetMapping("/modificar/{idPostre}")
    public String editarPostre(@PathVariable Integer idPostre,
            Model model, RedirectAttributes atributos) {

        var encontrado = postreService.buscarPostre(idPostre);

        if (encontrado.isEmpty()) {

            atributos.addFlashAttribute("error", messageSource.getMessage(
                    "postre.error01", null, Locale.getDefault()));

            return "redirect:/postres/listado";
        }

        var postre = encontrado.get();

        model.addAttribute("postre", postre);
        cargarCategorias(model, postre.getCategoriaPostre().getIdCategoria());

        return "postre/modifica";
    }

    @PostMapping("/guardar")
    public String guardarPostre(@Valid @ModelAttribute("postre") Postre postre,
            BindingResult resultado, @RequestParam(required = false) Integer idCategoria,
            Model model, RedirectAttributes atributos) {

        if (postre.getNombre() == null || postre.getNombre().isBlank()) {
            resultado.rejectValue("nombre", "postre.nombre.requerido");
        }

        if (idCategoria == null) {
            resultado.reject("postre.categoria.requerida");
        }

        if (!resultado.hasErrors()) {

            try {
                postreService.guardarPostre(postre, idCategoria);

                atributos.addFlashAttribute("todoOk", messageSource.getMessage(
                        "mensaje.actualizado", null, Locale.getDefault()));

                return "redirect:/postres/listado";

            } catch (DataIntegrityViolationException e) {
                resultado.reject("postre.error03");
            } catch (IllegalArgumentException e) {
                resultado.reject("postre.error03");
            }
        }

        cargarCategorias(model, idCategoria);

        if (postre.getIdPostre() != null) {
            return "postre/modifica";
        }

        cargarListado(model);
        model.addAttribute("abrirAgregar", true);

        return "postre/listado";
    }

    @PostMapping("/eliminar")
    public String eliminarPostre(@RequestParam Integer idPostre,
            RedirectAttributes atributos) {

        try {
            postreService.eliminarPostre(idPostre);

            atributos.addFlashAttribute("todoOk", messageSource.getMessage(
                    "mensaje.eliminado", null, Locale.getDefault()));

        } catch (IllegalArgumentException e) {
            atributos.addFlashAttribute("error", messageSource.getMessage(
                    "postre.error01", null, Locale.getDefault()));

        } catch (DataIntegrityViolationException e) {
            atributos.addFlashAttribute("error", messageSource.getMessage(
                    "postre.error02", null, Locale.getDefault()));
        }

        return "redirect:/postres/listado";
    }

    private void cargarListado(Model model) {

        var postres = postreService.consultarPostres(false);

        model.addAttribute("postres", postres);
        model.addAttribute("totalPostres", postres.size());
    }

    private void cargarCategorias(Model model, Integer idCategoria) {

        var categorias = new java.util.ArrayList<>(
                categoriaService.consultarCategorias(true));

        if (idCategoria != null && categorias.stream()
                .noneMatch(c -> idCategoria.equals(c.getIdCategoria()))) {

            categoriaService.buscarCategoria(idCategoria).ifPresent(categorias::add);
        }

        model.addAttribute("categorias", categorias);
        model.addAttribute("idCategoria", idCategoria);
    }
}
