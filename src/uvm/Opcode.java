package uvm;

import java.util.Locale;

enum Opcode {
    LOAD(12, 11),
    READ(41, 17),
    WRITE(61, 17),
    NOT(18, 0);

    private static final int SHORT_SIZE = 1;
    private static final int LONG_SIZE = 3;

    private final int code;
    private final int operandBits;

    Opcode(int code, int operandBits) {
        this.code = code;
        this.operandBits = operandBits;
    }

    int code() {
        return code;
    }

    boolean hasOperand() {
        return operandBits > 0;
    }

    int size() {
        return hasOperand() ? LONG_SIZE : SHORT_SIZE;
    }

    int maxOperand() {
        return (1 << operandBits) - 1;
    }

    String mnemonic() {
        return name().toLowerCase(Locale.ROOT);
    }

    static Opcode fromCode(int code) {
        for (Opcode opcode : values()) {
            if (opcode.code == code) {
                return opcode;
            }
        }
        throw new IllegalArgumentException("неизвестный код операции " + code);
    }

    static Opcode fromMnemonic(String mnemonic) {
        for (Opcode opcode : values()) {
            if (opcode.mnemonic().equals(mnemonic)) {
                return opcode;
            }
        }
        throw new IllegalArgumentException("неизвестная команда «" + mnemonic + "»");
    }
}
