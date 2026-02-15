package com.example.deberbimestral;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface ApiService {
    /**
     * Envía las credenciales de usuario para obtener un token de autenticación.
     * @param loginRequest Objeto con el usuario y la contraseña.
     * @return Una llamada (Call) que al ejecutarse devolverá una respuesta con el token.
     */
    @POST("/auth/login")
    Call<LoginResponse> login(@Body LoginRequest loginRequest);

    /**
     * Envía un objeto Pedido al servidor para sincronizarlo.
     * Requiere un token de autorización en el header.
     * @param authToken El token Bearer para la autenticación (ej. "Bearer tu_token_aqui").
     * @param pedido El objeto Pedido a sincronizar.
     * @return Una llamada (Call) que representa la operación.
     */
    @POST("/orders")
    Call<Void> sincronizarPedido(@Header("Authorization") String authToken, @Body Pedido pedido);
}
