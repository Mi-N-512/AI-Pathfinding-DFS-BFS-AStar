package org.example;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter seed (text or number): ");
        String seedInput = scanner.nextLine().trim();

        long seed = stringToSeed(seedInput);
        System.out.println("Seed value (numeric): " + seed);

        // Build and populate grid
        Grid grid = new Grid();
        grid.placeUTrap();
        RandomNoiseGenerator.apply(grid, seed, 0.15);

        // Print the clean starting grid
        printHeader("INITIAL GRID (before search)");
        GridPrinter.print(grid);

        // DFS
        resetVisited(grid);
        SearchAlgorithm.SearchResult dfsResult = new DFS().run(grid);

        printHeader("DFS — visited cells");
        GridPrinter.print(grid);

        printHeader("DFS — path found");
        resetVisited(grid);  // clear visited so path stands out cleanly
        GridPrinter.printWithPath(grid, dfsResult.path);
        printResult("DFS", dfsResult);

        // BFS
        resetVisited(grid);
        SearchAlgorithm.SearchResult bfsResult = new BFS().run(grid);

        printHeader("BFS — visited cells");
        GridPrinter.print(grid);

        printHeader("BFS — path found");
        resetVisited(grid);
        GridPrinter.printWithPath(grid, bfsResult.path);
        printResult("BFS", bfsResult);

        // A*
        resetVisited(grid);
        SearchAlgorithm.SearchResult astarResult = new AStar().run(grid);

        printHeader("A* — visited cells");
        GridPrinter.print(grid);

        printHeader("A* — path found");
        resetVisited(grid);
        GridPrinter.printWithPath(grid, astarResult.path);
        printResult("A*", astarResult);

        // Summary table
        System.out.println();
        System.out.println("╔══════════════════════╦══════════╦══════════╦══════════╗");
        System.out.println("║ Metric               ║   DFS    ║   BFS    ║    A*    ║");
        System.out.println("╠══════════════════════╬══════════╬══════════╬══════════╣");
        System.out.printf( "║ Path Cost (steps)    ║ %8d ║ %8d ║ %8d ║%n",
                dfsResult.pathCost, bfsResult.pathCost, astarResult.pathCost);
        System.out.printf( "║ Nodes Visited        ║ %8d ║ %8d ║ %8d ║%n",
                dfsResult.nodesVisited, bfsResult.nodesVisited, astarResult.nodesVisited);
        System.out.printf( "║ Execution Time (ms)  ║ %8d ║ %8d ║ %8d ║%n",
                dfsResult.timeMs, bfsResult.timeMs, astarResult.timeMs);
        System.out.println("║ Optimal?             ║    No    ║   Yes    ║   Yes    ║");
        System.out.println("╚══════════════════════╩══════════╩══════════╩══════════╝");

        scanner.close();
    }

    // Helpers
    //  Prints a clearly visible section header.

    private static void printHeader(String title) {
        System.out.println();
        System.out.println("╔══════════════════════════════════════╗");
        System.out.printf( "║  %-36s║%n", title);
        System.out.println("╚══════════════════════════════════════╝");
    }

    /*
      Converts any string to a reproducible long seed.
      Plain numbers pass through directly.
      Text strings are hashed character by character (polynomial roll).
      e.g. "hello" → deterministic long, "42" → 42L
     */
    private static long stringToSeed(String input) {
        try {
            return Long.parseLong(input);
        } catch (NumberFormatException ignored) {}

        long hash = 0;
        long multiplier = 1;
        for (char c : input.toCharArray()) {
            hash += (long) c * multiplier;
            multiplier *= 31L;
        }
        return hash;
    }

      // Clears all visited flags so each algorithm starts clean.
    private static void resetVisited(Grid grid) {
        for (int x = 0; x < Grid.WIDTH; x++) {
            for (int y = 0; y < Grid.HEIGHT; y++) {
                grid.cells[x][y].visited = false;
            }
        }
    }

     //  Prints a short inline summary for one algorithm run.
     private static void printResult(String name, SearchAlgorithm.SearchResult r) {
        System.out.printf("%n  [%s] Found: %s | Path cost: %d | Nodes visited: %d | Time: %dms%n",
                name, r.found, r.pathCost, r.nodesVisited, r.timeMs);
    }
}
