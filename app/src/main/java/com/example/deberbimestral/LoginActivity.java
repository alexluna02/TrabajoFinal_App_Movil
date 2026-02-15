package com.example.deberbimestral;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private EditText etUsuario;
    private EditText etContrasena;
    private Button btnLogin;

    private ApiService apiService;
    private TokenManager tokenManager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsuario = findViewById(R.id.et_usuario);
        etContrasena = findViewById(R.id.et_contrasena);
        btnLogin = findViewById(R.id.btn_login);

        // Apuntamos al cliente de Retrofit real
        apiService = RetrofitClient.getApiService();
        tokenManager = new TokenManager(this);

        // Pre-llenar con las credenciales para facilitar las pruebas
        etUsuario.setText("arlunaq");
        etContrasena.setText("arlunaq123");

        btnLogin.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        String usuario = etUsuario.getText().toString().trim();
        String contrasena = etContrasena.getText().toString().trim();

        if (usuario.isEmpty() || contrasena.isEmpty()) {
            Toast.makeText(this, "Usuario y contraseña son requeridos", Toast.LENGTH_SHORT).show();
            return;
        }

        // Creamos el cuerpo de la petición
        LoginRequest loginRequest = new LoginRequest(usuario, contrasena);

        // Hacemos la llamada asíncrona a la API
        apiService.login(loginRequest).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Login exitoso, guardamos el token
                    String token = response.body().getToken();
                    tokenManager.saveToken(token);
                    Log.d(TAG, "Login exitoso. Token guardado.");

                    // Navegamos a la actividad principal
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish(); // Finalizamos LoginActivity para que no se pueda volver atrás
                } else {
                    // Manejo de errores de la API (ej. 401 Unauthorized)
                    String errorMessage = "Credenciales incorrectas o error del servidor.";
                    if (response.errorBody() != null) {
                        try {
                            // Intentamos obtener un mensaje de error más específico del servidor
                            errorMessage = "Error: " + response.code() + " " + response.errorBody().string();
                        } catch (IOException e) {
                            Log.e(TAG, "Error al parsear el cuerpo del error", e);
                        }
                    }
                    Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                // Manejo de errores de red (no se pudo conectar al servidor)
                Log.e(TAG, "Fallo en la llamada de red", t);
                Toast.makeText(LoginActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
