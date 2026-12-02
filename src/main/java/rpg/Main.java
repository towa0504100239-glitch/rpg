package rpg;

import java.sql.SQLException;

import rpg.database.Database;

public class Main {
    public static void main(String[] args) {
        if (args.length == 1 && "--check-db".equals(args[0])) {
            checkDatabaseConnection();
            return;
        }

        System.out.println("ダンジョン探索RPG");
        System.out.println("起動成功！");
    }

    private static void checkDatabaseConnection() {
        String host = requiredEnvironmentVariable("DB_HOST");
        int port = Integer.parseInt(requiredEnvironmentVariable("DB_PORT"));
        String database = requiredEnvironmentVariable("DB_NAME");
        String user = requiredEnvironmentVariable("DB_USER");
        String password = requiredEnvironmentVariable("DB_PASSWORD");
        String url = "jdbc:mariadb://" + host + ":" + port + "/" + database;

        try (var connection = new Database(url, user, password).getConnection()) {
            if (!connection.isValid(2)) {
                throw new SQLException("Connection validation failed");
            }
            System.out.println("MariaDB connection successful");
        } catch (SQLException e) {
            throw new IllegalStateException("MariaDB connection check failed", e);
        }
    }

    private static String requiredEnvironmentVariable(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Required environment variable is not set: " + name);
        }
        return value;
    }
}
