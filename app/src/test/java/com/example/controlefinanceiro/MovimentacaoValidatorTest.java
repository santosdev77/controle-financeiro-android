package com.example.controlefinanceiro;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.example.controlefinanceiro.exception.DadosInvalidosException;
import com.example.controlefinanceiro.model.Movimentacao;
import com.example.controlefinanceiro.validator.MovimentacaoValidator;

import org.junit.Before;
import org.junit.Test;

/**
 * Testes unitários das regras de validação de movimentações financeiras.
 * Requisito coberto: RF07.
 */
public class MovimentacaoValidatorTest {

    private MovimentacaoValidator validator;

    @Before
    public void setUp() {
        validator = new MovimentacaoValidator();
    }

    /**
     * RF07: Deve aceitar uma movimentação com todos os dados preenchidos corretamente.
     */
    @Test
    public void deveAceitarMovimentacaoValida() throws DadosInvalidosException {
        Movimentacao mov = new Movimentacao(
                "Salário Mensal",
                3500.00,
                Movimentacao.TIPO_RECEITA,
                "Salário",
                "14/12/2026"
        );
        validator.validar(mov);
    }

    /**
     * RF07: Deve lançar exceção quando a descrição estiver vazia ou nula.
     */
    @Test
    public void deveRejeitarDescricaoVazia() {
        Movimentacao mov = new Movimentacao(
                "   ",
                120.50,
                Movimentacao.TIPO_DESPESA,
                "Alimentação",
                "14/12/2026"
        );
        DadosInvalidosException ex = assertThrows(
                DadosInvalidosException.class,
                () -> validator.validar(mov)
        );
        assertEquals("A descrição é obrigatória.", ex.getMessage());
    }

    /**
     * RF07: Deve lançar exceção quando o valor for zero ou negativo.
     */
    @Test
    public void deveRejeitarValorZeroOuNegativo() {
        Movimentacao mov = new Movimentacao(
                "Conta de Internet",
                -50.00,
                Movimentacao.TIPO_DESPESA,
                "Contas",
                "14/12/2026"
        );
        DadosInvalidosException ex = assertThrows(
                DadosInvalidosException.class,
                () -> validator.validar(mov)
        );
        assertEquals("O valor deve ser maior que zero.", ex.getMessage());
    }

    /**
     * RF07: Deve lançar exceção para datas inexistentes no calendário (ex: 99/99/9999 ou 31/02/2026).
     */
    @Test
    public void deveRejeitarDataInexistente() {
        Movimentacao movDataAbsurda = new Movimentacao(
                "Almoço",
                35.00,
                Movimentacao.TIPO_DESPESA,
                "Alimentação",
                "99/99/9999"
        );
        assertThrows(DadosInvalidosException.class, () -> validator.validar(movDataAbsurda));

        Movimentacao movFevereiroInvalido = new Movimentacao(
                "Transporte",
                15.00,
                Movimentacao.TIPO_DESPESA,
                "Transporte",
                "31/02/2026"
        );
        assertThrows(DadosInvalidosException.class, () -> validator.validar(movFevereiroInvalido));
    }

    /**
     * RF07: Deve lançar exceção quando o tipo não for RECEITA nem DESPESA.
     */
    @Test
    public void deveRejeitarTipoInvalido() {
        Movimentacao mov = new Movimentacao(
                "Transferência",
                200.00,
                "TRANSFERENCIA",
                "Outros",
                "14/12/2026"
        );
        assertThrows(DadosInvalidosException.class, () -> validator.validar(mov));
    }
}