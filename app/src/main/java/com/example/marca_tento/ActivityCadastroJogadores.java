
package com.example.marca_tento;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class ActivityCadastroJogadores extends AppCompatActivity {

    private Spinner spinnerEquipe;
    private Spinner spinnerQuantidade;
    private LinearLayout containerJogadores;
    private Button btnContinuar;
    private TextView txtQuantidade;

    private final ArrayList<EditText> camposJogadores =
            new ArrayList<>();

    private int tamanhoEquipe = 2;
    private int quantidadeJogadores = 4;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_jogadores);

        inicializarComponentes();
        configurarEquipe();
        configurarQuantidade();

        btnContinuar.setOnClickListener(v -> continuar());
    }

    private void inicializarComponentes() {

        spinnerEquipe = findViewById(R.id.spinnerEquipe);
        spinnerQuantidade = findViewById(R.id.spinnerQuantidade);
        containerJogadores = findViewById(R.id.containerJogadores);
        btnContinuar = findViewById(R.id.btnContinuar);
        txtQuantidade = findViewById(R.id.txtQuantidade);
    }

    private void configurarEquipe() {

        String[] equipes = {"Dupla", "Trio"};

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        equipes
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerEquipe.setAdapter(adapter);

        spinnerEquipe.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        tamanhoEquipe = position == 0 ? 2 : 3;

                        configurarQuantidade();
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {
                    }
                }
        );
    }

    private void configurarQuantidade() {

        String[] quantidades;

        if (tamanhoEquipe == 2) {
            quantidades = new String[]{
                    "4", "6", "8", "10"
            };
        } else {
            quantidades = new String[]{
                    "6", "9"
            };
        }

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        quantidades
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerQuantidade.setAdapter(adapter);

        quantidadeJogadores = Integer.parseInt(
                quantidades[0]
        );

        spinnerQuantidade.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        quantidadeJogadores = Integer.parseInt(
                                quantidades[position]
                        );

                        gerarCamposJogadores();
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {
                    }
                }
        );

        gerarCamposJogadores();
    }

    private void gerarCamposJogadores() {

        if (containerJogadores == null) {
            return;
        }

        containerJogadores.removeAllViews();
        camposJogadores.clear();

        txtQuantidade.setText(
                "Digite o nome dos " +
                        quantidadeJogadores + " participantes"
        );

        for (int i = 0; i < quantidadeJogadores; i++) {

            EditText campo = new EditText(this);

            campo.setHint("Nome do jogador " + (i + 1));

            campo.setSingleLine(true);

            campo.setInputType(
                    InputType.TYPE_CLASS_TEXT |
                            InputType.TYPE_TEXT_FLAG_CAP_WORDS
            );

            campo.setTextSize(16);

            campo.setPadding(24, 18, 24, 18);

            campo.setBackgroundResource(
                    R.drawable.bg_campo_jogador
            );

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            params.bottomMargin = 16;

            campo.setLayoutParams(params);

            containerJogadores.addView(campo);

            camposJogadores.add(campo);
        }
    }

    private void continuar() {

        ArrayList<String> nomesJogadores = new ArrayList<>();

        Set<String> nomesVerificados = new HashSet<>();

        for (int i = 0; i < camposJogadores.size(); i++) {

            String nome = camposJogadores.get(i)
                    .getText()
                    .toString()
                    .trim();

            if (nome.isEmpty()) {

                camposJogadores.get(i).setError(
                        "Digite o nome do jogador"
                );

                camposJogadores.get(i).requestFocus();

                return;
            }

            String nomeNormalizado = nome.toLowerCase();

            if (!nomesVerificados.add(nomeNormalizado)) {

                camposJogadores.get(i).setError(
                        "Esse nome já foi utilizado"
                );

                camposJogadores.get(i).requestFocus();

                return;
            }

            nomesJogadores.add(nome);
        }

        Intent intent = new Intent(
                ActivityCadastroJogadores.this,
                ActivityBaterReis.class
        );

        intent.putStringArrayListExtra(
                "nomesJogadores",
                nomesJogadores
        );

        intent.putExtra(
                "tamanhoEquipe",
                tamanhoEquipe
        );

        intent.putExtra(
                "quantidadeJogadores",
                quantidadeJogadores
        );

        startActivity(intent);
    }
}
