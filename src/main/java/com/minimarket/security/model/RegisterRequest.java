package com.minimarket.security.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

/**
 * DTO para el registro de un nuevo usuario.
 * El campo roles es opcional; si viene vacio se asigna el rol CLIENTE por defecto.
 *
 * Las restricciones de Bean Validation acotan el tamano y el conjunto de
 * caracteres permitidos. Restringir el username a caracteres alfanumericos
 * reduce la superficie de ataques de inyeccion (SQLi) y XSS al rechazar en el
 * borde de la aplicacion entradas con metacaracteres como ' " < > ; --.
 */
public class RegisterRequest {

    @NotBlank(message = "El username es obligatorio")
    @Size(min = 3, max = 50, message = "El username debe tener entre 3 y 50 caracteres")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$",
            message = "El username solo admite letras, numeros y los signos . _ -")
    private String username;

    @NotBlank(message = "La password es obligatoria")
    @Size(min = 8, max = 100, message = "La password debe tener al menos 8 caracteres")
    private String password;

    // Datos personales obligatorios: el caso exige que el usuario tenga su
    // informacion completa para poder asociarse a una venta valida.
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    private String apellido;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no tiene un formato valido")
    private String email;

    @NotBlank(message = "La direccion es obligatoria")
    private String direccion;

    /** Nombres de rol solicitados, p. ej. ["ROLE_CLIENTE"]. Opcional. */
    private Set<String> roles;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }
}
