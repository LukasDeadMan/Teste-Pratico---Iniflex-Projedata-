package br.com.industria.controller;

import br.com.industria.model.Funcionario;
import br.com.industria.service.FuncionarioService;
import br.com.industria.view.FuncionarioView;

import java.util.List;
import java.util.Map;

public class FuncionarioController {

    private final FuncionarioService service;
    private final FuncionarioView view;

    public FuncionarioController() {
        this.service = new FuncionarioService();
        this.view = new FuncionarioView();
    }

    public void executar() {
        service.prepararBase();

        view.imprimirTitulo("3.1 - Funcionários inseridos");
        view.imprimirFuncionarios(service.listarTodos());

        service.removerJoao();
        view.imprimirTitulo("3.2 e 3.3 - João removido e lista formatada");
        view.imprimirFuncionarios(service.listarTodos());

        service.aplicarAumentoDeDezPorCento();
        view.imprimirTitulo("3.4 - Funcionários com 10% de aumento");
        view.imprimirFuncionarios(service.listarTodos());

        Map<String, List<Funcionario>> agrupados = service.agruparPorFuncao();
        view.imprimirTitulo("3.5 e 3.6 - Funcionários agrupados por função");
        view.imprimirAgrupadosPorFuncao(agrupados);

        view.imprimirTitulo("3.8 - Aniversariantes dos meses 10 e 12");
        view.imprimirFuncionarios(service.buscarAniversariantes(10, 12));

        Funcionario maisVelho = service.buscarMaisVelho();
        int idade = service.calcularIdade(maisVelho);
        view.imprimirTitulo("3.9 - Funcionário com maior idade");
        view.imprimirFuncionarioMaisVelho(maisVelho, idade);

        view.imprimirTitulo("3.10 - Funcionários em ordem alfabética");
        view.imprimirFuncionarios(service.listarOrdenadosPorNome());

        view.imprimirTitulo("3.11 - Total dos salários");
        view.imprimirTotalSalarios(service.calcularTotalSalarios());

        view.imprimirTitulo("3.12 - Quantos salários mínimos ganha cada funcionário");
        view.imprimirSalariosMinimos(service.listarTodos(), service::calcularQuantidadeSalariosMinimos);
    }
}