package uvm;

import java.io.ByteArrayOutputStream;
import java.util.HexFormat;
import java.util.List;

final class MachineCode {
    private static final int OPCODE_BITS = 6;
    private static final int OPCODE_MASK = (1 << OPCODE_BITS) - 1;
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

    static Instruction decode(byte[] bytes, int offset) {
        int code = Byte.toUnsignedInt(bytes[offset]) & OPCODE_MASK;
        Opcode opcode = Opcode.fromCode(code);
        if (bytes.length - offset < opcode.size()) {
            throw new IllegalArgumentException("неполная команда по смещению " + offset);
        }

        int word = 0;
        for (int index = 0; index < opcode.size(); index++) {
            word |= Byte.toUnsignedInt(bytes[offset + index]) << (Byte.SIZE * index);
        }
        int operand = word >>> OPCODE_BITS;
        if (operand > opcode.maxOperand()) {
            throw new IllegalArgumentException("неиспользуемые биты команды по смещению " + offset);
        }
        return new Instruction(opcode, operand);
    }

    static String hex(byte[] bytes) {
        return HEX.formatHex(bytes);
    }
}
