
package com.example.marca_tento;

import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.graphics.Color;

import androidx.appcompat.app.AppCompatActivity;

public class ActivityInicio extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Remover ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Fundo transparente das barras
        Window window = getWindow();
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);

        // Carregar layout
        setContentView(R.layout.activity_inicio);

        // Ativar tela cheia
        esconderBarras();
    }

    private void esconderBarras() {

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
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
