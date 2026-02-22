package com.example.deberbimestral;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKeys; // Corregido: se usa MasterKeys (plural)

import java.io.IOException;
import java.security.GeneralSecurityException;

public class TokenManager {

    private static final String FILE_NAME = "secret_shared_prefs";
    private static final String AUTH_TOKEN_KEY = "auth_token";
    private SharedPreferences sharedPreferences;

    public TokenManager(Context context) {
        try {
            // --- Código corregido para la librería de seguridad v1.0.0 ---
            String masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC);

            this.sharedPreferences = EncryptedSharedPreferences.create(
                    FILE_NAME,      // Nombre del archivo
                    masterKeyAlias, // Alias de la llave maestra
                    context,        // Contexto
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException e) {
            // Fallback a SharedPreferences normales si la encriptación falla.
            Log.w("TokenManager", "No se pudo crear EncryptedSharedPreferences. Usando SharedPreferences normales como fallback.", e);
            this.sharedPreferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE);
        }
    }

    public void saveToken(String token) {
        if (token != null) {
            sharedPreferences.edit().putString(AUTH_TOKEN_KEY, token).apply();
        }
    }

    public String getToken() {
        return sharedPreferences.getString(AUTH_TOKEN_KEY, null);
    }

    public void deleteToken() {
        sharedPreferences.edit().remove(AUTH_TOKEN_KEY).apply();
    }
}
