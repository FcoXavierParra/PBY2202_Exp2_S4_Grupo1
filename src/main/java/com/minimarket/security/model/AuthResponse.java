package com.minimarket.security.model;

import java.util.List;

/**
 * DTO de respuesta tras un login exitoso. Devuelve el token JWT y datos basicos
 * del usuario autenticado (nunca la contrasena).
 */
public class AuthResponse {

    private String token;
    private String tipo = "Bearer";
    private String username;
    private List<String> roles;

    public AuthResponse(String token, String username, List<String> roles) {
        this.token = token;
        this.username = username;
        this.roles = roles;
    }

    public String getToken() {
        return token;
    }

    public String getTipo() {
        return tipo;
    }

    public String getUsername() {
        return username;
    }

    public List<String> getRoles() {
        return roles;
    }
}
