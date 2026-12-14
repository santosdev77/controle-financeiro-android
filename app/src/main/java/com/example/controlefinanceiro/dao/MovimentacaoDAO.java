package com.example.controlefinanceiro.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.controlefinanceiro.model.Movimentacao;

import java.util.ArrayList;
import java.util.List;

/**
 * Objeto de Acesso a Dados (DAO) responsável pelas operações CRUD de {@link Movimentacao} no SQLite.
 * Utiliza consultas parametrizadas para evitar injeção de SQL.
 */
public class MovimentacaoDAO {

    private static final String TAG = "MovimentacaoDAO";
    private final DatabaseHelper dbHelper;

    /**
     * Inicializa o DAO com o contexto da aplicação para acesso ao banco SQLite.
     *
     * @param context Contexto Android.
     */
    public MovimentacaoDAO(Context context) {
        this.dbHelper = new DatabaseHelper(context.getApplicationContext());
    }

    /**
     * Cadastra uma nova movimentação financeira no banco de dados (RF01).
     *
     * @param movimentacao Objeto contendo os dados validados da movimentação.
     * @return O ID gerado no banco para o novo registro.
     * @throws SQLException Caso ocorra falha na gravação no SQLite.
     */
    public long inserir(Movimentacao movimentacao) throws SQLException {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues valores = montarContentValues(movimentacao);
            long idGerado = db.insertOrThrow(DatabaseHelper.TABELA_MOVIMENTACOES, null, valores);
            movimentacao.setId(idGerado);
            return idGerado;
        } catch (SQLException e) {
            Log.e(TAG, "Erro ao inserir movimentação no SQLite", e);
            throw e;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    /**
     * Lista todas as movimentações financeiras cadastradas, ordenadas das mais recentes para as mais antigas (RF02).
     *
     * @return Lista de objetos {@link Movimentacao}.
     * @throws SQLException Caso ocorra falha na leitura do SQLite.
     */
    public List<Movimentacao> listarTodas() throws SQLException {
        List<Movimentacao> lista = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.query(
                    DatabaseHelper.TABELA_MOVIMENTACOES,
                    null,
                    null,
                    null,
                    null,
                    null,
                    DatabaseHelper.COLUNA_ID + " DESC"
            );

            while (cursor.moveToNext()) {
                lista.add(cursorParaMovimentacao(cursor));
            }
            return lista;
        } catch (SQLException e) {
            Log.e(TAG, "Erro ao listar movimentações no SQLite", e);
            throw e;
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    /**
     * Busca uma movimentação financeira específica pelo seu identificador único (RF04).
     *
     * @param id Identificador da movimentação no banco.
     * @return O objeto {@link Movimentacao} encontrado, ou {@code null} se não existir.
     * @throws SQLException Caso ocorra falha na consulta ao SQLite.
     */
    public Movimentacao buscarPorId(long id) throws SQLException {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.query(
                    DatabaseHelper.TABELA_MOVIMENTACOES,
                    null,
                    DatabaseHelper.COLUNA_ID + " = ?",
                    new String[]{String.valueOf(id)},
                    null,
                    null,
                    null
            );

            if (cursor.moveToFirst()) {
                return cursorParaMovimentacao(cursor);
            }
            return null;
        } catch (SQLException e) {
            Log.e(TAG, "Erro ao buscar movimentação por ID: " + id, e);
            throw e;
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    /**
     * Atualiza os dados de uma movimentação financeira existente no banco de dados (RF05).
     *
     * @param movimentacao Objeto com o ID existente e os novos valores validados.
     * @return Quantidade de registros afetados (1 se atualizado com sucesso).
     * @throws SQLException Caso ocorra falha na atualização no SQLite.
     */
    public int atualizar(Movimentacao movimentacao) throws SQLException {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues valores = montarContentValues(movimentacao);
            return db.update(
                    DatabaseHelper.TABELA_MOVIMENTACOES,
                    valores,
                    DatabaseHelper.COLUNA_ID + " = ?",
                    new String[]{String.valueOf(movimentacao.getId())}
            );
        } catch (SQLException e) {
            Log.e(TAG, "Erro ao atualizar movimentação ID: " + movimentacao.getId(), e);
            throw e;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    /**
     * Exclui permanentemente uma movimentação financeira do banco de dados pelo seu ID (RF06).
     *
     * @param id Identificador da movimentação a ser removida.
     * @return Quantidade de registros removidos (1 se excluído com sucesso).
     * @throws SQLException Caso ocorra falha na exclusão no SQLite.
     */
    public int excluir(long id) throws SQLException {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            return db.delete(
                    DatabaseHelper.TABELA_MOVIMENTACOES,
                    DatabaseHelper.COLUNA_ID + " = ?",
                    new String[]{String.valueOf(id)}
            );
        } catch (SQLException e) {
            Log.e(TAG, "Erro ao excluir movimentação ID: " + id, e);
            throw e;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    private ContentValues montarContentValues(Movimentacao movimentacao) {
        ContentValues valores = new ContentValues();
        valores.put(DatabaseHelper.COLUNA_DESCRICAO, movimentacao.getDescricao().trim());
        valores.put(DatabaseHelper.COLUNA_VALOR, movimentacao.getValor());
        valores.put(DatabaseHelper.COLUNA_TIPO, movimentacao.getTipo());
        valores.put(DatabaseHelper.COLUNA_CATEGORIA, movimentacao.getCategoria().trim());
        valores.put(DatabaseHelper.COLUNA_DATA, movimentacao.getData().trim());
        return valores;
    }

    private Movimentacao cursorParaMovimentacao(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUNA_ID));
        String descricao = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUNA_DESCRICAO));
        double valor = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUNA_VALOR));
        String tipo = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUNA_TIPO));
        String categoria = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUNA_CATEGORIA));
        String data = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUNA_DATA));
        return new Movimentacao(id, descricao, valor, tipo, categoria, data);
    }
}