package com.son.inventario.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.son.inventario.entity.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findByNombreContainingIgnoreCase(String nombre);

    List<Producto> findByStockLessThanEqual(Integer stockMaximo);

    @Query(value = "CALL SP_LISTAR_PRODUCTOS()", nativeQuery = true)
    List<Producto> listarMedianteProcedimiento();
}
