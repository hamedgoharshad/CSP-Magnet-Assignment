package ir.magnet;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.Arrays;

/** Reads the text format described in the README. */
public final class PuzzleParser {
    private PuzzleParser() {
    }

    public static Puzzle parse(Reader reader) throws IOException {
        BufferedReader in = reader instanceof BufferedReader b ? b : new BufferedReader(reader);
        int[] size = nextRow(in, "board size");
        if (size.length != 2 || size[0] < 1 || size[1] < 1) {
            throw new InvalidPuzzleException("The first line must be: <rows> <columns>");
        }
        int[] rowPositives = nextRow(in, "row positive counts");
        int[] rowNegatives = nextRow(in, "row negative counts");
        int[] columnPositives = nextRow(in, "column positive counts");
        int[] columnNegatives = nextRow(in, "column negative counts");
        int[][] slots = new int[size[0]][];
        for (int r = 0; r < size[0]; r++) {
            slots[r] = nextRow(in, "board row " + (r + 1));
            if (slots[r].length != size[1]) {
                throw new InvalidPuzzleException(
                        "Board row %d has %d cells, expected %d".formatted(r + 1, slots[r].length, size[1]));
            }
        }
        return new Puzzle(rowPositives, rowNegatives, columnPositives, columnNegatives, slots);
    }

    private static int[] nextRow(BufferedReader in, String what) throws IOException {
        String line = in.readLine();
        while (line != null && line.isBlank()) {
            line = in.readLine();
        }
        if (line == null) {
            throw new InvalidPuzzleException("Unexpected end of input while reading " + what);
        }
        try {
            return Arrays.stream(line.trim().split("\\s+")).mapToInt(Integer::parseInt).toArray();
        } catch (NumberFormatException e) {
            throw new InvalidPuzzleException("Expected whole numbers for " + what + " but found: " + line);
        }
    }
}
