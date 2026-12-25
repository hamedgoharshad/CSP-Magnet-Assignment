package ir.magnet;

/** Two neighbouring cells (row-major indices) covered by one magnet slot. */
public record Domino(int id, int first, int second) {
}
