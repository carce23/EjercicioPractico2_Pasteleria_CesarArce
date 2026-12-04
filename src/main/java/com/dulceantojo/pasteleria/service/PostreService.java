package com.dulceantojo.pasteleria.service;

import com.dulceantojo.pasteleria.domain.Postre;
import com.dulceantojo.pasteleria.repository.PostreRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostreService {

    private final PostreRepository postreRepository;
    private final CategoriaPostreService categoriaService;

    public PostreService(PostreRepository postreRepository,
            CategoriaPostreService categoriaService) {
        this.postreRepository = postreRepository;
        this.categoriaService = categoriaService;
    }

    @Transactional(readOnly = true)
    public List<Postre> consultarPostres(boolean activos) {
        if (activos) {
            return postreRepository.findAllByActivoTrue();
        }
        return postreRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Postre> buscarPostre(Integer idPostre) {
        return postreRepository.findById(idPostre);
    }

    @Transactional
    public void guardarPostre(Postre datos, Integer idCategoria) {

        if (datos.getNombre() == null || datos.getNombre().isBlank()
                || idCategoria == null || datos.getPrecio() == null
                || datos.getPrecio().compareTo(new BigDecimal("0.01")) < 0
                || datos.getPrecio().compareTo(new BigDecimal("99999999.99")) > 0
                || datos.getPrecio().stripTrailingZeros().scale() > 2
                || datos.getExistencias() < 0) {
            throw new IllegalArgumentException("Datos del postre inválidos");
        }

        Postre postre = new Postre();

        if (datos.getIdPostre() != null) {
            postre = postreRepository.findById(datos.getIdPostre())
                    .orElseThrow(() -> new IllegalArgumentException("Postre no encontrado"));
        }

        var categoria = categoriaService.buscarCategoria(idCategoria)
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada"));

        if (!categoria.isActivo() && (postre.getCategoriaPostre() == null
                || !idCategoria.equals(postre.getCategoriaPostre().getIdCategoria()))) {
            throw new IllegalArgumentException("La categoría no está activa");
        }

        postre.setCategoriaPostre(categoria);
        postre.setNombre(datos.getNombre().trim());
        postre.setDescripcion(datos.getDescripcion());
        postre.setPrecio(datos.getPrecio());
        postre.setExistencias(datos.getExistencias());
        postre.setActivo(datos.isActivo());

        postreRepository.saveAndFlush(postre);
    }

    @Transactional
    public void eliminarPostre(Integer idPostre) {
        if (!postreRepository.existsById(idPostre)) {
            throw new IllegalArgumentException("Postre no encontrado");
        }

        postreRepository.deleteById(idPostre);
        postreRepository.flush();
    }

    @Transactional(readOnly = true)
    public List<Postre> consultarPorCategoria(Integer idCategoria) {
        return postreRepository
                .findByCategoriaPostre_IdCategoriaAndActivoTrueOrderByNombreAsc(idCategoria);
    }

    @Transactional(readOnly = true)
    public List<Postre> consultarPorPrecio(BigDecimal minimo, BigDecimal maximo) {
        return postreRepository.buscarConExistenciasPorPrecio(minimo, maximo);
    }

    @Transactional(readOnly = true)
    public List<Object[]> consultarVentas() {
        return postreRepository.reporteVentas();
    }
}
