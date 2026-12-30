
package com.example.marca_tento;

import android.content.Intent;
import android.os.Bundle;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class ActivityInicio extends AppCompatActivity {

    private Button btnBaterReis;
    private Button btnContinuar;
    private ImageButton btnPerfil;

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

        // Inicializar botões
        btnBaterReis = findViewById(R.id.btnBaterReis);
        btnContinuar = findViewById(R.id.btnContinuar);
        btnPerfil = findViewById(R.id.btnPerfil);

        configurarBotoes();

        esconderBarras();
    }

    private void configurarBotoes() {

        // Botão Bater Reis
        btnBaterReis.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ActivityInicio.this,
                    ActivityCadastroJogadores.class
            );

            startActivity(intent);
        });

        // Botão Continuar
        btnContinuar.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ActivityInicio.this,
                    ActivityContinuar.class
            );

            startActivity(intent);
        });

        // Botão Perfil
        btnPerfil.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ActivityInicio.this,
                    ActivityPerfil.class
            );

            startActivity(intent);
        });
    }

    private void esconderBarras() {

        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(
                        getWindow(),
                        getWindow().getDecorView()
                );

        controller.hide(WindowInsetsCompat.Type.systemBars());

        controller.setSystemBarsBehavior(
                WindowInsetsControllerCompat
                        .BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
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
