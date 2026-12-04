package uvm;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class Stage5Test {
    private static final int INPUT_START = 32;
    private static final int RESULT_START = 40;
    private static final int VECTOR_LENGTH = 8;

    @TempDir
    Path temp;

    @ParameterizedTest(name = "{0}")
    @MethodSource("examples")
    void invertsEveryElementIntoSeparateVector(String example, List<Integer> input, List<Integer> expected)
            throws Exception {
        int dumpEnd = RESULT_START + VECTOR_LENGTH - 1;
        Path dump = MemoryTestSupport.execute(temp, "examples/" + example, INPUT_START, dumpEnd);
        var cells = MemoryTestSupport.cells(dump, INPUT_START, dumpEnd);
        var source = vector(cells, INPUT_START);
        var result = vector(cells, RESULT_START);
        assertEquals(input, source);
        assertEquals(expected, result);
        System.out.printf("%s (XML): [%d–%d] %s → [%d–%d] %s%n",
                example, INPUT_START, RESULT_START - 1, source, RESULT_START, dumpEnd, result);
    }

    private List<Integer> vector(Map<Integer, Integer> cells, int start) {
        return IntStream.range(start, start + VECTOR_LENGTH).mapToObj(cells::get).toList();
    }

    static Stream<Arguments> examples() {
        return Stream.of(
                Arguments.of("vector.yaml", List.of(0, 1, 2, 3, 4, 5, 6, 7),
                        List.of(-1, -2, -3, -4, -5, -6, -7, -8)),
                Arguments.of("vector-varied.yaml", List.of(5, 12, 23, 42, 99, 255, 512, 1024),
                        List.of(-6, -13, -24, -43, -100, -256, -513, -1025)),
                Arguments.of("vector-limits.yaml", List.of(2047, 2046, 1024, 1023, 511, 255, 1, 0),
                        List.of(-2048, -2047, -1025, -1024, -512, -256, -2, -1)),
                Arguments.of("vector-signed.yaml", List.of(170, -86, 1365, -683, 7, -1, 2047, -257),
                        List.of(-171, 85, -1366, 682, -8, 0, -2048, 256)));
    }
}
