package ir.magnet;

/** A completed board together with the amount of search it took. */
public final class Solution {
    private final int columns;
    private final Pole[] cells;
    private final long visitedNodes;

    Solution(int columns, Pole[] cells, long visitedNodes) {
        this.columns = columns;
        this.cells = cells.clone();
        this.visitedNodes = visitedNodes;
    }

    public Pole at(int cell) {
        return cells[cell];
    }

    public long visitedNodes() {
        return visitedNodes;
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < cells.length; i++) {
            out.append(cells[i].symbol());
            out.append(i % columns == columns - 1 ? '\n' : ' ');
        }
        return out.toString();
    }
}
