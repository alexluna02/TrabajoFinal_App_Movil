package com.example.deberbimestral; // O el paquete que uses para tus modelos de API

import com.google.gson.annotations.SerializedName;

// Objeto para la respuesta de login
public class LoginResponse {

    @SerializedName("token")
    private String token;

    // Getters y Setters
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
