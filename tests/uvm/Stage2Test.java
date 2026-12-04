package uvm;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HexFormat;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class Stage2Test {
    private static final String REFERENCE_BYTES = "0xCC, 0x63, 0x00, 0x29, 0x44, 0x00, 0xFD, 0x9F, 0x00, 0x12";
    private static final byte[] REFERENCE_BINARY = HexFormat.of().parseHex("CC6300294400FD9F0012");

    @TempDir
    Path temp;

    @Test
    void matchesAllReferenceBytes() throws Exception {
        Path binary = temp.resolve("spec.bin");
        var result = CliTestSupport.run("asm", "examples/spec.yaml", binary.toString(), "--test");
        assertEquals(0, result.status(), result.err());
        assertEquals("Команд собрано: 4\n" + REFERENCE_BYTES + "\n", result.out());
        assertArrayEquals(REFERENCE_BINARY, Files.readAllBytes(binary));
        System.out.print(result.out());
    }

    @Test
    void encodesFullWidthOperandsAndLeavesUnusedBitsClear() {
        var program = List.of(new Instruction(Opcode.LOAD, 2047), new Instruction(Opcode.READ, 131071),
                new Instruction(Opcode.WRITE, 131071), new Instruction(Opcode.NOT, 0));
        assertArrayEquals(HexFormat.of().parseHex("CCFF01E9FF7FFDFF7F12"), MachineCode.encode(program));
    }

    @Test
    void writesBinaryWithoutDebugOutputByDefault() throws Exception {
        Path binary = temp.resolve("spec.bin");
        var result = CliTestSupport.run("asm", "examples/spec.yaml", binary.toString());
        assertEquals(0, result.status(), result.err());
        assertEquals("Команд собрано: 4\n", result.out());
        assertArrayEquals(REFERENCE_BINARY, Files.readAllBytes(binary));
    }

    @Test
    void writesEmptyBinaryForEmptyProgram() throws Exception {
        Path source = temp.resolve("empty.yaml");
        Path binary = temp.resolve("empty.bin");
        Files.writeString(source, "[]");
        var result = CliTestSupport.run("asm", source.toString(), binary.toString());
        assertEquals(0, result.status(), result.err());
        assertEquals("Команд собрано: 0\n", result.out());
        assertEquals(0L, Files.size(binary));
    }

    @Test
    void keepsPreviousOutputOnInvalidSource() throws Exception {
        Path source = temp.resolve("invalid.yaml");
        Path binary = temp.resolve("existing.bin");
        Files.writeString(source, "- load: 2048");
        Files.write(binary, REFERENCE_BINARY);
        var result = CliTestSupport.run("asm", source.toString(), binary.toString());
        assertEquals(2, result.status());
        assertTrue(result.err().contains("строка 1"));
        assertArrayEquals(REFERENCE_BINARY, Files.readAllBytes(binary));
    }

    @Test
    void rejectsUnknownOptionWithoutCreatingOutput() {
        Path binary = temp.resolve("spec.bin");
        var result = CliTestSupport.run("asm", "examples/spec.yaml", binary.toString(), "--unknown");
        assertEquals(2, result.status());
        assertTrue(result.err().contains("Использование"));
        assertFalse(Files.exists(binary));
    }
}
