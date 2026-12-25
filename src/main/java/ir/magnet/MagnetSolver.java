package ir.magnet;

import java.util.List;
import java.util.Optional;

/**
 * Backtracking search over dominoes.
 *
 * <p>A variable is a whole domino, not a cell, so the "opposite poles" rule holds by
 * construction and each variable has only three values. The search
 * <ul>
 *   <li>always branches on the domino with the fewest legal values left (MRV), and</li>
 *   <li>rejects a value as soon as a row or column has too many poles, or too few open
 *       cells left to reach its target.</li>
 * </ul>
 */
public final class MagnetSolver {
    /** Pole placed on the first cell of a domino; the second cell gets the opposite. */
    private static final Pole[] VALUES = {Pole.POSITIVE, Pole.NEGATIVE, Pole.EMPTY};

    public Optional<Solution> solve(Puzzle puzzle) {
        Search search = new Search(puzzle);
        return search.run()
                ? Optional.of(new Solution(puzzle.columns(), search.board, search.visitedNodes))
                : Optional.empty();
    }

    private static final class Search {
        private final Puzzle puzzle;
        private final List<Domino> dominoes;
        private final Pole[] board;
        private final int[][] neighbours;
        private final Line[] rows;
        private final Line[] columns;
        private long visitedNodes;

        Search(Puzzle puzzle) {
            this.puzzle = puzzle;
            this.dominoes = puzzle.dominoes();
            this.board = new Pole[puzzle.cellCount()];
            this.neighbours = new int[puzzle.cellCount()][];
            for (int cell = 0; cell < neighbours.length; cell++) {
                neighbours[cell] = puzzle.neighbours(cell);
            }
            this.rows = lines(puzzle.rowTargets(Pole.POSITIVE), puzzle.rowTargets(Pole.NEGATIVE), puzzle.columns());
            this.columns = lines(puzzle.columnTargets(Pole.POSITIVE), puzzle.columnTargets(Pole.NEGATIVE), puzzle.rows());
        }

        private static Line[] lines(int[] positives, int[] negatives, int length) {
            Line[] lines = new Line[positives.length];
            for (int i = 0; i < lines.length; i++) {
                lines[i] = new Line(positives[i], negatives[i], length);
            }
            return lines;
        }

        boolean run() {
            for (Line line : rows) if (!line.isReachable()) return false;
            for (Line line : columns) if (!line.isReachable()) return false;
            return search();
        }

        private boolean search() {
            visitedNodes++;
            Domino next = null;
            int fewest = Integer.MAX_VALUE;
            for (Domino domino : dominoes) {
                if (board[domino.first()] != null) continue;
                int legal = 0;
                for (Pole value : VALUES) if (isLegal(domino, value)) legal++;
                if (legal == 0) return false;
                if (legal < fewest) {
                    fewest = legal;
                    next = domino;
                }
            }
            if (next == null) return true;

            for (Pole value : VALUES) {
                if (!isLegal(next, value)) continue;
                place(next, value);
                if (search()) return true;
                remove(next, value);
            }
            return false;
        }

        private boolean isLegal(Domino domino, Pole value) {
            if (value != Pole.EMPTY
                    && (touchesSamePole(domino.first(), value)
                    || touchesSamePole(domino.second(), value.opposite()))) {
                return false;
            }
            place(domino, value);
            boolean reachable = isReachable(domino.first()) && isReachable(domino.second());
            remove(domino, value);
            return reachable;
        }

        private boolean touchesSamePole(int cell, Pole pole) {
            for (int neighbour : neighbours[cell]) {
                if (board[neighbour] == pole) return true;
            }
            return false;
        }

        private boolean isReachable(int cell) {
            return rows[puzzle.rowOf(cell)].isReachable() && columns[puzzle.columnOf(cell)].isReachable();
        }

        private void place(Domino domino, Pole value) {
            set(domino.first(), value);
            set(domino.second(), value.opposite());
        }

        private void set(int cell, Pole pole) {
            board[cell] = pole;
            rows[puzzle.rowOf(cell)].add(pole);
            columns[puzzle.columnOf(cell)].add(pole);
        }

        private void remove(Domino domino, Pole value) {
            clear(domino.first(), value);
            clear(domino.second(), value.opposite());
        }

        private void clear(int cell, Pole pole) {
            board[cell] = null;
            rows[puzzle.rowOf(cell)].remove(pole);
            columns[puzzle.columnOf(cell)].remove(pole);
        }
    }

    /** Remaining demand of one row or column. */
    private static final class Line {
        private int positivesLeft;
        private int negativesLeft;
        private int openCells;

        Line(int positives, int negatives, int length) {
            this.positivesLeft = positives;
            this.negativesLeft = negatives;
            this.openCells = length;
        }

        void add(Pole pole) {
            openCells--;
            if (pole == Pole.POSITIVE) positivesLeft--;
            if (pole == Pole.NEGATIVE) negativesLeft--;
        }

        void remove(Pole pole) {
            openCells++;
            if (pole == Pole.POSITIVE) positivesLeft++;
            if (pole == Pole.NEGATIVE) negativesLeft++;
        }

        boolean isReachable() {
            return positivesLeft >= 0 && negativesLeft >= 0 && positivesLeft + negativesLeft <= openCells;
        }
    }
}
