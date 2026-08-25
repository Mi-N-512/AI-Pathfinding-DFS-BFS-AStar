package org.example;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/*
  Breadth-First Search implementation.
  Uses a FIFO queue to guarantee the shortest path on an unweighted grid.
  Marks nodes visited when expanded and counts nodes expanded.
 */
public class BFS extends SearchAlgorithm {

    @Override
    public SearchResult run(Grid grid) {

        // Store grid dimensions in local variables for easy access
        final int width  = Grid.WIDTH;
        final int height = Grid.HEIGHT;

        // This object will hold all the results we return at the end
        SearchResult result = new SearchResult();

        /*
          parentX and parentY track who discovered each cell.
          If parentX[3][5] = 2 and parentY[3][5] = 5,
          it means cell (2,5) discovered cell (3,5).
          We use this to trace the path backwards from goal to start.
         */
        int[][] parentX = new int[width][height];
        int[][] parentY = new int[width][height];

        // Set all parents to MIN_VALUE meaning "not yet discovered"
        // Also reset visited flags from any previous search run
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                parentX[x][y] = Integer.MIN_VALUE;
                parentY[x][y] = Integer.MIN_VALUE;
                grid.cells[x][y].visited = false;
            }
        }

        // Read start and goal coordinates from the grid
        int sx = grid.start.x;
        int sy = grid.start.y;
        int gx = grid.goal.x;
        int gy = grid.goal.y;

        /*
          BFS uses a FIFO queue — first cell added is first cell processed.
          This ensures we always process cells in order of distance from start.
          Cells 1 step away are processed before cells 2 steps away, and so on.
          This is why BFS always finds the shortest path.
         */
        Deque<int[]> queue  = new ArrayDeque<>();

        /*
          inQueue[x][y] = true means this cell has already been added
          to the queue and does not need to be added again.
          Without this, the same cell could be queued multiple times.
         */
        boolean[][] inQueue = new boolean[width][height];

        // Add the start cell to the queue to begin the search
        queue.addLast(new int[]{sx, sy});
        inQueue[sx][sy] = true;
        parentX[sx][sy] = -1; // -1 means "no parent" — this is the start
        parentY[sx][sy] = -1;

        long nodesVisited = 0;
        long t0 = System.nanoTime(); // record start time in nanoseconds

        while (!queue.isEmpty()) {

            // Take the next cell from the FRONT of the queue (oldest entry)
            int[] cur = queue.removeFirst();
            int cx = cur[0];
            int cy = cur[1];

            // Skip if already visited (safety check)
            if (grid.cells[cx][cy].visited) continue;

            // Mark this cell as visited
            grid.visitCell(cx, cy);           // updates the visual display
            grid.cells[cx][cy].visited = true;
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

                // Skip if neighbour is a wall
                if (grid.cells[nx][ny].obstacle) continue;

                // Only add to queue if not already queued and not already visited
                if (!inQueue[nx][ny] && !grid.cells[nx][ny].visited) {
                    queue.addLast(new int[]{nx, ny});
                    inQueue[nx][ny] = true;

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