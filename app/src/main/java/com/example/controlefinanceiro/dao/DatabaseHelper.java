package com.example.controlefinanceiro.dao;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Gerencia a criação e atualização do banco de dados SQLite local do aplicativo (RF08).
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "controle_financeiro.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABELA_MOVIMENTACOES = "movimentacoes";
    public static final String COLUNA_ID = "id";
    public static final String COLUNA_DESCRICAO = "descricao";
    public static final String COLUNA_VALOR = "valor";
    public static final String COLUNA_TIPO = "tipo";
    public static final String COLUNA_CATEGORIA = "categoria";
    public static final String COLUNA_DATA = "data";

    private static final String SQL_CREATE_TABELA =
            "CREATE TABLE " + TABELA_MOVIMENTACOES + " (" +
                    COLUNA_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUNA_DESCRICAO + " TEXT NOT NULL, " +
                    COLUNA_VALOR + " REAL NOT NULL, " +
                    COLUNA_TIPO + " TEXT NOT NULL, " +
                    COLUNA_CATEGORIA + " TEXT NOT NULL, " +
                    COLUNA_DATA + " TEXT NOT NULL" +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_TABELA);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABELA_MOVIMENTACOES);
        onCreate(db);
    }
}