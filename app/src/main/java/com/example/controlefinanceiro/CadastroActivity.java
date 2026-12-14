package com.example.controlefinanceiro;

import android.database.SQLException;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.controlefinanceiro.dao.MovimentacaoDAO;
import com.example.controlefinanceiro.exception.DadosInvalidosException;
import com.example.controlefinanceiro.model.Movimentacao;
import com.example.controlefinanceiro.validator.MovimentacaoValidator;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Tela responsável pelo cadastro (RF01) e edição (RF04, RF05) de movimentações financeiras.
 */
public class CadastroActivity extends AppCompatActivity {

    public static final String EXTRA_MOVIMENTACAO_ID = "MOVIMENTACAO_ID";
    private static final String TAG = "CadastroActivity";

    private TextView tvTituloFormulario;
    private RadioGroup rgTipo;
    private RadioButton rbReceita;
    private RadioButton rbDespesa;
    private EditText etDescricao;
    private EditText etValor;
    private Spinner spCategoria;
    private EditText etData;
    private Button btnSalvar;
    private Button btnCancelar;

    private MovimentacaoDAO dao;
    private MovimentacaoValidator validator;
    private DecimalFormat formatoValorDecimal;
    private long movimentacaoIdEdicao = -1;

    private final List<String> categorias = Arrays.asList(
            "Alimentação", "Transporte", "Salário", "Contas", "Lazer", "Saúde", "Outros"
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro);

        dao = new MovimentacaoDAO(this);
        validator = new MovimentacaoValidator();

        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(new Locale("pt", "BR"));
        formatoValorDecimal = new DecimalFormat("#,##0.00", simbolos);

        inicializarComponentes();
        configurarSpinnerCategorias();
        configurarMascaraValor();

        if (getIntent() != null && getIntent().hasExtra(EXTRA_MOVIMENTACAO_ID)) {
            movimentacaoIdEdicao = getIntent().getLongExtra(EXTRA_MOVIMENTACAO_ID, -1);
            if (movimentacaoIdEdicao != -1) {
                carregarDadosParaEdicao(movimentacaoIdEdicao);
            }
        } else {
            String hoje = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            etData.setText(hoje);
        }

        btnSalvar.setOnClickListener(v -> salvarMovimentacao());
        btnCancelar.setOnClickListener(v -> finish());
    }

    private void inicializarComponentes() {
        tvTituloFormulario = findViewById(R.id.tvTituloFormulario);
        rgTipo = findViewById(R.id.rgTipo);
        rbReceita = findViewById(R.id.rbReceita);
        rbDespesa = findViewById(R.id.rbDespesa);
        etDescricao = findViewById(R.id.etDescricao);
        etValor = findViewById(R.id.etValor);
        spCategoria = findViewById(R.id.spCategoria);
        etData = findViewById(R.id.etData);
        btnSalvar = findViewById(R.id.btnSalvar);
        btnCancelar = findViewById(R.id.btnCancelar);
    }

    private void configurarSpinnerCategorias() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categorias
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategoria.setAdapter(adapter);
    }

    /**
     * Aplica formatação monetária automática com vírgula para centavos enquanto o usuário digita.
     */
    private void configurarMascaraValor() {
        etValor.addTextChangedListener(new TextWatcher() {
            private String textoAtual = "";

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!s.toString().equals(textoAtual)) {
                    etValor.removeTextChangedListener(this);

                    String apenasDigitos = s.toString().replaceAll("[^\\d]", "");
                    if (apenasDigitos.isEmpty()) {
                        textoAtual = "";
                        etValor.setText("");
                    } else {
                        double valorCentavos = Double.parseDouble(apenasDigitos) / 100.0;
                        String formatado = formatoValorDecimal.format(valorCentavos);
                        textoAtual = formatado;
                        etValor.setText(formatado);
                        etValor.setSelection(formatado.length());
                    }

                    etValor.addTextChangedListener(this);
                }
            }
        });
    }

    private void carregarDadosParaEdicao(long id) {
        try {
            Movimentacao mov = dao.buscarPorId(id);
            if (mov == null) {
                Toast.makeText(this, "Movimentação não encontrada.", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            tvTituloFormulario.setText("Editar Movimentação");
            btnSalvar.setText("Atualizar Movimentação");

            if (Movimentacao.TIPO_RECEITA.equals(mov.getTipo())) {
                rbReceita.setChecked(true);
            } else {
                rbDespesa.setChecked(true);
            }

            etDescricao.setText(mov.getDescricao());
            etValor.setText(formatoValorDecimal.format(mov.getValor()));
            etData.setText(mov.getData());

            int posicaoCategoria = categorias.indexOf(mov.getCategoria());
            if (posicaoCategoria >= 0) {
                spCategoria.setSelection(posicaoCategoria);
            }
        } catch (SQLException e) {
            Log.e(TAG, "Erro ao carregar movimentação para edição", e);
            Toast.makeText(this, "Erro ao carregar dados do banco.", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void salvarMovimentacao() {
        String tipo = rbReceita.isChecked() ? Movimentacao.TIPO_RECEITA : Movimentacao.TIPO_DESPESA;
        String descricao = etDescricao.getText().toString();
        String valorTexto = etValor.getText().toString().trim()
                .replace(".", "")
                .replace(",", ".");
        String categoria = spCategoria.getSelectedItem() != null
                ? spCategoria.getSelectedItem().toString()
                : "";
        String data = etData.getText().toString();

        double valor;
        try {
            valor = valorTexto.isEmpty() ? 0 : Double.parseDouble(valorTexto);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Informe um valor numérico válido.", Toast.LENGTH_SHORT).show();
            return;
        }

        Movimentacao mov = new Movimentacao(descricao, valor, tipo, categoria, data);

        try {
            validator.validar(mov);

            if (movimentacaoIdEdicao == -1) {
                dao.inserir(mov);
                Toast.makeText(this, "Movimentação cadastrada com sucesso!", Toast.LENGTH_SHORT).show();
            } else {
                mov.setId(movimentacaoIdEdicao);
                dao.atualizar(mov);
                Toast.makeText(this, "Movimentação atualizada com sucesso!", Toast.LENGTH_SHORT).show();
            }
            finish();
        } catch (DadosInvalidosException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
        } catch (SQLException e) {
            Log.e(TAG, "Falha ao persistir movimentação no SQLite", e);
            Toast.makeText(this, "Erro ao salvar no banco de dados. Tente novamente.", Toast.LENGTH_LONG).show();
        }
    }
}