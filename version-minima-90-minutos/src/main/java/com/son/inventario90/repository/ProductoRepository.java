package com.son.inventario90.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.son.inventario90.entity.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findByNombreContainingIgnoreCase(String nombre);
}
