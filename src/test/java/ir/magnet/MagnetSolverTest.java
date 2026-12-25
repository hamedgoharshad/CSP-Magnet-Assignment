package ir.magnet;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class MagnetSolverTest {
    private final MagnetSolver solver = new MagnetSolver();

    @Test
    public void solvesASingleMagnet() {
        Puzzle puzzle = new Puzzle(new int[]{1}, new int[]{1}, new int[]{0, 1}, new int[]{1, 0}, new int[][]{{1, 1}});
        assertEquals("- +\n", solver.solve(puzzle).orElseThrow().toString());
    }

    @Test
    public void reportsAnImpossiblePuzzle() {
        Puzzle puzzle = new Puzzle(new int[]{1}, new int[]{0}, new int[]{1, 0}, new int[]{0, 0}, new int[][]{{1, 1}});
        assertTrue(solver.solve(puzzle).isEmpty());
    }

    @Test
    public void equalPolesMayNotTouch() {
        // Counts alone would allow "+ -" stacked on "+ -".
        Puzzle puzzle = new Puzzle(new int[]{1, 1}, new int[]{1, 1}, new int[]{2, 0}, new int[]{0, 2},
                new int[][]{{1, 1}, {2, 2}});
        assertTrue(solver.solve(puzzle).isEmpty());
    }

    @Test
    public void solvesNonSquareAndLargeBoards() {
        Random random = new Random(7);
        for (int[] size : new int[][]{{3, 4}, {4, 3}, {2, 9}, {8, 8}, {10, 12}}) {
            for (int i = 0; i < 20; i++) {
                int[][] slots = randomTiling(size[0], size[1], random);
                Puzzle puzzle = puzzleFor(slots, randomLegalBoard(slots, random));
                assertValid(puzzle, solver.solve(puzzle).orElseThrow());
            }
        }
    }

    @Test
    public void agreesWithBruteForceOnRandomCounts() {
        Random random = new Random(42);
        int solvable = 0;
        int unsolvable = 0;
        for (int i = 0; i < 3000; i++) {
            int rows = 2 + random.nextInt(2);
            int columns = rows == 3 ? 2 + 2 * random.nextInt(2) : 2 + random.nextInt(3);
            int[][] slots = randomTiling(rows, columns, random);
            Pole[] board = randomLegalBoard(slots, random);
            // Damage half of the boards so that both outcomes are covered.
            if (random.nextBoolean()) board[random.nextInt(board.length)] = Pole.values()[random.nextInt(3)];
            Puzzle puzzle = puzzleFor(slots, board);

            Optional<Solution> solution = solver.solve(puzzle);
            assertEquals(bruteForce(puzzle, 0, new Pole[puzzle.cellCount()]), solution.isPresent());
            solution.ifPresent(s -> assertValid(puzzle, s));
            if (solution.isPresent()) solvable++; else unsolvable++;
        }
        assertTrue("both outcomes must be exercised", solvable > 300 && unsolvable > 300);
    }

    // --- independent checks, deliberately sharing no code with the solver ---

    private static void assertValid(Puzzle puzzle, Solution solution) {
        Pole[] board = new Pole[puzzle.cellCount()];
        for (int i = 0; i < board.length; i++) board[i] = solution.at(i);
        for (Domino d : puzzle.dominoes()) {
            assertEquals(board[d.first()].opposite(), board[d.second()]);
        }
        assertTrue(noEqualPolesTouch(puzzle.rows(), puzzle.columns(), board));
        assertTrue(countsMatch(puzzle, board));
        assertNotEquals(0, solution.visitedNodes());
    }

    private static boolean bruteForce(Puzzle puzzle, int index, Pole[] board) {
        if (index == puzzle.dominoes().size()) {
            return noEqualPolesTouch(puzzle.rows(), puzzle.columns(), board) && countsMatch(puzzle, board);
        }
        Domino d = puzzle.dominoes().get(index);
        for (Pole pole : Pole.values()) {
            board[d.first()] = pole;
            board[d.second()] = pole.opposite();
            if (bruteForce(puzzle, index + 1, board)) return true;
        }
        return false;
    }

    private static boolean noEqualPolesTouch(int rows, int columns, Pole[] board) {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                Pole pole = board[r * columns + c];
                if (pole == Pole.EMPTY || pole == null) continue;
                if (r + 1 < rows && board[(r + 1) * columns + c] == pole) return false;
                if (c + 1 < columns && board[r * columns + c + 1] == pole) return false;
            }
        }
        return true;
    }

    private static boolean countsMatch(Puzzle puzzle, Pole[] board) {
        for (Pole pole : new Pole[]{Pole.POSITIVE, Pole.NEGATIVE}) {
            int[][] counts = count(puzzle.rows(), puzzle.columns(), board, pole);
            if (!java.util.Arrays.equals(counts[0], puzzle.rowTargets(pole))) return false;
            if (!java.util.Arrays.equals(counts[1], puzzle.columnTargets(pole))) return false;
        }
        return true;
    }

    private static int[][] count(int rows, int columns, Pole[] board, Pole pole) {
        int[] byRow = new int[rows];
        int[] byColumn = new int[columns];
        for (int i = 0; i < board.length; i++) {
            if (board[i] == pole) {
                byRow[i / columns]++;
                byColumn[i % columns]++;
            }
        }
        return new int[][]{byRow, byColumn};
    }

    private static Puzzle puzzleFor(int[][] slots, Pole[] board) {
        int[][] positive = count(slots.length, slots[0].length, board, Pole.POSITIVE);
        int[][] negative = count(slots.length, slots[0].length, board, Pole.NEGATIVE);
        return new Puzzle(positive[0], negative[0], positive[1], negative[1], slots);
    }

    private static Pole[] randomLegalBoard(int[][] slots, Random random) {
        int rows = slots.length;
        int columns = slots[0].length;
        Pole[] board = new Pole[rows * columns];
        for (int cell = 0; cell < board.length; cell++) {
            if (board[cell] != null) continue;
            int partner = partnerOf(slots, cell);
            List<Pole> options = new ArrayList<>();
            for (Pole pole : new Pole[]{Pole.POSITIVE, Pole.NEGATIVE}) {
                board[cell] = pole;
                board[partner] = pole.opposite();
                if (noEqualPolesTouch(rows, columns, board)) options.add(pole);
            }
            Pole chosen = options.isEmpty() || random.nextInt(4) == 0
                    ? Pole.EMPTY : options.get(random.nextInt(options.size()));
            board[cell] = chosen;
            board[partner] = chosen.opposite();
        }
        return board;
    }

    private static int partnerOf(int[][] slots, int cell) {
        int columns = slots[0].length;
        int id = slots[cell / columns][cell % columns];
        for (int i = cell + 1; i < slots.length * columns; i++) {
            if (slots[i / columns][i % columns] == id) return i;
        }
        throw new AssertionError("unpaired cell " + cell);
    }

    private static int[][] randomTiling(int rows, int columns, Random random) {
        int[][] slots = new int[rows][columns];
        if (!tile(slots, 1, random)) throw new AssertionError("board cannot be tiled");
        return slots;
    }

    private static boolean tile(int[][] slots, int id, Random random) {
        for (int r = 0; r < slots.length; r++) {
            for (int c = 0; c < slots[0].length; c++) {
                if (slots[r][c] != 0) continue;
                boolean downFirst = random.nextBoolean();
                for (int attempt = 0; attempt < 2; attempt++) {
                    boolean down = downFirst == (attempt == 0);
                    int r2 = down ? r + 1 : r;
                    int c2 = down ? c : c + 1;
                    if (r2 == slots.length || c2 == slots[0].length || slots[r2][c2] != 0) continue;
                    slots[r][c] = slots[r2][c2] = id;
                    if (tile(slots, id + 1, random)) return true;
                    slots[r][c] = slots[r2][c2] = 0;
                }
                return false;
            }
        }
        return true;
    }
}
