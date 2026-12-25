package ir.magnet;

/** What a single cell of the board can hold. */
public enum Pole {
    EMPTY('0'), POSITIVE('+'), NEGATIVE('-');

    private final char symbol;

    Pole(char symbol) {
        this.symbol = symbol;
    }

    public char symbol() {
        return symbol;
    }

    public Pole opposite() {
        return switch (this) {
            case EMPTY -> EMPTY;
            case POSITIVE -> NEGATIVE;
            case NEGATIVE -> POSITIVE;
        };
    }
}
