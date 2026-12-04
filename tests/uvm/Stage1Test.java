package uvm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class Stage1Test {
    private final Assembler assembler = new Assembler();

    @Test
    void matchesAllReferenceFields() throws Exception {
        try (var source = Files.newBufferedReader(Path.of("examples/spec.yaml"))) {
            var fields = assembler.parse(source).stream().map(Instruction::fields).toList();
            assertEquals(List.of("A=12, B=399", "A=41, B=272", "A=61, B=639", "A=18"), fields);
            fields.forEach(System.out::println);
        }
    }

    @Test
    void acceptsYamlFlowStyleAndFieldLimits() {
        var source = new StringReader("[{load: 0}, {load: 2047}, {read: 131071}, {write: 131071}, not]");
        var fields = assembler.parse(source).stream().map(Instruction::fields).toList();
        assertEquals(List.of("A=12, B=0", "A=12, B=2047", "A=41, B=131071", "A=61, B=131071", "A=18"), fields);
    }

    @Test
    void acceptsAnEmptySequence() {
        assertTrue(assembler.parse(new StringReader("[]")).isEmpty());
    }

    @Test
    void reportsTheSourceLine() {
        var error = assertThrows(IllegalArgumentException.class,
                () -> assembler.parse(new StringReader("- load: 1\n- write: 131072\n")));
        assertTrue(error.getMessage().contains("строка 2"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "", "load: 1", "- [load, 1]", "- {load: 1, load: 2}", "- load", "- not: 1", "- unknown",
            "- read: -1", "- load: 2048", "- write: 131072", "- load: '1'", "- load: 1.0",
            "- load: 9999999999999", "- load: 0x10", "- load: [1", "- not\n---\n- not"
    })
    void rejectsInvalidPrograms(String yaml) {
        assertThrows(IllegalArgumentException.class, () -> assembler.parse(new StringReader(yaml)));
    }
}
