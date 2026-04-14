package br.com.industria.repository;

import br.com.industria.db.ConnectionFactory;
import br.com.industria.model.Funcionario;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FuncionarioRepository {

    public void criarTabela() {
        String sql = """
                CREATE TABLE IF NOT EXISTS funcionarios (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome TEXT NOT NULL,
                    data_nascimento TEXT NOT NULL,
                    salario NUMERIC NOT NULL,
                    funcao TEXT NOT NULL
                )
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao criar tabela de funcionários.", e);
        }
    }

    public void limparTabela() {
        String sql = "DELETE FROM funcionarios";

        try (Connection connection = ConnectionFactory.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao limpar tabela de funcionários.", e);
        }
    }

    public void inserir(Funcionario funcionario) {
        String sql = "INSERT INTO funcionarios (nome, data_nascimento, salario, funcao) VALUES (?, ?, ?, ?)";

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, funcionario.getNome());
            statement.setString(2, funcionario.getDataNascimento().toString());
            statement.setBigDecimal(3, funcionario.getSalario());
            statement.setString(4, funcionario.getFuncao());
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir funcionário.", e);
        }
    }

    public void removerPorNome(String nome) {
        String sql = "DELETE FROM funcionarios WHERE nome = ?";

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, nome);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover funcionário por nome.", e);
        }
    }

    public List<Funcionario> listarTodos() {
        String sql = "SELECT nome, data_nascimento, salario, funcao FROM funcionarios";
        List<Funcionario> funcionarios = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                String nome = resultSet.getString("nome");
                LocalDate dataNascimento = LocalDate.parse(resultSet.getString("data_nascimento"));
                BigDecimal salario = resultSet.getBigDecimal("salario");
                String funcao = resultSet.getString("funcao");

                funcionarios.add(new Funcionario(nome, dataNascimento, salario, funcao));
            }

            return funcionarios;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar funcionários.", e);
        }
    }

    public void atualizarSalarioPorNome(String nome, BigDecimal novoSalario) {
        String sql = "UPDATE funcionarios SET salario = ? WHERE nome = ?";

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBigDecimal(1, novoSalario);
            statement.setString(2, nome);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar salário do funcionário.", e);
        }
    }
}