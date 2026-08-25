package org.example;

import java.util.List;
import java.util.HashSet;
import java.util.Set;

/*
  Responsible for printing the grid to the console.

  Visual symbols:
    🔴  - start
    🏁  - goal
    🔵  - obstacle
    𓀦   - visited by algorithm
    ⬜  - path found (actual route)
    '  ' - empty traversable space (two spaces to match emoji width)
 */
public class GridPrinter {

    /*
      Prints the grid with visited cells only (no path overlay).
     */
    public static void print(Grid grid) {
        printWithPath(grid, null);
    }

    /*
      Prints the grid with the found path highlighted in 🟡.
      Pass null for path to skip path overlay.
     */
    public static void printWithPath(Grid grid, List<int[]> path) {

        // Build a fast lookup set of path coordinates
        Set<Integer> pathSet = new HashSet<>();
        if (path != null) {
            for (int[] p : path) {
                pathSet.add(p[0] * Grid.HEIGHT + p[1]);
            }
        }

        for (int y = 0; y < Grid.HEIGHT; y++) {

            StringBuilder row = new StringBuilder();

            for (int x = 0; x < Grid.WIDTH; x++) {

                Node n = grid.get(x, y);

                if (n == grid.start) {
                    row.append("🔴");
                } else if (n == grid.goal) {
                    row.append("🏁");
                } else if (n.obstacle) {
                    row.append("🔵");
                } else if (pathSet.contains(x * Grid.HEIGHT + y)) {
                    row.append("⬜");  // actual path
                } else if (n.visited) {
                    row.append("𓀦");   // explored but not on path
                } else {
                    row.append("  ");  // two spaces match emoji width
                }
            }

            System.out.println(row);
        }
    }
}