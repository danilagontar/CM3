package uvm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class Stage4Test {
    @TempDir
    Path temp;

    @Test
    void invertsTheAddressedCellAndWritesTheResult() throws Exception {
        Path dump = MemoryTestSupport.execute(temp, "examples/not.yaml", 20, 26);
        assertEquals(Map.of(20, 0, 21, 42, 22, 2047, 23, -1, 24, -43, 25, -2048, 26, 42),
                MemoryTestSupport.cells(dump, 20, 26));
        System.out.print(Files.readString(dump));
    }

    @Test
    void rejectsNegativeIndirectAddressWithoutWritingDump() throws Exception {
        Path source = temp.resolve("negative-address.yaml");
        Path binary = temp.resolve("negative-address.bin");
        Path dump = temp.resolve("dump.xml");
        Files.writeString(source, "- load: 0\n- not\n- not\n");
        var assembler = CliTestSupport.run("asm", source.toString(), binary.toString());
        assertEquals(0, assembler.status(), assembler.err());

        var interpreter = CliTestSupport.run("interp", binary.toString(), dump.toString(), "0", "0");
        assertEquals(2, interpreter.status());
        assertTrue(interpreter.err().contains("недопустимый адрес памяти -1"));
        assertFalse(Files.exists(dump));
    }
}
