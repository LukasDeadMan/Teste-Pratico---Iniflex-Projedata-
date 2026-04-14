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
import java.util.Map;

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
        String sqlResetSequencia = "DELETE FROM sqlite_sequence WHERE name = 'funcionarios'";

        try (Connection connection = ConnectionFactory.getConnection()) {
            connection.setAutoCommit(false);

            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(sql);
                // Reinicia o AUTOINCREMENT para manter os IDs previsíveis ao recarregar a base.
                statement.executeUpdate(sqlResetSequencia);
                connection.commit();
            } catch (SQLException e) {
                rollbackSilencioso(connection);
                throw new RuntimeException("Erro ao limpar tabela de funcionários.", e);
            }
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

    public int removerPorId(int id) {
        String sql = "DELETE FROM funcionarios WHERE id = ?";

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            return statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover funcionário por id.", e);
        }
    }

    public List<Funcionario> listarTodos() {
        String sql = "SELECT id, nome, data_nascimento, salario, funcao FROM funcionarios ORDER BY id";
        List<Funcionario> funcionarios = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                String nome = resultSet.getString("nome");
                LocalDate dataNascimento = LocalDate.parse(resultSet.getString("data_nascimento"));
                BigDecimal salario = resultSet.getBigDecimal("salario");
                String funcao = resultSet.getString("funcao");

                funcionarios.add(new Funcionario(id, nome, dataNascimento, salario, funcao));
            }

            return funcionarios;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar funcionários.", e);
        }
    }

    public int atualizarSalarioPorId(int id, BigDecimal novoSalario) {
        String sql = "UPDATE funcionarios SET salario = ? WHERE id = ?";

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBigDecimal(1, novoSalario);
            statement.setInt(2, id);
            return statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar salário do funcionário.", e);
        }
    }

    public int atualizarSalariosPorId(Map<Integer, BigDecimal> salariosPorId) {
        String sql = "UPDATE funcionarios SET salario = ? WHERE id = ?";
        int totalAtualizados = 0;

        try (Connection connection = ConnectionFactory.getConnection()) {
            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                // O lote inteiro é tratado como uma única transação.
                for (Map.Entry<Integer, BigDecimal> entry : salariosPorId.entrySet()) {
                    statement.setBigDecimal(1, entry.getValue());
                    statement.setInt(2, entry.getKey());
                    totalAtualizados += statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException e) {
                rollbackSilencioso(connection);
                throw new RuntimeException("Erro ao atualizar salários em lote.", e);
            }
            return totalAtualizados;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar salários em lote.", e);
        }
    }

    private void rollbackSilencioso(Connection connection) {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
            // Mantém o erro original como causa principal da falha.
        }
    }
}
