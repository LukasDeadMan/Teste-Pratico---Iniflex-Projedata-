package br.com.industria.service;

import br.com.industria.model.Funcionario;
import br.com.industria.repository.FuncionarioRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class FuncionarioService {

    private static final BigDecimal SALARIO_MINIMO = new BigDecimal("1212.00");

    private final FuncionarioRepository repository;

    public FuncionarioService() {
        this.repository = new FuncionarioRepository();
    }

    public void prepararBase() {
        repository.criarTabela();
        repository.limparTabela();

        inserirDadosIniciais().forEach(repository::inserir);
    }

    public List<Funcionario> listarTodos() {
        return repository.listarTodos();
    }

    public List<Funcionario> listarOrdenadosPorId() {
        return repository.listarTodos()
                .stream()
                .sorted(Comparator.comparing(Funcionario::getId))
                .toList();
    }

    public int removerPorId(int id) {
        return repository.removerPorId(id);
    }

    public List<Funcionario> buscarPorNome(String nome) {
        String nomeNormalizado = nome == null ? "" : nome.trim();

        return repository.listarTodos()
                .stream()
                .filter(funcionario -> funcionario.getNome().equalsIgnoreCase(nomeNormalizado))
                .sorted(Comparator.comparing(Funcionario::getId))
                .toList();
    }

    public int aplicarAumentoDeDezPorCento() {
        List<Funcionario> funcionarios = repository.listarTodos();
        // O LinkedHashMap mantém a ordem da leitura caso a impressão dependa dela depois.
        Map<Integer, BigDecimal> salariosAtualizadosPorId = new LinkedHashMap<>();

        for (Funcionario funcionario : funcionarios) {
            BigDecimal novoSalario = funcionario.getSalario()
                    .multiply(new BigDecimal("1.10"))
                    .setScale(2, RoundingMode.HALF_UP);

            salariosAtualizadosPorId.put(funcionario.getId(), novoSalario);
        }

        return repository.atualizarSalariosPorId(salariosAtualizadosPorId);
    }

    public Map<String, List<Funcionario>> agruparPorFuncao() {
        return repository.listarTodos()
                .stream()
                .sorted(Comparator.comparing(Funcionario::getFuncao).thenComparing(Funcionario::getNome))
                // LinkedHashMap preserva a ordem calculada acima para a impressão no console.
                .collect(Collectors.groupingBy(
                        Funcionario::getFuncao,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
    }

    public List<Funcionario> buscarAniversariantes(int... meses) {
        List<Integer> listaMeses = new ArrayList<>();
        for (int mes : meses) {
            listaMeses.add(mes);
        }

        return repository.listarTodos()
                .stream()
                .filter(funcionario -> listaMeses.contains(funcionario.getDataNascimento().getMonthValue()))
                .toList();
    }

    public Funcionario buscarMaisVelho() {
        return repository.listarTodos()
                .stream()
                .min(Comparator.comparing(Funcionario::getDataNascimento))
                .orElseThrow(() -> new IllegalStateException("Nenhum funcionário cadastrado."));
    }

    public int calcularIdade(Funcionario funcionario) {
        return Period.between(funcionario.getDataNascimento(), LocalDate.now()).getYears();
    }

    public List<Funcionario> listarOrdenadosPorNome() {
        return repository.listarTodos()
                .stream()
                .sorted(Comparator.comparing(Funcionario::getNome))
                .toList();
    }

    public BigDecimal calcularTotalSalarios() {
        return repository.listarTodos()
                .stream()
                .map(Funcionario::getSalario)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calcularQuantidadeSalariosMinimos(Funcionario funcionario) {
        // A divisão é arredondada para duas casas para manter a saída monetária consistente.
        return funcionario.getSalario().divide(SALARIO_MINIMO, 2, RoundingMode.HALF_UP);
    }

    private List<Funcionario> inserirDadosIniciais() {
        List<Funcionario> funcionarios = new ArrayList<>();

        funcionarios.add(new Funcionario("Maria", LocalDate.of(2000, 10, 18), new BigDecimal("2009.44"), "Operador"));
        funcionarios.add(new Funcionario("João", LocalDate.of(1990, 5, 12), new BigDecimal("2284.38"), "Operador"));
        funcionarios.add(new Funcionario("Caio", LocalDate.of(1961, 5, 2), new BigDecimal("9836.14"), "Coordenador"));
        funcionarios.add(new Funcionario("Miguel", LocalDate.of(1988, 10, 14), new BigDecimal("19119.88"), "Diretor"));
        funcionarios.add(new Funcionario("Alice", LocalDate.of(1995, 1, 5), new BigDecimal("2234.68"), "Recepcionista"));
        funcionarios.add(new Funcionario("Heitor", LocalDate.of(1999, 11, 19), new BigDecimal("1582.72"), "Operador"));
        funcionarios.add(new Funcionario("Arthur", LocalDate.of(1993, 3, 31), new BigDecimal("4071.84"), "Contador"));
        funcionarios.add(new Funcionario("Laura", LocalDate.of(1994, 7, 8), new BigDecimal("3017.45"), "Gerente"));
        funcionarios.add(new Funcionario("Heloísa", LocalDate.of(2003, 5, 24), new BigDecimal("1606.85"), "Eletricista"));
        funcionarios.add(new Funcionario("Helena", LocalDate.of(1996, 9, 2), new BigDecimal("2799.93"), "Gerente"));

        return funcionarios;
    }
}
