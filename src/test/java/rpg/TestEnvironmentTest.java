package rpg;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TestEnvironmentTest {
    @Test
    void canUseJava21ListApi() {
        var entries = List.of("first", "second");

        assertEquals("first", entries.getFirst());
    }
}
