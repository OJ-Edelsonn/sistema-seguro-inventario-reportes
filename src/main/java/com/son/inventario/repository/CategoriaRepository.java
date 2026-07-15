package com.son.inventario.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.son.inventario.entity.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
