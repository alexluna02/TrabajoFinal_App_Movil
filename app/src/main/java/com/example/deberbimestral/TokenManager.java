package com.example.deberbimestral;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import java.io.IOException;
import java.security.GeneralSecurityException;

/**
 * Gestiona el almacenamiento seguro del token de autenticación
 * usando EncryptedSharedPreferences.
 */
public class TokenManager {

    private static final String FILE_NAME = "secret_shared_prefs";
    private static final String AUTH_TOKEN_KEY = "auth_token";
    private SharedPreferences sharedPreferences;

    public TokenManager(Context context) {
        try {
            // 1. Crear la MasterKey que se usará para encriptar
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            // 2. Crear la instancia de EncryptedSharedPreferences
            this.sharedPreferences = EncryptedSharedPreferences.create(
                    context,
                    FILE_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException e) {
            // Es crucial manejar esta excepción. Si la encriptación falla, la app no puede
            // manejar tokens de forma segura. En un escenario real, se podría deshabilitar
            // la funcionalidad online o notificar al usuario.
            Log.e("TokenManager", "Error al inicializar EncryptedSharedPreferences", e);
            throw new RuntimeException("No se pudieron crear las EncryptedSharedPreferences", e);
        }
    }

    /**
     * Guarda el token de autenticación de forma segura.
     * @param token El token recibido de la API.
     */
    public void saveToken(String token) {
        if (token != null) {
            sharedPreferences.edit().putString(AUTH_TOKEN_KEY, token).apply();
        }
    }

    /**
     * Recupera el token de autenticación.
     * @return El token guardado, o null si no existe.
     */
    public String getToken() {
        return sharedPreferences.getString(AUTH_TOKEN_KEY, null);
    }

    /**
     * Borra el token guardado (útil para el logout).
     */
    public void deleteToken() {
        sharedPreferences.edit().remove(AUTH_TOKEN_KEY).apply();
    }
}
