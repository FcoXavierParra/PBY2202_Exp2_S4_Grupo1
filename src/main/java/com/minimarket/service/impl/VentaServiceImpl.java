package com.minimarket.service.impl;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.VentaRepository;
import com.minimarket.service.UsuarioService;
import com.minimarket.service.VentaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VentaServiceImpl implements VentaService {

    @Autowired
    private VentaRepository ventaRepository;

    // Dependencia externa para verificar el stock real del producto al vender.
    @Autowired
    private ProductoRepository productoRepository;

    // Dependencia para validar que el usuario asociado a la venta sea valido.
    @Autowired
    private UsuarioService usuarioService;

    @Override
    public List<Venta> findAll() {
        return ventaRepository.findAll();
    }

    @Override
    public Venta findById(Long id) {
        return ventaRepository.findById(id).orElse(null);
    }

    @Override
    public Venta save(Venta venta) {
        return ventaRepository.save(venta);
    }

    @Override
    public List<Venta> findByUsuarioId(Long usuarioId) {
        return ventaRepository.findByUsuarioId(usuarioId);
    }

    @Override
    public double calcularTotal(Venta venta) {
        if (venta == null || venta.getDetalles() == null) {
            return 0.0;
        }
        double total = 0.0;
        for (DetalleVenta detalle : venta.getDetalles()) {
            total += detalle.getCantidad() * detalle.getPrecio();
        }
        return total;
    }

    @Override
    public Venta registrarVenta(Venta venta) {
        if (venta == null) {
            throw new IllegalArgumentException("La venta no puede ser nula.");
        }

        // 1. La venta debe estar vinculada a un usuario valido y con datos completos.
        Usuario usuario = venta.getUsuario();
        if (usuario == null) {
            throw new IllegalArgumentException("La venta debe estar asociada a un usuario.");
        }
        if (!usuarioService.datosCompletos(usuario)) {
            throw new IllegalArgumentException(
                    "El usuario tiene datos incompletos; no puede registrar ventas.");
        }

        // 2. Cada producto del detalle debe tener stock suficiente (verificado
        //    contra el stock actual almacenado, no contra el objeto recibido).
        if (venta.getDetalles() != null) {
            for (DetalleVenta detalle : venta.getDetalles()) {
                Producto producto = detalle.getProducto();
                if (producto == null) {
                    throw new IllegalArgumentException("El detalle no tiene producto asociado.");
                }
                Producto productoActual = productoRepository.findById(producto.getId())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "El producto " + producto.getId() + " no existe."));
                if (productoActual.getStock() < detalle.getCantidad()) {
                    throw new IllegalArgumentException(
                            "Stock insuficiente para el producto " + productoActual.getNombre()
                                    + " (disponible: " + productoActual.getStock()
                                    + ", solicitado: " + detalle.getCantidad() + ").");
                }
            }
        }

        // 3. Todo valido: se persiste la venta.
        return ventaRepository.save(venta);
    }
}
