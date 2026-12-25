# Magnets puzzle solver

A small, dependency-free Java 17 solver for the Magnets logic puzzle, modelled as a [constraint satisfaction problem](https://en.wikipedia.org/wiki/Constraint_satisfaction_problem).

## Rules

The board is tiled with dominoes. Each domino is either blank or a magnet with one `+` and one `-` end, such that:

- every row and column contains exactly the stated number of `+` and `-` cells;
- equal poles never touch horizontally or vertically.

## Run

Requires JDK 17+ and Maven.

```bash
mvn verify
java -jar target/magnet-solver-1.0.0.jar examples/4x4.txt   # or pipe the puzzle to stdin
```

```
+ - + 0
- + - 0
+ - + -
- + - +
```

Exit codes: `0` solved, `1` no solution exists, `2` invalid input. Timing and node count go to stderr, so stdout is only the board.

## Input format

```
<rows> <columns>
<+ count of each row>
<- count of each row>
<+ count of each column>
<- count of each column>
<board: one line per row; the two cells of a magnet share the same number>
```

Malformed input (wrong counts, a magnet that does not cover two neighbouring cells, …) is rejected with a message that says what is wrong.

## How it works

| Class | Role |
|---|---|
| `PuzzleParser` | text → `Puzzle` |
| `Puzzle` | immutable, validated model |
| `MagnetSolver` | the search |
| `Solution` | completed board and search statistics |

A variable is a **domino**, not a cell. That makes the "opposite poles" rule true by construction and leaves three values per variable. The backtracking search

1. picks the domino with the fewest legal values left (minimum remaining values), and
2. drops a value as soon as a row or column would exceed its target, or could no longer reach it with the cells still open.

## Tests

The tests compare the solver with an independent brute-force search on 3,000 random small boards, both solvable and unsolvable, and check every returned board against the rules on sizes up to 10×12.
