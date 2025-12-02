package com.example.medicamentos;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private RecyclerView recyclerMedicamentos;
    private TextView txtListaVazia;
    private MedicamentoAdapter adapter;
    private RadioGroup rgFiltros;

    private ConstraintLayout layoutConfirmacaoExclusao;
    private Button btnConfirmarExclusao, btnCancelarExclusao;
    private Medicamento medicamentoParaExcluir = null;

    private List<Medicamento> listaMedicamentos = new ArrayList<>();
    private List<Medicamento> listaCompleta = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        db = FirebaseFirestore.getInstance();

        recyclerMedicamentos = findViewById(R.id.recyclerMedicamentos);
        txtListaVazia = findViewById(R.id.txtListaVazia);
        Button btnAdicionar = findViewById(R.id.btnAdicionar);
        rgFiltros = findViewById(R.id.rgFiltros);

        layoutConfirmacaoExclusao = findViewById(R.id.layoutConfirmacaoExclusao);
        btnConfirmarExclusao = findViewById(R.id.btnConfirmarExclusao);
        btnCancelarExclusao = findViewById(R.id.btnCancelarExclusao);

        recyclerMedicamentos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MedicamentoAdapter(listaMedicamentos);
        recyclerMedicamentos.setAdapter(adapter);

        btnAdicionar.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CadastroActivity.class);
            startActivity(intent);
        });

        rgFiltros.setOnCheckedChangeListener((group, checkedId) -> aplicarFiltro());

        btnConfirmarExclusao.setOnClickListener(v -> {
            if (medicamentoParaExcluir != null) {
                db.collection("medicamentos").document(medicamentoParaExcluir.getId())
                        .delete()
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(MainActivity.this, getString(R.string.msg_sucesso_exclusao), Toast.LENGTH_SHORT).show();
                            carregarMedicamentos();
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(MainActivity.this, "Erro ao excluir.", Toast.LENGTH_SHORT).show()
                        );
            }
            layoutConfirmacaoExclusao.setVisibility(View.GONE);
            medicamentoParaExcluir = null;
        });

        btnCancelarExclusao.setOnClickListener(v -> {
            layoutConfirmacaoExclusao.setVisibility(View.GONE);
            medicamentoParaExcluir = null;
        });

        configurarCliquesAdapter();
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarMedicamentos();
    }

    private void carregarMedicamentos() {
        db.collection("medicamentos")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    listaCompleta.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Medicamento m = doc.toObject(Medicamento.class);
                        m.setId(doc.getId());
                        listaCompleta.add(m);
                    }
                    aplicarFiltro();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Erro ao carregar dados.", Toast.LENGTH_SHORT).show();
                    Log.e("FIREBASE", "Erro ao buscar", e);
                });
    }

    private void aplicarFiltro() {
        listaMedicamentos.clear();

        int idSelecionado = rgFiltros.getCheckedRadioButtonId();

        for (Medicamento m : listaCompleta) {
            if (idSelecionado == R.id.rbTodos) {
                listaMedicamentos.add(m);
            } else if (idSelecionado == R.id.rbPendentes) {
                if (!m.isTomado()) {
                    listaMedicamentos.add(m);
                }
            } else if (idSelecionado == R.id.rbTomados) {
                if (m.isTomado()) {
                    listaMedicamentos.add(m);
                }
            }
        }

        adapter.notifyDataSetChanged();

        if (listaMedicamentos.isEmpty()) {
            txtListaVazia.setVisibility(View.VISIBLE);
        } else {
            txtListaVazia.setVisibility(View.GONE);
        }
    }

    private void configurarCliquesAdapter() {
        adapter.setOnItemClickListener(medicamento -> {
            Intent intent = new Intent(MainActivity.this, CadastroActivity.class);
            intent.putExtra("idMedicamento", medicamento.getId());
            intent.putExtra("nome", medicamento.getNome());
            intent.putExtra("descricao", medicamento.getDescricao());
            intent.putExtra("horario", medicamento.getHorario());
            intent.putExtra("endereco", medicamento.getEnderecoFarmacia());
            intent.putExtra("tomado", medicamento.isTomado());
            startActivity(intent);
        });

        adapter.setOnItemLongClickListener(medicamento -> {
            medicamentoParaExcluir = medicamento;
            layoutConfirmacaoExclusao.setVisibility(View.VISIBLE);
        });

        adapter.setOnStatusClickListener((medicamento, position) -> {
            boolean novoStatus = !medicamento.isTomado();
            medicamento.setTomado(novoStatus);

            db.collection("medicamentos").document(medicamento.getId())
                    .set(medicamento)
                    .addOnSuccessListener(aVoid -> {
                        carregarMedicamentos();
                        String msg = novoStatus ? getString(R.string.status_tomado) : getString(R.string.status_pendente);
                        Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
                    });
        });
    }
}
