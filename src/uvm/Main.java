package uvm;

import java.io.IOException;
import java.io.PrintStream;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class Main {
    private static final int SUCCESS = 0;
    private static final int IO_ERROR = 1;
    private static final int INPUT_ERROR = 2;
    private static final int ASM_ARGUMENTS = 3;
    private static final int ASM_TEST_ARGUMENTS = 4;
    private static final String ASM_USAGE = "Использование: ./run.sh asm <программа.yaml> <код.bin> [--test]";

    private Main() {
    }

    public static void main(String[] args) {
        System.exit(run(args, System.out, System.err));
    }

    static int run(String[] args, PrintStream out, PrintStream err) {
        try {
            if (args.length == 0 || !args[0].equals("asm")) {
                throw new IllegalArgumentException(ASM_USAGE);
            }
            assemble(args, out);
            return SUCCESS;
        } catch (IllegalArgumentException ex) {
            err.println(ex.getMessage());
            return INPUT_ERROR;
        } catch (IOException ex) {
            err.println("Ошибка ввода-вывода: " + ex.getMessage());
            return IO_ERROR;
        }
    }

    private static void assemble(String[] args, PrintStream out) throws IOException {
        boolean test = args.length == ASM_TEST_ARGUMENTS && args[3].equals("--test");
        if (args.length != ASM_ARGUMENTS && !test) {
            throw new IllegalArgumentException(ASM_USAGE);
        }
        Path input = Path.of(args[1]);
        Path output = Path.of(args[2]);
        List<Instruction> program;
        try (Reader reader = Files.newBufferedReader(input)) {
            program = new Assembler().parse(reader);
        }
        byte[] binary = MachineCode.encode(program);
        Files.write(output, binary);
        out.println("Команд собрано: " + program.size());
        if (test && binary.length > 0) {
            out.println(MachineCode.hex(binary));
        }
    }
}
