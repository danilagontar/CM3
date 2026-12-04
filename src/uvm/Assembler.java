package uvm;

import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.NodeTuple;
import org.yaml.snakeyaml.nodes.ScalarNode;
import org.yaml.snakeyaml.nodes.SequenceNode;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Tag;

final class Assembler {
    private static final Pattern DECIMAL = Pattern.compile("0|[1-9][0-9]*");

    List<Instruction> parse(Reader source) {
        Node root = readYaml(source);
        if (!(root instanceof SequenceNode sequence) || !Tag.SEQ.equals(root.getTag())) {
            throw new IllegalArgumentException("программа должна быть последовательностью YAML");
        }

        List<Instruction> program = new ArrayList<>();
        for (Node node : sequence.getValue()) {
            try {
                program.add(parseInstruction(node));
            } catch (IllegalArgumentException ex) {
                int line = node.getStartMark().getLine() + 1;
                throw new IllegalArgumentException("строка " + line + ": " + ex.getMessage(), ex);
            }
        }
        return program;
    }

    private Node readYaml(Reader source) {
        LoaderOptions options = new LoaderOptions();
        options.setMaxAliasesForCollections(0);
        try {
            return new Yaml(new SafeConstructor(options)).compose(source);
        } catch (YAMLException ex) {
            throw new IllegalArgumentException("некорректный YAML: " + ex.getMessage(), ex);
        }
    }

    private Instruction parseInstruction(Node node) {
        if (node instanceof ScalarNode scalar) {
            Opcode opcode = readOpcode(scalar);
            if (opcode.hasOperand()) {
                throw new IllegalArgumentException("для команды " + opcode.mnemonic() + " нужен операнд");
            }
            return new Instruction(opcode, 0);
        }
        if (node instanceof MappingNode mapping && Tag.MAP.equals(node.getTag()) && mapping.getValue().size() == 1) {
            return parseWithOperand(mapping.getValue().get(0));
        }
        throw new IllegalArgumentException("ожидалась одна команда YAML");
    }

    private Instruction parseWithOperand(NodeTuple entry) {
        Opcode opcode = readOpcode(entry.getKeyNode());
        if (!opcode.hasOperand()) {
            throw new IllegalArgumentException("команда " + opcode.mnemonic() + " пишется без операнда");
        }
        return new Instruction(opcode, readOperand(entry.getValueNode()));
    }

    private Opcode readOpcode(Node node) {
        if (!(node instanceof ScalarNode scalar) || !Tag.STR.equals(node.getTag())) {
            throw new IllegalArgumentException("имя команды должно быть строкой");
        }
        return Opcode.fromMnemonic(scalar.getValue());
    }

    private int readOperand(Node node) {
        if (!(node instanceof ScalarNode scalar) || !Tag.INT.equals(node.getTag())
                || !DECIMAL.matcher(scalar.getValue()).matches()) {
            throw new IllegalArgumentException("нужно неотрицательное десятичное целое число");
        }
        try {
            return Integer.parseInt(scalar.getValue());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("число слишком велико", ex);
        }
    }
}
