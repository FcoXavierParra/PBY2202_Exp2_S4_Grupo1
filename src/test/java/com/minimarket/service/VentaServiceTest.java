package com.minimarket.service;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.VentaRepository;
import com.minimarket.service.impl.VentaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de la logica de ventas (caso MiniMarket Plus).
 *
 * Dependencias externas simuladas con Mockito para aislar la prueba:
 *  - VentaRepository  : persistencia de la venta.
 *  - ProductoRepository: consulta del stock real del producto.
 *  - UsuarioService    : validacion de que el usuario asociado sea valido
 *                        (simula la dependencia entre ventas y usuarios).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("VentaService - calculo de total y validacion de stock")
class VentaServiceTest {

    @Mock
    private VentaRepository ventaRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private VentaServiceImpl ventaService;

    private Usuario usuario;
    private Producto arroz;     // precio 1290, stock 50
    private Producto bebida;    // precio 990,  stock 120

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("cliente1");
        usuario.setNombre("Carla");
        usuario.setApellido("Cliente");
        usuario.setEmail("carla.cliente@minimarket.cl");
        usuario.setDireccion("Pasaje Sur 30, Santiago");

        arroz = nuevoProducto(10L, "Arroz 1kg", 1290.0, 50);
        bebida = nuevoProducto(20L, "Agua mineral 1.5L", 990.0, 120);
    }

    // =========================================================================
    // Calculo del total (criterio 5: >=2 resultados derivados de calculo interno)
    // =========================================================================

    @Test
    @DisplayName("El total de una venta con un detalle es cantidad * precio")
    void calcularTotal_unDetalle() {
        Venta venta = nuevaVenta(usuario, detalle(arroz, 3, 1290.0)); // 3 * 1290

        assertEquals(3870.0, ventaService.calcularTotal(venta), 0.001);
    }

    @Test
    @DisplayName("El total suma correctamente varios detalles de la venta")
    void calcularTotal_variosDetalles() {
        Venta venta = nuevaVenta(usuario,
                detalle(arroz, 2, 1290.0),   // 2580
                detalle(bebida, 4, 990.0));  // 3960

        assertEquals(6540.0, ventaService.calcularTotal(venta), 0.001);
    }

    @Test
    @DisplayName("Una venta sin detalles tiene total 0")
    void calcularTotal_sinDetalles_esCero() {
        Venta venta = nuevaVenta(usuario);
        venta.setDetalles(null);

        assertEquals(0.0, ventaService.calcularTotal(venta), 0.001);
    }

    // =========================================================================
    // Validacion de stock (criterio 3: >=3 comportamientos segun condiciones)
    // =========================================================================

    @Test
    @DisplayName("Se registra la venta cuando hay stock suficiente para todos los productos")
    void registrarVenta_conStockSuficiente_persiste() {
        Venta venta = nuevaVenta(usuario, detalle(arroz, 5, 1290.0)); // pide 5, hay 50
        when(usuarioService.datosCompletos(usuario)).thenReturn(true);
        when(productoRepository.findById(10L)).thenReturn(Optional.of(arroz));
        when(ventaRepository.save(venta)).thenReturn(venta);

        Venta resultado = ventaService.registrarVenta(venta);

        assertNotNull(resultado);
        verify(ventaRepository).save(venta);
    }

    @Test
    @DisplayName("Se rechaza la venta si la cantidad pedida supera el stock disponible")
    void registrarVenta_stockInsuficiente_lanzaExcepcionYNoPersiste() {
        Venta venta = nuevaVenta(usuario, detalle(arroz, 51, 1290.0)); // pide 51, hay 50
        when(usuarioService.datosCompletos(usuario)).thenReturn(true);
        when(productoRepository.findById(10L)).thenReturn(Optional.of(arroz));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ventaService.registrarVenta(venta));
        assertTrue(ex.getMessage().contains("Stock insuficiente"));
        // Garantia clave: una venta sin stock NUNCA se persiste.
        verify(ventaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Se acepta la venta cuando la cantidad pedida es exactamente el stock disponible")
    void registrarVenta_stockExacto_persiste() {
        Venta venta = nuevaVenta(usuario, detalle(arroz, 50, 1290.0)); // pide 50, hay 50
        when(usuarioService.datosCompletos(usuario)).thenReturn(true);
        when(productoRepository.findById(10L)).thenReturn(Optional.of(arroz));
        when(ventaRepository.save(venta)).thenReturn(venta);

        assertDoesNotThrow(() -> ventaService.registrarVenta(venta));
        verify(ventaRepository).save(venta);
    }

    // =========================================================================
    // Relaciones entre objetos del modelo (criterio 4: >=2 relaciones distintas)
    // =========================================================================

    @Test
    @DisplayName("Relacion Venta-Usuario: se rechaza la venta si el usuario tiene datos incompletos")
    void registrarVenta_usuarioIncompleto_lanzaExcepcion() {
        Venta venta = nuevaVenta(usuario, detalle(arroz, 1, 1290.0));
        when(usuarioService.datosCompletos(usuario)).thenReturn(false);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ventaService.registrarVenta(venta));
        assertTrue(ex.getMessage().contains("datos incompletos"));
        verify(ventaRepository, never()).save(any());
        // No se consulta el stock si el usuario ya es invalido.
        verify(productoRepository, never()).findById(anyLong());
    }

    @Test
    @DisplayName("Relacion Venta-Usuario: se rechaza la venta sin usuario asociado")
    void registrarVenta_sinUsuario_lanzaExcepcion() {
        Venta venta = nuevaVenta(null, detalle(arroz, 1, 1290.0));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ventaService.registrarVenta(venta));
        assertTrue(ex.getMessage().contains("usuario"));
        verify(ventaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Relacion Venta-DetalleVenta-Producto: el detalle apunta al producto correcto y su stock se verifica")
    void registrarVenta_relacionDetalleProducto_seVerificaContraElRepositorio() {
        DetalleVenta det = detalle(bebida, 10, 990.0);
        Venta venta = nuevaVenta(usuario, det);
        when(usuarioService.datosCompletos(usuario)).thenReturn(true);
        when(productoRepository.findById(20L)).thenReturn(Optional.of(bebida));
        when(ventaRepository.save(venta)).thenReturn(venta);

        ventaService.registrarVenta(venta);

        // La venta navega a su DetalleVenta y este a su Producto (id 20),
        // que es el que se consulta para validar el stock.
        assertEquals(bebida, venta.getDetalles().get(0).getProducto());
        verify(productoRepository).findById(20L);
    }

    @Test
    @DisplayName("Se rechaza la venta si el producto del detalle no existe en el catalogo")
    void registrarVenta_productoInexistente_lanzaExcepcion() {
        Venta venta = nuevaVenta(usuario, detalle(arroz, 1, 1290.0));
        when(usuarioService.datosCompletos(usuario)).thenReturn(true);
        when(productoRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> ventaService.registrarVenta(venta));
        verify(ventaRepository, never()).save(any());
    }

    // =========================================================================
    // Metodos de consulta (delegacion en el repositorio)
    // =========================================================================

    @Test
    @DisplayName("findAll devuelve las ventas entregadas por el repositorio")
    void findAll_delegaEnRepositorio() {
        Venta venta = nuevaVenta(usuario, detalle(arroz, 1, 1290.0));
        when(ventaRepository.findAll()).thenReturn(List.of(venta));

        assertEquals(1, ventaService.findAll().size());
        verify(ventaRepository).findAll();
    }

    @Test
    @DisplayName("findById devuelve la venta cuando existe")
    void findById_existente_devuelveVenta() {
        Venta venta = nuevaVenta(usuario, detalle(arroz, 1, 1290.0));
        when(ventaRepository.findById(99L)).thenReturn(Optional.of(venta));

        assertNotNull(ventaService.findById(99L));
        verify(ventaRepository).findById(99L);
    }

    @Test
    @DisplayName("findById devuelve null cuando la venta no existe")
    void findById_inexistente_devuelveNull() {
        when(ventaRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(ventaService.findById(99L));
    }

    @Test
    @DisplayName("findByUsuarioId delega la consulta de ventas por usuario en el repositorio")
    void findByUsuarioId_delegaEnRepositorio() {
        when(ventaRepository.findByUsuarioId(1L)).thenReturn(List.of());

        assertNotNull(ventaService.findByUsuarioId(1L));
        verify(ventaRepository).findByUsuarioId(1L);
    }

    @Test
    @DisplayName("save persiste la venta tal cual en el repositorio")
    void save_delegaEnRepositorio() {
        Venta venta = nuevaVenta(usuario, detalle(arroz, 1, 1290.0));
        when(ventaRepository.save(venta)).thenReturn(venta);

        assertEquals(venta, ventaService.save(venta));
        verify(ventaRepository).save(venta);
    }

    // ----------------------------- Helpers -----------------------------

    private Producto nuevoProducto(Long id, String nombre, Double precio, Integer stock) {
        Producto p = new Producto();
        p.setId(id);
        p.setNombre(nombre);
        p.setPrecio(precio);
        p.setStock(stock);
        return p;
    }

    private DetalleVenta detalle(Producto producto, int cantidad, double precio) {
        DetalleVenta d = new DetalleVenta();
        d.setProducto(producto);
        d.setCantidad(cantidad);
        d.setPrecio(precio);
        return d;
    }

    private Venta nuevaVenta(Usuario usuario, DetalleVenta... detalles) {
        Venta venta = new Venta();
        venta.setUsuario(usuario);
        venta.setFecha(new Date());
        List<DetalleVenta> lista = new ArrayList<>();
        for (DetalleVenta d : detalles) {
            d.setVenta(venta);
            lista.add(d);
        }
        venta.setDetalles(lista);
        return venta;
    }
}
