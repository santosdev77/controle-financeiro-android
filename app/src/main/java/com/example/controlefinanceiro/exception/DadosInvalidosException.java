package com.example.controlefinanceiro.exception;

/**
 * Exceção lançada quando os dados de uma movimentação financeira violam as regras de validação (RF07).
 */
public class DadosInvalidosException extends Exception {

    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }
}