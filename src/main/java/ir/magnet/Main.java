package ir.magnet;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        System.exit(run(args));
    }

    /** Exit codes: 0 solved, 1 no solution exists, 2 bad input. */
    static int run(String[] args) {
        Puzzle puzzle;
        try (Reader in = args.length > 0
                ? Files.newBufferedReader(Path.of(args[0]))
                : new InputStreamReader(System.in, StandardCharsets.UTF_8)) {
            puzzle = PuzzleParser.parse(in);
        } catch (InvalidPuzzleException e) {
            System.err.println("Invalid puzzle: " + e.getMessage());
            return 2;
        } catch (IOException e) {
            System.err.println("Cannot read the puzzle: " + e.getMessage());
            return 2;
        }

        long start = System.nanoTime();
        Optional<Solution> solution = new MagnetSolver().solve(puzzle);
        long millis = (System.nanoTime() - start) / 1_000_000;
        if (solution.isEmpty()) {
            System.out.println("No solution");
            return 1;
        }
        System.out.print(solution.get());
        System.err.printf("Solved in %d ms, %d search nodes%n", millis, solution.get().visitedNodes());
        return 0;
    }
}
