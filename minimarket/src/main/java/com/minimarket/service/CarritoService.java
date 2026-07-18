package com.minimarket.service;

import com.minimarket.entity.Carrito;

import java.util.List;
import java.util.Optional;

public interface CarritoService {
    List<Carrito> findAll();
    Optional<Carrito> findById(Long id);
    Carrito save(Carrito carrito);
    void deleteById(Long id);
    List<Carrito> findByUsuarioId(Long usuarioId);
}
