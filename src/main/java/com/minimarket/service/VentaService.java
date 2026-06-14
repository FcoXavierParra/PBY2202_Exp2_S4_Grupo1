package com.minimarket.service;

import com.minimarket.entity.Venta;

import java.util.List;

public interface VentaService {
    List<Venta> findAll();
    Venta findById(Long id);
    Venta save(Venta venta);
    List<Venta> findByUsuarioId(Long usuarioId);

    /**
     * Calcula el total de una venta sumando, por cada detalle, cantidad * precio.
     * Devuelve 0.0 si la venta no tiene detalles.
     */
    double calcularTotal(Venta venta);

    /**
     * Registra una venta solo si: el usuario asociado tiene sus datos completos,
     * y cada producto del detalle cuenta con stock suficiente (verificado contra
     * el stock actual del producto). Lanza IllegalArgumentException si no se cumple.
     */
    Venta registrarVenta(Venta venta);
}
