package com.example.controlefinanceiro.model;

/**
 * Representa uma movimentação financeira (Receita ou Despesa) no aplicativo.
 */
public class Movimentacao {

    public static final String TIPO_RECEITA = "RECEITA";
    public static final String TIPO_DESPESA = "DESPESA";

    private long id;
    private String descricao;
    private double valor;
    private String tipo;
    private String categoria;
    private String data;

    public Movimentacao() {
    }

    public Movimentacao(String descricao, double valor, String tipo, String categoria, String data) {
        this.descricao = descricao;
        this.valor = valor;
        this.tipo = tipo;
        this.categoria = categoria;
        this.data = data;
    }

    public Movimentacao(long id, String descricao, double valor, String tipo, String categoria, String data) {
        this.id = id;
        this.descricao = descricao;
        this.valor = valor;
        this.tipo = tipo;
        this.categoria = categoria;
        this.data = data;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }
}