package com.example.deberbimestral;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TokenManager tokenManager = new TokenManager(this);

        // Decidir a qué actividad ir
        if (tokenManager.getToken() != null && !tokenManager.getToken().isEmpty()) {
            // Si hay un token, ir a la MainActivity
            startActivity(new Intent(this, MainActivity.class));
        } else {
            // Si no hay token, ir a la LoginActivity
            startActivity(new Intent(this, LoginActivity.class));
        }

        // Finalizar esta actividad para que el usuario no pueda volver a ella
        finish();
    }
}
