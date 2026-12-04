package uvm;

import java.io.ByteArrayOutputStream;
import java.util.HexFormat;
import java.util.List;

final class MachineCode {
    private static final int OPCODE_BITS = 6;
    private static final HexFormat HEX = HexFormat.ofDelimiter(", ").withPrefix("0x").withUpperCase();

    private MachineCode() {
    }

    static byte[] encode(List<Instruction> program) {
        var bytes = new ByteArrayOutputStream();
        for (Instruction instruction : program) {
            Opcode opcode = instruction.opcode();
            int word = opcode.code() | (instruction.operand() << OPCODE_BITS);
            for (int index = 0; index < opcode.size(); index++) {
                bytes.write(word >>> (Byte.SIZE * index));
            }
        }
        return bytes.toByteArray();
    }

    static String hex(byte[] bytes) {
        return HEX.formatHex(bytes);
    }
}
