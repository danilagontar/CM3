package uvm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HexFormat;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class Stage3Test {
    @TempDir
    Path temp;

    @Test
    void copiesArrayWithoutChangingItsSource() throws Exception {
        Path dump = MemoryTestSupport.execute(temp, "examples/copy.yaml", 10, 17);
        assertEquals(Map.of(10, 7, 11, 0, 12, 2047, 13, 42, 14, 7, 15, 0, 16, 2047, 17, 42),
                MemoryTestSupport.cells(dump, 10, 17));
        System.out.print(Files.readString(dump));
    }

    @Test
    void supportsInclusiveMaximumAddressAndReadsUnwrittenMemoryAsZero() throws Exception {
        Path source = temp.resolve("edge.yaml");
        Files.writeString(source, "- load: 2047\n- write: 131071\n- read: 1\n- write: 131070\n");
        Path dump = MemoryTestSupport.execute(temp, source.toString(), 131070, 131071);
        assertEquals(Map.of(131070, 0, 131071, 2047), MemoryTestSupport.cells(dump, 131070, 131071));
    }

    @Test
    void supportsEmptyProgramAndSingleCellRange() throws Exception {
        Path source = temp.resolve("empty.yaml");
        Files.writeString(source, "[]");
        Path dump = MemoryTestSupport.execute(temp, source.toString(), 0, 0);
        assertEquals(Map.of(0, 0), MemoryTestSupport.cells(dump, 0, 0));
    }

    @ParameterizedTest
    @CsvSource({"000000, неизвестный код", "0C00, неполная команда",
            "0C0002, неиспользуемые биты", "290080, неиспользуемые биты", "52, неиспользуемые биты"})
    void rejectsMalformedBinaryWithoutWritingDump(String bytes, String message) throws Exception {
        Path binary = temp.resolve("malformed.bin");
        Path dump = temp.resolve("dump.xml");
        Files.write(binary, HexFormat.of().parseHex(bytes));
        var result = CliTestSupport.run("interp", binary.toString(), dump.toString(), "0", "0");
        assertEquals(2, result.status());
        assertTrue(result.err().contains(message), result.err());
        assertFalse(Files.exists(dump));
    }

    @ParameterizedTest
    @CsvSource({"-1, 0", "2, 1", "0, 131072", "xyz, 2"})
    void rejectsInvalidDumpRange(String start, String end) throws Exception {
        Path binary = temp.resolve("empty.bin");
        Path dump = temp.resolve("dump.xml");
        Files.createFile(binary);
        var result = CliTestSupport.run("interp", binary.toString(), dump.toString(), start, end);
        assertEquals(2, result.status());
        assertFalse(Files.exists(dump));
    }

    @Test
    void reportsInputOutputErrors() {
        var result = CliTestSupport.run("interp", temp.resolve("missing.bin").toString(),
                temp.resolve("dump.xml").toString(), "0", "0");
        assertEquals(1, result.status());
        assertTrue(result.err().contains("Ошибка ввода-вывода"));
    }
}
