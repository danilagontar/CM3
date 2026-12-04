package uvm;

record Instruction(Opcode opcode, int operand) {
    Instruction {
        if (operand < 0 || operand > opcode.maxOperand()) {
            throw new IllegalArgumentException(
                    opcode.mnemonic() + " принимает число от 0 до " + opcode.maxOperand());
        }
    }

    String fields() {
        String fieldA = "A=" + opcode.code();
        return opcode.hasOperand() ? fieldA + ", B=" + operand : fieldA;
    }
}
