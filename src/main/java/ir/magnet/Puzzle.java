package ir.magnet;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * An immutable, validated Magnets puzzle.
 *
 * <p>The board is tiled with dominoes. Each domino is either blank or a magnet with one
 * positive and one negative pole. Every row and column states how many poles of each kind
 * it holds, and equal poles may not touch horizontally or vertically.
 */
public final class Puzzle {
    private final int rows;
    private final int columns;
    private final int[] rowPositives;
    private final int[] rowNegatives;
    private final int[] columnPositives;
    private final int[] columnNegatives;
    private final List<Domino> dominoes;

    public Puzzle(int[] rowPositives, int[] rowNegatives,
                  int[] columnPositives, int[] columnNegatives, int[][] slots) {
        this.rows = slots.length;
        if (rows == 0 || slots[0].length == 0) {
            throw new InvalidPuzzleException("The board must have at least one cell");
        }
        this.columns = slots[0].length;
        this.rowPositives = checkedCounts("row positive", rowPositives, rows, columns);
        this.rowNegatives = checkedCounts("row negative", rowNegatives, rows, columns);
        this.columnPositives = checkedCounts("column positive", columnPositives, columns, rows);
        this.columnNegatives = checkedCounts("column negative", columnNegatives, columns, rows);
        this.dominoes = readDominoes(slots);
    }

    private static int[] checkedCounts(String name, int[] counts, int expected, int max) {
        if (counts.length != expected) {
            throw new InvalidPuzzleException(
                    "Expected %d %s counts but found %d".formatted(expected, name, counts.length));
        }
        for (int count : counts) {
            if (count < 0 || count > max) {
                throw new InvalidPuzzleException(
                        "A %s count must be between 0 and %d but was %d".formatted(name, max, count));
            }
        }
        return counts.clone();
    }

    private List<Domino> readDominoes(int[][] slots) {
        Map<Integer, List<Integer>> cellsById = new HashMap<>();
        for (int r = 0; r < rows; r++) {
            if (slots[r].length != columns) {
                throw new InvalidPuzzleException(
                        "Row %d has %d cells, expected %d".formatted(r + 1, slots[r].length, columns));
            }
            for (int c = 0; c < columns; c++) {
                cellsById.computeIfAbsent(slots[r][c], id -> new ArrayList<>()).add(r * columns + c);
            }
        }
        List<Domino> result = new ArrayList<>();
        cellsById.forEach((id, cells) -> {
            if (cells.size() != 2 || !areNeighbours(cells.get(0), cells.get(1))) {
                throw new InvalidPuzzleException(
                        "Magnet %d must cover exactly two neighbouring cells".formatted(id));
            }
            result.add(new Domino(id, cells.get(0), cells.get(1)));
        });
        result.sort((a, b) -> Integer.compare(a.first(), b.first()));
        return List.copyOf(result);
    }

    private boolean areNeighbours(int a, int b) {
        return Math.abs(rowOf(a) - rowOf(b)) + Math.abs(columnOf(a) - columnOf(b)) == 1;
    }

    public int rows() {
        return rows;
    }

    public int columns() {
        return columns;
    }

    public int cellCount() {
        return rows * columns;
    }

    public int rowOf(int cell) {
        return cell / columns;
    }

    public int columnOf(int cell) {
        return cell % columns;
    }

    public List<Domino> dominoes() {
        return dominoes;
    }

    /** Required number of {@code pole} cells per row. */
    public int[] rowTargets(Pole pole) {
        return (pole == Pole.POSITIVE ? rowPositives : rowNegatives).clone();
    }

    /** Required number of {@code pole} cells per column. */
    public int[] columnTargets(Pole pole) {
        return (pole == Pole.POSITIVE ? columnPositives : columnNegatives).clone();
    }

    /** Orthogonal neighbours of a cell. */
    public int[] neighbours(int cell) {
        int r = rowOf(cell);
        int c = columnOf(cell);
        int[] buffer = new int[4];
        int size = 0;
        if (r > 0) buffer[size++] = cell - columns;
        if (r < rows - 1) buffer[size++] = cell + columns;
        if (c > 0) buffer[size++] = cell - 1;
        if (c < columns - 1) buffer[size++] = cell + 1;
        return Arrays.copyOf(buffer, size);
    }
}
