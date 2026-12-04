package uvm;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;

final class MemoryTestSupport {
    private MemoryTestSupport() {
    }

    static Path execute(Path temp, String source, int start, int end) {
        Path binary = temp.resolve("program.bin");
        Path dump = temp.resolve("dump.xml");
        var assembler = CliTestSupport.run("asm", source, binary.toString());
        assertEquals(0, assembler.status(), assembler.err());
        var interpreter = CliTestSupport.run("interp", binary.toString(), dump.toString(),
                Integer.toString(start), Integer.toString(end));
        assertEquals(0, interpreter.status(), interpreter.err());
        return dump;
    }

    static Map<Integer, Integer> cells(Path dump, int start, int end) throws Exception {
        var builder = DocumentBuilderFactory.newDefaultInstance().newDocumentBuilder();
        var root = builder.parse(dump.toFile()).getDocumentElement();
        assertEquals("memory", root.getTagName());
        assertEquals(Integer.toString(start), root.getAttribute("start"));
        assertEquals(Integer.toString(end), root.getAttribute("end"));

        var entries = root.getElementsByTagName("cell");
        assertEquals(end - start + 1, entries.getLength());
        Map<Integer, Integer> data = new LinkedHashMap<>();
        for (int index = 0; index < entries.getLength(); index++) {
            Element entry = (Element) entries.item(index);
            int address = Integer.parseInt(entry.getAttribute("address"));
            assertEquals(start + index, address);
            data.put(address, Integer.parseInt(entry.getTextContent()));
        }
        return data;
    }
}
