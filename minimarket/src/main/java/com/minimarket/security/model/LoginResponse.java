package com.minimarket.security.model;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Token JWT entregado despues de una autenticacion correcta.")
public class LoginResponse {

    @Schema(description = "Token JWT que debe enviarse como Bearer token.", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String token;

    @Schema(description = "Tipo de token usado en el header Authorization.", example = "Bearer")
    private String tokenType = "Bearer";

    @Schema(description = "Usuario autenticado.", example = "admin")
    private String username;

    @Schema(description = "Roles incluidos en el token.", example = "[\"ROLE_ADMIN\"]")
    private List<String> roles;

    public LoginResponse() {
    }

    public LoginResponse(String token, String username, List<String> roles) {
        this.token = token;
        this.username = username;
        this.roles = roles;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }
}
