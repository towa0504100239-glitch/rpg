package rpg.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.testcontainers.mariadb.MariaDBContainer;

class MainLaunchTest {
    @Test
    void launchesMenuAndDatabaseCheckAndReportsMissingSettings() throws Exception {
        try (var container = TestDatabase.newContainer()) {
            container.start();
            var menu = launch(container);
            assertEquals(0, menu.waitFor());
            assertTrue(output(menu).contains("新しいゲーム"));
            var check = launch(container, "--check-db");
            assertEquals(0, check.waitFor());
            assertTrue(output(check).contains("MariaDB connection successful"));
            var missing = launch(null);
            assertNotEquals(0, missing.waitFor());
            assertTrue(output(missing).contains("DB_HOST"));
        }
    }

    private Process launch(MariaDBContainer database, String... args) throws Exception {
        var command = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
            "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8", "-cp",
            System.getProperty("surefire.test.class.path"), "rpg.Main"));
        command.addAll(List.of(args));
        var builder = new ProcessBuilder(command).redirectErrorStream(true);
        var env = builder.environment();
        if (database == null) {
            env.remove("DB_HOST");
        } else {
            env.put("DB_HOST", database.getHost());
            env.put("DB_PORT", database.getMappedPort(3306).toString());
            env.put("DB_NAME", database.getDatabaseName());
            env.put("DB_USER", database.getUsername());
            env.put("DB_PASSWORD", database.getPassword());
        }
        Process process = builder.start();
        try (var stream = process.getOutputStream()) {
            stream.write("0\n".getBytes(StandardCharsets.UTF_8));
        }
        return process;
    }

    private String output(Process process) throws Exception {
        try (var stream = process.getInputStream()) {
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
