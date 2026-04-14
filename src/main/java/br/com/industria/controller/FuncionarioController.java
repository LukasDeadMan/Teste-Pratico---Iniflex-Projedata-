package br.com.industria.controller;

import br.com.industria.model.Funcionario;
import br.com.industria.service.FuncionarioService;
import br.com.industria.view.FuncionarioView;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class FuncionarioController {

    private final FuncionarioService service;
    private final FuncionarioView view;

    public FuncionarioController() {
        this.service = new FuncionarioService();
        this.view = new FuncionarioView();
    }

    public void executar() {
        reiniciarBase();

        try (Scanner scanner = new Scanner(System.in)) {
            boolean executando = true;

            // Loop principal do menu até o usuário escolher sair.
            while (executando) {
                view.imprimirMenu();
                if (!scanner.hasNextLine()) {
                    view.imprimirMensagem("Entrada finalizada. Aplicação encerrada.");
                    break;
                }
                String opcao = scanner.nextLine().trim();
                executando = processarOpcao(opcao, scanner);
            }
        }
    }

    private boolean processarOpcao(String opcao, Scanner scanner) {
        switch (opcao) {
            case "1" -> listarFuncionariosAgrupadosPorFuncao();
            case "2" -> removerFuncionario(scanner);
            case "3" -> aplicarAumento();
            case "4" -> listarAniversariantes();
            case "5" -> exibirMaisVelho();
            case "6" -> listarOrdenadosPorNome();
            case "7" -> exibirTotalSalarios();
            case "8" -> exibirSalariosMinimos();
            case "9" -> reiniciarBase();
            case "0" -> {
                view.imprimirMensagem("Aplicação encerrada.");
                return false;
            }
            default -> view.imprimirMensagem("Opção inválida. Tente novamente.");
        }

        return true;
    }

    private void reiniciarBase() {
        // O menu sempre começa com a massa de dados do enunciado.
        service.prepararBase();
        int totalFuncionarios = service.listarTodos().size();
        view.imprimirTitulo("Base inicial carregada");
        view.imprimirMensagem("Funcionários disponíveis: " + totalFuncionarios);
    }

    private void listarFuncionariosAgrupadosPorFuncao() {
        Map<String, List<Funcionario>> agrupados = service.agruparPorFuncao();
        view.imprimirTitulo("Funcionários agrupados por função");
        view.imprimirAgrupadosPorFuncao(agrupados);
    }

    private void removerFuncionario(Scanner scanner) {
        List<Funcionario> funcionarios = service.listarOrdenadosPorId();

        if (funcionarios.isEmpty()) {
            view.imprimirTitulo("Remoção de funcionário");
            view.imprimirMensagem("Nenhum funcionário disponível para remoção.");
            return;
        }

        view.imprimirTitulo("Funcionários disponíveis para remoção");
        view.imprimirFuncionarios(funcionarios);
        view.imprimirMensagem("Para remover, digite o ID ou o nome exato do funcionário. Para cancelar, pressione Enter.");

        if (!scanner.hasNextLine()) {
            view.imprimirMensagem("Entrada finalizada. Remoção cancelada.");
            return;
        }

        String valorInformado = scanner.nextLine().trim();
        if (valorInformado.isBlank()) {
            view.imprimirMensagem("Remoção cancelada.");
            return;
        }

        // Uma única entrada atende os dois casos de uso: ID numérico ou nome do funcionário.
        if (valorInformado.chars().allMatch(Character::isDigit)) {
            removerFuncionarioPorId(valorInformado);
        } else {
            removerFuncionarioPorNome(valorInformado);
        }
    }

    private void removerFuncionarioPorId(String valorInformado) {
        try {
            int id = Integer.parseInt(valorInformado);
            int totalRemovidos = service.removerPorId(id);

            view.imprimirTitulo("Remoção de funcionário");
            view.imprimirMensagem(totalRemovidos > 0
                    ? "Funcionário removido com sucesso."
                    : "Nenhum funcionário encontrado com o ID informado.");
        } catch (NumberFormatException e) {
            view.imprimirMensagem("ID inválido. Informe apenas números inteiros.");
        }
    }

    private void removerFuncionarioPorNome(String nome) {
        List<Funcionario> encontrados = service.buscarPorNome(nome);

        if (encontrados.isEmpty()) {
            view.imprimirTitulo("Remoção de funcionário");
            view.imprimirMensagem("Nenhum funcionário encontrado com esse nome.");
            return;
        }

        if (encontrados.size() > 1) {
            view.imprimirTitulo("Remoção de funcionário");
            // Como o nome não é único na base, o ID vira a chave segura para remoção.
            view.imprimirMensagem("Mais de um funcionário encontrado com esse nome. Use a remoção por ID.");
            view.imprimirFuncionarios(encontrados);
            return;
        }

        Funcionario funcionario = encontrados.getFirst();
        service.removerPorId(funcionario.getId());

        view.imprimirTitulo("Remoção de funcionário");
        view.imprimirMensagem("Funcionário removido: " + funcionario.getNome() + " (ID " + funcionario.getId() + ").");
    }

    private void aplicarAumento() {
        int totalAtualizados = service.aplicarAumentoDeDezPorCento();
        view.imprimirTitulo("Aumento de 10%");
        view.imprimirMensagem("Salários atualizados: " + totalAtualizados);
    }

    private void listarAniversariantes() {
        view.imprimirTitulo("Aniversariantes dos meses 10 e 12");
        view.imprimirFuncionarios(service.buscarAniversariantes(10, 12));
    }

    private void exibirMaisVelho() {
        if (service.listarTodos().isEmpty()) {
            view.imprimirTitulo("Funcionário com maior idade");
            view.imprimirMensagem("Nenhum funcionário disponível na base.");
            return;
        }

        Funcionario maisVelho = service.buscarMaisVelho();
        int idade = service.calcularIdade(maisVelho);
        view.imprimirTitulo("Funcionário com maior idade");
        view.imprimirFuncionarioMaisVelho(maisVelho, idade);
    }

    private void listarOrdenadosPorNome() {
        view.imprimirTitulo("Funcionários em ordem alfabética");
        view.imprimirFuncionarios(service.listarOrdenadosPorNome());
    }

    private void exibirTotalSalarios() {
        view.imprimirTitulo("Total dos salários");
        view.imprimirTotalSalarios(service.calcularTotalSalarios());
    }

    private void exibirSalariosMinimos() {
        view.imprimirTitulo("Salários mínimos por funcionário");
        view.imprimirSalariosMinimos(
                service.listarOrdenadosPorNome(),
                service::calcularQuantidadeSalariosMinimos
        );
    }
}
