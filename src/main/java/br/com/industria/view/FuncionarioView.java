package br.com.industria.view;

import br.com.industria.model.Funcionario;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class FuncionarioView {

    private static final DateTimeFormatter FORMATADOR_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final NumberFormat FORMATADOR_NUMERO = NumberFormat.getNumberInstance(new Locale("pt", "BR"));

    static {
        // A saída do teste pede sempre duas casas decimais.
        FORMATADOR_NUMERO.setMinimumFractionDigits(2);
        FORMATADOR_NUMERO.setMaximumFractionDigits(2);
    }

    public void imprimirTitulo(String titulo) {
        System.out.println();
        System.out.println("=== " + titulo + " ===");
    }

    public void imprimirMenu() {
        System.out.println();
        System.out.println("1 - Listar funcionários por cargos");
        System.out.println("2 - Remover funcionário por id ou nome");
        System.out.println("3 - Aplicar aumento de 10% de todos funcionários");
        System.out.println("4 - Aniversariantes dos meses 10 e 12");
        System.out.println("5 - Funcionário com maior idade");
        System.out.println("6 - Funcionários em ordem alfabética");
        System.out.println("7 - Total dos salários");
        System.out.println("8 - Salários mínimos por funcionário");
        System.out.println("9 - Reiniciar base com dados iniciais");
        System.out.println("0 - Sair");
        System.out.print("Escolha uma opção: ");
        System.out.flush();
    }

    public void imprimirMensagem(String mensagem) {
        System.out.println(mensagem);
    }

    public void imprimirFuncionarios(List<Funcionario> funcionarios) {
        if (funcionarios.isEmpty()) {
            System.out.println("Nenhum funcionário encontrado.");
            return;
        }

        for (Funcionario funcionario : funcionarios) {
            System.out.println(
                    "ID: " + formatarId(funcionario.getId()) +
                    " | Nome: " + funcionario.getNome() +
                    " | Nascimento: " + FORMATADOR_DATA.format(funcionario.getDataNascimento()) +
                    " | Salário: " + formatarNumero(funcionario.getSalario()) +
                    " | Função: " + funcionario.getFuncao()
            );
        }
    }

    public void imprimirAgrupadosPorFuncao(Map<String, List<Funcionario>> agrupados) {
        if (agrupados.isEmpty()) {
            System.out.println("Nenhum funcionário encontrado.");
            return;
        }

        // Cada chave do mapa representa uma função e seu respectivo grupo de funcionários.
        for (Map.Entry<String, List<Funcionario>> entry : agrupados.entrySet()) {
            System.out.println("Função: " + entry.getKey());
            imprimirFuncionarios(entry.getValue());
            System.out.println();
        }
    }

    public void imprimirFuncionarioMaisVelho(Funcionario funcionario, int idade) {
        System.out.println(
                "ID: " + formatarId(funcionario.getId()) +
                " | Nome: " + funcionario.getNome() +
                " | Idade: " + idade
        );
    }

    public void imprimirTotalSalarios(BigDecimal total) {
        System.out.println("Total dos salários: " + formatarNumero(total));
    }

    public void imprimirSalariosMinimos(List<Funcionario> funcionarios, java.util.function.Function<Funcionario, BigDecimal> calculadora) {
        for (Funcionario funcionario : funcionarios) {
            System.out.println(
                    "ID: " + formatarId(funcionario.getId()) +
                    " | Nome: " + funcionario.getNome() +
                    " | Salários mínimos: " + formatarNumero(calculadora.apply(funcionario))
            );
        }
    }

    private String formatarId(Integer id) {
        return id == null ? "-" : id.toString();
    }

    private String formatarNumero(BigDecimal valor) {
        return FORMATADOR_NUMERO.format(valor);
    }
}
