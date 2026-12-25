package ir.magnet;

import org.junit.Test;

import java.io.IOException;
import java.io.StringReader;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class PuzzleParserTest {
    @Test
    public void readsRowsAndColumnsInTheRightOrder() throws IOException {
        Puzzle puzzle = parse("2 3\n1 1\n1 0\n1 1 0\n0 1 0\n\n1 1 2\n3  3 2\n");
        assertEquals(2, puzzle.rows());
        assertEquals(3, puzzle.columns());
        assertEquals(3, puzzle.dominoes().size());
        assertArrayEquals(new int[]{1, 1, 0}, puzzle.columnTargets(Pole.POSITIVE));
        assertArrayEquals(new int[]{1, 0}, puzzle.rowTargets(Pole.NEGATIVE));
    }

    @Test
    public void rejectsMalformedInputWithAUsefulMessage() {
        assertRejected("", "Unexpected end of input");
        assertRejected("2\n", "<rows> <columns>");
        assertRejected("1 2\n1\n1\n1 0\n0 x\n1 1\n", "whole numbers");
        assertRejected("1 2\n1\n1\n1 0\n0 1\n", "board row 1");
        assertRejected("1 2\n1 1\n1\n1 0\n0 1\n1 1\n", "row positive");
        assertRejected("1 2\n9\n1\n1 0\n0 1\n1 1\n", "between 0 and 2");
        assertRejected("1 2\n1\n1\n1 0\n0 1\n1 2\n", "two neighbouring cells");
        assertRejected("1 4\n1\n1\n1 0 0 0\n0 0 1 0\n1 2 1 2\n", "two neighbouring cells");
    }

    private static Puzzle parse(String text) throws IOException {
        return PuzzleParser.parse(new StringReader(text));
    }

    private static void assertRejected(String text, String expected) {
        var e = assertThrows(InvalidPuzzleException.class, () -> parse(text));
        assertTrue(e.getMessage(), e.getMessage().contains(expected));
    }
}
