package com.medina.fragrances.fragrance_app.dao;

import com.medina.fragrances.fragrance_app.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductoDao extends JpaRepository<Producto, Integer> {
    java.util.Optional<Producto> findFirstByNombreAndCategoria(String nombre, String categoria);
    List<Producto> findByCategoria(String categoria);
    List<Producto> findByMarca(String marca);
    List<Producto> findByNombreContainingIgnoreCase(String nombre);
}
