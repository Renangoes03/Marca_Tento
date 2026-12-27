
package com.example.marca_tento;

import android.content.Intent;
import android.os.Bundle;
import android.view.Window;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class ActivityInicio extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Remover ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        Window window = getWindow();
        WindowCompat.setDecorFitsSystemWindows(window, false);

        // Carregar layout
        setContentView(R.layout.activity_inicio);

        Button btnBaterReis = findViewById(R.id.btnBaterReis);

        btnBaterReis.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ActivityInicio.this,
                    ActivityCadastroJogadores.class
            );
            startActivity(intent);
        });

        esconderBarras();
    }

    private void esconderBarras() {
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(
                        getWindow(),
                        getWindow().getDecorView()
                );

        controller.hide(WindowInsetsCompat.Type.systemBars());

        controller.setSystemBarsBehavior(
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        );
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        if (hasFocus) {
            esconderBarras();
        }
    }
}
