package com.minimarket.service;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.service.impl.UsuarioServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de la logica de usuarios (caso MiniMarket Plus).
 *
 * Se prueban en AISLAMIENTO: la base de datos (UsuarioRepository) y el cifrador
 * (PasswordEncoder) se sustituyen por mocks de Mockito, de modo que las pruebas
 * no dependen de infraestructura externa y verifican solo la logica del servicio.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UsuarioService - validacion de datos y roles de usuario")
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    private Usuario usuarioCompleto;

    @BeforeEach
    void setUp() {
        usuarioCompleto = new Usuario();
        usuarioCompleto.setId(1L);
        usuarioCompleto.setUsername("cliente1");
        usuarioCompleto.setPassword("password123");
        usuarioCompleto.setNombre("Carla");
        usuarioCompleto.setApellido("Cliente");
        usuarioCompleto.setEmail("carla.cliente@minimarket.cl");
        usuarioCompleto.setDireccion("Pasaje Sur 30, Santiago");
        Rol rolCliente = new Rol();
        rolCliente.setNombre("ROLE_CLIENTE");
        usuarioCompleto.setRoles(Set.of(rolCliente));
    }

    // ---- Validacion de datos completos (criterio 2: >=4 pruebas de datos de usuario) ----

    @Test
    @DisplayName("Un usuario con nombre, apellido, email y direccion se considera completo")
    void datosCompletos_usuarioConTodosLosDatos_retornaTrue() {
        assertTrue(usuarioService.datosCompletos(usuarioCompleto));
    }

    @Test
    @DisplayName("Si falta el email, el usuario NO esta completo")
    void datosCompletos_sinEmail_retornaFalse() {
        usuarioCompleto.setEmail(null);
        assertFalse(usuarioService.datosCompletos(usuarioCompleto));
    }

    @Test
    @DisplayName("Un nombre en blanco (solo espacios) NO cuenta como dato completo")
    void datosCompletos_nombreEnBlanco_retornaFalse() {
        usuarioCompleto.setNombre("   ");
        assertFalse(usuarioService.datosCompletos(usuarioCompleto));
    }

    @Test
    @DisplayName("Si falta la direccion, el usuario NO esta completo")
    void datosCompletos_sinDireccion_retornaFalse() {
        usuarioCompleto.setDireccion(null);
        assertFalse(usuarioService.datosCompletos(usuarioCompleto));
    }

    @Test
    @DisplayName("Un usuario nulo no esta completo (no lanza excepcion)")
    void datosCompletos_usuarioNulo_retornaFalse() {
        assertFalse(usuarioService.datosCompletos(null));
    }

    // ---- Acceso segun rol (criterio 3: comportamientos segun condiciones) ----

    @Test
    @DisplayName("tieneRol reconoce el rol asignado sin distinguir mayusculas/minusculas")
    void tieneRol_usuarioConRol_retornaTrue() {
        assertTrue(usuarioService.tieneRol(usuarioCompleto, "role_cliente"));
    }

    @Test
    @DisplayName("tieneRol devuelve false cuando el usuario no posee el rol")
    void tieneRol_usuarioSinRol_retornaFalse() {
        assertFalse(usuarioService.tieneRol(usuarioCompleto, "ROLE_GERENTE"));
    }

    // ---- Interaccion con dependencias mockeadas (criterio 6: mock de dependencia) ----

    @Test
    @DisplayName("save cifra la password con el encoder y persiste via el repositorio")
    void save_ciframosPasswordYGuardamos() {
        when(passwordEncoder.encode("password123")).thenReturn("HASH_BCRYPT");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario guardado = usuarioService.save(usuarioCompleto);

        // La password almacenada nunca queda en texto plano.
        assertEquals("HASH_BCRYPT", guardado.getPassword());
        verify(passwordEncoder).encode("password123");
        verify(usuarioRepository).save(usuarioCompleto);
    }

    @Test
    @DisplayName("findByUsername delega la consulta en el repositorio (dependencia simulada)")
    void findByUsername_delegaEnRepositorio() {
        when(usuarioRepository.findByUsername("cliente1"))
                .thenReturn(Optional.of(usuarioCompleto));

        Optional<Usuario> resultado = usuarioService.findByUsername("cliente1");

        assertTrue(resultado.isPresent());
        assertEquals("Carla", resultado.get().getNombre());
        verify(usuarioRepository, times(1)).findByUsername("cliente1");
    }

    @Test
    @DisplayName("findAll devuelve la lista entregada por el repositorio")
    void findAll_delegaEnRepositorio() {
        when(usuarioRepository.findAll()).thenReturn(List.of(usuarioCompleto));

        assertEquals(1, usuarioService.findAll().size());
        verify(usuarioRepository).findAll();
    }

    @Test
    @DisplayName("findById delega la busqueda por id en el repositorio")
    void findById_delegaEnRepositorio() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioCompleto));

        assertTrue(usuarioService.findById(1L).isPresent());
        verify(usuarioRepository).findById(1L);
    }

    @Test
    @DisplayName("deleteById delega la eliminacion en el repositorio")
    void deleteById_delegaEnRepositorio() {
        usuarioService.deleteById(1L);

        verify(usuarioRepository).deleteById(1L);
    }
}
