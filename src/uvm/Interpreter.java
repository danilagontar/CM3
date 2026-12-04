package uvm;

final class Interpreter {
    static final int MAX_ADDRESS = Opcode.READ.maxOperand();

    private Interpreter() {
    }

    static int[] execute(byte[] program) {
        int[] data = new int[MAX_ADDRESS + 1];
        int accumulator = 0;
        int offset = 0;
        while (offset < program.length) {
            Instruction command = MachineCode.decode(program, offset);
            switch (command.opcode()) {
                case LOAD -> accumulator = command.operand();
                case READ -> accumulator = data[command.operand()];
                case WRITE -> data[command.operand()] = accumulator;
                case NOT -> accumulator = invert(data, accumulator);
            }
            offset += command.opcode().size();
        }
        return data;
    }

    private static int invert(int[] data, int address) {
        if (address < 0 || address > MAX_ADDRESS) {
            throw new IllegalArgumentException("недопустимый адрес памяти " + address + " в команде not");
        }
        return ~data[address];
    }
}
