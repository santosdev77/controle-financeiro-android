package com.example.controlefinanceiro.validator;

import com.example.controlefinanceiro.exception.DadosInvalidosException;
import com.example.controlefinanceiro.model.Movimentacao;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Classe responsável por validar os dados de uma {@link Movimentacao} antes da persistência (RF07).
 * Mantém as regras de negócio isoladas das Activities.
 */
public class MovimentacaoValidator {

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    /**
     * Valida todos os campos obrigatórios de uma movimentação financeira.
     *
     * @param movimentacao Objeto contendo os dados a serem validados.
     * @throws DadosInvalidosException Caso algum campo seja nulo, vazio, negativo ou possua data inexistente.
     */
    public void validar(Movimentacao movimentacao) throws DadosInvalidosException {
        if (movimentacao == null) {
            throw new DadosInvalidosException("Os dados da movimentação não podem ser nulos.");
        }

        validarDescricao(movimentacao.getDescricao());
        validarValor(movimentacao.getValor());
        validarTipo(movimentacao.getTipo());
        validarCategoria(movimentacao.getCategoria());
        validarData(movimentacao.getData());
    }

    /**
     * Valida se a descrição foi preenchida e possui tamanho mínimo.
     *
     * @param descricao Texto descritivo da movimentação.
     * @throws DadosInvalidosException Se a descrição for nula, vazia ou tiver menos de 2 caracteres.
     */
    public void validarDescricao(String descricao) throws DadosInvalidosException {
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new DadosInvalidosException("A descrição é obrigatória.");
        }
        if (descricao.trim().length() < 2) {
            throw new DadosInvalidosException("A descrição deve ter pelo menos 2 caracteres.");
        }
    }

    /**
     * Valida se o valor financeiro é estritamente positivo.
     *
     * @param valor Valor monetário da movimentação.
     * @throws DadosInvalidosException Se o valor for menor ou igual a zero, ou inválido (NaN/Infinito).
     */
    public void validarValor(double valor) throws DadosInvalidosException {
        if (Double.isNaN(valor) || Double.isInfinite(valor) || valor <= 0) {
            throw new DadosInvalidosException("O valor deve ser maior que zero.");
        }
    }

    /**
     * Valida se o tipo corresponde a RECEITA ou DESPESA.
     *
     * @param tipo Tipo da movimentação.
     * @throws DadosInvalidosException Se o tipo for nulo ou diferente das constantes permitidas.
     */
    public void validarTipo(String tipo) throws DadosInvalidosException {
        if (tipo == null ||
                (!tipo.equals(Movimentacao.TIPO_RECEITA) && !tipo.equals(Movimentacao.TIPO_DESPESA))) {
            throw new DadosInvalidosException("Tipo inválido. Informe RECEITA ou DESPESA.");
        }
    }

    /**
     * Valida se a categoria da movimentação foi informada.
     *
     * @param categoria Nome da categoria selecionada.
     * @throws DadosInvalidosException Se a categoria for nula ou vazia.
     */
    public void validarCategoria(String categoria) throws DadosInvalidosException {
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new DadosInvalidosException("A categoria é obrigatória.");
        }
    }

    /**
     * Valida estritamente se a data existe no calendário no formato dd/MM/aaaa.
     * Impede datas fictícias como 99/99/9999 ou 31/02/2026.
     *
     * @param data Texto da data no formato dd/MM/aaaa.
     * @throws DadosInvalidosException Se a data estiver fora do formato ou não existir no calendário.
     */
    public void validarData(String data) throws DadosInvalidosException {
        if (data == null || data.trim().isEmpty()) {
            throw new DadosInvalidosException("A data é obrigatória.");
        }
        try {
            LocalDate.parse(data.trim(), FORMATO_DATA);
        } catch (DateTimeParseException e) {
            throw new DadosInvalidosException("Data inválida. Use o formato dd/MM/aaaa com uma data existente.");
        }
    }
}