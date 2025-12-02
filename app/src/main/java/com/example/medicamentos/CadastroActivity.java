package com.example.medicamentos;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class CadastroActivity extends AppCompatActivity {

    private EditText edtNome, edtDescricao, edtHorario, edtCep, edtEndereco;
    private Button btnBuscarCep, btnSalvar;

    private ImageButton btnVoltar, btnAbrirMapa;
    private ConstraintLayout layoutConfirmacao;
    private Button btnConfirmarSaida, btnCancelarSaida;

    private FirebaseFirestore db;
    private String idMedicamentoSelecionado = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro);

        db = FirebaseFirestore.getInstance();

        edtNome = findViewById(R.id.edtNome);
        edtDescricao = findViewById(R.id.edtDescricao);
        edtHorario = findViewById(R.id.edtHorario);
        edtCep = findViewById(R.id.edtCep);
        edtEndereco = findViewById(R.id.edtEndereco);
        btnBuscarCep = findViewById(R.id.btnBuscarCep);
        btnSalvar = findViewById(R.id.btnSalvarMedicamento);

        btnVoltar = findViewById(R.id.btnVoltar);
        btnAbrirMapa = findViewById(R.id.btnAbrirMapa);

        layoutConfirmacao = findViewById(R.id.layoutConfirmacao);
        btnConfirmarSaida = findViewById(R.id.btnConfirmarSaida);
        btnCancelarSaida = findViewById(R.id.btnCancelarSaida);

        if (getIntent().hasExtra("idMedicamento")) {
            idMedicamentoSelecionado = getIntent().getStringExtra("idMedicamento");
            edtNome.setText(getIntent().getStringExtra("nome"));
            edtDescricao.setText(getIntent().getStringExtra("descricao"));
            edtHorario.setText(getIntent().getStringExtra("horario"));
            edtEndereco.setText(getIntent().getStringExtra("endereco"));
            btnSalvar.setText("Atualizar");
        }

        btnBuscarCep.setOnClickListener(v -> buscarEnderecoViaCep());
        btnSalvar.setOnClickListener(v -> salvarMedicamento());

        btnVoltar.setOnClickListener(v -> {
            if (!edtNome.getText().toString().isEmpty()) {
                layoutConfirmacao.setVisibility(View.VISIBLE);
            } else {
                finish();
            }
        });

        btnConfirmarSaida.setOnClickListener(v -> finish());
        btnCancelarSaida.setOnClickListener(v -> layoutConfirmacao.setVisibility(View.GONE));

        btnAbrirMapa.setOnClickListener(v -> {
            String endereco = edtEndereco.getText().toString();

            if (!endereco.isEmpty()) {
                Uri uriGeo = Uri.parse("geo:0,0?q=" + endereco);

                Intent intentMapa = new Intent(Intent.ACTION_VIEW, uriGeo);

                try {
                    startActivity(intentMapa);
                } catch (Exception e) {
                    Toast.makeText(this, "Nenhum app de mapa encontrado.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Busque um endereço primeiro.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void salvarMedicamento() {
        String nome = edtNome.getText().toString();
        String descricao = edtDescricao.getText().toString();
        String horario = edtHorario.getText().toString();
        String endereco = edtEndereco.getText().toString();

        if (nome.isEmpty() || horario.isEmpty()) {
            Toast.makeText(this, getString(R.string.msg_erro_cadastro), Toast.LENGTH_SHORT).show();
            return;
        }

        boolean tomadoAtual = getIntent().getBooleanExtra("tomado", false);
        Medicamento m = new Medicamento(idMedicamentoSelecionado, nome, descricao, horario, endereco, tomadoAtual);

        Intent serviceIntent = new Intent(this, BackgroundService.class);
        serviceIntent.putExtra("nomeMedicamento", nome);
        serviceIntent.putExtra("horarioMedicamento", horario);

        if (idMedicamentoSelecionado == null) {
            db.collection("medicamentos")
                    .add(m)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(CadastroActivity.this, getString(R.string.msg_sucesso_cadastro), Toast.LENGTH_SHORT).show();
                        startService(serviceIntent);
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(CadastroActivity.this, "Erro ao salvar", Toast.LENGTH_SHORT).show());
        } else {
            db.collection("medicamentos").document(idMedicamentoSelecionado)
                    .set(m)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(CadastroActivity.this, "Atualizado com sucesso!", Toast.LENGTH_SHORT).show();
                        startService(serviceIntent);
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(CadastroActivity.this, "Erro ao atualizar", Toast.LENGTH_SHORT).show());
        }
    }

    private void buscarEnderecoViaCep() {
        String cep = edtCep.getText().toString();
        if (cep.isEmpty() || cep.length() != 8) {
            Toast.makeText(this, "CEP inválido", Toast.LENGTH_SHORT).show();
            return;
        }
        new Thread(() -> {
            try {
                URL url = new URL("https://viacep.com.br/ws/" + cep + "/json/");
                HttpURLConnection conexao = (HttpURLConnection) url.openConnection();
                conexao.setRequestMethod("GET");

                if (conexao.getResponseCode() == 200) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conexao.getInputStream()));
                    StringBuilder resultado = new StringBuilder();
                    String linha;
                    while ((linha = reader.readLine()) != null) {
                        resultado.append(linha);
                    }
                    reader.close();

                    Gson gson = new Gson();
                    Endereco endereco = gson.fromJson(resultado.toString(), Endereco.class);

                    runOnUiThread(() -> {
                        if (endereco.getLogradouro() != null) {
                            String texto = endereco.getLogradouro() + ", " + endereco.getBairro() + " - " + endereco.getLocalidade();
                            edtEndereco.setText(texto);
                        } else {
                            Toast.makeText(CadastroActivity.this, getString(R.string.msg_erro_cep), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}

class Endereco {
    private String logradouro, bairro, localidade, uf;
    public String getLogradouro() { return logradouro; }
    public String getBairro() { return bairro; }
    public String getLocalidade() { return localidade; }
    public String getUf() { return uf; }
}