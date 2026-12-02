package rpg.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.mariadb.MariaDBContainer;

class DatabaseSchemaTest {
    private static final MariaDBContainer DATABASE = TestDatabase.newContainer();

    @BeforeAll
    static void startDatabase() {
        DATABASE.start();
    }

    @AfterAll
    static void stopDatabase() {
        DATABASE.stop();
    }

    @Test
    void initializesSixTablesOnAnIsolatedPort() throws SQLException {
        assertNotEquals(3307, DATABASE.getMappedPort(3306));
        try (Connection connection = connect();
            Statement statement = connection.createStatement();
            ResultSet result = statement.executeQuery("SHOW TABLES")) {
            Set<String> tables = new HashSet<>();
            while (result.next()) {
                tables.add(result.getString(1));
            }
            assertEquals(Set.of("jobs", "monsters", "items", "players", "player_items", "routes"), tables);
        }
    }

    @Test
    void loadsMasterDataAndExpectedDropRate() throws SQLException {
        try (Connection connection = connect();
            Statement statement = connection.createStatement()) {
            assertEquals(3, scalar(statement, "SELECT COUNT(*) FROM jobs").intValueExact());
            assertEquals(6, scalar(statement, "SELECT COUNT(*) FROM monsters").intValueExact());
            assertEquals(6, scalar(statement, "SELECT COUNT(*) FROM items").intValueExact());
            assertEquals(new BigDecimal("100.00"), scalar(statement, "SELECT SUM(drop_rate) FROM items"));
        }
    }

    @Test
    void rejectsMissingForeignKeysAndDuplicateDirections() throws SQLException {
        try (Connection connection = connect();
            Statement statement = connection.createStatement()) {
            connection.setAutoCommit(false);
            try {
                SQLException missingPlayer = assertThrows(SQLException.class, () -> statement.executeUpdate(
                    "INSERT INTO routes (player_id, direction, event_type) VALUES (-1, 1, 'EMPTY')"));
                assertEquals(1452, missingPlayer.getErrorCode());
                statement.executeUpdate("""
                    INSERT INTO players (name, job_id, hp, max_hp, atk, def, created_at, updated_at)
                    VALUES ('Test', 1, 120, 120, 20, 15, NOW(), NOW())
                    """);
                try (var route = connection.prepareStatement("""
                    INSERT INTO routes (player_id, direction, event_type) VALUES (?, 1, 'EMPTY')
                    """)) {
                    route.setInt(1, scalar(statement, "SELECT LAST_INSERT_ID()").intValueExact());
                    assertEquals(1, route.executeUpdate());
                    assertEquals(1062, assertThrows(SQLException.class, route::executeUpdate).getErrorCode());
                }
            } finally {
                connection.rollback();
            }
        }
    }

    private static Connection connect() throws SQLException {
        return DriverManager.getConnection(DATABASE.getJdbcUrl(), DATABASE.getUsername(), DATABASE.getPassword());
    }

    private static BigDecimal scalar(Statement statement, String sql) throws SQLException {
        try (ResultSet result = statement.executeQuery(sql)) {
            result.next();
            return result.getBigDecimal(1);
        }
    }
}
