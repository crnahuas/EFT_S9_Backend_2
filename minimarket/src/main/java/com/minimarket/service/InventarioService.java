package com.minimarket.service;

import com.minimarket.entity.Inventario;

import java.util.List;
import java.util.Optional;

public interface InventarioService {
    List<Inventario> findAll();
    Optional<Inventario> findById(Long id);
    Inventario save(Inventario inventario);
    void deleteById(Long id);
    List<Inventario> findByProductoId(Long productoId);
}
