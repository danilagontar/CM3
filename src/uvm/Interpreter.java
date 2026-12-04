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
                case NOT -> throw new IllegalArgumentException("команда not реализуется на этапе 4");
            }
            offset += command.opcode().size();
        }
        return data;
    }
}
