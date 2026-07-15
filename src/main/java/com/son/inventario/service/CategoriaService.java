package com.son.inventario.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.son.inventario.entity.Categoria;
import com.son.inventario.repository.CategoriaRepository;

@Service
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public List<Categoria> listarTodas() {
        return categoriaRepository.findAll();
    }

    public Categoria buscarPorId(Long idCategoria) {
        if (idCategoria == null) {
            throw new IllegalArgumentException("El ID de la categoria es obligatorio");
        }

        return categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontro la categoria con ID: " + idCategoria));
    }
}
