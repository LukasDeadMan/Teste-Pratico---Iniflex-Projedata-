package br.com.industria.db;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {

    private static final String DB_PATH_ENV = "INDUSTRIA_DB_PATH";
    private static final String DEFAULT_DB_PATH = "data/industria.db";

    private ConnectionFactory() {
    }

    public static Connection getConnection() throws SQLException {
        // Fora do Docker, o banco cai no caminho local padrão para não depender de /data.
        String dbPath = obterCaminhoBanco();
        criarDiretorioPaiSeNecessario(dbPath);
        return DriverManager.getConnection("jdbc:sqlite:" + dbPath);
    }

    private static String obterCaminhoBanco() {
        String configurado = System.getenv(DB_PATH_ENV);
        if (configurado == null || configurado.isBlank()) {
            return DEFAULT_DB_PATH;
        }
        return configurado;
    }

    private static void criarDiretorioPaiSeNecessario(String dbPath) {
        Path caminho = Paths.get(dbPath).toAbsolutePath();
        Path diretorioPai = caminho.getParent();

        if (diretorioPai == null) {
            return;
        }

        try {
            Files.createDirectories(diretorioPai);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao preparar diretório do banco de dados.", e);
        }
    }
}
