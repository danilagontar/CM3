package uvm;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

final class XmlDump {
    private XmlDump() {
    }

    static void write(Path path, int[] data, Range range) throws IOException {
        try (var writer = Files.newBufferedWriter(path)) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<memory start=\"" + range.start() + "\" end=\"" + range.end() + "\">\n");
            for (int address = range.start(); address <= range.end(); address++) {
                writer.write("  <cell address=\"" + address + "\">" + data[address] + "</cell>\n");
            }
            writer.write("</memory>\n");
        }
    }

    record Range(int start, int end) {
        Range {
            if (start < 0 || start > end || end > Interpreter.MAX_ADDRESS) {
                throw new IllegalArgumentException(
                        "нужен диапазон 0 ≤ начало ≤ конец ≤ " + Interpreter.MAX_ADDRESS);
            }
        }

        static Range parse(String start, String end) {
            try {
                return new Range(Integer.parseInt(start), Integer.parseInt(end));
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("границы диапазона должны быть целыми десятичными числами", ex);
            }
        }
    }
}
