package com.minimarket.service;

import com.minimarket.entity.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioService {
    List<Usuario> findAll();
    Optional<Usuario> findById(Long id);
    Optional<Usuario> findByUsername(String username);
    Usuario save(Usuario usuario);
    void deleteById(Long id);

    /**
     * Valida que el usuario tenga su informacion personal completa
     * (nombre, apellido, email y direccion no vacios), requisito del caso
     * MiniMarket Plus para que pueda asociarse a una venta valida.
     */
    boolean datosCompletos(Usuario usuario);

    /**
     * Indica si el usuario posee el rol indicado (p. ej. "ADMIN" o "VENDEDOR"),
     * usado para autorizar operaciones criticas como registrar ventas.
     */
    boolean tieneRol(Usuario usuario, String nombreRol);
}