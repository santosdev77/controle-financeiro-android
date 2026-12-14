package com.example.controlefinanceiro;

import android.content.Intent;
import android.database.SQLException;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.controlefinanceiro.dao.MovimentacaoDAO;
import com.example.controlefinanceiro.model.Movimentacao;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Tela principal do aplicativo. Exibe o resumo financeiro (RF03), lista as movimentações (RF02)
 * e coordena a navegação para cadastro, edição e exclusão (RF01, RF04, RF05, RF06).
 */
public class MainActivity extends AppCompatActivity implements MovimentacaoAdapter.OnItemActionListener {

    private static final String TAG = "MainActivity";

    private TextView tvSaldoAtual;
    private TextView tvTotalReceitas;
    private TextView tvTotalDespesas;
    private TextView tvListaVazia;
    private RecyclerView recyclerMovimentacoes;
    private FloatingActionButton fabAdicionar;

    private MovimentacaoDAO dao;
    private MovimentacaoAdapter adapter;
    private NumberFormat formatoMoeda;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dao = new MovimentacaoDAO(this);
        formatoMoeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

        inicializarComponentes();
        configurarRecyclerView();

        fabAdicionar.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CadastroActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarMovimentacoes();
    }

    private void inicializarComponentes() {
        tvSaldoAtual = findViewById(R.id.tvSaldoAtual);
        tvTotalReceitas = findViewById(R.id.tvTotalReceitas);
        tvTotalDespesas = findViewById(R.id.tvTotalDespesas);
        tvListaVazia = findViewById(R.id.tvListaVazia);
        recyclerMovimentacoes = findViewById(R.id.recyclerMovimentacoes);
        fabAdicionar = findViewById(R.id.fabAdicionar);
    }

    private void configurarRecyclerView() {
        adapter = new MovimentacaoAdapter(new ArrayList<>(), this);
        recyclerMovimentacoes.setLayoutManager(new LinearLayoutManager(this));
        recyclerMovimentacoes.setAdapter(adapter);
    }

    private void carregarMovimentacoes() {
        try {
            List<Movimentacao> lista = dao.listarTodas();
            adapter.atualizarLista(lista);
            atualizarResumoFinanceiro(lista);

            if (lista.isEmpty()) {
                tvListaVazia.setVisibility(View.VISIBLE);
                recyclerMovimentacoes.setVisibility(View.GONE);
            } else {
                tvListaVazia.setVisibility(View.GONE);
                recyclerMovimentacoes.setVisibility(View.VISIBLE);
            }
        } catch (SQLException e) {
            Log.e(TAG, "Erro ao carregar movimentações do banco", e);
            Toast.makeText(this, "Não foi possível carregar as movimentações.", Toast.LENGTH_LONG).show();
        }
    }

    private void atualizarResumoFinanceiro(List<Movimentacao> lista) {
        double totalReceitas = 0.0;
        double totalDespesas = 0.0;

        for (Movimentacao m : lista) {
            if (Movimentacao.TIPO_RECEITA.equals(m.getTipo())) {
                totalReceitas += m.getValor();
            } else if (Movimentacao.TIPO_DESPESA.equals(m.getTipo())) {
                totalDespesas += m.getValor();
            }
        }

        double saldo = totalReceitas - totalDespesas;

        tvTotalReceitas.setText(formatoMoeda.format(totalReceitas));
        tvTotalDespesas.setText(formatoMoeda.format(totalDespesas));
        tvSaldoAtual.setText(formatoMoeda.format(saldo));
        tvSaldoAtual.setTextColor(Color.parseColor(saldo >= 0 ? "#FFFFFF" : "#FCA5A5"));
    }

    @Override
    public void onEditarClick(Movimentacao movimentacao) {
        Intent intent = new Intent(MainActivity.this, CadastroActivity.class);
        intent.putExtra(CadastroActivity.EXTRA_MOVIMENTACAO_ID, movimentacao.getId());
        startActivity(intent);
    }

    @Override
    public void onExcluirClick(Movimentacao movimentacao) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmar Exclusão")
                .setMessage("Deseja realmente excluir \"" + movimentacao.getDescricao() + "\"?")
                .setPositiveButton("Excluir", (dialog, which) -> excluirMovimentacao(movimentacao))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void excluirMovimentacao(Movimentacao movimentacao) {
        try {
            dao.excluir(movimentacao.getId());
            Toast.makeText(this, "Movimentação excluída.", Toast.LENGTH_SHORT).show();
            carregarMovimentacoes();
        } catch (SQLException e) {
            Log.e(TAG, "Erro ao excluir movimentação ID: " + movimentacao.getId(), e);
            Toast.makeText(this, "Erro ao excluir registro do banco.", Toast.LENGTH_LONG).show();
        }
    }
}