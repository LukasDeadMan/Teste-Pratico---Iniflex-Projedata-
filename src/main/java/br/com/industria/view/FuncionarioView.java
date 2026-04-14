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
        FORMATADOR_NUMERO.setMinimumFractionDigits(2);
        FORMATADOR_NUMERO.setMaximumFractionDigits(2);
    }

    public void imprimirTitulo(String titulo) {
        System.out.println();
        System.out.println("=== " + titulo + " ===");
    }

    public void imprimirFuncionarios(List<Funcionario> funcionarios) {
        for (Funcionario funcionario : funcionarios) {
            System.out.println(
                    "Nome: " + funcionario.getNome() +
                    " | Nascimento: " + FORMATADOR_DATA.format(funcionario.getDataNascimento()) +
                    " | Salário: " + formatarNumero(funcionario.getSalario()) +
                    " | Função: " + funcionario.getFuncao()
            );
        }
    }

    public void imprimirAgrupadosPorFuncao(Map<String, List<Funcionario>> agrupados) {
        for (Map.Entry<String, List<Funcionario>> entry : agrupados.entrySet()) {
            System.out.println("Função: " + entry.getKey());
            imprimirFuncionarios(entry.getValue());
            System.out.println();
        }
    }

    public void imprimirFuncionarioMaisVelho(Funcionario funcionario, int idade) {
        System.out.println("Nome: " + funcionario.getNome() + " | Idade: " + idade);
    }

    public void imprimirTotalSalarios(BigDecimal total) {
        System.out.println("Total dos salários: " + formatarNumero(total));
    }

    public void imprimirSalariosMinimos(List<Funcionario> funcionarios, java.util.function.Function<Funcionario, BigDecimal> calculadora) {
        for (Funcionario funcionario : funcionarios) {
            System.out.println(
                    "Nome: " + funcionario.getNome() +
                    " | Salários mínimos: " + formatarNumero(calculadora.apply(funcionario))
            );
        }
    }

    private String formatarNumero(BigDecimal valor) {
        return FORMATADOR_NUMERO.format(valor);
    }
}