package com.dulceantojo.pasteleria.service;

import com.dulceantojo.pasteleria.domain.CategoriaPostre;
import com.dulceantojo.pasteleria.repository.CategoriaPostreRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaPostreService {

    private final CategoriaPostreRepository categoriaRepository;

    public CategoriaPostreService(CategoriaPostreRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoriaPostre> consultarCategorias(boolean activas) {
        if (activas) {
            return categoriaRepository.findAllByActivoTrue();
        }
        return categoriaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<CategoriaPostre> buscarCategoria(Integer idCategoria) {
        return categoriaRepository.findById(idCategoria);
    }

    @Transactional
    public void guardarCategoria(CategoriaPostre datos) {
        if (datos.getNombre() == null || datos.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        CategoriaPostre categoria = new CategoriaPostre();

        if (datos.getIdCategoria() != null) {
            categoria = categoriaRepository.findById(datos.getIdCategoria())
                    .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada"));
        }

        categoria.setNombre(datos.getNombre().trim());
        categoria.setDescripcion(datos.getDescripcion());
        categoria.setActivo(datos.isActivo());

        categoriaRepository.saveAndFlush(categoria);
    }

    @Transactional
    public void eliminarCategoria(Integer idCategoria) {
        if (!categoriaRepository.existsById(idCategoria)) {
            throw new IllegalArgumentException("Categoría no encontrada");
        }

        categoriaRepository.deleteById(idCategoria);
        categoriaRepository.flush();
    }
}
