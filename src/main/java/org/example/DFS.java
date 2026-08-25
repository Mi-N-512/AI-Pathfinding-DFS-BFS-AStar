package org.example;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/*
  Iterative Depth First Search.

  Notes:
  - Uses an explicit stack.
  - Marks cells visited when expanded using grid.visitCell(x, y).
  - Records parent pointers for path reconstruction.
 */
public class DFS extends SearchAlgorithm {

    @Override
    public SearchResult run(Grid grid) {

        // Store grid dimensions in local variables for easy access
        final int width  = Grid.WIDTH;
        final int height = Grid.HEIGHT;

        // This object will hold all the results we return at the end
        SearchResult result = new SearchResult();

        /*
         * parentX and parentY track who discovered each cell.
         * If parentX[3][5] = 2 and parentY[3][5] = 5,
         * it means cell (2,5) discovered cell (3,5).
         * We use this to trace the path backwards from goal to start.
         */
        int[][] parentX = new int[width][height];
        int[][] parentY = new int[width][height];

        // Set all parents to MIN_VALUE meaning "not yet discovered"
        // Also reset visited flags from any previous search run
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                parentX[x][y] = Integer.MIN_VALUE;
                parentY[x][y] = Integer.MIN_VALUE;
                Node cell = grid.get(x, y);
                if (cell != null) cell.visited = false;
            }
        }

        // Read start and goal coordinates from the grid
        int sx = grid.start.x;
        int sy = grid.start.y;
        int gx = grid.goal.x;
        int gy = grid.goal.y;

        /*
          DFS uses a LIFO stack — last cell added is first cell processed.
          This makes the search go as DEEP as possible in one direction
          before backtracking, unlike BFS which spreads outward evenly.
          This is why DFS finds a path quickly but not necessarily
          the shortest one.
         */
        Deque<int[]> stack  = new ArrayDeque<>();

        /*
          inStack[x][y] = true means this cell has already been added
          to the stack and does not need to be added again.
         */
        boolean[][] inStack = new boolean[width][height];

        // Push the start cell onto the stack to begin the search
        stack.push(new int[]{sx, sy});
        inStack[sx][sy] = true;
        parentX[sx][sy] = -1; // -1 means "no parent" — this is the start
        parentY[sx][sy] = -1;

        long nodesVisited = 0;
        long t0 = System.nanoTime(); // record start time in nanoseconds

        while (!stack.isEmpty()) {

            // Take the next cell from the TOP of the stack (most recently added)
            int[] cur = stack.pop();
            int cx = cur[0];
            int cy = cur[1];

            // Get the actual cell object from the grid
            Node curCell = grid.get(cx, cy);
            if (curCell == null) continue;

            // Skip if already visited (can happen if cell was pushed multiple times)
            if (curCell.visited) continue;

            // Mark this cell as visited
            grid.visitCell(cx, cy);           // updates the visual display
            curCell.visited = true;
            nodesVisited++;

            // If this is the goal cell, we are done — build the path
            if (cx == gx && cy == gy) {
                long t1 = System.nanoTime();
                result.timeMs       = (t1 - t0) / 1_000_000L; // convert ns to ms
                result.found        = true;
                result.nodesVisited = nodesVisited;

                // Trace backwards from goal to start using parent arrays
                List<int[]> path = reconstructPath(parentX, parentY, gx, gy, grid);
                result.path     = path;
                // Path cost = number of steps = number of cells - 1
                result.pathCost = (path.isEmpty() ? -1 : path.size() - 1);
                return result;
            }

            // Check all 4 neighbours (up, down, left, right)
            for (int[] d : DIRS) {
                int nx = cx + d[0];
                int ny = cy + d[1];

                // Skip if neighbour is outside the grid boundary
                if (nx < 0 || ny < 0 || nx >= width || ny >= height) continue;

                // Get the actual neighbour cell object
                Node ncell = grid.get(nx, ny);
                if (ncell == null)  continue;

                // Skip if neighbour is a wall
                if (ncell.obstacle) continue;

                // Only push to stack if not already added and not already visited
                if (!inStack[nx][ny] && !ncell.visited) {
                    stack.push(new int[]{nx, ny});
                    inStack[nx][ny] = true;

                    // Record that (cx, cy) discovered this neighbour
                    parentX[nx][ny] = cx;
                    parentY[nx][ny] = cy;
                }
            }
        }

        // If we exit the loop without finding the goal, no path exists
        long t1 = System.nanoTime();
        result.timeMs       = (t1 - t0) / 1_000_000L;
        result.found        = false;
        result.nodesVisited = nodesVisited;
        result.pathCost     = -1;
        result.path         = new ArrayList<>();
        return result;
    }
}