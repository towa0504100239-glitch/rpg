package rpg.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.mariadb.MariaDBContainer;

class DatabaseConnectionTest {
    private static final MariaDBContainer CONTAINER = TestDatabase.newContainer();

    @BeforeAll
    static void startDatabase() {
        CONTAINER.start();
    }

    @AfterAll
    static void stopDatabase() {
        CONTAINER.stop();
    }

    @Test
    void opensAConnectionThatCanQueryTheDatabase() throws SQLException {
        Database database = new Database(CONTAINER.getJdbcUrl(), CONTAINER.getUsername(), CONTAINER.getPassword());

        try (var connection = database.getConnection();
            var statement = connection.prepareStatement("SELECT COUNT(*) FROM jobs");
            var result = statement.executeQuery()) {
            assertTrue(connection.isValid(2));
            assertTrue(result.next());
            assertEquals(3, result.getInt(1));
        }
    }

    @Test
    void propagatesAnAuthenticationFailure() {
        Database database = new Database(CONTAINER.getJdbcUrl(), CONTAINER.getUsername(),
            CONTAINER.getPassword() + "-invalid");

        SQLException failure = assertThrows(SQLException.class, database::getConnection);

        assertEquals("28000", failure.getSQLState());
    }
}
