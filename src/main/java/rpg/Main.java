package rpg;

import java.sql.SQLException;
import java.util.Random;
import java.util.Scanner;

import rpg.database.Database;
import rpg.game.Game;

public class Main {
    public static void main(String[] args) {
        Database database = databaseFromEnvironment();
        if (args.length == 1 && "--check-db".equals(args[0])) {
            checkDatabaseConnection(database);
            return;
        }

        System.out.println("ダンジョン探索RPG");
        try (Scanner scanner = new Scanner(System.in)) {
            Game game = new Game(database, scanner, new Random());
            game.start();
        } catch (SQLException e) {
            throw new IllegalStateException("RPG database operation failed", e);
        }
    }

    private static Database databaseFromEnvironment() {
        String host = requiredEnvironmentVariable("DB_HOST");
        int port = Integer.parseInt(requiredEnvironmentVariable("DB_PORT"));
        String name = requiredEnvironmentVariable("DB_NAME");
        return new Database("jdbc:mariadb://" + host + ":" + port + "/" + name,
            requiredEnvironmentVariable("DB_USER"), requiredEnvironmentVariable("DB_PASSWORD"));
    }

    private static void checkDatabaseConnection(Database database) {
        try (var connection = database.getConnection()) {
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
