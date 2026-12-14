# Controle Financeiro (Android)

Aplicativo Android desenvolvido em **Java** com layouts **XML** e persistência local em **SQLite** para gerenciamento pessoal de receitas e despesas.

* **Aluno:** Cauã Santos de Oliveira
* **Turma:** DESENVOLVIMENTO DE SISTEMAS
* **Tema:** Controle Financeiro Pessoal

---

## Requisitos Funcionais

* **RF01:** O app deve permitir cadastrar uma nova movimentação financeira com descrição, valor, tipo (Receita ou Despesa), categoria e data.
* **RF02:** O app deve listar todas as movimentações financeiras cadastradas em ordem cronológica (mais recentes primeiro) utilizando RecyclerView.
* **RF03:** O app deve exibir o resumo financeiro atualizado no topo da tela principal (Total de Receitas, Total de Despesas e Saldo Atual).
* **RF04:** O app deve permitir buscar uma movimentação pelo seu identificador (ID) para visualização ou edição.
* **RF05:** O app deve permitir editar os dados de uma movimentação financeira já cadastrada.
* **RF06:** O app deve permitir excluir uma movimentação financeira mediante diálogo de confirmação do usuário.
* **RF07:** O app deve validar os dados informados antes de salvar ou atualizar, impedindo descrição vazia, valor menor ou igual a zero, tipo inválido ou data inexistente.
* **RF08:** O app deve persistir os dados localmente em banco de dados SQLite, mantendo as informações após girar a tela ou encerrar o aplicativo.

---

## Arquitetura do Projeto

O código-fonte está organizado em pacotes por responsabilidade:

* `model`: Classe `Movimentacao`, representando a entidade principal do domínio.
* `exception`: Exceção personalizada `DadosInvalidosException`, lançada quando regras de negócio são violadas.
* `validator`: Classe Java pura `MovimentacaoValidator`, isolando toda a lógica de validação fora das Activities.
* `dao`: Classes `DatabaseHelper` (gerenciamento de versão e schema SQLite) e `MovimentacaoDAO` (operações CRUD com consultas parametrizadas).
* `com.example.controlefinanceiro`: Camada de apresentação composta por `MainActivity`, `CadastroActivity` e `MovimentacaoAdapter`.

---

## Matriz de Rastreabilidade

| Requisito | Descrição Resumida | Classes Relacionadas | Teste Unitário (JUnit) |
| :--- | :--- | :--- | :--- |
| **RF01** | Cadastro de movimentação financeira | `CadastroActivity`, `MovimentacaoDAO`, `Movimentacao` | — |
| **RF02** | Listagem de movimentações com RecyclerView | `MainActivity`, `MovimentacaoAdapter`, `MovimentacaoDAO` | — |
| **RF03** | Exibição de resumo financeiro (Saldo, Receitas, Despesas) | `MainActivity` | — |
| **RF04** | Busca de movimentação por ID | `CadastroActivity`, `MovimentacaoDAO` | — |
| **RF05** | Edição de movimentação existente | `CadastroActivity`, `MovimentacaoDAO` | — |
| **RF06** | Exclusão com diálogo de confirmação | `MainActivity`, `MovimentacaoDAO` | — |
| **RF07** | Validação de campos, valores e datas reais | `MovimentacaoValidator`, `DadosInvalidosException` | `MovimentacaoValidatorTest` (`deveAceitarMovimentacaoValida`, `deveRejeitarDescricaoVazia`, `deveRejeitarValorZeroOuNegativo`, `deveRejeitarDataInexistente`, `deveRejeitarTipoInvalido`) |
| **RF08** | Persistência local em SQLite entre sessões e rotações | `DatabaseHelper`, `MovimentacaoDAO`, `MainActivity` | — |

---

## Como Executar o Projeto

1. Clone este repositório:
   ```bash
   git clone [https://github.com/santosdev77/controle-financeiro-android.git](https://github.com/santosdev77/controle-financeiro-android.git)